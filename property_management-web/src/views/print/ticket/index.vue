<template>
  <div class="app-container">
    <!-- 页头 -->
    <div class="page-head">
      <div class="page-head__main">
        <h2 class="page-title">单据打印</h2>
        <p class="page-desc">选择业务类型与打印模板，勾选单据后单张打印或批量打印</p>
      </div>
      <div class="page-head__meta">
        <span class="meta-pill">{{ listData.total }} 条可打印</span>
      </div>
    </div>

    <!-- 筛选 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" label-width="76px">
        <el-form-item label="业务类型">
          <el-select v-model="bizType" style="width: 170px" @change="handleBizTypeChange">
            <el-option v-for="b in bizTypeOptions" :key="b.value" :label="b.label" :value="b.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="打印模板">
          <el-select v-model="templateCode" style="width: 230px" placeholder="请选择模板">
            <el-option v-for="t in templatesOfType" :key="t.templateCode" :label="t.templateName" :value="t.templateCode" />
          </el-select>
        </el-form-item>
        <el-form-item v-for="f in filterFields" :key="f.key" :label="f.label">
          <el-select v-if="f.type === 'select'" v-model="filterForm[f.key]" clearable style="width: 140px" placeholder="全部">
            <el-option v-for="o in f.options" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
          <el-input v-else v-model="filterForm[f.key]" clearable style="width: 170px" :placeholder="f.placeholder" @keyup.enter="fetchList" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="fetchList">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <span class="title">{{ listData.title || '可打印单据' }}</span>
            <span class="subtitle">共 {{ listData.total }} 条，单次最多展示 500 条</span>
            <span v-if="listData.printedAt" class="subtitle">· 生成于 {{ listData.printedAt }}</span>
          </div>
          <div class="card-actions">
            <el-input-number v-model="copies" :min="1" :max="5" controls-position="right" style="width: 100px" />
            <span class="copies-tip">联数</span>
            <el-button icon="Files" :disabled="!selectedRows.length" @click="batchSelected">
              批量打印{{ selectedRows.length ? `（${selectedRows.length}）` : '' }}
            </el-button>
            <el-button type="primary" icon="Printer" @click="batchByFilter">按筛选全部打印</el-button>
          </div>
        </div>
      </template>

      <el-alert
        v-if="listData.truncated"
        class="truncate-alert"
        type="warning"
        :closable="false"
        show-icon
        :title="`符合条件共 ${listData.total} 条，当前仅展示前 ${listData.rows.length} 条，请缩小筛选范围后再批量打印`"
      />

      <el-table
        ref="table"
        v-loading="loading"
        :data="listData.rows"
        row-key="id"
        stripe
        header-cell-class-name="table-head-cell"
        empty-text="暂无数据"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="46" :selectable="row => !!row.id" />
        <el-table-column
          v-for="col in listData.columns"
          :key="col.prop"
          :prop="col.prop"
          :label="col.label"
          :width="col.width || undefined"
          :align="col.align || 'left'"
          show-overflow-tooltip
          :formatter="row => formatCell(row, col)"
        />
        <el-table-column label="操作" width="190" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="text" :disabled="!templateCode" @click="previewRow(row)">预览</el-button>
            <el-button type="text" :disabled="!templateCode" @click="printRow(row)">打印</el-button>
            <el-button type="text" :disabled="!templateCode" @click="downloadRow(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 单张预览 -->
    <el-dialog
      v-model="preview.visible"
      :title="preview.fileName || '打印预览'"
      width="900px"
      top="4vh"
      class="preview-dialog"
      @closed="closePreview"
    >
      <iframe v-if="preview.url" :src="preview.url" class="preview-frame"></iframe>
      <template #footer>
        <el-button @click="preview.visible = false">关闭</el-button>
        <el-button icon="Download" @click="savePreview">下载 PDF</el-button>
        <el-button type="primary" icon="Printer" @click="browserPrint">打印</el-button>
      </template>
    </el-dialog>

    <!-- 批量任务 -->
    <el-dialog v-model="batch.visible" title="批量打印" width="440px" :close-on-click-modal="false" @closed="stopPolling">
      <div v-if="batch.loading" class="batch-loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>正在提交批量打印...</span>
      </div>
      <div v-else class="batch-body">
        <el-progress
          :percentage="batchPercent"
          :status="batch.status === 3 ? 'exception' : (batch.status >= 2 ? 'success' : '')"
        />
        <div class="batch-row">
          <span>任务号</span><b>#{{ batch.taskId }}</b>
        </div>
        <div class="batch-row">
          <span>状态</span><b>{{ batch.statusText || '-' }}</b>
        </div>
        <div class="batch-row">
          <span>进度</span><b>{{ batch.done }} / {{ batch.total }}</b>
        </div>
        <div v-if="batch.errorMsg" class="batch-error">{{ batch.errorMsg }}</div>
      </div>
      <template #footer>
        <el-button @click="batch.visible = false">关闭</el-button>
        <el-button type="primary" :disabled="batch.status !== 2" :loading="batch.downloading" @click="downloadTask">
          下载合并 PDF
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {
  renderPrint,
  batchPrint,
  filterBatchPrint,
  getPrintList,
  getPrintTemplatePage,
  getPrintTask,
  downloadPrintTask
} from '@/api/print'
import { readPdf, readJsonBlob, isJsonResponse, fileNameOf, saveBlob, printBlob, blobUrl } from '@/utils/print'
import { ElMessage, ElMessageBox } from 'element-plus'

