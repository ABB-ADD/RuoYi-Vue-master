package com.ruoyi.supplier.service;

import com.ruoyi.supplier.domain.SysUserApplyRecord;
import java.util.List;

/**
 * 供应商申请记录 Service 接口
 */
public interface ISysUserApplyRecordService {

    /**
     * 分步暂存申请内容
     * 每次点击"下一步"时调用，将当前步骤数据合并写入 apply_content JSON
     *
     * @param userId   用户ID
     * @param stepKey  步骤键名，如 businessDetails / contactDetails 等
     * @param stepData 当前步骤的数据（JSON字符串）
     * @return 申请记录（含 id，供前端后续步骤复用）
     */
    SysUserApplyRecord saveDraft(Long userId, String stepKey, String stepData);

    /**
     * 提交申请（待提交 → 审核中）
     */
    int submitApply(Long userId);

    /**
     * 获取当前有效申请（含状态、驳回原因）
     */
    SysUserApplyRecord getCurrentApply(Long userId);

    /**
     * 获取申请内容 JSON，用于驳回后回填页面
     */
    String getApplyContent(Long userId);

    /**
     * 获取申请记录ID
     */
    Long getApplyRecordId(Long userId);

    /**
     * 驳回后重新编辑并提交
     * 将状态重置为待提交，清空驳回原因，更新内容
     */
    int resubmitApply(Long userId, String fullContent);

    /**
     * 查询历史申请记录列表
     */
    List<SysUserApplyRecord> listApplyRecords(Long userId);

    /**
     * 根据 userId 查询申请详情（最新一条）
     */
    SysUserApplyRecord getApplyDetailByUserId(Long userId);
}
