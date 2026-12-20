import request, { toPageData } from '@/utils/request'

// 管理项目/小区接口：property_project（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyProjectList(params) {
  return request({
    url: '/api/demo/property_project/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyProject(params) {
  return request({
    url: '/api/demo/property_project/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyProjectDetail(id) {
  return request({
    url: `/api/demo/property_project/${id}`,
    method: 'get'
  })
}
export function createPropertyProject(data) {
  return request({
    url: '/api/demo/property_project',
    method: 'post',
    data
  })
}
export function updatePropertyProject(id, data) {
  return request({
    url: '/api/demo/property_project',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyProject(id) {
  return request({
    url: `/api/demo/property_project/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
