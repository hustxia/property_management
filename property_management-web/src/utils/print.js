import { ElMessage } from 'element-plus'

/**
 * 打印响应处理：后端 PDF 接口出错时返回真实 HTTP 状态 + JSON，
 * 因此不能把 Blob 一律当 PDF 打开，必须先按 content-type 判断。
 */

function headerOf(headers, key) {
  if (!headers) return ''
  if (typeof headers.get === 'function') {
    const v = headers.get(key)
    if (v) return String(v)
  }
  return String(headers[key] || headers[key.toLowerCase()] || '')
}

/** 是否为 JSON 响应（错误体或异步任务体） */
export function isJsonResponse(res) {
  return headerOf(res && res.headers, 'content-type').toLowerCase().includes('json')
}

/** 从 Content-Disposition 解析服务端文件名 */
export function fileNameOf(res, fallback) {
  const cd = headerOf(res && res.headers, 'content-disposition')
  const m = /filename\*=UTF-8''([^;]+)/i.exec(cd)
  if (m) {
    try {
      return decodeURIComponent(m[1])
    } catch (e) {
      return fallback
    }
  }
  return fallback
}

/** 把 Blob 当文本读出来并解析 JSON，失败返回 null */
export async function readJsonBlob(res) {
  try {
    const text = typeof res.data === 'string' ? res.data : await res.data.text()
    return JSON.parse(text)
  } catch (e) {
    return null
  }
}

/** 若响应是错误（状态码 ≥400 或 JSON 错误体），返回 Error；否则 null */
export async function toPrintError(res, fallback) {
  if (!res) return new Error(fallback || '打印失败')
  if (res.status < 400 && !isJsonResponse(res)) return null
  let msg = fallback || '打印失败'
  const json = await readJsonBlob(res)
  if (json) {
    msg = json.msg || json.message || msg
  }
  const err = new Error(msg)
  err.printError = true
  return err
}

/** 解析 PDF 响应：异常弹提示并抛出，正常返回 Blob */
export async function readPdf(res, fallback) {
  const err = await toPrintError(res, fallback)
  if (err) {
    ElMessage({ message: err.message, type: 'error', duration: 5000 })
    throw err
  }
  return res.data
}

/** 保存 Blob 为文件 */
export function saveBlob(blob, fileName) {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = fileName || 'print.pdf'
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  setTimeout(() => URL.revokeObjectURL(url), 1000)
}

/** 调起浏览器打印 PDF（隐藏 iframe），失败降级为新标签页打开 */
export function printBlob(blob) {
  const url = URL.createObjectURL(blob)
  const iframe = document.createElement('iframe')
  iframe.style.position = 'fixed'
  iframe.style.right = '0'
  iframe.style.bottom = '0'
  iframe.style.width = '0'
  iframe.style.height = '0'
  iframe.style.border = '0'
  iframe.src = url
  iframe.onload = () => {
    try {
      iframe.contentWindow.focus()
      iframe.contentWindow.print()
    } catch (e) {
      window.open(url, '_blank')
    }
  }
  document.body.appendChild(iframe)
  // 打印弹窗关闭后再回收，60s 足够覆盖用户操作
  setTimeout(() => {
    if (iframe.parentNode) iframe.parentNode.removeChild(iframe)
    URL.revokeObjectURL(url)
  }, 60000)
}

/** 生成预览用 Blob URL（调用方负责 revoke） */
export function blobUrl(blob) {
  return URL.createObjectURL(blob)
}
