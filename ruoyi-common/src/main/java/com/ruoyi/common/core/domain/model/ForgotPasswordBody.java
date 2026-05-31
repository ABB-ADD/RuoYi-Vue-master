package com.ruoyi.common.core.domain.model;

/**
 * 忘记密码请求体
 * 
 * @author ruoyi
 */
public class ForgotPasswordBody
{
    /** 公司名称 */
    private String companyName;

    /** 联系人 */
    private String contactPerson;

    /** 手机号 */
    private String phone;

    /** 验证码 */
    private String code;

    /** 验证码唯一标识 */
    private String uuid;

    public String getCompanyName()
    {
        return companyName;
    }

    public void setCompanyName(String companyName)
    {
        this.companyName = companyName;
    }

    public String getContactPerson()
    {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson)
    {
        this.contactPerson = contactPerson;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getCode()
    {
        return code;
    }

    public void setCode(String code)
    {
        this.code = code;
    }

    public String getUuid()
    {
        return uuid;
    }

    public void setUuid(String uuid)
    {
        this.uuid = uuid;
    }
}
