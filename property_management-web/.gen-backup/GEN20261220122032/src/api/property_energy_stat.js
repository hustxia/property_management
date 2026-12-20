import request, { toPageData } from '@/utils/request'

// 能耗统计接口：property_energy_stat（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyEnergyStatList(params) {
  return request({
    url: '/api/demo/property_energy_stat/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function getPropertyEnergyStatOptions(refTable, label, keyword) {
  return request({
    url: '/api/demo/property_energy_stat/options',
    method: 'get',
    params: { refTable, label, keyword }
  })
}
export function exportPropertyEnergyStat(params) {
  return request({
    url: '/api/demo/property_energy_stat/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyEnergyStatDetail(id) {
  return request({
    url: `/api/demo/property_energy_stat/${id}`,
    method: 'get'
  })
}
export function createPropertyEnergyStat(data) {
  return request({
    url: '/api/demo/property_energy_stat',
    method: 'post',
    data
  })
}
export function updatePropertyEnergyStat(id, data) {
  return request({
    url: '/api/demo/property_energy_stat',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyEnergyStat(id) {
  return request({
    url: `/api/demo/property_energy_stat/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
