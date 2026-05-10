package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.entity.SysUserExtend;
import com.ruoyi.common.core.domain.vo.SysUserExtendVo;
import com.ruoyi.system.mapper.SysUserExtendMapper;
import com.ruoyi.system.service.ISysUserExtendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 用户扩展信息Service实现
 * 
 * @author ruoyi
 */
@Service
public class SysUserExtendServiceImpl implements ISysUserExtendService
{
    @Autowired
    private SysUserExtendMapper userExtendMapper;

    @Override
    public int insertUserExtend(SysUserExtend userExtend)
    {
        return userExtendMapper.insertUserExtend(userExtend);
    }

    @Override
    public SysUserExtend selectUserExtendByUserId(Long userId)
    {
        return userExtendMapper.selectUserExtendByUserId(userId);
    }

    @Override
    public int updateUserExtend(SysUserExtend userExtend)
    {
        return userExtendMapper.updateUserExtend(userExtend);
    }

    @Override
    public List<SysUserExtendVo> selectUserExtendVoList(SysUserExtendVo sysUserExtendVo)
    {
        return userExtendMapper.selectUserExtendVoList(sysUserExtendVo);
    }
}
