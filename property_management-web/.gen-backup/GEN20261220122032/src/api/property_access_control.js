import request, { toPageData } from '@/utils/request'

// 门禁管理接口：property_access_control（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyAccessControlList(params) {
  return request({
    url: '/api/demo/property_access_control/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyAccessControl(params) {
  return request({
    url: '/api/demo/property_access_control/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyAccessControlDetail(id) {
  return request({
    url: `/api/demo/property_access_control/${id}`,
    method: 'get'
  })
}
export function createPropertyAccessControl(data) {
  return request({
    url: '/api/demo/property_access_control',
    method: 'post',
    data
  })
}
export function updatePropertyAccessControl(id, data) {
  return request({
    url: '/api/demo/property_access_control',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyAccessControl(id) {
  return request({
    url: `/api/demo/property_access_control/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
