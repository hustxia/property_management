import request from '@/utils/request'

// 打印中心接口：后端 /print/**，经网关 /api/demo 访问
// blob 接口统一放开 validateStatus，由 utils/print.js 按 content-type 解析真实错误
const BLOB = { responseType: 'blob', validateStatus: () => true }

// ===== 渲染与批量 =====

/** 单张渲染：format=pdf|html，inline=1 预览 / 0 下载 */
export function renderPrint(templateCode, params) {
  return request({
    url: `/api/demo/print/render/${templateCode}`,
    method: 'get',
    params,
    ...BLOB
  })
}

/** 批量打印：≤50 张同步返回合并 PDF；超过阈值或 async=true 返回 {async:true, taskId} */
export function batchPrint(data) {
  return request({
    url: '/api/demo/print/batch',
    method: 'post',
    data,
    ...BLOB
  })
}

/** 按筛选条件取批量打印的业务 ID 列表 */
export function filterBatchPrint(params) {
  return request({
    url: '/api/demo/print/batch/filter',
    method: 'get',
    params
  })
}

/** 异步批量任务进度 */
export function getPrintTask(id) {
  return request({
    url: `/api/demo/print/task/${id}`,
    method: 'get'
  })
}

/** 下载异步批量任务 PDF */
export function downloadPrintTask(id) {
  return request({
    url: `/api/demo/print/task/${id}/download`,
    method: 'get',
    ...BLOB
  })
}

// ===== 列表打印数据 =====

/** 通用列表打印数据：返回 columns/rows/total，rows 首列含 id */
export function getPrintList(bizType, params) {
  return request({
    url: `/api/demo/print/list/${bizType}`,
    method: 'get',
    params: { pageSize: 500, ...(params || {}) }
  })
}

// ===== 模板管理 =====

export function getPrintTemplatePage(params) {
  return request({
    url: '/api/demo/print/template/page',
    method: 'get',
    params
  })
}

export function getPrintTemplate(id) {
  return request({
    url: `/api/demo/print/template/${id}`,
    method: 'get'
  })
}

export function createPrintTemplate(data) {
  return request({
    url: '/api/demo/print/template',
    method: 'post',
    data
  })
}

export function updatePrintTemplate(id, data) {
  return request({
    url: `/api/demo/print/template/${id}`,
    method: 'put',
    data
  })
}

export function deletePrintTemplate(id) {
  return request({
    url: `/api/demo/print/template/${id}`,
    method: 'delete'
  })
}

/** 模板在线预览：取该业务最近一条记录渲染 PDF */
export function previewPrintTemplate(id) {
  return request({
    url: `/api/demo/print/template/${id}/preview`,
    method: 'post',
    ...BLOB
  })
}

// ===== 日志与参数 =====

export function getPrintLogPage(params) {
  return request({
    url: '/api/demo/print/log/page',
    method: 'get',
    params
  })
}

export function getPrintSettingList() {
  return request({
    url: '/api/demo/print/setting/list',
    method: 'get'
  })
}

export function savePrintSetting(data) {
  return request({
    url: '/api/demo/print/setting',
    method: 'put',
    data
  })
}
