package com.ruoyi.common.core.domain.vo.supplier;

import java.io.Serializable;

/**
 * 供应商看板 — 最近注册供应商 VO
 *
 * @author ruoyi
 */
public class SupplierDashboardRecentVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 供应商名称（公司名，来自 sys_user_extend.company_name） */
    private String name;

    /** 🆕 用户账号（来自 sys_user.user_name） */
    private String account;

    /** 🆕 联系人（来自 sys_user_extend.contact_person） */
    private String contactPerson;

    /** 🆕 联系方式（来自 sys_user.phonenumber） */
    private String contactInfo;

    /** 类型（Java 层从 applyContent JSON 解析） */
    private String type;

    /** 地区（Java 层从 applyContent JSON 解析） */
    private String region;

    /** 状态文本 */
    private String status;

    /** 注册时间 */
    private String time;

    /** 原始申请内容 JSON（longblob，Java 层解析） */
    private String applyContent;

    /** 🆕 提交时间（审核中列表用） */
    private String submitTime;

    /** 🆕 审批时间（审批通过列表用） */
    private String approveTime;

    // ==================== getters & setters ====================

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getApplyContent() { return applyContent; }
    public void setApplyContent(String applyContent) { this.applyContent = applyContent; }

    public String getSubmitTime() { return submitTime; }
    public void setSubmitTime(String submitTime) { this.submitTime = submitTime; }

    public String getApproveTime() { return approveTime; }
    public void setApproveTime(String approveTime) { this.approveTime = approveTime; }
}
