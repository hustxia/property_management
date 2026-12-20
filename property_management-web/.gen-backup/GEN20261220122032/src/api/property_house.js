import request, { toPageData } from '@/utils/request'

// 房屋档案接口：property_house（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyHouseList(params) {
  return request({
    url: '/api/demo/property_house/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyHouse(params) {
  return request({
    url: '/api/demo/property_house/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyHouseDetail(id) {
  return request({
    url: `/api/demo/property_house/${id}`,
    method: 'get'
  })
}
export function createPropertyHouse(data) {
  return request({
    url: '/api/demo/property_house',
    method: 'post',
    data
  })
}
export function updatePropertyHouse(id, data) {
  return request({
    url: '/api/demo/property_house',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyHouse(id) {
  return request({
    url: `/api/demo/property_house/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
