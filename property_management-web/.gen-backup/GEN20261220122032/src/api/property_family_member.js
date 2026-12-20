import request, { toPageData } from '@/utils/request'

// 家庭成员接口：property_family_member（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyFamilyMemberList(params) {
  return request({
    url: '/api/demo/property_family_member/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyFamilyMember(params) {
  return request({
    url: '/api/demo/property_family_member/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyFamilyMemberDetail(id) {
  return request({
    url: `/api/demo/property_family_member/${id}`,
    method: 'get'
  })
}
export function createPropertyFamilyMember(data) {
  return request({
    url: '/api/demo/property_family_member',
    method: 'post',
    data
  })
}
export function updatePropertyFamilyMember(id, data) {
  return request({
    url: '/api/demo/property_family_member',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyFamilyMember(id) {
  return request({
    url: `/api/demo/property_family_member/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
