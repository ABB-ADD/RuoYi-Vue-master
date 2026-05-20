import request from '@/utils/request'

/**
 * 供应商看板 API
 */

// 获取看板聚合数据
export function getDashboard(query) {
  return request({
    url: '/supplierRegister/dashboard/summary',
    method: 'get',
    params: query
  })
}

// 🆕 获取今日+昨日新增供应商明细
export function getTodayNewList() {
  return request({
    url: '/supplierRegister/dashboard/todayNewList',
    method: 'get'
  })
}

// 🆕 获取审批通过供应商列表（分页）
export function getApprovedSupplierList(params) {
  return request({
    url: '/supplierRegister/dashboard/approvedList',
    method: 'get',
    params
  })
}

// 🆕 获取审核中供应商列表（分页）
export function getPendingSupplierList(params) {
  return request({
    url: '/supplierRegister/dashboard/pendingList',
    method: 'get',
    params
  })
}
