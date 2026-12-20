import request, { toPageData } from '@/utils/request'

// 单元档案接口：property_unit（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyUnitList(params) {
  return request({
    url: '/api/demo/property_unit/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyUnit(params) {
  return request({
    url: '/api/demo/property_unit/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyUnitDetail(id) {
  return request({
    url: `/api/demo/property_unit/${id}`,
    method: 'get'
  })
}
export function createPropertyUnit(data) {
  return request({
    url: '/api/demo/property_unit',
    method: 'post',
    data
  })
}
export function updatePropertyUnit(id, data) {
  return request({
    url: '/api/demo/property_unit',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyUnit(id) {
  return request({
    url: `/api/demo/property_unit/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
