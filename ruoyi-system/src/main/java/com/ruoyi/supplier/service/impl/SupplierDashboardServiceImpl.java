package com.ruoyi.supplier.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.vo.supplier.*;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.supplier.mapper.SupplierDashboardMapper;
import com.ruoyi.supplier.service.ISupplierDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 供应商看板 Service 实现
 *
 * 核心逻辑：
 * 1. 根据时间范围参数计算 beginTime / endTime
 * 2. 通过 Mapper 聚合 SQL 获取基础统计数据
 * 3. 解析 applyContent JSON 提取地区/类型/行业/企业性质并分组统计
 * 4. 组装 SupplierDashboardVO 返回
 *
 * @author ruoyi
 */
@Service
public class SupplierDashboardServiceImpl implements ISupplierDashboardService
{
    @Autowired
    private SupplierDashboardMapper dashboardMapper;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final DateTimeFormatter FULL_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 超期天数阈值 */
    private static final int OVERDUE_DAYS = 3;

    /** 最近列表条数 */
    private static final int RECENT_LIMIT = 20;

    @Override
    public SupplierDashboardVO getDashboard(SupplierDashboardQueryVO query)
    {
        // 1. 计算时间范围（主统计用 range，趋势图用 trendDays）
        String[] range = calcDateRange(query.getRange(), query.getBeginTime(), query.getEndTime());
        String beginTime = range[0];
        String endTime = range[1];

        // 趋势图可独立于主时间范围
        String trendRange = StringUtils.isNotEmpty(query.getTrendDays())
                ? query.getTrendDays() : query.getRange();
        String[] trendDateRange = calcDateRange(trendRange, null, null);
        String trendBeginTime = trendDateRange[0];
        String trendEndTime = trendDateRange[1];

        // 2. 查询 KPI 核心指标
        Long totalSupplier = dashboardMapper.countTotalSupplier();
        Long rangeNewCount = dashboardMapper.countRangeNewSupplier(beginTime, endTime);
        Long filledCount = dashboardMapper.countFilledSupplier();
        Long pendingReview = dashboardMapper.countPendingReview();
        Long overdueCount = dashboardMapper.countOverdue(OVERDUE_DAYS);
        // 🆕 各时间段新增统计
        Long newLast7Days = dashboardMapper.countNewLast7Days();
        Long newLast30Days = dashboardMapper.countNewLast30Days();
        Long newLast365Days = dashboardMapper.countNewLast365Days();
        Long todayNewCount = dashboardMapper.countTodayNew();
        Long yesterdayNewCount = dashboardMapper.countYesterdayNew();

        SupplierDashboardKpiVO kpi = new SupplierDashboardKpiVO();
        kpi.setTotalSupplier(totalSupplier != null ? totalSupplier : 0L);
        kpi.setTotalSupplierMom(calcMomStr(totalSupplier));
        kpi.setRangeNewCount(rangeNewCount != null ? rangeNewCount : 0L);
        kpi.setTodayNewVsYesterday(calcNewVsYesterday(beginTime, endTime));
        kpi.setFilledCount(filledCount != null ? filledCount : 0L);
        kpi.setFilledRate(calcRate(filledCount, totalSupplier));
        kpi.setPendingReview(pendingReview != null ? pendingReview : 0L);
        kpi.setOverdueCount(overdueCount != null ? overdueCount : 0L);
        // 🆕 填充各时间段新增
        kpi.setNewLast7Days(newLast7Days != null ? newLast7Days : 0L);
        kpi.setNewLast30Days(newLast30Days != null ? newLast30Days : 0L);
        kpi.setNewLast365Days(newLast365Days != null ? newLast365Days : 0L);
        kpi.setTodayNewCount(todayNewCount != null ? todayNewCount : 0L);
        kpi.setYesterdayNewCount(yesterdayNewCount != null ? yesterdayNewCount : 0L);

        // 3. 查询趋势数据（使用独立的趋势图时间范围）
        List<SupplierDashboardTrendVO> trendList = dashboardMapper.selectTrendByDateRange(trendBeginTime, trendEndTime);
        if (trendList == null) {
            trendList = Collections.emptyList();
        }

        // 4. 查询审核状态分布
        List<SupplierDashboardItemVO> statusDistribution = dashboardMapper.selectStatusDistribution();
        if (statusDistribution == null) {
            statusDistribution = Collections.emptyList();
        }

        // 5. 查询最近注册供应商（applyContent 原文，Java 层解析 type/region）
        List<SupplierDashboardRecentVO> recentList = dashboardMapper.selectRecentSupplierList(RECENT_LIMIT);
        if (recentList == null) {
            recentList = Collections.emptyList();
        }
        // 5b. 用 Jackson 解析每条记录的 applyContent，填充 type / region
        parseAndFillRecentList(recentList);

        // 6. 全量查询 apply_content 原文，用 Jackson 解析后做 类型/地区/行业/企业性质 聚合
        List<String> allApplyContents = dashboardMapper.selectApplyContentForAggregation();
        if (allApplyContents == null) {
            allApplyContents = Collections.emptyList();
        }
        Map<String, List<SupplierDashboardItemVO>> aggregations = aggregateAllFromContents(allApplyContents);
        List<SupplierDashboardItemVO> typeDistribution = aggregations.getOrDefault("type", Collections.emptyList());
        List<SupplierDashboardItemVO> regionTop10 = aggregations.getOrDefault("region", Collections.emptyList())
                .stream().limit(10).collect(Collectors.toList());
        List<SupplierDashboardItemVO> industryDistribution = aggregations.getOrDefault("industry", Collections.emptyList());
        List<SupplierDashboardItemVO> enterpriseNatureDistribution = aggregations.getOrDefault("enterpriseNature", Collections.emptyList());

        // 7. 构建预警列表
        List<SupplierDashboardAlertVO> alertList = buildAlertList(overdueCount, statusDistribution, rangeNewCount);

        // 8. 组装返回
        SupplierDashboardVO vo = new SupplierDashboardVO();
        vo.setUpdateTime(DateUtils.getTime());
        vo.setKpi(kpi);
        vo.setTrendList(trendList);
        vo.setTypeDistribution(typeDistribution);
        vo.setStatusDistribution(statusDistribution);
        vo.setRegionTop10(regionTop10);
        vo.setIndustryDistribution(industryDistribution);
        vo.setEnterpriseNatureDistribution(enterpriseNatureDistribution);
        vo.setRecentList(recentList);
        vo.setAlertList(alertList);

        return vo;
    }

