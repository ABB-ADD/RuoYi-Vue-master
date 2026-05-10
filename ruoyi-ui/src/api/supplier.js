import request from '@/utils/request'
import { getToken } from '@/utils/auth'
import supplierBaseUrl from '@/utils/supplierConfig'

export function getApplyContent() {
  return request({
    url: supplierBaseUrl + '/supplierRegister/apply/content',
    method: 'get',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    }
  })
}

export function getProductAttr() {
  return request({
    url: supplierBaseUrl + '/supplierRegister/queryProductAttr',
    method: 'get'
  })
}

export function getProductDetailByType(type) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/queryProductDetailByType',
    method: 'get',
    params: { type }
  })
}

export function getProductDetailByNo(no) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/queryProductDetailByNo',
    method: 'get',
    params: { no }
  })
}

export function saveDraft(data) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/apply/draft',
    method: 'post',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    },
    data
  })
}

export function getCurrentApply() {
  return request({
    url: supplierBaseUrl + '/supplierRegister/apply/current',
    method: 'get',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    }
  })
}

export function submitApply(data) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/submit',
    method: 'post',
    headers: {
      'Content-Type': 'application/json'
    },
    data
  })
}

export function submitApplyStatus() {
  return request({
    url: supplierBaseUrl + '/supplierRegister/apply/submit',
    method: 'post',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    },
    data: {}
  })
}

export function getApplyList(params) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/apply/list',
    method: 'get',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    },
    params
  })
}

export function resubmitApply(data) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/apply/resubmit',
    method: 'put',
    headers: {
      'Authorization': 'Bearer ' + getToken(),
      'Content-Type': 'application/json'
    },
    data
  })
}

export function getCusMenuId() {
  return request({
    url: supplierBaseUrl + '/supplierRegister/apply/getCusMenuId',
    method: 'get'
  })
}

export function getApplyDetail(userId) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/apply/detail/' + userId,
    method: 'get'
  })
}

export function updateFile(data) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/updateFile',
    method: 'post',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    },
    data
  })
}

export function getSupplierMangeList(params) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/supplierMange/list',
    method: 'get',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    },
    params
  })
}

export function getSupplierMange(userId) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/supplierMange/' + userId,
    method: 'get',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    }
  })
}

export function addSupplierMange(data) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/supplierMange',
    method: 'post',
    headers: {
      'Authorization': 'Bearer ' + getToken(),
      'Content-Type': 'application/json'
    },
    data
  })
}

export function updateSupplierMange(data) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/supplierMange',
    method: 'put',
    headers: {
      'Authorization': 'Bearer ' + getToken(),
      'Content-Type': 'application/json'
    },
    data
  })
}

export function delSupplierMange(userIds) {
  return request({
    url: supplierBaseUrl + '/supplierRegister/supplierMange/' + userIds,
    method: 'delete',
    headers: {
      'Authorization': 'Bearer ' + getToken()
    }
  })
}
