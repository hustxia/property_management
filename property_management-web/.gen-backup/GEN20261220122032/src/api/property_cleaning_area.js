import request, { toPageData } from '@/utils/request'

// 保洁区域接口：property_cleaning_area（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyCleaningAreaList(params) {
  return request({
    url: '/api/demo/property_cleaning_area/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyCleaningArea(params) {
  return request({
    url: '/api/demo/property_cleaning_area/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyCleaningAreaDetail(id) {
  return request({
    url: `/api/demo/property_cleaning_area/${id}`,
    method: 'get'
  })
}
export function createPropertyCleaningArea(data) {
  return request({
    url: '/api/demo/property_cleaning_area',
    method: 'post',
    data
  })
}
export function updatePropertyCleaningArea(id, data) {
  return request({
    url: '/api/demo/property_cleaning_area',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyCleaningArea(id) {
  return request({
    url: `/api/demo/property_cleaning_area/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
