package com.ruoyi.common.core.domain.vo.supplier;

import java.io.Serializable;

/**
 * 供应商看板 — 预警项 VO
 *
 * @author ruoyi
 */
public class SupplierDashboardAlertVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 级别：red / yellow / green */
    private String level;

    /** 图标 */
    private String icon;

    /** 标题 */
    private String title;

    /** 描述 */
    private String desc;

    /** 时间 */
    private String time;

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}