const BIZ_META = {
  FEE_BILL: { label: '物业费账单', filters: ['billPeriod', 'billStatus', 'keyword'] },
  PAYMENT: { label: '收款记录', filters: ['billPeriod', 'payMethod', 'keyword'] },
  REPAIR: { label: '报修记录', filters: ['handleStatus', 'repairType', 'keyword'] },
  TICKET: { label: '服务工单', filters: ['handleStatus', 'type', 'keyword'] },
  ARREARS: { label: '欠费台账', filters: ['dunStatus', 'keyword'] },
  HOUSE: { label: '房屋档案', filters: ['propertyStatus', 'keyword'] },
  OWNER: { label: '业主档案', filters: ['ownerType', 'keyword'] },
  NOTICE: { label: '通知公告', filters: ['type', 'keyword'] }
}

const FILTER_DEFS = {
  billPeriod: { key: 'billPeriod', label: '账期', type: 'input', placeholder: '如 2026-11' },
  keyword: { key: 'keyword', label: '关键字', type: 'input', placeholder: '单号 / 房号 / 业主' },
  billStatus: {
    key: 'billStatus',
    label: '账单状态',
    type: 'select',
    options: [
      { label: '未缴费', value: 0 },
      { label: '已缴费', value: 1 },
      { label: '部分缴费', value: 2 },
      { label: '已逾期', value: 3 }
    ]
  },
  payMethod: {
    key: 'payMethod',
    label: '收款方式',
    type: 'select',
    options: [
      { label: '现金', value: 0 },
      { label: '微信', value: 1 },
      { label: '支付宝', value: 2 },
      { label: '银行转账', value: 3 }
    ]
  },
  handleStatus: {
    key: 'handleStatus',
    label: '处理状态',
    type: 'select',
    options: [
      { label: '待受理', value: 0 },
      { label: '处理中', value: 1 },
      { label: '待复核', value: 2 },
      { label: '已完成', value: 3 }
    ]
  },
  repairType: { key: 'repairType', label: '报修类型', type: 'input', placeholder: '请输入报修类型' },
  type: { key: 'type', label: '类型', type: 'input', placeholder: '请输入类型' },
  dunStatus: {
    key: 'dunStatus',
    label: '催缴状态',
    type: 'select',
    options: [
      { label: '未催缴', value: 0 },
      { label: '已催缴', value: 1 },
      { label: '已缴清', value: 2 }
    ]
  },
  propertyStatus: {
    key: 'propertyStatus',
    label: '产权状态',
    type: 'select',
    options: [
      { label: '未售', value: 0 },
      { label: '已售', value: 1 },
      { label: '已出租', value: 2 }
    ]
  },
  ownerType: {
    key: 'ownerType',
    label: '业主类型',
    type: 'select',
    options: [
      { label: '个人', value: 0 },
      { label: '企业', value: 1 }
    ]
  }
}

function emptyFilters() {
  return {
    billPeriod: '',
    keyword: '',
    billStatus: '',
    payMethod: '',
    handleStatus: '',
    repairType: '',
    type: '',
    dunStatus: '',
    propertyStatus: '',
    ownerType: ''
  }
}

