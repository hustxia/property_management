import request, { toPageData } from '@/utils/request'

// 员工档案接口：property_staff（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyStaffList(params) {
  return request({
    url: '/api/demo/property_staff/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyStaff(params) {
  return request({
    url: '/api/demo/property_staff/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyStaffDetail(id) {
  return request({
    url: `/api/demo/property_staff/${id}`,
    method: 'get'
  })
}
export function createPropertyStaff(data) {
  return request({
    url: '/api/demo/property_staff',
    method: 'post',
    data
  })
}
export function updatePropertyStaff(id, data) {
  return request({
    url: '/api/demo/property_staff',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyStaff(id) {
  return request({
    url: `/api/demo/property_staff/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
