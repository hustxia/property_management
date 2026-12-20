import request, { toPageData } from '@/utils/request'

// 收费标准接口：property_fee_standard（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyFeeStandardList(params) {
  return request({
    url: '/api/demo/property_fee_standard/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function getPropertyFeeStandardOptions(refTable, label, keyword) {
  return request({
    url: '/api/demo/property_fee_standard/options',
    method: 'get',
    params: { refTable, label, keyword }
  })
}
export function exportPropertyFeeStandard(params) {
  return request({
    url: '/api/demo/property_fee_standard/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyFeeStandardDetail(id) {
  return request({
    url: `/api/demo/property_fee_standard/${id}`,
    method: 'get'
  })
}
export function createPropertyFeeStandard(data) {
  return request({
    url: '/api/demo/property_fee_standard',
    method: 'post',
    data
  })
}
export function updatePropertyFeeStandard(id, data) {
  return request({
    url: '/api/demo/property_fee_standard',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyFeeStandard(id) {
  return request({
    url: `/api/demo/property_fee_standard/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
