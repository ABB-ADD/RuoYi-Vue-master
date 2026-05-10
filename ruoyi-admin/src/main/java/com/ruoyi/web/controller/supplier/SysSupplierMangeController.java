package com.ruoyi.web.controller.supplier;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.entity.SysUserExtend;
import com.ruoyi.common.core.domain.vo.SysUserExtendVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.service.ISysUserExtendService;
import com.ruoyi.system.service.ISysUserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商管理 Controller
 *
 * 接口列表：
 *   GET    /supplierRegister/supplierMange/list       查询供应商列表
 *   GET    /supplierRegister/supplierMange/{userId}  获取供应商详细信息
 *   POST   /supplierRegister/supplierMange           新增供应商
 *   PUT    /supplierRegister/supplierMange           修改供应商
 *   DELETE /supplierRegister/supplierMange/{userIds} 删除供应商
 *   POST   /supplierRegister/supplierMange/export   导出供应商列表
 */
@RestController
@RequestMapping("/supplierRegister/supplierMange")
public class SysSupplierMangeController extends BaseController
{
    @Autowired
    private ISysUserExtendService userExtendService;

    @Autowired
    private ISysUserService userService;

    /**
     * 获取供应商列表
     */
    @PreAuthorize("@ss.hasPermi('supplier:mange:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysUserExtendVo sysUserExtendVo)
    {
        startPage();
        List<SysUserExtendVo> list = userExtendService.selectUserExtendVoList(sysUserExtendVo);
        return getDataTable(list);
    }

    /**
     * 导出供应商列表
     */
    @PreAuthorize("@ss.hasPermi('supplier:mange:export')")
    @Log(title = "供应商管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysUserExtendVo sysUserExtendVo)
    {
        List<SysUserExtendVo> list = userExtendService.selectUserExtendVoList(sysUserExtendVo);
        ExcelUtil<SysUserExtendVo> util = new ExcelUtil<SysUserExtendVo>(SysUserExtendVo.class);
        util.exportExcel(response, list, "供应商数据");
    }

    /**
     * 根据用户编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('supplier:mange:query')")
    @GetMapping(value = "/{userId}")
    public AjaxResult getInfo(@PathVariable(value = "userId", required = false) Long userId)
    {
        AjaxResult ajax = AjaxResult.success();
        if (userId != null)
        {
            SysUserExtendVo sysUserExtendVo = new SysUserExtendVo();
            sysUserExtendVo.setUserId(userId);
            List<SysUserExtendVo> list = userExtendService.selectUserExtendVoList(sysUserExtendVo);
            if (list != null && !list.isEmpty())
            {
                ajax.put(AjaxResult.DATA_TAG, list.get(0));
            }
        }
        return ajax;
    }

    /**
     * 新增供应商
     */
    @PreAuthorize("@ss.hasPermi('supplier:mange:add')")
    @Log(title = "供应商管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysUserExtendVo sysUserExtendVo)
    {
        SysUser checkUserName = new SysUser();
        checkUserName.setUserName(sysUserExtendVo.getUserName());
        if (!userService.checkUserNameUnique(checkUserName))
        {
            return error("新增供应商'" + sysUserExtendVo.getUserName() + "'失败，登录账号已存在");
        }

        SysUser checkPhone = new SysUser();
        checkPhone.setPhonenumber(sysUserExtendVo.getPhonenumber());
        if (StringUtils.isNotEmpty(sysUserExtendVo.getPhonenumber()) && !userService.checkPhoneUnique(checkPhone))
        {
            return error("新增供应商'" + sysUserExtendVo.getUserName() + "'失败，手机号码已存在");
        }

        SysUser user = new SysUser();
        user.setUserName(sysUserExtendVo.getUserName());
        user.setPhonenumber(sysUserExtendVo.getPhonenumber());
        user.setStatus(sysUserExtendVo.getStatus() != null ? sysUserExtendVo.getStatus() : "0");
        user.setCreateBy(getUsername());
        user.setPassword(SecurityUtils.encryptPassword("123456"));
        int rows = userService.insertUser(user);

        if (rows > 0)
        {
            SysUserExtend userExtend = new SysUserExtend();
            userExtend.setUserId(user.getUserId());
            userExtend.setCompanyName(sysUserExtendVo.getCompanyName());
            userExtend.setContactPerson(sysUserExtendVo.getContactPerson());
            userExtend.setCreateBy(getUsername());
            userExtendService.insertUserExtend(userExtend);
        }

        return toAjax(rows);
    }

    /**
     * 修改供应商
     */
    @PreAuthorize("@ss.hasPermi('supplier:mange:edit')")
    @Log(title = "供应商管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysUserExtendVo sysUserExtendVo)
    {
        if (sysUserExtendVo.getUserId() == null)
        {
            return error("用户ID不能为空");
        }

        userService.checkUserDataScope(sysUserExtendVo.getUserId());

        SysUser user = new SysUser();
        user.setUserId(sysUserExtendVo.getUserId());
        user.setPhonenumber(sysUserExtendVo.getPhonenumber());
        user.setStatus(sysUserExtendVo.getStatus());
        user.setUpdateBy(getUsername());
        int rows = userService.updateUser(user);

        if (rows > 0)
        {
            SysUserExtend userExtend = new SysUserExtend();
            userExtend.setUserId(sysUserExtendVo.getUserId());
            userExtend.setCompanyName(sysUserExtendVo.getCompanyName());
            userExtend.setContactPerson(sysUserExtendVo.getContactPerson());
            userExtend.setUpdateBy(getUsername());
            userExtendService.updateUserExtend(userExtend);
        }

        return toAjax(rows);
    }

    /**
     * 删除供应商
     */
    @PreAuthorize("@ss.hasPermi('supplier:mange:remove')")
    @Log(title = "供应商管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds)
    {
        return toAjax(userService.deleteUserByIds(userIds));
    }
}
