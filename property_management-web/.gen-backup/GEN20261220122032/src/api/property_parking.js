import request, { toPageData } from '@/utils/request'

// 车位档案接口：property_parking（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyParkingList(params) {
  return request({
    url: '/api/demo/property_parking/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function getPropertyParkingOptions(refTable, label, keyword) {
  return request({
    url: '/api/demo/property_parking/options',
    method: 'get',
    params: { refTable, label, keyword }
  })
}
export function exportPropertyParking(params) {
  return request({
    url: '/api/demo/property_parking/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyParkingDetail(id) {
  return request({
    url: `/api/demo/property_parking/${id}`,
    method: 'get'
  })
}
export function createPropertyParking(data) {
  return request({
    url: '/api/demo/property_parking',
    method: 'post',
    data
  })
}
export function updatePropertyParking(id, data) {
  return request({
    url: '/api/demo/property_parking',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyParking(id) {
  return request({
    url: `/api/demo/property_parking/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
