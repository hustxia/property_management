import request, { toPageData } from '@/utils/request'

// 房源状态变更接口：property_house_status（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyHouseStatusList(params) {
  return request({
    url: '/api/demo/property_house_status/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyHouseStatus(params) {
  return request({
    url: '/api/demo/property_house_status/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyHouseStatusDetail(id) {
  return request({
    url: `/api/demo/property_house_status/${id}`,
    method: 'get'
  })
}
export function createPropertyHouseStatus(data) {
  return request({
    url: '/api/demo/property_house_status',
    method: 'post',
    data
  })
}
export function updatePropertyHouseStatus(id, data) {
  return request({
    url: '/api/demo/property_house_status',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyHouseStatus(id) {
  return request({
    url: `/api/demo/property_house_status/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