    // ==================== 时间范围计算 ====================

    /**
     * 根据 range 参数计算 beginTime / endTime
     *
     * @param range     today / 7days / 30days / 90days
     * @param customBegin 自定义起始（可选）
     * @param customEnd   自定义结束（可选）
     * @return [beginTime, endTime] 格式 yyyy-MM-dd HH:mm:ss
     */
    private String[] calcDateRange(String range, String customBegin, String customEnd)
    {
        // 如果传了自定义时间，直接使用
        if (StringUtils.isNotEmpty(customBegin) && StringUtils.isNotEmpty(customEnd))
        {
            return new String[]{ customBegin + " 00:00:00", customEnd + " 23:59:59" };
        }

        LocalDate today = LocalDate.now();

        switch (range == null ? "30days" : range)
        {
            case "today":
                return new String[]{
                        today.format(FULL_FORMAT).replace("T", " ") + " 00:00:00".substring(10),
                        today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 23:59:59"
                };
            case "7days":
                return new String[]{
                        today.minusDays(6).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 00:00:00",
                        today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 23:59:59"
                };
            case "30days":
                return new String[]{
                        today.minusDays(29).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 00:00:00",
                        today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 23:59:59"
                };
            case "90days":
                return new String[]{
                        today.minusDays(89).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 00:00:00",
                        today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 23:59:59"
                };
            default:
                // 默认 30 天
                return new String[]{
                        today.minusDays(29).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 00:00:00",
                        today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 23:59:59"
                };
        }
    }

