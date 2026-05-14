package com.ruoyi.supplier.service;

import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardQueryVO;
import com.ruoyi.common.core.domain.vo.supplier.SupplierDashboardVO;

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
}
