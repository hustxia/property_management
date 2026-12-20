import request, { toPageData } from '@/utils/request'

// 住户档案接口：property_resident（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyResidentList(params) {
  return request({
    url: '/api/demo/property_resident/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyResident(params) {
  return request({
    url: '/api/demo/property_resident/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyResidentDetail(id) {
  return request({
    url: `/api/demo/property_resident/${id}`,
    method: 'get'
  })
}
export function createPropertyResident(data) {
  return request({
    url: '/api/demo/property_resident',
    method: 'post',
    data
  })
}
export function updatePropertyResident(id, data) {
  return request({
    url: '/api/demo/property_resident',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyResident(id) {
  return request({
    url: `/api/demo/property_resident/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
