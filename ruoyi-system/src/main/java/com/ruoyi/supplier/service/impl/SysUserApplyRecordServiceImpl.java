package com.ruoyi.supplier.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.supplier.domain.SysUserApplyRecord;
import com.ruoyi.supplier.mapper.SysUserApplyRecordMapper;
import com.ruoyi.supplier.service.ISysUserApplyRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 供应商申请记录 Service 实现
 */
@Service
public class SysUserApplyRecordServiceImpl implements ISysUserApplyRecordService {

    @Autowired
    private SysUserApplyRecordMapper applyRecordMapper;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /** 申请状态常量 */
    private static final int STATUS_DRAFT    = 0; // 待提交
    private static final int STATUS_PENDING  = 1; // 审核中
    private static final int STATUS_REJECTED = 3; // 已驳回

    /**
     * 分步暂存：每次点击"下一步"调用
     * 逻辑：查找当前草稿 → 不存在则新建 → 合并 stepKey 数据 → 保存
     */
    @Override
    @Transactional
    public SysUserApplyRecord saveDraft(Long userId, String stepKey, String stepData) {
        SysUserApplyRecord record = applyRecordMapper.selectCurrentByUserId(userId);
        Date now = DateUtils.getNowDate();

        if (record == null) {
            // 首次填报：新建草稿记录
            record = new SysUserApplyRecord();
            record.setUserId(userId);
            record.setApplyStatus(STATUS_DRAFT);
            record.setIsCurrent(1);
            record.setFirstFillTime(now);
            record.setApplyContent(buildInitialContent(stepKey, stepData));
            record.setCreateBy(SecurityUtils.getUsername());
            record.setCreateTime(now);
            applyRecordMapper.insertApplyRecord(record);
        } else {
            // 已有草稿：合并当前步骤数据
            String merged = mergeStepData(record.getApplyContent(), stepKey, stepData);
            record.setApplyContent(merged);
            record.setUpdateBy(SecurityUtils.getUsername());
            applyRecordMapper.updateApplyRecord(record);
        }
        return record;
    }

    /**
     * 提交申请：草稿 → 审核中
     */
    @Override
    @Transactional
    public int submitApply(Long userId) {
        SysUserApplyRecord record = applyRecordMapper.selectCurrentByUserId(userId);
        if (record == null || record.getApplyStatus() != STATUS_DRAFT) {
            return 0;
        }
        Date now = DateUtils.getNowDate();
        record.setApplyStatus(STATUS_PENDING);
        record.setSubmitTime(now);
        record.setLastStatusUpdateTime(now);
        record.setUpdateBy(SecurityUtils.getUsername());
        return applyRecordMapper.updateApplyRecord(record);
    }

    /**
     * 获取当前有效申请（含状态、驳回原因）
     */
    @Override
    public SysUserApplyRecord getCurrentApply(Long userId) {
        return applyRecordMapper.selectCurrentByUserId(userId);
    }

    /**
     * 获取申请内容 JSON，用于驳回后回填
     */
    @Override
    public String getApplyContent(Long userId) {
        SysUserApplyRecord record = applyRecordMapper.selectCurrentByUserId(userId);
        return record != null ? record.getApplyContent() : null;
    }

    /**
     * 获取申请记录ID
     */
    @Override
    public Long getApplyRecordId(Long userId) {
        SysUserApplyRecord record = applyRecordMapper.selectCurrentByUserId(userId);
        return record != null ? record.getId() : null;
    }

    /**
     * 驳回后重新编辑提交
     * 将当前记录重置为草稿状态，清空驳回原因，更新内容
     */
    @Override
    @Transactional
    public int resubmitApply(Long userId, String fullContent) {
        SysUserApplyRecord record = applyRecordMapper.selectCurrentByUserId(userId);
        if (record == null || record.getApplyStatus() != STATUS_REJECTED) {
            return 0;
        }
        record.setApplyStatus(STATUS_DRAFT);
        record.setRejectReason(null);
        record.setApplyContent(fullContent);
        record.setLastStatusUpdateTime(DateUtils.getNowDate());
        record.setUpdateBy(SecurityUtils.getUsername());
        return applyRecordMapper.updateApplyRecord(record);
    }

    /**
     * 历史申请记录列表
     */
    @Override
    public List<SysUserApplyRecord> listApplyRecords(Long userId) {
        return applyRecordMapper.selectListByUserId(userId);
    }

    /**
     * 根据 userId 查询申请详情（最新一条）
     */
    @Override
    public SysUserApplyRecord getApplyDetailByUserId(Long userId) {
        return applyRecordMapper.selectByUserId(userId);
    }

    // -------------------------------------------------------------------------
    // 私有工具方法
    // -------------------------------------------------------------------------

    /** 构建初始 apply_content，包含第一个步骤的数据 */
    private String buildInitialContent(String stepKey, String stepData) {
        try {
            ObjectNode root = OBJECT_MAPPER.createObjectNode();
            JsonNode stepNode = OBJECT_MAPPER.readTree(stepData);
            root.set(stepKey, stepNode);
            return OBJECT_MAPPER.writeValueAsString(root);
        } catch (Exception e) {
            // 解析失败时直接包装为字符串节点，保证不丢数据
            ObjectNode root = OBJECT_MAPPER.createObjectNode();
            root.put(stepKey, stepData);
            try { return OBJECT_MAPPER.writeValueAsString(root); } catch (Exception ex) { return "{}"; }
        }
    }

    /** 将新步骤数据合并到已有 apply_content JSON 中 */
    private String mergeStepData(String existingContent, String stepKey, String stepData) {
        try {
            ObjectNode root = existingContent != null
                    ? (ObjectNode) OBJECT_MAPPER.readTree(existingContent)
                    : OBJECT_MAPPER.createObjectNode();
            JsonNode stepNode = OBJECT_MAPPER.readTree(stepData);
            root.set(stepKey, stepNode);
            return OBJECT_MAPPER.writeValueAsString(root);
        } catch (Exception e) {
            return existingContent != null ? existingContent : "{}";
        }
    }
}
