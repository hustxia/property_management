import request, { toPageData } from '@/utils/request'

// 领用记录接口：property_material_issue（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyMaterialIssueList(params) {
  return request({
    url: '/api/demo/property_material_issue/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyMaterialIssue(params) {
  return request({
    url: '/api/demo/property_material_issue/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyMaterialIssueDetail(id) {
  return request({
    url: `/api/demo/property_material_issue/${id}`,
    method: 'get'
  })
}
export function createPropertyMaterialIssue(data) {
  return request({
    url: '/api/demo/property_material_issue',
    method: 'post',
    data
  })
}
export function updatePropertyMaterialIssue(id, data) {
  return request({
    url: '/api/demo/property_material_issue',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyMaterialIssue(id) {
  return request({
    url: `/api/demo/property_material_issue/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
