package com.ruoyi.supplier.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;
import java.util.Date;

/**
 * 供应商申请记录 sys_user_applyrecord
 */
public class SysUserApplyRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long id;

    /** 供应商用户ID */
    private Long userId;

    /** 申请内容，JSON格式 */
    private String applyContent;

    /**
     * 申请状态：0-待提交，1-审核中，2-已通过，3-已驳回
     */
    private Integer applyStatus;

    /** 驳回原因 */
    private String rejectReason;

    /** 首次填报时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date firstFillTime;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    /** 最近一次状态变动时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastStatusUpdateTime;

    /** 是否为当前有效申请：0-否，1-是 */
    private Integer isCurrent;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getApplyContent() { return applyContent; }
    public void setApplyContent(String applyContent) { this.applyContent = applyContent; }

    public Integer getApplyStatus() { return applyStatus; }
    public void setApplyStatus(Integer applyStatus) { this.applyStatus = applyStatus; }

    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    public Date getFirstFillTime() { return firstFillTime; }
    public void setFirstFillTime(Date firstFillTime) { this.firstFillTime = firstFillTime; }

    public Date getSubmitTime() { return submitTime; }
    public void setSubmitTime(Date submitTime) { this.submitTime = submitTime; }

    public Date getLastStatusUpdateTime() { return lastStatusUpdateTime; }
    public void setLastStatusUpdateTime(Date lastStatusUpdateTime) { this.lastStatusUpdateTime = lastStatusUpdateTime; }

    public Integer getIsCurrent() { return isCurrent; }
    public void setIsCurrent(Integer isCurrent) { this.isCurrent = isCurrent; }
}
