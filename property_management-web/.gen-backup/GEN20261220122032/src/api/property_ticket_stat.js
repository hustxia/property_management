import request, { toPageData } from '@/utils/request'

// 工单统计接口：property_ticket_stat（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyTicketStatList(params) {
  return request({
    url: '/api/demo/property_ticket_stat/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyTicketStat(params) {
  return request({
    url: '/api/demo/property_ticket_stat/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyTicketStatDetail(id) {
  return request({
    url: `/api/demo/property_ticket_stat/${id}`,
    method: 'get'
  })
}
export function createPropertyTicketStat(data) {
  return request({
    url: '/api/demo/property_ticket_stat',
    method: 'post',
    data
  })
}
export function updatePropertyTicketStat(id, data) {
  return request({
    url: '/api/demo/property_ticket_stat',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyTicketStat(id) {
  return request({
    url: `/api/demo/property_ticket_stat/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
