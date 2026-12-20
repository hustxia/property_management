import request, { toPageData } from '@/utils/request'

// 采购申请接口：property_purchase_request（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyPurchaseRequestList(params) {
  return request({
    url: '/api/demo/property_purchase_request/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyPurchaseRequest(params) {
  return request({
    url: '/api/demo/property_purchase_request/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyPurchaseRequestDetail(id) {
  return request({
    url: `/api/demo/property_purchase_request/${id}`,
    method: 'get'
  })
}
export function createPropertyPurchaseRequest(data) {
  return request({
    url: '/api/demo/property_purchase_request',
    method: 'post',
    data
  })
}
export function updatePropertyPurchaseRequest(id, data) {
  return request({
    url: '/api/demo/property_purchase_request',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyPurchaseRequest(id) {
  return request({
    url: `/api/demo/property_purchase_request/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
