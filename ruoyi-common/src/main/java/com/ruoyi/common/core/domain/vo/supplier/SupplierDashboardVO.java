package com.ruoyi.common.core.domain.vo.supplier;

import java.io.Serializable;
import java.util.List;

/**
 * 供应商看板 — 聚合返回 VO（单接口返回整页数据）
 *
 * @author ruoyi
 */
public class SupplierDashboardVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 数据更新时间 */
    private String updateTime;

    /** KPI 指标卡片 */
    private SupplierDashboardKpiVO kpi;

    /** 每日新增趋势 */
    private List<SupplierDashboardTrendVO> trendList;

    /** 供应商类型分布 */
    private List<SupplierDashboardItemVO> typeDistribution;

    /** 审核状态分布 */
    private List<SupplierDashboardItemVO> statusDistribution;

    /** 地域分布 TOP10 */
    private List<SupplierDashboardItemVO> regionTop10;

    /** 行业类别分布 */
    private List<SupplierDashboardItemVO> industryDistribution;

    /** 企业性质分布 */
    private List<SupplierDashboardItemVO> enterpriseNatureDistribution;

    /** 最近注册供应商列表 */
    private List<SupplierDashboardRecentVO> recentList;

    /** 预警列表 */
    private List<SupplierDashboardAlertVO> alertList;

    /** 🆕 主营业务分布（旭日图 + 二级分类 TOP10） */
    private SupplierBusinessScopeVO businessScope;

    // ==================== getters & setters ====================

    public String getUpdateTime() { return updateTime; }
    public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }

    public SupplierDashboardKpiVO getKpi() { return kpi; }
    public void setKpi(SupplierDashboardKpiVO kpi) { this.kpi = kpi; }

    public List<SupplierDashboardTrendVO> getTrendList() { return trendList; }
    public void setTrendList(List<SupplierDashboardTrendVO> trendList) { this.trendList = trendList; }

    public List<SupplierDashboardItemVO> getTypeDistribution() { return typeDistribution; }
    public void setTypeDistribution(List<SupplierDashboardItemVO> typeDistribution) { this.typeDistribution = typeDistribution; }

    public List<SupplierDashboardItemVO> getStatusDistribution() { return statusDistribution; }
    public void setStatusDistribution(List<SupplierDashboardItemVO> statusDistribution) { this.statusDistribution = statusDistribution; }

    public List<SupplierDashboardItemVO> getRegionTop10() { return regionTop10; }
    public void setRegionTop10(List<SupplierDashboardItemVO> regionTop10) { this.regionTop10 = regionTop10; }

    public List<SupplierDashboardItemVO> getIndustryDistribution() { return industryDistribution; }
    public void setIndustryDistribution(List<SupplierDashboardItemVO> industryDistribution) { this.industryDistribution = industryDistribution; }

    public List<SupplierDashboardItemVO> getEnterpriseNatureDistribution() { return enterpriseNatureDistribution; }
    public void setEnterpriseNatureDistribution(List<SupplierDashboardItemVO> enterpriseNatureDistribution) { this.enterpriseNatureDistribution = enterpriseNatureDistribution; }

    public List<SupplierDashboardRecentVO> getRecentList() { return recentList; }
    public void setRecentList(List<SupplierDashboardRecentVO> recentList) { this.recentList = recentList; }

    public List<SupplierDashboardAlertVO> getAlertList() { return alertList; }
    public void setAlertList(List<SupplierDashboardAlertVO> alertList) { this.alertList = alertList; }

    public SupplierBusinessScopeVO getBusinessScope() { return businessScope; }
    public void setBusinessScope(SupplierBusinessScopeVO businessScope) { this.businessScope = businessScope; }
}
