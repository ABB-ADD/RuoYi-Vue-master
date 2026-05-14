package com.ruoyi.common.core.domain.vo.supplier;

import java.io.Serializable;

/**
 * 供应商看板 — 通用 name/value 分布项 VO
 * 用于：类型分布、审核状态分布、行业类别分布、企业性质分布、地域分布
 *
 * @author ruoyi
 */
public class SupplierDashboardItemVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 名称（如 "制造商"、"审核中"、"广东"） */
    private String name;

    /** 数量 */
    private Long value;

    public SupplierDashboardItemVO() {}

    public SupplierDashboardItemVO(String name, Long value) {
        this.name = name;
        this.value = value;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getValue() { return value; }
    public void setValue(Long value) { this.value = value; }
}
