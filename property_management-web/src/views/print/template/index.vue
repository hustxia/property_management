<template>
  <div class="app-container">
    <div class="page-head">
      <div class="page-head__main">
        <h2 class="page-title">打印模板</h2>
        <p class="page-desc">维护单据打印模板（HTML/CSS + Thymeleaf 变量），保存即版本 +1</p>
      </div>
      <div class="page-head__meta">
        <span class="meta-pill">{{ total }} 套模板</span>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" label-width="76px">
        <el-form-item label="模板编码">
          <el-input v-model="query.templateCode" clearable style="width: 180px" placeholder="如 FEE_BILL_A5" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="模板名称">
          <el-input v-model="query.templateName" clearable style="width: 180px" placeholder="模糊搜索" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select v-model="query.bizType" clearable style="width: 150px" placeholder="全部">
            <el-option v-for="b in bizOptions" :key="b.value" :label="b.label" :value="b.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable style="width: 120px" placeholder="全部">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <span class="title">模板列表</span>
            <span class="subtitle">共 {{ total }} 套</span>
          </div>
          <div class="card-actions">
            <el-button type="primary" icon="Plus" @click="openCreate">新增模板</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="list" stripe header-cell-class-name="table-head-cell" empty-text="暂无模板">
        <el-table-column prop="templateCode" label="模板编码" min-width="170" show-overflow-tooltip />
        <el-table-column prop="templateName" label="模板名称" min-width="170" show-overflow-tooltip />
        <el-table-column prop="bizType" label="业务类型" width="130" :formatter="row => bizLabel(row.bizType)" />
        <el-table-column label="纸张" width="150">
          <template #default="{ row }">
            {{ row.paperSize }} / {{ row.orientation === 'landscape' ? '横向' : '纵向' }}
          </template>
        </el-table-column>
        <el-table-column prop="marginMm" label="页边距" width="120" align="center" />
        <el-table-column label="联数" width="110" align="center">
          <template #default="{ row }">{{ row.copies }}{{ row.copyLabels ? `（${row.copyLabels}）` : '' }}</template>
        </el-table-column>
        <el-table-column label="版本" width="80" align="center">
          <template #default="{ row }"><span class="mono">v{{ row.version }}</span></template>
        </el-table-column>
        <el-table-column label="默认" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 1" type="success" size="small">默认</el-tag>
            <span v-else class="muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="170" align="center" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="text" :disabled="row.status !== 1" @click="previewTemplate(row)">预览</el-button>
            <el-button type="text" @click="openEdit(row)">编辑</el-button>
            <el-button type="text" class="danger-btn" :disabled="row.isDefault === 1" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :page-sizes="[10, 20, 50]"
        :page-size="query.pageSize"
        v-model:current-page="query.pageNum"
        @size-change="handleSizeChange"
        @current-change="fetchList"
      />
    </el-card>

    <!-- 新增/编辑 -->
    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑打印模板' : '新增打印模板'"
      width="92%"
      top="4vh"
      class="template-dialog"
      :close-on-click-modal="false"
    >
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-form :model="form" label-width="100px">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="模板编码" required>
                  <el-input v-model="form.templateCode" :disabled="!!form.id" placeholder="大写字母开头，如 FEE_BILL_A5" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="模板名称" required>
                  <el-input v-model="form.templateName" placeholder="如 物业费账单 A5" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="业务类型" required>
                  <el-select v-model="form.bizType" style="width: 100%" :disabled="!!form.id">
                    <el-option v-for="b in bizOptions" :key="b.value" :label="b.label" :value="b.value" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="纸张类型">
                  <el-select v-model="form.paperSize" style="width: 100%">
                    <el-option label="A4" value="A4" />
                    <el-option label="A5" value="A5" />
                    <el-option label="A6" value="A6" />
                    <el-option label="80mm 小票" value="80MM" />
                    <el-option label="58mm 小票" value="58MM" />
                    <el-option label="自定义" value="CUSTOM" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col v-if="form.paperSize === 'CUSTOM'" :span="8">
                <el-form-item label="宽 / 高(mm)">
                  <div class="size-pair">
                    <el-input-number v-model="form.widthMm" :min="20" :max="1200" controls-position="right" />
                    <span class="muted">×</span>
                    <el-input-number v-model="form.heightMm" :min="20" :max="1200" controls-position="right" />
                  </div>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="纸张方向">
                  <el-select v-model="form.orientation" style="width: 100%">
                    <el-option label="纵向" value="portrait" />
                    <el-option label="横向" value="landscape" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="页边距(mm)">
                  <el-input v-model="form.marginMm" placeholder="上,右,下,左，如 10,10,12,10" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="默认联数">
                  <el-input-number v-model="form.copies" :min="1" :max="5" controls-position="right" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="联次名称">
                  <el-input v-model="form.copyLabels" placeholder="如 存根,客户,财务" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="是否默认">
                  <el-select v-model="form.isDefault" style="width: 100%">
                    <el-option label="否" :value="0" />
                    <el-option label="是" :value="1" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="状态">
                  <el-select v-model="form.status" style="width: 100%">
                    <el-option label="启用" :value="1" />
                    <el-option label="停用" :value="0" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="16">
                <el-form-item label="备注">
                  <el-input v-model="form.remark" placeholder="模板用途说明" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="模板 HTML" name="html">
          <div class="editor-tip">
            模板为 Thymeleaf HTML：禁止 script/iframe/form/link 等标签与 on* 事件，图片仅允许 data:image 内联图或 /img/ 路径，体积上限 256KB。
          </div>
          <el-input v-model="form.htmlContent" type="textarea" :rows="20" class="code-editor" placeholder="模板 HTML 源码" />
        </el-tab-pane>

        <el-tab-pane label="模板 CSS" name="css">
          <div class="editor-tip">CSS 会内联进模板样式，可使用 @page 控制打印页边距。</div>
          <el-input v-model="form.cssContent" type="textarea" :rows="20" class="code-editor" placeholder="模板 CSS 源码" />
        </el-tab-pane>
      </el-tabs>

      <template #footer>
        <span v-if="form.version" class="version-tip">当前版本 v{{ form.version }}</span>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- 在线预览 -->
    <el-dialog
      v-model="preview.visible"
      :title="preview.fileName || '模板预览'"
      width="900px"
      top="4vh"
      @closed="closePreview"
    >
      <iframe v-if="preview.url" :src="preview.url" class="preview-frame"></iframe>
      <template #footer>
        <el-button @click="preview.visible = false">关闭</el-button>
        <el-button icon="Download" @click="savePreview">下载 PDF</el-button>
        <el-button type="primary" icon="Printer" @click="browserPrint">打印</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {
  getPrintTemplatePage,
  getPrintTemplate,
  createPrintTemplate,
  updatePrintTemplate,
  deletePrintTemplate,
  previewPrintTemplate
} from '@/api/print'
import { readPdf, fileNameOf, saveBlob, printBlob, blobUrl } from '@/utils/print'
import { ElMessage, ElMessageBox } from 'element-plus'

