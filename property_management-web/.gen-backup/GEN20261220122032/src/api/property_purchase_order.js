import request, { toPageData } from '@/utils/request'

// 采购订单接口：property_purchase_order（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyPurchaseOrderList(params) {
  return request({
    url: '/api/demo/property_purchase_order/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyPurchaseOrder(params) {
  return request({
    url: '/api/demo/property_purchase_order/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyPurchaseOrderDetail(id) {
  return request({
    url: `/api/demo/property_purchase_order/${id}`,
    method: 'get'
  })
}
export function createPropertyPurchaseOrder(data) {
  return request({
    url: '/api/demo/property_purchase_order',
    method: 'post',
    data
  })
}
export function updatePropertyPurchaseOrder(id, data) {
  return request({
    url: '/api/demo/property_purchase_order',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyPurchaseOrder(id) {
  return request({
    url: `/api/demo/property_purchase_order/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
