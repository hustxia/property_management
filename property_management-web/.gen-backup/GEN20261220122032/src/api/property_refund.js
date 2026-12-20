import request, { toPageData } from '@/utils/request'

// 退款管理接口：property_refund（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyRefundList(params) {
  return request({
    url: '/api/demo/property_refund/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyRefund(params) {
  return request({
    url: '/api/demo/property_refund/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyRefundDetail(id) {
  return request({
    url: `/api/demo/property_refund/${id}`,
    method: 'get'
  })
}
export function createPropertyRefund(data) {
  return request({
    url: '/api/demo/property_refund',
    method: 'post',
    data
  })
}
export function updatePropertyRefund(id, data) {
  return request({
    url: '/api/demo/property_refund',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyRefund(id) {
  return request({
    url: `/api/demo/property_refund/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