export default {
  name: 'PrintTicket',
  data() {
    return {
      bizType: '',
      templates: [],
      templateCode: '',
      copies: 1,
      filterForm: emptyFilters(),
      loading: false,
      listData: { title: '', printedAt: '', operator: '', filters: [], columns: [], rows: [], total: 0, truncated: false },
      selectedRows: [],
      preview: { visible: false, url: '', blob: null, fileName: '' },
      batch: {
        visible: false,
        loading: false,
        taskId: 0,
        status: 0,
        statusText: '',
        total: 0,
        done: 0,
        errorMsg: '',
        fileName: '',
        downloading: false
      },
      timer: null
    }
  },
  computed: {
    bizTypeOptions() {
      const seen = []
      this.templates.forEach(t => {
        if (t.bizType && !seen.some(s => s.value === t.bizType)) {
          seen.push({ value: t.bizType, label: (BIZ_META[t.bizType] && BIZ_META[t.bizType].label) || t.bizType })
        }
      })
      return seen
    },
    templatesOfType() {
      return this.templates.filter(t => t.bizType === this.bizType)
    },
    filterFields() {
      const meta = BIZ_META[this.bizType]
      const keys = (meta && meta.filters) || ['keyword']
      return keys.map(k => FILTER_DEFS[k]).filter(Boolean)
    },
    batchPercent() {
      if (!this.batch.total) return 0
      return Math.min(100, Math.round((this.batch.done * 100) / this.batch.total))
    }
  },
  watch: {
    templateCode(code) {
      const t = this.templates.find(x => x.templateCode === code)
      if (t && t.copies) this.copies = t.copies
    }
  },
  created() {
    this.filterForm = emptyFilters()
  },
  async mounted() {
    await this.loadTemplates()
    this.fetchList()
  },
  beforeUnmount() {
    this.stopPolling()
    this.closePreview()
  },
  methods: {
    async loadTemplates() {
      try {
        const res = await getPrintTemplatePage({ status: 1, pageNum: 1, pageSize: 200 })
        this.templates = (res.data && res.data.list) || []
        if (!this.templates.length) {
          ElMessage.warning('暂无启用的打印模板，请先到「打印模板」维护')
          return
        }
        const first = this.templates.find(t => t.bizType === 'FEE_BILL') || this.templates[0]
        this.bizType = first.bizType
        const def = this.templatesOfType.find(t => t.isDefault === 1) || this.templatesOfType[0]
        this.templateCode = def ? def.templateCode : ''
      } catch (e) {
        // 错误提示已由请求拦截器统一处理
      }
    },
    handleBizTypeChange() {
      this.filterForm = emptyFilters()
      const def = this.templatesOfType.find(t => t.isDefault === 1) || this.templatesOfType[0]
      this.templateCode = def ? def.templateCode : ''
      this.fetchList()
    },
    buildParams(onlyFilters) {
      const params = onlyFilters ? {} : { pageSize: 500 }
      Object.keys(this.filterForm).forEach(k => {
        const v = this.filterForm[k]
        if (v !== '' && v !== null && v !== undefined) params[k] = v
      })
      return params
    },
    async fetchList() {
      if (!this.bizType) return
      this.loading = true
      try {
        const res = await getPrintList(this.bizType, this.buildParams())
        const d = res.data || {}
        this.listData = {
          title: d.title || '',
          printedAt: d.printedAt || '',
          operator: d.operator || '',
          filters: d.filters || [],
          columns: d.columns || [],
          rows: d.rows || [],
          total: d.total || 0,
          truncated: !!d.truncated
        }
        if (this.$refs.table) this.$refs.table.clearSelection()
      } finally {
        this.loading = false
      }
    },
    handleReset() {
      this.filterForm = emptyFilters()
      this.fetchList()
    },
    handleSelectionChange(rows) {
      this.selectedRows = rows
    },
    formatCell(row, col) {
      const v = row[col.prop]
      if (v === null || v === undefined || v === '') return '-'
      if (col.format === 'money') {
        const n = Number(v)
        return isNaN(n) ? v : n.toFixed(2)
      }
      if (col.format === 'area') {
        const n = Number(v)
        return isNaN(n) ? v : n.toFixed(2)
      }
      return v
    },
    async renderPdf(bizId, inline) {
      if (!this.templateCode) {
        ElMessage.warning('请先选择打印模板')
        return null
      }
      const res = await renderPrint(this.templateCode, { bizId, inline, format: 'pdf' })
      return { blob: await readPdf(res, '生成打印文件失败'), fileName: fileNameOf(res, `${this.bizType}_${bizId}.pdf`) }
    },
    async previewRow(row) {
      try {
        const r = await this.renderPdf(row.id, 1)
        if (!r) return
        this.openPreview(r.blob, r.fileName)
      } catch (e) {
        // 已提示
      }
    },
    async printRow(row) {
      try {
        const r = await this.renderPdf(row.id, 0)
        if (!r) return
        printBlob(r.blob)
      } catch (e) {
        // 已提示
      }
    },
    async downloadRow(row) {
      try {
        const r = await this.renderPdf(row.id, 0)
        if (!r) return
        saveBlob(r.blob, r.fileName)
      } catch (e) {
        // 已提示
      }
    },
    openPreview(blob, fileName) {
      this.closePreview()
      this.preview.blob = blob
      this.preview.url = blobUrl(blob)
      this.preview.fileName = fileName
      this.preview.visible = true
    },
    closePreview() {
      if (this.preview.url) URL.revokeObjectURL(this.preview.url)
      this.preview.url = ''
      this.preview.blob = null
    },
    savePreview() {
      if (this.preview.blob) saveBlob(this.preview.blob, this.preview.fileName || 'print.pdf')
    },
    browserPrint() {
      if (this.preview.blob) printBlob(this.preview.blob)
    },
    batchSelected() {
      if (!this.templateCode) return ElMessage.warning('请先选择打印模板')
      const ids = this.selectedRows.map(r => r.id).filter(id => id)
      if (!ids.length) return ElMessage.warning('请先勾选要打印的单据')
      this.doBatch(ids)
    },
    async batchByFilter() {
      if (!this.templateCode) return ElMessage.warning('请先选择打印模板')
      try {
        const res = await filterBatchPrint({
          templateCode: this.templateCode,
          limit: 500,
          ...this.buildParams(true)
        })
        const d = res.data || {}
        const ids = d.bizIds || []
        if (!ids.length) return ElMessage.warning('当前筛选没有可打印的单据')
        await ElMessageBox.confirm(
          `当前筛选命中 ${d.total} 条，将按输出顺序打印 ${ids.length} 张（单次上限 500 张），是否继续？`,
          '批量打印确认',
          { type: 'warning', confirmButtonText: '开始打印', cancelButtonText: '取消' }
        )
        this.doBatch(ids)
      } catch (e) {
        // 取消确认或接口报错
      }
    },
    async doBatch(ids) {
      this.batch.visible = true
      this.batch.loading = true
      this.batch.taskId = 0
      this.batch.status = 0
      this.batch.statusText = ''
      this.batch.total = ids.length
      this.batch.done = 0
      this.batch.errorMsg = ''
      this.batch.fileName = ''
      try {
        const res = await batchPrint({ templateCode: this.templateCode, bizIds: ids, copies: this.copies })
        if (isJsonResponse(res)) {
          const json = await readJsonBlob(res)
          if (json && (json.code === 200 || json.code === 0) && json.data && json.data.async) {
            this.batch.taskId = json.data.taskId
            this.batch.total = json.data.total || ids.length
            this.batch.statusText = '排队中'
            this.startPolling()
            return
          }
          throw new Error((json && json.msg) || '批量打印失败')
        }
        const pdf = await readPdf(res, '批量打印失败')
        saveBlob(pdf, fileNameOf(res, '批量打印.pdf'))
        this.batch.visible = false
        ElMessage.success(`已生成 ${ids.length} 张合并 PDF`)
      } catch (e) {
        if (!this.batch.taskId) this.batch.visible = false
        if (!e.printError) ElMessage.error(e.message || '批量打印失败')
      } finally {
        this.batch.loading = false
      }
    },
    startPolling() {
      this.stopPolling()
      this.pollOnce()
      this.timer = setInterval(this.pollOnce, 1500)
    },
    stopPolling() {
      if (this.timer) {
        clearInterval(this.timer)
        this.timer = null
      }
    },
    async pollOnce() {
      if (!this.batch.taskId) return
      try {
        const res = await getPrintTask(this.batch.taskId)
        const d = res.data || {}
        this.batch.status = d.status
        this.batch.statusText = d.statusText || ''
        this.batch.total = d.total || this.batch.total
        this.batch.done = d.done || 0
        this.batch.errorMsg = d.errorMsg || ''
        this.batch.fileName = d.fileName || this.batch.fileName
        if (d.status === 2 || d.status === 3 || d.status === 4) this.stopPolling()
      } catch (e) {
        this.stopPolling()
        this.batch.errorMsg = e.message || '任务状态查询失败'
      }
    },
    async downloadTask() {
      if (!this.batch.taskId) return
      this.batch.downloading = true
      try {
        const res = await downloadPrintTask(this.batch.taskId)
        const pdf = await readPdf(res, '下载批量打印文件失败')
        saveBlob(pdf, fileNameOf(res, this.batch.fileName || '批量打印.pdf'))
        this.batch.status = 4
        this.batch.statusText = '已下载'
      } catch (e) {
        // 已提示
      } finally {
        this.batch.downloading = false
      }
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 0;
  background: transparent;

  --app-text: #1f2d50;
  --app-text-secondary: #7c87a3;
  --app-text-placeholder: #9fa8bd;
  --app-primary: #3d6df5;
  --app-primary-soft: #ecf0fe;
  --app-border: #e9eef8;
  --app-bg-hover: #f5f8fe;
  --app-danger: #d64545;
  --app-success: #0f9d58;
  --app-warn: #d98a16;
  --app-mono: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
}

.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--app-border);
}

