import request, { toPageData } from '@/utils/request'

// 工单分派接口：property_ticket_dispatch（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyTicketDispatchList(params) {
  return request({
    url: '/api/demo/property_ticket_dispatch/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyTicketDispatch(params) {
  return request({
    url: '/api/demo/property_ticket_dispatch/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyTicketDispatchDetail(id) {
  return request({
    url: `/api/demo/property_ticket_dispatch/${id}`,
    method: 'get'
  })
}
export function createPropertyTicketDispatch(data) {
  return request({
    url: '/api/demo/property_ticket_dispatch',
    method: 'post',
    data
  })
}
export function updatePropertyTicketDispatch(id, data) {
  return request({
    url: '/api/demo/property_ticket_dispatch',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyTicketDispatch(id) {
  return request({
    url: `/api/demo/property_ticket_dispatch/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
