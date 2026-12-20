import request, { toPageData } from '@/utils/request'

// 巡逻路线接口：property_patrol_route（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyPatrolRouteList(params) {
  return request({
    url: '/api/demo/property_patrol_route/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyPatrolRoute(params) {
  return request({
    url: '/api/demo/property_patrol_route/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyPatrolRouteDetail(id) {
  return request({
    url: `/api/demo/property_patrol_route/${id}`,
    method: 'get'
  })
}
export function createPropertyPatrolRoute(data) {
  return request({
    url: '/api/demo/property_patrol_route',
    method: 'post',
    data
  })
}
export function updatePropertyPatrolRoute(id, data) {
  return request({
    url: '/api/demo/property_patrol_route',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyPatrolRoute(id) {
  return request({
    url: `/api/demo/property_patrol_route/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
