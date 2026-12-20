<template>
  <div class="app-container">
    <div class="page-head">
      <div class="page-head__main">
        <h2 class="page-title">打印参数</h2>
        <p class="page-desc">统一配置打印抬头、页脚、水印、脱敏与二维码校验地址，保存后即时生效</p>
      </div>
      <div class="page-head__meta">
        <span class="meta-pill">{{ rows.length }} 项参数</span>
      </div>
    </div>

    <el-card v-loading="loading" shadow="never" class="setting-card">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <span class="title">全局打印参数</span>
            <span class="subtitle">修改后点击保存，模板渲染立即使用新值</span>
          </div>
          <div class="card-actions">
            <el-button icon="Refresh" @click="loadSettings">重新加载</el-button>
            <el-button type="primary" icon="Check" :loading="saving" @click="saveSettings">保存参数</el-button>
          </div>
        </div>
      </template>

      <el-form :model="form" label-width="150px" class="setting-form">
        <el-form-item v-for="f in fields" :key="f.key" :label="f.label">
          <el-switch
            v-if="f.type === 'switch'"
            v-model="form[f.key]"
            active-value="1"
            inactive-value="0"
            active-text="开启"
            inactive-text="关闭"
          />
          <el-input
            v-else-if="f.type === 'textarea'"
            v-model="form[f.key]"
            type="textarea"
            :rows="3"
            :placeholder="f.placeholder"
          />
          <el-input v-else v-model="form[f.key]" clearable :placeholder="f.placeholder" />
          <div v-if="f.tip" class="field-tip">{{ f.tip }}</div>
          <div v-if="updateTimeOf(f.key)" class="field-tip">最近更新：{{ updateTimeOf(f.key) }}</div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getPrintSettingList, savePrintSetting } from '@/api/print'
import { ElMessage } from 'element-plus'

const FIELDS = [
  { key: 'org.name', label: '物业公司名称', type: 'input', placeholder: '打印抬头公司名' },
  { key: 'org.logo', label: '抬头 Logo 地址', type: 'input', placeholder: '/img/logo.png 或 data:image 内联图' },
  { key: 'org.phone', label: '服务电话', type: 'input', placeholder: '如 400-000-0000' },
  { key: 'org.address', label: '公司地址', type: 'input', placeholder: '打印抬头地址' },
  { key: 'footer.note', label: '页脚备注', type: 'textarea', placeholder: '如「本单据由系统生成，请妥善保管」' },
  {
    key: 'watermark.enabled',
    label: '水印开关',
    type: 'switch',
    tip: '开启后单据背景叠加水印文字（模板支持时生效）'
  },
  {
    key: 'mask.enabled',
    label: '敏感信息脱敏',
    type: 'switch',
    tip: '开启后列表打印中的业主姓名与电话做脱敏展示'
  },
  { key: 'qr.verify-base', label: '二维码校验地址', type: 'input', placeholder: 'https://example.com/verify' }
]

export default {
  name: 'PrintSetting',
  data() {
    return {
      fields: FIELDS,
      rows: [],
      form: FIELDS.reduce((acc, f) => {
        acc[f.key] = f.type === 'switch' ? '0' : ''
        return acc
      }, {}),
      loading: false,
      saving: false
    }
  },
  created() {
    this.loadSettings()
  },
  methods: {
    async loadSettings() {
      this.loading = true
      try {
        const res = await getPrintSettingList()
        this.rows = res.data || []
        const form = { ...this.form }
        this.rows.forEach(r => {
          form[r.settingKey] = r.settingValue === null || r.settingValue === undefined ? '' : String(r.settingValue)
        })
        this.form = form
      } finally {
        this.loading = false
      }
    },
    updateTimeOf(key) {
      const hit = this.rows.find(r => r.settingKey === key)
      return (hit && hit.updateTime) || ''
    },
    async saveSettings() {
      this.saving = true
      try {
        const payload = {}
        this.fields.forEach(f => {
          payload[f.key] = this.form[f.key] === null || this.form[f.key] === undefined ? '' : String(this.form[f.key]).trim()
        })
        await savePrintSetting(payload)
        ElMessage.success('打印参数已保存')
        this.loadSettings()
      } catch (e) {
        // 已提示
      } finally {
        this.saving = false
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
  --app-border: #e9eef8;
  --app-bg-hover: #f5f8fe;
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

.setting-card {
  border: 1px solid var(--app-border);
  border-radius: 6px;
  box-shadow: none;
}

.setting-card :deep(.el-card__header) {
  padding: 12px 18px;
  border-bottom: 1px solid var(--app-border);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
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

.card-actions :deep(.el-button + .el-button) {
  margin-left: 8px;
}

.setting-form {
  max-width: 760px;
  padding: 8px 4px 0;
}

.setting-form :deep(.el-form-item__label) {
  color: var(--app-text-secondary);
  font-size: 13px;
}

.field-tip {
  width: 100%;
  margin-top: 4px;
  color: var(--app-text-placeholder);
  font-size: 12px;
  line-height: 1.6;
}
</style>
