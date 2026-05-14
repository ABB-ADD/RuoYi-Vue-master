package com.ruoyi.common.core.domain.vo.supplier;

import java.io.Serializable;

/**
 * 供应商看板 KPI 指标 VO
 *
 * @author ruoyi
 */
public class SupplierDashboardKpiVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 供应商注册总数 */
    private Long totalSupplier;

    /** 环比变化（字符串，如 "+5.2%"） */
    private String totalSupplierMom;

    /** 时间范围内新增数量 */
    private Long rangeNewCount;

    /** 今日新增 vs 昨日变化（字符串） */
    private String todayNewVsYesterday;

    /** 已完成填报供应商数（审核通过） */
    private Long filledCount;

    /** 已完成填报占比 */
    private String filledRate;

    /** 待审核供应商数量 */
    private Long pendingReview;

    /** 超期未审核数量 */
    private Long overdueCount;

    // ==================== 🆕 新增：各时间段新增统计 ====================

    /** 近7天新增供应商数 */
    private Long newLast7Days;

    /** 近30天新增供应商数 */
    private Long newLast30Days;

    /** 近一年新增供应商数 */
    private Long newLast365Days;

    /** 今日新增数量 */
    private Long todayNewCount;

    /** 昨日新增数量 */
    private Long yesterdayNewCount;

    public Long getTotalSupplier() { return totalSupplier; }
    public void setTotalSupplier(Long totalSupplier) { this.totalSupplier = totalSupplier; }

    public String getTotalSupplierMom() { return totalSupplierMom; }
    public void setTotalSupplierMom(String totalSupplierMom) { this.totalSupplierMom = totalSupplierMom; }

    public Long getRangeNewCount() { return rangeNewCount; }
    public void setRangeNewCount(Long rangeNewCount) { this.rangeNewCount = rangeNewCount; }

    public String getTodayNewVsYesterday() { return todayNewVsYesterday; }
    public void setTodayNewVsYesterday(String todayNewVsYesterday) { this.todayNewVsYesterday = todayNewVsYesterday; }

    public Long getFilledCount() { return filledCount; }
    public void setFilledCount(Long filledCount) { this.filledCount = filledCount; }

    public String getFilledRate() { return filledRate; }
    public void setFilledRate(String filledRate) { this.filledRate = filledRate; }

    public Long getPendingReview() { return pendingReview; }
    public void setPendingReview(Long pendingReview) { this.pendingReview = pendingReview; }

    public Long getOverdueCount() { return overdueCount; }
    public void setOverdueCount(Long overdueCount) { this.overdueCount = overdueCount; }

    public Long getNewLast7Days() { return newLast7Days; }
    public void setNewLast7Days(Long newLast7Days) { this.newLast7Days = newLast7Days; }

    public Long getNewLast30Days() { return newLast30Days; }
    public void setNewLast30Days(Long newLast30Days) { this.newLast30Days = newLast30Days; }

    public Long getNewLast365Days() { return newLast365Days; }
    public void setNewLast365Days(Long newLast365Days) { this.newLast365Days = newLast365Days; }

    public Long getTodayNewCount() { return todayNewCount; }
    public void setTodayNewCount(Long todayNewCount) { this.todayNewCount = todayNewCount; }

    public Long getYesterdayNewCount() { return yesterdayNewCount; }
    public void setYesterdayNewCount(Long yesterdayNewCount) { this.yesterdayNewCount = yesterdayNewCount; }
}
