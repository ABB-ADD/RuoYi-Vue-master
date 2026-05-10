package com.ruoyi.web.controller.supplier;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.supplier.domain.SysUserApplyRecord;
import com.ruoyi.supplier.service.ISysUserApplyRecordService;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserExtendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

/**
 * 供应商申请记录 Controller
 *
 * 接口列表：
 *   POST   /supplier/apply/draft      分步暂存（每次点下一步调用）
 *   POST   /supplier/apply/submit     提交申请
 *   GET    /supplier/apply/current    查询当前申请状态 & 驳回原因
 *   GET    /supplier/apply/content    获取申请内容（用于回填页面）
 *   PUT    /supplier/apply/resubmit   驳回后修改并重新提交
 *   GET    /supplier/apply/list       查看历史申请记录列表
 */
@RestController
@RequestMapping("/supplierRegister/apply")
public class SysUserApplyRecordController extends BaseController {

    @Autowired
    private ISysUserApplyRecordService applyRecordService;

    @Autowired
    private ISysUserExtendService userExtendService;


    @Autowired
    private ISysConfigService sysConfigService;

    // ------------------------------------------------------------------
    // 1. 分步暂存（每次点击"下一步"时调用）
    //    前端传：完整的表单数据对象 { formData: {...}, qualificationDetails: [...], ... }
    // ------------------------------------------------------------------
    @Log(title = "供应商申请-暂存", businessType = BusinessType.INSERT)
    @PostMapping("/draft")
    public AjaxResult saveDraft(@RequestBody Map<String, Object> draftData) {
        Long userId = getUserId();
//        print(userId);
        if (userId == null) {
            return error("用户未登录，请先登录");
        }
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String fullData = objectMapper.writeValueAsString(draftData);
            SysUserApplyRecord record = applyRecordService.saveDraft(userId, "all", fullData);
            // 返回记录 id，前端可存起来用于后续步骤定位
            AjaxResult result = success("暂存成功");
            result.put("recordId", record.getId());
            return result;
        } catch (Exception e) {
            return error("数据序列化失败: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // 2. 提交申请（所有步骤填完后调用）
    // ------------------------------------------------------------------
    @Log(title = "供应商申请-提交", businessType = BusinessType.UPDATE)
    @PostMapping("/submit")
    public AjaxResult submitApply() {
        Long userId = getUserId();
        int rows = applyRecordService.submitApply(userId);
        return rows > 0 ? success("提交成功") : error("当前没有可提交的草稿，请先填写申请信息");
    }

    // ------------------------------------------------------------------
    // 3. 查询当前申请状态（含驳回原因）
    //    前端用于：进入"我的申请"页面时展示状态
    // ------------------------------------------------------------------
    @GetMapping("/current")
    public AjaxResult getCurrentApply() {
        Long userId = getUserId();
        SysUserApplyRecord record = applyRecordService.getCurrentApply(userId);
        if (record == null) {
            return AjaxResult.success("暂无申请记录");
        }
        return success(record);
    }

    // ------------------------------------------------------------------
    // 4. 获取申请内容（用于驳回后回填页面）
    //    前端拿到 JSON 后按 key 分发给各步骤表单
    // ------------------------------------------------------------------
    @GetMapping("/content")
    public AjaxResult getApplyContent() {
        Long userId = getUserId();
        String content = applyRecordService.getApplyContent(userId);
        AjaxResult result = success();
        if (userExtendService.selectUserExtendByUserId(userId) != null) {
            result.put("companyName", userExtendService.selectUserExtendByUserId(userId).getCompanyName());
        }
        if (content == null) {
            return result;
        }
        result.put("applyContent", content);
        result.put("recordId", applyRecordService.getApplyRecordId(userId));
        return result;
    }

    // ------------------------------------------------------------------
    // 5. 驳回后修改并重新提交
    //    前端传完整的 applyContent JSON 字符串
    // ------------------------------------------------------------------
    @Log(title = "供应商申请-重新提交", businessType = BusinessType.UPDATE)
    @PutMapping("/resubmit")
    public AjaxResult resubmitApply(@RequestBody Map<String, Object> body) {
        Long userId = getUserId();
        String fullContent = body.get("applyContent") != null
                ? body.get("applyContent").toString()
                : "{}";
        int rows = applyRecordService.resubmitApply(userId, fullContent);
        return rows > 0 ? success("重新提交成功") : error("当前申请不处于驳回状态，无法重新提交");
    }

    // ------------------------------------------------------------------
    // 6. 历史申请记录列表（分页）
    // ------------------------------------------------------------------
    @GetMapping("/list")
    public TableDataInfo listApplyRecords() {
        Long userId = getUserId();
        startPage();
        List<SysUserApplyRecord> list = applyRecordService.listApplyRecords(userId);
        return getDataTable(list);
    }

    // ------------------------------------------------------------------
    // 7. 根据 userId 查询申请详情（用于管理员查看指定供应商的申请详情）
    //    前端通过 /supplierRegister/apply/detail/{userId} 调用
    // ------------------------------------------------------------------
    @GetMapping("/detail/{userId}")
    public AjaxResult getApplyDetail(@PathVariable Long userId) {
        SysUserApplyRecord record = applyRecordService.getApplyDetailByUserId(userId);
        return success(record);
    }

    /**
     * 获取用于校验的 cusMenuId 系统参数值（无需登录）
     */
    @Anonymous  // 核心注解：允许匿名访问
    @GetMapping("/getCusMenuId")
    public AjaxResult getCusMenuId() {
        // 从系统参数表获取 key 为 "cusMenuId" 的值
        String cusMenuId = sysConfigService.selectConfigByKey("cusMenuId");
        // 返回给前端，若依标准格式：{ code: 200, msg: "参数值", data: null }
        return AjaxResult.success(cusMenuId);
    }
}