const BIZ_OPTIONS = [
  { value: 'FEE_BILL', label: '物业费账单' },
  { value: 'PAYMENT', label: '收款记录（收据）' },
  { value: 'REPAIR', label: '报修派工' },
  { value: 'TICKET', label: '服务工单' },
  { value: 'ARREARS', label: '欠费催缴' },
  { value: 'NOTICE', label: '通知公告' }
]

function emptyForm() {
  return {
    id: null,
    templateCode: '',
    templateName: '',
    bizType: 'FEE_BILL',
    paperSize: 'A5',
    orientation: 'portrait',
    widthMm: null,
    heightMm: null,
    marginMm: '10,10,12,10',
    copies: 1,
    copyLabels: '',
    isDefault: 0,
    status: 1,
    remark: '',
    htmlContent: '',
    cssContent: '',
    version: 0
  }
}

export default {
  name: 'PrintTemplate',
  data() {
    return {
      bizOptions: BIZ_OPTIONS,
      query: { templateCode: '', templateName: '', bizType: '', status: '', pageNum: 1, pageSize: 10 },
      list: [],
      total: 0,
      loading: false,
      dialogVisible: false,
      saving: false,
      activeTab: 'basic',
      form: emptyForm(),
      preview: { visible: false, url: '', blob: null, fileName: '' }
    }
  },
  created() {
    this.fetchList()
  },
  beforeUnmount() {
    this.closePreview()
  },
  methods: {
    bizLabel(code) {
      const hit = BIZ_OPTIONS.find(b => b.value === code)
      return hit ? hit.label : code
    },
    async fetchList() {
      this.loading = true
      try {
        const params = { ...this.query }
        if (params.status === '' || params.status === null) delete params.status
        const res = await getPrintTemplatePage(params)
        this.list = (res.data && res.data.list) || []
        this.total = (res.data && res.data.total) || 0
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.query.pageNum = 1
      this.fetchList()
    },
    handleReset() {
      this.query = { templateCode: '', templateName: '', bizType: '', status: '', pageNum: 1, pageSize: 10 }
      this.fetchList()
    },
    handleSizeChange(size) {
      this.query.pageSize = size
      this.query.pageNum = 1
      this.fetchList()
    },
    openCreate() {
      this.form = emptyForm()
      this.activeTab = 'basic'
      this.dialogVisible = true
    },
    async openEdit(row) {
      try {
        const res = await getPrintTemplate(row.id)
        const d = res.data || {}
        this.form = {
          ...emptyForm(),
          ...d,
          widthMm: d.widthMm === undefined ? null : d.widthMm,
          heightMm: d.heightMm === undefined ? null : d.heightMm,
          copyLabels: d.copyLabels || '',
          remark: d.remark || '',
          cssContent: d.cssContent || ''
        }
        this.activeTab = 'basic'
        this.dialogVisible = true
      } catch (e) {
        // 已提示
      }
    },
    buildPayload() {
      const data = { ...this.form }
      delete data.id
      delete data.version
      delete data.updateTime
      if (data.paperSize !== 'CUSTOM') {
        data.widthMm = null
        data.heightMm = null
      }
      data.copies = Number(data.copies) || 1
      data.isDefault = Number(data.isDefault) || 0
      data.status = Number(data.status)
      return data
    },
    async submitForm() {
      if (!this.form.templateCode) return ElMessage.warning('请填写模板编码')
      if (!this.form.templateName) return ElMessage.warning('请填写模板名称')
      if (!this.form.htmlContent) return ElMessage.warning('请填写模板 HTML')
      this.saving = true
      try {
        const data = this.buildPayload()
        if (this.form.id) {
          await updatePrintTemplate(this.form.id, data)
          ElMessage.success('模板已保存，版本 +1')
        } else {
          await createPrintTemplate(data)
          ElMessage.success('模板已创建')
        }
        this.dialogVisible = false
        this.fetchList()
      } catch (e) {
        // 已提示
      } finally {
        this.saving = false
      }
    },
    handleDelete(row) {
      ElMessageBox.confirm(`确认删除模板「${row.templateName}」？删除后不影响历史打印日志。`, '删除确认', {
        type: 'warning',
        confirmButtonText: '删除',
        cancelButtonText: '取消'
      })
        .then(async () => {
          await deletePrintTemplate(row.id)
          ElMessage.success('模板已删除')
          this.fetchList()
        })
        .catch(() => {})
    },
    async previewTemplate(row) {
      try {
        const res = await previewPrintTemplate(row.id)
        const blob = await readPdf(res, '生成模板预览失败')
        this.closePreview()
        this.preview.blob = blob
        this.preview.url = blobUrl(blob)
        this.preview.fileName = fileNameOf(res, `${row.templateCode}_预览.pdf`)
        this.preview.visible = true
      } catch (e) {
        // 已提示
      }
    },
    closePreview() {
      if (this.preview.url) URL.revokeObjectURL(this.preview.url)
      this.preview.url = ''
      this.preview.blob = null
    },
    savePreview() {
      if (this.preview.blob) saveBlob(this.preview.blob, this.preview.fileName || 'template-preview.pdf')
    },
    browserPrint() {
      if (this.preview.blob) printBlob(this.preview.blob)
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
  --app-border: #e9eef8;
  --app-bg-hover: #f5f8fe;
  --app-danger: #d64545;
  --app-success: #0f9d58;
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
}

.page-desc {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--app-text-secondary);
}

.meta-pill {
  padding: 3px 10px;
  border: 1px solid var(--app-border);
  border-radius: 4px;
  color: var(--app-primary);
  font-family: var(--app-mono);
  font-size: 12px;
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
}

.card-title {
  display: flex;
  align-items: baseline;
  gap: 10px;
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

.table-card :deep(.table-head-cell) {
  background: var(--app-bg-hover) !important;
  color: var(--app-text-secondary);
  font-weight: 600;
}

.table-card :deep(.el-button--text) {
  padding: 3px 6px;
  color: var(--app-primary);
  font-weight: 400;
}

.danger-btn {
  color: var(--app-danger);
}

.mono {
  font-family: var(--app-mono);
}

.muted {
  color: var(--app-text-placeholder);
}

.pagination {
  margin-top: 16px;
  text-align: right;
}

.pagination :deep(.el-pager li) {
  border: 1px solid var(--app-border);
  border-radius: 4px;
  font-family: var(--app-mono);
}

.pagination :deep(.el-pager li.is-active) {
  border-color: var(--app-primary);
  color: var(--app-primary);
}

.size-pair {
  display: flex;
  align-items: center;
  gap: 6px;
}

.size-pair :deep(.el-input-number) {
  width: 110px;
}

.editor-tip {
  margin-bottom: 10px;
  padding: 8px 12px;
  background: var(--app-bg-hover);
  border: 1px solid var(--app-border);
  border-radius: 4px;
  color: var(--app-text-secondary);
  font-size: 12px;
  line-height: 1.7;
}

.code-editor :deep(textarea) {
  font-family: var(--app-mono);
  font-size: 12px;
  line-height: 1.6;
  background: #fbfcff;
}

.version-tip {
  float: left;
  line-height: 32px;
  color: var(--app-text-placeholder);
  font-size: 12px;
  font-family: var(--app-mono);
}

.preview-frame {
  width: 100%;
  height: 70vh;
  border: 1px solid var(--app-border);
  border-radius: 4px;
  background: #fff;
}
</style>
