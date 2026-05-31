package com.ruoyi.framework.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.entity.SysUserExtend;
import com.ruoyi.common.core.domain.model.ForgotPasswordBody;
import com.ruoyi.common.core.domain.model.RegisterBody;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.user.CaptchaException;
import com.ruoyi.common.exception.user.CaptchaExpireException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncFactory;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserExtendService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.mapper.SysUserMapper;

/**
 * 注册校验方法
 * 
 * @author ruoyi
 */
@Component
public class SysRegisterService
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysUserExtendService userExtendService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private RedisCache redisCache;

    /**
     * 注册
     */
    public String register(RegisterBody registerBody)
    {
        String msg = "", username = registerBody.getUsername(), password = registerBody.getPassword(),phone = registerBody.getPhone();
        SysUser sysUser = new SysUser();
        sysUser.setUserName(username);

        // 验证码开关
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled)
        {
            validateCaptcha(username, registerBody.getCode(), registerBody.getUuid());
        }

        if (StringUtils.isEmpty(username))
        {
            msg = "用户名不能为空";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            msg = "账户长度必须在2到20个字符之间";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (!userService.checkUserNameUnique(sysUser))
        {
            msg = "保存用户'" + username + "'失败，注册账号已存在";
        }
        else
        {
            sysUser.setNickName(username);
            sysUser.setPwdUpdateDate(DateUtils.getNowDate());
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
            sysUser.setPhonenumber(phone); // 设置手机号
            boolean regFlag = userService.registerUser(sysUser);
            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                // 创建用户扩展信息
                SysUserExtend userExtend = new SysUserExtend();
                userExtend.setUserId(sysUser.getUserId());
                userExtend.setCompanyName(registerBody.getCompanyName());
                userExtend.setContactPerson(registerBody.getContactPerson());
                userExtend.setCreateBy(username);
                userExtend.setCreateTime(DateUtils.getNowDate());
                userExtend.setUpdateBy(username);
                userExtend.setUpdateTime(DateUtils.getNowDate());
                userExtendService.insertUserExtend(userExtend);
                
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.REGISTER, MessageUtils.message("user.register.success")));
            }
        }
        return msg;
    }

    /**
     * 校验验证码
     * 
     * @param username 用户名
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public void validateCaptcha(String username, String code, String uuid)
    {
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null)
        {
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha))
        {
            throw new CaptchaException();
        }
    }

    /**
     * 忘记密码 - 验证身份并重置密码
     */
    public String forgotPassword(ForgotPasswordBody body)
    {
        String companyName = body.getCompanyName();
        String contactPerson = body.getContactPerson();
        String phone = body.getPhone();

        if (StringUtils.isEmpty(companyName))
        {
            return "公司名称不能为空";
        }
        if (StringUtils.isEmpty(contactPerson))
        {
            return "联系人不能为空";
        }
        if (StringUtils.isEmpty(phone))
        {
            return "手机号不能为空";
        }

        // 根据手机号查询用户
        SysUser sysUser = userMapper.selectUserByPhonenumber(phone);
        if (sysUser == null)
        {
            return "手机号验证失败，未找到匹配用户";
        }

        // 根据 userId 查询扩展信息
        SysUserExtend extend = userExtendService.selectUserExtendByUserId(sysUser.getUserId());
        if (extend == null)
        {
            return "用户扩展信息不存在，请联系管理员";
        }

        // 验证公司名称
        if (!companyName.equals(extend.getCompanyName()))
        {
            return "公司名称验证失败";
        }

        // 验证联系人
        if (!contactPerson.equals(extend.getContactPerson()))
        {
            return "联系人验证失败";
        }

        // 重置密码为 Aa123456
        String defaultPassword = "Aa123456";
        String encryptedPassword = SecurityUtils.encryptPassword(defaultPassword);
        userService.resetUserPwd(sysUser.getUserId(), encryptedPassword);

        return "OK:" + sysUser.getUserName();
    }
}
