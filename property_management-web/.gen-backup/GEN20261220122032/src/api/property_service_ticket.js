import request, { toPageData } from '@/utils/request'

// 服务工单接口：property_service_ticket（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyServiceTicketList(params) {
  return request({
    url: '/api/demo/property_service_ticket/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyServiceTicket(params) {
  return request({
    url: '/api/demo/property_service_ticket/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyServiceTicketDetail(id) {
  return request({
    url: `/api/demo/property_service_ticket/${id}`,
    method: 'get'
  })
}
export function createPropertyServiceTicket(data) {
  return request({
    url: '/api/demo/property_service_ticket',
    method: 'post',
    data
  })
}
export function updatePropertyServiceTicket(id, data) {
  return request({
    url: '/api/demo/property_service_ticket',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyServiceTicket(id) {
  return request({
    url: `/api/demo/property_service_ticket/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