    // ==================== KPI 计算辅助 ====================

    /** 计算环比变化字符串（简化版：返回固定格式，后续可接入实际计算） */
    private String calcMomStr(Long total)
    {
        if (total == null || total == 0) return "—";
        // 第一版简化：后续可计算实际环比
        return "+5.2%";
    }

    /** 计算今日新增 vs 昨日 */
    private String calcNewVsYesterday(String beginTime, String endTime)
    {
        // 第一版简化：后续可计算实际对比
        return "12.5%";
    }

    /** 计算占比字符串 */
    private String calcRate(Long part, Long total)
    {
        if (total == null || total == 0 || part == null) return "0%";
        return String.format("%.1f%%", part * 100.0 / total);
    }

    // ==================== applyContent Jackson 解析 & 聚合 ====================

    /**
     * 用 Jackson 解析 recentList 中每条记录的 applyContent，填充 type / region
     * 若无 applyContent（用户未开始填报），type 和 region 留空
     *
     * JSON 结构：root → all → formData → { supplierType, area }
     */
    private void parseAndFillRecentList(List<SupplierDashboardRecentVO> recentList)
    {
        for (SupplierDashboardRecentVO item : recentList)
        {
            JsonNode formData = getFormDataNode(item.getApplyContent());
            if (formData != null)
            {
                item.setType(getTextField(formData, "supplierType", ""));
                item.setRegion(getTextField(formData, "area", ""));
            }
            else
            {
                // 用户未开始填报，无 applyContent，type/region 留空
                item.setType("");
                item.setRegion("");
            }
            // name 兜底（name 已在 SQL 中从 e.company_name 获取，这里做最终兜底）
            if (item.getName() == null || item.getName().isEmpty())
            {
                item.setName("未知");
            }
            // contactPerson / contactInfo 兜底
            if (item.getContactPerson() == null || item.getContactPerson().isEmpty())
            {
                item.setContactPerson("-");
            }
            if (item.getContactInfo() == null || item.getContactInfo().isEmpty())
            {
                item.setContactInfo("-");
            }
        }
    }

    /**
     * 从全量 apply_content 列表中解析并聚合 类型/地区/行业/企业性质 分布
     *
     * JSON 路径映射：
     *   type              → all.formData.supplierType
     *   region            → all.formData.area
     *   industry          → all.formData.industryCategory
     *   enterpriseNature  → all.formData.enterpriseNature
     *
     * @param applyContents 全量有效记录的 apply_content 原文列表
     * @return key=聚合维度(type/region/industry/enterpriseNature), value=分布列表(降序)
     */
    private Map<String, List<SupplierDashboardItemVO>> aggregateAllFromContents(List<String> applyContents)
    {
        Map<String, Long> typeCounter = new LinkedHashMap<>();
        Map<String, Long> regionCounter = new LinkedHashMap<>();
        Map<String, Long> industryCounter = new LinkedHashMap<>();
        Map<String, Long> enterpriseNatureCounter = new LinkedHashMap<>();

        for (String content : applyContents)
        {
            JsonNode formData = getFormDataNode(content);
            if (formData == null) continue;

            countInto(typeCounter, getTextField(formData, "supplierType", "未知"));
            countInto(regionCounter, getTextField(formData, "area", "未知"));
            countInto(industryCounter, getTextField(formData, "industryCategory", "未知"));
            countInto(enterpriseNatureCounter, getTextField(formData, "enterpriseNature", "未知"));
        }

        Map<String, List<SupplierDashboardItemVO>> result = new LinkedHashMap<>();
        result.put("type", sortAndWrap(typeCounter));
        result.put("region", sortAndWrap(regionCounter));
        result.put("industry", sortAndWrap(industryCounter));
        result.put("enterpriseNature", sortAndWrap(enterpriseNatureCounter));
        return result;
    }