.page-title {
  margin: 0;
  font-size: 21px;
  font-weight: 700;
  color: var(--app-text);
  letter-spacing: 0.2px;
}

.page-desc {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--app-text-secondary);
}

.page-head__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-top: 4px;
}

.meta-pill {
  padding: 3px 10px;
  border: 1px solid var(--app-border);
  border-radius: 4px;
  color: var(--app-primary);
  font-family: var(--app-mono);
  font-size: 12px;
  font-weight: 500;
}

.filter-card,
.table-card {
  border: 1px solid var(--app-border);
  border-radius: 6px;
  box-shadow: none;
}

.filter-card {
  margin-bottom: 14px;
}

.filter-card :deep(.el-card__body) {
  padding: 16px 18px 2px;
}

.filter-card :deep(.el-form-item) {
  margin-right: 16px;
  margin-bottom: 14px;
}

.filter-card :deep(.el-form-item__label) {
  color: var(--app-text-secondary);
  font-size: 13px;
}

.table-card :deep(.el-card__header) {
  padding: 12px 18px;
  border-bottom: 1px solid var(--app-border);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.card-title {
  display: flex;
  align-items: baseline;
  gap: 10px;
  flex-wrap: wrap;
}

.card-title .title {
  font-size: 15px;
  font-weight: 700;
  color: var(--app-text);
}

.card-title .subtitle {
  font-size: 12px;
  color: var(--app-text-placeholder);
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}

.copies-tip {
  font-size: 12px;
  color: var(--app-text-secondary);
  margin-right: 4px;
}

.truncate-alert {
  margin-bottom: 12px;
}

.data-table :deep(.table-head-cell) {
  background: var(--app-bg-hover) !important;
  color: var(--app-text-secondary);
  font-weight: 600;
}

.table-card :deep(.el-table) {
  font-variant-numeric: tabular-nums;
}

.table-card :deep(.el-button--text) {
  padding: 3px 6px;
  color: var(--app-primary);
  font-weight: 400;
}

.preview-frame {
  width: 100%;
  height: 70vh;
  border: 1px solid var(--app-border);
  border-radius: 4px;
  background: #fff;
}

.batch-loading {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 2px;
  color: var(--app-text-secondary);
}

.batch-body {
  padding: 4px 2px 2px;
}

.batch-row {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 13px;
  color: var(--app-text-secondary);
}

.batch-row b {
  color: var(--app-text);
  font-family: var(--app-mono);
  font-weight: 600;
}

.batch-error {
  margin-top: 12px;
  padding: 8px 10px;
  border-radius: 4px;
  background: #fdf1f1;
  color: var(--app-danger);
  font-size: 12px;
  line-height: 1.6;
  word-break: break-all;
}
</style>
