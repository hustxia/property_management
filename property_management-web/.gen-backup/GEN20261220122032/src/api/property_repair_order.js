import request, { toPageData } from '@/utils/request'

// 维修工单接口：property_repair_order（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyRepairOrderList(params) {
  return request({
    url: '/api/demo/property_repair_order/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyRepairOrder(params) {
  return request({
    url: '/api/demo/property_repair_order/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyRepairOrderDetail(id) {
  return request({
    url: `/api/demo/property_repair_order/${id}`,
    method: 'get'
  })
}
export function createPropertyRepairOrder(data) {
  return request({
    url: '/api/demo/property_repair_order',
    method: 'post',
    data
  })
}
export function updatePropertyRepairOrder(id, data) {
  return request({
    url: '/api/demo/property_repair_order',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyRepairOrder(id) {
  return request({
    url: `/api/demo/property_repair_order/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
