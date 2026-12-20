import request, { toPageData } from '@/utils/request'

// 巡检记录接口：property_inspection（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyInspectionList(params) {
  return request({
    url: '/api/demo/property_inspection/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyInspection(params) {
  return request({
    url: '/api/demo/property_inspection/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyInspectionDetail(id) {
  return request({
    url: `/api/demo/property_inspection/${id}`,
    method: 'get'
  })
}
export function createPropertyInspection(data) {
  return request({
    url: '/api/demo/property_inspection',
    method: 'post',
    data
  })
}
export function updatePropertyInspection(id, data) {
  return request({
    url: '/api/demo/property_inspection',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyInspection(id) {
  return request({
    url: `/api/demo/property_inspection/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
