package com.ruoyi.supplier.mapper;

import com.ruoyi.common.core.domain.vo.supplier.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 供应商看板 Mapper（聚合统计查询）
 *
 * @author ruoyi
 */
public interface SupplierDashboardMapper
{
    // ==================== KPI 统计 ====================

    /** 供应商总数（sys_user 未删除） */
    Long countTotalSupplier();

    /** 时间范围内新增供应商数 */
    Long countRangeNewSupplier(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /** 已完成填报的供应商数（审核通过且当前有效） */
    Long countFilledSupplier();

    /** 待审核供应商数（审核中且当前有效） */
    Long countPendingReview();

    /** 超期未审核数量（审核中 + 提交超 3 天） */
    Long countOverdue(@Param("overdueDays") int overdueDays);
    // ==================== 🆕 各时间段新增 ====================

    /** 近7天新增供应商数 */
    Long countNewLast7Days();

    /** 近30天新增供应商数 */
    Long countNewLast30Days();

    /** 近一年新增供应商数 */
    Long countNewLast365Days();

    /** 今日新增供应商数 */
    Long countTodayNew();

    /** 昨日新增供应商数 */
    Long countYesterdayNew();
    // ==================== 趋势统计 ====================

    /** 每日新增趋势（按 submit_time 日期聚合） */
    List<SupplierDashboardTrendVO> selectTrendByDateRange(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    // ==================== 审核状态分布 ====================

    /** 按 apply_status 分组统计（仅统计 is_current=1 的记录） */
    List<SupplierDashboardItemVO> selectStatusDistribution();

    // ==================== 最近注册 ====================

    /** 最近注册的供应商列表（关联 sys_user + sys_user_extend + sys_user_applyrecord） */
    List<SupplierDashboardRecentVO> selectRecentSupplierList(@Param("limit") int limit);

    /** 查询所有有效记录的 apply_content 原文，用于 Java 层做地区/类型/行业/企业性质聚合 */
    List<String> selectApplyContentForAggregation();

    // ==================== 🆕 KPI 卡片下钻分页列表 ====================

    /** 今日新增供应商列表 */
    List<SupplierDashboardRecentVO> selectTodayNewList();

    /** 昨日新增供应商列表 */
    List<SupplierDashboardRecentVO> selectYesterdayNewList();

    /** 审批通过供应商列表（分页由 PageHelper 控制） */
    List<SupplierDashboardRecentVO> selectApprovedSupplierList();

    /** 审核中供应商列表（分页由 PageHelper 控制） */
    List<SupplierDashboardRecentVO> selectPendingSupplierList();

}
