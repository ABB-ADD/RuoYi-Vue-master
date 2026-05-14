package com.ruoyi.common.core.domain.vo.supplier;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 供应商看板 — 每日新增趋势项 VO
 *
 * @author ruoyi
 */
public class SupplierDashboardTrendVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 日期（格式 M/d，如 "5/11"） */
    private String date;

    /** 当日新增数量 */
    private Long count;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }
}
