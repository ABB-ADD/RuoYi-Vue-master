package com.ruoyi.supplier.service;

import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardQueryVO;
import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardRecentVO;
import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardVO;

import java.util.List;

/**
 * 供应商看板 Service 接口
 *
 * @author ruoyi
 */
public interface ISupplierDashboardService
{
    /**
     * 获取供应商看板聚合数据
     *
     * @param query 查询参数（时间范围）
     * @return 看板聚合 VO
     */
    SupplierDashboardVO getDashboard(SupplierDashboardQueryVO query);

    // ==================== 🆕 KPI 卡片下钻列表 ====================

    /** 今日新增供应商列表 */
    List<SupplierDashboardRecentVO> getTodayNewList();

    /** 昨日新增供应商列表 */
    List<SupplierDashboardRecentVO> getYesterdayNewList();

    /** 审批通过供应商列表（由 PageHelper 分页） */
    List<SupplierDashboardRecentVO> getApprovedSupplierList();

    /** 审核中供应商列表（由 PageHelper 分页） */
    List<SupplierDashboardRecentVO> getPendingSupplierList();
}
