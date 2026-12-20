import request, { toPageData } from '@/utils/request'

// 欠费催缴接口：property_arrears（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyArrearsList(params) {
  return request({
    url: '/api/demo/property_arrears/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyArrears(params) {
  return request({
    url: '/api/demo/property_arrears/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyArrearsDetail(id) {
  return request({
    url: `/api/demo/property_arrears/${id}`,
    method: 'get'
  })
}
export function createPropertyArrears(data) {
  return request({
    url: '/api/demo/property_arrears',
    method: 'post',
    data
  })
}
export function updatePropertyArrears(id, data) {
  return request({
    url: '/api/demo/property_arrears',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyArrears(id) {
  return request({
    url: `/api/demo/property_arrears/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
