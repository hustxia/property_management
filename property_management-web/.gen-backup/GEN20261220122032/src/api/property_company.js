import request, { toPageData } from '@/utils/request'

// 物业公司档案接口：property_company（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyCompanyList(params) {
  return request({
    url: '/api/demo/property_company/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyCompany(params) {
  return request({
    url: '/api/demo/property_company/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyCompanyDetail(id) {
  return request({
    url: `/api/demo/property_company/${id}`,
    method: 'get'
  })
}
export function createPropertyCompany(data) {
  return request({
    url: '/api/demo/property_company',
    method: 'post',
    data
  })
}
export function updatePropertyCompany(id, data) {
  return request({
    url: '/api/demo/property_company',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyCompany(id) {
  return request({
    url: `/api/demo/property_company/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
