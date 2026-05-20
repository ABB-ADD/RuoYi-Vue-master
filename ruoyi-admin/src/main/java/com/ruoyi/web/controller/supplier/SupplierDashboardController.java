package com.ruoyi.web.controller.supplier;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardQueryVO;
import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardRecentVO;
import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardVO;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.supplier.service.ISupplierDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 供应商看板 Controller
 *
 * 接口列表：
 *   GET  /supplierRegister/dashboard/summary       获取看板聚合数据
 *   GET  /supplierRegister/dashboard/todayNewList   今日/昨日新增供应商明细
 *   GET  /supplierRegister/dashboard/approvedList   审批通过供应商列表（分页）
 *   GET  /supplierRegister/dashboard/pendingList    审核中供应商列表（分页）
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/supplierRegister/dashboard")
public class SupplierDashboardController extends BaseController
{
    @Autowired
    private ISupplierDashboardService dashboardService;

    /**
     * 获取供应商看板聚合数据（单接口返回整页所需数据）
     *
     * @param query 查询参数：range（today/7days/30days/90days），可选 beginTime/endTime
     * @return 看板聚合 VO
     */
//    @PreAuthorize("@ss.hasPermi('supplier:dashboard:query')")
    @GetMapping("/summary")
    public AjaxResult summary(SupplierDashboardQueryVO query)
    {
        SupplierDashboardVO vo = dashboardService.getDashboard(query);
        return success(vo);
    }

    // ==================== 🆕 KPI 卡片下钻列表 ====================

    /**
     * 获取今日 + 昨日新增供应商明细（无分页，数据量小）
     *
     * @return { todayList: [...], yesterdayList: [...] }
     */
    @GetMapping("/todayNewList")
    public AjaxResult todayNewList()
    {
        List<SupplierDashboardRecentVO> todayList = dashboardService.getTodayNewList();
        List<SupplierDashboardRecentVO> yesterdayList = dashboardService.getYesterdayNewList();
        AjaxResult result = success();
        result.put("todayList", todayList);
        result.put("yesterdayList", yesterdayList);
        return result;
    }

    /**
     * 获取审批通过供应商列表（分页）
     */
    @GetMapping("/approvedList")
    public TableDataInfo approvedList()
    {
        startPage();
        List<SupplierDashboardRecentVO> list = dashboardService.getApprovedSupplierList();
        return getDataTable(list);
    }

    /**
     * 获取审核中供应商列表（分页）
     */
    @GetMapping("/pendingList")
    public TableDataInfo pendingList()
    {
        startPage();
        List<SupplierDashboardRecentVO> list = dashboardService.getPendingSupplierList();
        return getDataTable(list);
    }
}
