package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.entity.SysUserExtend;
import com.ruoyi.common.core.domain.vo.SysUserExtendVo;
import java.util.List;

/**
 * 用户扩展信息Service接口
 * 
 * @author ruoyi
 */
public interface ISysUserExtendService
{
    /**
     * 新增用户扩展信息
     * 
     * @param userExtend 用户扩展信息
     * @return 结果
     */
    public int insertUserExtend(SysUserExtend userExtend);

    /**
     * 根据用户ID查询用户扩展信息
     * 
     * @param userId 用户ID
     * @return 用户扩展信息
     */
    public SysUserExtend selectUserExtendByUserId(Long userId);

    /**
     * 修改用户扩展信息
     * 
     * @param userExtend 用户扩展信息
     * @return 结果
     */
    public int updateUserExtend(SysUserExtend userExtend);

    /**
     * 查询用户和扩展信息关联列表
     * 
     * @param sysUserExtendVo 用户扩展信息VO
     * @return 用户扩展信息集合
     */
    public List<SysUserExtendVo> selectUserExtendVoList(SysUserExtendVo sysUserExtendVo);
}
