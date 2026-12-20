import request, { toPageData } from '@/utils/request'

// 环境检查接口：property_env_check（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyEnvCheckList(params) {
  return request({
    url: '/api/demo/property_env_check/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyEnvCheck(params) {
  return request({
    url: '/api/demo/property_env_check/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyEnvCheckDetail(id) {
  return request({
    url: `/api/demo/property_env_check/${id}`,
    method: 'get'
  })
}
export function createPropertyEnvCheck(data) {
  return request({
    url: '/api/demo/property_env_check',
    method: 'post',
    data
  })
}
export function updatePropertyEnvCheck(id, data) {
  return request({
    url: '/api/demo/property_env_check',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyEnvCheck(id) {
  return request({
    url: `/api/demo/property_env_check/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
