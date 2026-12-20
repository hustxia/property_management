import request, { toPageData } from '@/utils/request'

// 收费项目接口：property_fee_item（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyFeeItemList(params) {
  return request({
    url: '/api/demo/property_fee_item/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyFeeItem(params) {
  return request({
    url: '/api/demo/property_fee_item/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyFeeItemDetail(id) {
  return request({
    url: `/api/demo/property_fee_item/${id}`,
    method: 'get'
  })
}
export function createPropertyFeeItem(data) {
  return request({
    url: '/api/demo/property_fee_item',
    method: 'post',
    data
  })
}
export function updatePropertyFeeItem(id, data) {
  return request({
    url: '/api/demo/property_fee_item',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyFeeItem(id) {
  return request({
    url: `/api/demo/property_fee_item/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
