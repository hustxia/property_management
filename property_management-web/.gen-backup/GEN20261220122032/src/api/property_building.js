import request, { toPageData } from '@/utils/request'

// 楼栋档案接口：property_building（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyBuildingList(params) {
  return request({
    url: '/api/demo/property_building/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function getPropertyBuildingOptions(refTable, label, keyword) {
  return request({
    url: '/api/demo/property_building/options',
    method: 'get',
    params: { refTable, label, keyword }
  })
}
export function exportPropertyBuilding(params) {
  return request({
    url: '/api/demo/property_building/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyBuildingDetail(id) {
  return request({
    url: `/api/demo/property_building/${id}`,
    method: 'get'
  })
}
export function createPropertyBuilding(data) {
  return request({
    url: '/api/demo/property_building',
    method: 'post',
    data
  })
}
export function updatePropertyBuilding(id, data) {
  return request({
    url: '/api/demo/property_building',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyBuilding(id) {
  return request({
    url: `/api/demo/property_building/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