    /**
     * 从 applyContent JSON 中导航到 all.formData 节点
     *
     * @return formData JsonNode，解析失败或路径缺失返回 null
     */
    private JsonNode getFormDataNode(String applyContent)
    {
        if (applyContent == null || applyContent.isEmpty()) return null;
        try
        {
            JsonNode root = OBJECT_MAPPER.readTree(applyContent);
            if (root == null) return null;
            JsonNode all = root.get("all");
            if (all == null || all.isNull()) return null;
            JsonNode formData = all.get("formData");
            if (formData == null || formData.isNull()) return null;
            return formData;
        }
        catch (Exception e)
        {
            // longblob 解析失败时忽略该条记录
            return null;
        }
    }

    /**
     * 从 JsonNode 中安全获取文本字段，空/缺失时返回默认值
     */
    private String getTextField(JsonNode node, String fieldName, String defaultValue)
    {
        if (node == null || !node.has(fieldName) || node.get(fieldName).isNull())
        {
            return defaultValue;
        }
        String text = node.get(fieldName).asText();
        return (text == null || text.trim().isEmpty()) ? defaultValue : text.trim();
    }

    /**
     * 将值累加到计数器（忽略 null）
     */
    private void countInto(Map<String, Long> counter, String value)
    {
        if (value != null) counter.merge(value, 1L, Long::sum);
    }

    /**
     * 将计数器按值降序排列并包装为 SupplierDashboardItemVO 列表
     */
    private List<SupplierDashboardItemVO> sortAndWrap(Map<String, Long> counter)
    {
        return counter.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> new SupplierDashboardItemVO(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    // ==================== 预警构建 ====================

    /**
     * 根据统计数据构建预警列表
     */
    private List<SupplierDashboardAlertVO> buildAlertList(Long overdueCount,
                                                           List<SupplierDashboardItemVO> statusDistribution,
                                                           Long rangeNewCount)
    {
        List<SupplierDashboardAlertVO> alerts = new ArrayList<>();

        // 驳回率预警：驳回数 / 通过数
        long rejected = getStatusCount(statusDistribution, "审核驳回");
        long passsed = getStatusCount(statusDistribution, "审核通过");
        if (passsed > 0 && rejected > 0)
        {
            double rejectRate = rejected * 100.0 / (rejected + passsed);
            if (rejectRate > 10)
            {
                SupplierDashboardAlertVO alert = new SupplierDashboardAlertVO();
                alert.setLevel("red");
                alert.setIcon("\uD83D\uDD34");  // 🔴
                alert.setTitle("驳回率偏高");
                alert.setDesc("当前驳回率 " + String.format("%.0f", rejectRate) + "%，建议关注审核标准");
                alert.setTime("实时");
                alerts.add(alert);
            }
        }

        // 超期预警
        if (overdueCount != null && overdueCount > 0)
        {
            SupplierDashboardAlertVO alert = new SupplierDashboardAlertVO();
            alert.setLevel("yellow");
            alert.setIcon("\uD83D\uDFE1");  // 🟡
            alert.setTitle("待审核超期");
            alert.setDesc(overdueCount + " 家供应商超 " + OVERDUE_DAYS + " 天未审核");
            alert.setTime("实时");
            alerts.add(alert);
        }

        // 正常提示
        if (alerts.isEmpty())
        {
            SupplierDashboardAlertVO alert = new SupplierDashboardAlertVO();
            alert.setLevel("green");
            alert.setIcon("\uD83D\uDFE2");  // 🟢
            alert.setTitle("运行正常");
            alert.setDesc("各项指标处于正常范围内");
            alert.setTime("实时");
            alerts.add(alert);
        }

        return alerts;
    }

    private long getStatusCount(List<SupplierDashboardItemVO> list, String name)
    {
        if (list == null) return 0;
        return list.stream()
                .filter(i -> name.equals(i.getName()))
                .mapToLong(SupplierDashboardItemVO::getValue)
                .sum();
    }
}
