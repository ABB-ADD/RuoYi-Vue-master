package com.ruoyi.supplier.mapper;

import com.ruoyi.supplier.domain.SysUserApplyRecord;
import java.util.List;

/**
 * 供应商申请记录 Mapper
 */
public interface SysUserApplyRecordMapper {

    /** 查询用户当前有效申请（is_current=1） */
    SysUserApplyRecord selectCurrentByUserId(Long userId);

    /** 查询用户所有申请记录（历史列表） */
    List<SysUserApplyRecord> selectListByUserId(Long userId);

    /** 根据 userId 查询最新一条申请记录 */
    SysUserApplyRecord selectByUserId(Long userId);

    /** 新增申请记录 */
    int insertApplyRecord(SysUserApplyRecord record);

    /** 更新申请记录 */
    int updateApplyRecord(SysUserApplyRecord record);

    /** 将用户所有记录的 is_current 置为 0 */
    int clearCurrentByUserId(Long userId);
}
