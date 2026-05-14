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
