import request, { toPageData } from '@/utils/request'

// 资产分析接口：property_asset_analysis（经网关 /api/demo）
// <gen:begin key="api-fns">
function toPageQuery(params) {
  const { page, size, ...query } = params || {}
  return { pageNum: page || 1, pageSize: size || 10, ...query }
}
export function getPropertyAssetAnalysisList(params) {
  return request({
    url: '/api/demo/property_asset_analysis/page',
    method: 'post',
    data: toPageQuery(params)
  }).then(toPageData)
}
export function exportPropertyAssetAnalysis(params) {
  return request({
    url: '/api/demo/property_asset_analysis/export',
    method: 'post',
    data: params || {},
    responseType: 'blob'
  })
}
export function getPropertyAssetAnalysisDetail(id) {
  return request({
    url: `/api/demo/property_asset_analysis/${id}`,
    method: 'get'
  })
}
export function createPropertyAssetAnalysis(data) {
  return request({
    url: '/api/demo/property_asset_analysis',
    method: 'post',
    data
  })
}
export function updatePropertyAssetAnalysis(id, data) {
  return request({
    url: '/api/demo/property_asset_analysis',
    method: 'put',
    data: { ...data, id }
  })
}
export function deletePropertyAssetAnalysis(id) {
  return request({
    url: `/api/demo/property_asset_analysis/${id}`,
    method: 'delete'
  })
}
// <gen:end key="api-fns">
// ===== 以下为手写区：自定义请求写在这里，重新生成不会被覆盖 =====
