package com.ruoyi.web.controller.supplier;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardQueryVO;
import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardVO;
import com.ruoyi.supplier.service.ISupplierDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 供应商看板 Controller
 *
 * 接口列表：
 *   GET  /supplierRegister/dashboard/summary    获取看板聚合数据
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
}
