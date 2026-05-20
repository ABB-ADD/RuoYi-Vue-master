package com.ruoyi.common.core.domain.vo.supplier;

import java.io.Serializable;

/**
 * 供应商看板查询参数 VO
 *
 * @author ruoyi
 */
public class SupplierDashboardQueryVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 时间范围：today / 7days / 30days / 90days */
    private String range;

    /** 趋势图天数（独立于 timeRange，用于趋势折线图的粒度切换） */
    private String trendDays;

    /** 自定义起始时间（可选，格式 yyyy-MM-dd） */
    private String beginTime;

    /** 自定义结束时间（可选，格式 yyyy-MM-dd） */
    private String endTime;

    /** 最近注册列表条数（默认20） */
    private Integer recentLimit;

    public String getRange() { return range; }
    public void setRange(String range) { this.range = range; }

    public String getTrendDays() { return trendDays; }
    public void setTrendDays(String trendDays) { this.trendDays = trendDays; }

    public String getBeginTime() { return beginTime; }
    public void setBeginTime(String beginTime) { this.beginTime = beginTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public Integer getRecentLimit() { return recentLimit; }
    public void setRecentLimit(Integer recentLimit) { this.recentLimit = recentLimit; }
}
