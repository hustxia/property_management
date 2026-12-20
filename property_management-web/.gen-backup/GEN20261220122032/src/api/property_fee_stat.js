import request, { toPageData } from '@/utils/request'

// 收费统计接口：property_fee_stat（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyFeeStatList(params) {
  return request({
    url: '/api/demo/property_fee_stat/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function getPropertyFeeStatOptions(refTable, label, keyword) {
  return request({
    url: '/api/demo/property_fee_stat/options',
    method: 'get',
    params: { refTable, label, keyword }
  })
}
export function exportPropertyFeeStat(params) {
  return request({
    url: '/api/demo/property_fee_stat/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyFeeStatDetail(id) {
  return request({
    url: `/api/demo/property_fee_stat/${id}`,
    method: 'get'
  })
}
export function createPropertyFeeStat(data) {
  return request({
    url: '/api/demo/property_fee_stat',
    method: 'post',
    data
  })
}
export function updatePropertyFeeStat(id, data) {
  return request({
    url: '/api/demo/property_fee_stat',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyFeeStat(id) {
  return request({
    url: `/api/demo/property_fee_stat/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
