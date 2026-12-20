<template>
  <div class="app-container">
    <!-- <gen:begin key="vue-template"> -->
    <!-- 页头：一眼看清「我在哪个页面、这页能干什么」 -->
    <div class="page-head">
      <div class="page-head__main">
        <h2 class="page-title">收费统计</h2>
        <p class="page-desc">维护收费统计数据，可按条件筛选、编辑与导出</p>
      </div>
      <div class="page-head__meta">
        <span class="meta-pill">{{ total }} 条记录</span>
      </div>
    </div>
    <!-- 列表 -->
    <el-card shadow="never" class="table-card">
      <template #header><div class="card-header">
        <div class="card-title">
          <span class="title">收费统计</span>
          <span class="subtitle">共 {{ total }} 条</span>
        </div>
        <div class="card-actions">
          <el-button v-hasPermi="['property_management_property_fee_stat:add']" type="primary" icon="Plus" size="small" @click="openDialog()">新增收费统计</el-button>
          <el-button icon="Download" size="small" @click="handleExport">导出</el-button>
        </div>
      </div></template>

      <el-table
        v-loading="loading"
        :data="list"
        class="data-table"
        stripe
        header-cell-class-name="table-head-cell"
        empty-text="暂无数据"
      >
        <el-table-column prop="period" label="账期" min-width="140" show-overflow-tooltip />
        <el-table-column prop="projectId" label="项目" min-width="110" show-overflow-tooltip
          :formatter="(row) => refText('projectId', row.projectId)" />
        <el-table-column prop="amountDue" label="应收金额" width="110" align="right" show-overflow-tooltip />
        <el-table-column prop="amountPaid" label="实收金额" width="110" align="right" show-overflow-tooltip />
        <el-table-column prop="arrears" label="欠费金额" width="110" align="right" show-overflow-tooltip />
        <el-table-column prop="collectionRate" label="收缴率" width="110" align="right" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="110" align="right" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" min-width="130" show-overflow-tooltip
          :formatter="(row) => enumText('status', row.status)" />
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column prop="ownerId" label="责任人" width="110" align="right" show-overflow-tooltip  :formatter="(r)=>refText('ownerId', r.ownerId)" />
        <el-table-column prop="priority" label="优先级" width="110" align="right" show-overflow-tooltip  :formatter="(r)=>enumText('priority', r.priority)" />
        <el-table-column prop="source" label="来源" min-width="140" show-overflow-tooltip  :formatter="(r)=>enumText('source', r.source)" />
        <el-table-column prop="version" label="版本" min-width="140" show-overflow-tooltip />
        <el-table-column prop="effectiveDate" label="生效日期" width="120" align="center" />
        <el-table-column prop="expireDate" label="失效日期" width="120" align="center" />
        <el-table-column prop="attachmentCount" label="附件数" width="110" align="right" show-overflow-tooltip />
        <el-table-column prop="updateTime" label="更新时间" width="170" align="center" />
        <el-table-column label="操作" width="216" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="text" @click="openDetail(row)">详情</el-button>
            <el-button v-hasPermi="['property_management_property_fee_stat:edit']" type="text" @click="openDialog(row)">编辑</el-button>
            <el-button v-hasPermi="['property_management_property_fee_stat:remove']" type="text" class="danger-btn" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :page-sizes="[10, 20, 50]"
        :page-size="query.size"
        v-model:current-page="query.page"
        @size-change="handleSizeChange"
        @current-change="fetchList"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="form.id ? '编辑收费统计' : '新增收费统计'" v-model="dialogVisible" width="760px" top="6vh" class="form-dialog">
      <el-form ref="form" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="20">
          <el-col :span="12">
        <el-form-item label="账期" prop="period">
          <el-input v-model="form.period" placeholder="请输入账期" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="项目" prop="projectId">
          <el-select v-model="form.projectId" filterable remote clearable placeholder="输入关键字搜索项目"
            :remote-method="kw => searchRef('projectId', 'property_project', 'project_name', kw)"
            :loading="refLoading['projectId']" style="width: 100%">
            <el-option v-for="o in refOptions['projectId'] || []" :key="o.id" :label="o.label" :value="o.id" />
          </el-select>
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="应收金额" prop="amountDue">
          <el-input-number v-model="form.amountDue" controls-position="right" style="width: 100%" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="实收金额" prop="amountPaid">
          <el-input-number v-model="form.amountPaid" controls-position="right" style="width: 100%" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="欠费金额" prop="arrears">
          <el-input-number v-model="form.arrears" controls-position="right" style="width: 100%" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="收缴率" prop="collectionRate">
          <el-input-number v-model="form.collectionRate" controls-position="right" style="width: 100%" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" controls-position="right" style="width: 100%" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" clearable style="width: 100%">
            <el-option v-for="d in enumMap.status || []" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="责任人" prop="ownerId">
          <el-select v-model="form.ownerId" clearable filterable remote style="width: 100%" placeholder="输入关键字搜索" :remote-method="kw => vvSearchRef('ownerId', 'property_owner', 'name', kw)" :loading="vvRefLoading['ownerId']"><el-option v-for="o in vvRefOptions['ownerId'] || []" :key="o.id" :label="o.label" :value="o.id" /></el-select>
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="form.priority" clearable filterable style="width: 100%" placeholder="请选择"><el-option v-for="d in enumMap.priority || []" :key="d.value" :label="d.label" :value="d.value" /></el-select>
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="来源" prop="source">
          <el-select v-model="form.source" clearable filterable style="width: 100%" placeholder="请选择"><el-option v-for="d in enumMap.source || []" :key="d.value" :label="d.label" :value="d.value" /></el-select>
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="版本" prop="version">
          <el-input v-model="form.version" placeholder="请输入版本" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker v-model="form.effectiveDate" type="date" value-format="yyyy-MM-dd" placeholder="请选择生效日期" style="width: 100%" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="失效日期" prop="expireDate">
          <el-date-picker v-model="form.expireDate" type="date" value-format="yyyy-MM-dd" placeholder="请选择失效日期" style="width: 100%" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="附件数" prop="attachmentCount">
          <el-input-number v-model="form.attachmentCount" controls-position="right" style="width: 100%" />
        </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉（只读）。主子表：宽抽屉 + el-tabs，tab1 主表字段，tab2..N 每张明细一张只读表；
         数据复用 /with-children 一次拉全，不逐 tab 发请求 -->
    <el-drawer title="收费统计详情" v-model="detailVisible" size="420px">
      <div class="detail-body">
        <div class="detail-row">
          <span class="detail-label">账期</span>
          <span class="detail-value">{{ detail.period }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">项目</span>
          <span class="detail-value">{{ refText('projectId', detail.projectId) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">应收金额</span>
          <span class="detail-value">{{ detail.amountDue }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">实收金额</span>
          <span class="detail-value">{{ detail.amountPaid }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">欠费金额</span>
          <span class="detail-value">{{ detail.arrears }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">收缴率</span>
          <span class="detail-value">{{ detail.collectionRate }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">排序</span>
          <span class="detail-value">{{ detail.sort }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">状态</span>
          <span class="detail-value">{{ enumText('status', detail.status) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">备注</span>
          <span class="detail-value">{{ detail.remark }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">责任人</span>
          <span class="detail-value">{{ refText('ownerId', detail.ownerId) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">优先级</span>
          <span class="detail-value">{{ enumText('priority', detail.priority) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">来源</span>
          <span class="detail-value">{{ enumText('source', detail.source) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">版本</span>
          <span class="detail-value">{{ detail.version }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">生效日期</span>
          <span class="detail-value">{{ detail.effectiveDate }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">失效日期</span>
          <span class="detail-value">{{ detail.expireDate }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">附件数</span>
          <span class="detail-value">{{ detail.attachmentCount }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">创建时间</span>
          <span class="detail-value">{{ detail.createTime }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">更新时间</span>
          <span class="detail-value">{{ detail.updateTime }}</span>
        </div>
      </div>
    </el-drawer>

    <!-- <gen:end key="vue-template"> -->
  </div>
</template>

<script>
import {
  getPropertyFeeStatList,
  getPropertyFeeStatOptions,
  exportPropertyFeeStat,
  createPropertyFeeStat,
  updatePropertyFeeStat,
  deletePropertyFeeStat
} from '@/api/property_fee_stat'
// 字典兜底、唯一性查重、导入失败明细下载都直接用通用 request，不依赖宿主是否提供专用 api 模块
import request from '@/utils/request'

const defaultForm = () => ({
  id: undefined,
  period: '',
  projectId: undefined,
  amountDue: undefined,
  amountPaid: undefined,
  arrears: undefined,
  collectionRate: undefined,
  sort: undefined,
  status: '',
  remark: '',
  ownerId: undefined,
  priority: undefined,
  source: '',
  version: '',
  effectiveDate: undefined,
  expireDate: undefined,
  attachmentCount: undefined,
})

export default {
  name: 'PropertyFeeStat',
  data() {
    return {
      // <gen:begin key="vue-data">
      loading: false,
      list: [],
      total: 0,
      query: { page: 1, size: 10 },
      dialogVisible: false,
      submitting: false,
      detailVisible: false,
      detail: {},
      refOptions: {},
      refLoading: {},
      // 列表/详情里把 xxxId 显示成名称用的字典：{ 字段名: { id: label } }
      refLabels: {},
      dicts: { sys_status: [] },
      // <codegen-polish:data>
      enumMap: {
        status: [{ value: 0, label: '停用' }, { value: 1, label: '正常' }],
        priority: [{ value: 0, label: '低' }, { value: 1, label: '中' }, { value: 2, label: '高' }, { value: 3, label: '紧急' }],
        source: [{ value: 0, label: '电话' }, { value: 1, label: '网络' }, { value: 2, label: '现场' }]
      },
      vvRefOptions: {},
      vvRefLoading: {},
      // </codegen-polish:data>


      rules: {
        period: [{ max: 32, message: '账期长度不能超过32个字符', trigger: 'blur' }],
        remark: [{ max: 512, message: '备注长度不能超过512个字符', trigger: 'blur' }],
        source: [{ max: 64, message: '来源长度不能超过64个字符', trigger: 'blur' }],
        version: [{ max: 32, message: '版本长度不能超过32个字符', trigger: 'blur' }],
      },
      form: defaultForm()
      // <gen:end key="vue-data">
    }
  },
  created() {
    if (this.vvLoadRefs) this.vvLoadRefs()
    this.loadDicts()
    this.loadRefLabels()
    this.fetchList()
  },
  methods: {
    // <gen:begin key="vue-methods">
    async loadDicts() {
      const codes = ['sys_status']
      await Promise.all(codes.map(async code => {
        try {
          // 直接走通用 request，不依赖宿主工程是否提供 @/api/dict；
          // 宿主没有字典接口时这里会抛错，下面 catch 把选项降级为空数组，页面照常可用
          const res = await request({ url: '/api/demo/system/dict/data/type/' + code, method: 'get' })
          this.dicts[code] = (res && res.data) || []
        } catch (e) {
          this.dicts[code] = []
        }
      }))
    },
    dictText(code, value) {
      const hit = (this.dicts[code] || []).find(d => String(d.value) === String(value))
      return hit ? hit.label : (value === undefined || value === null ? '' : value)
    },
    async fetchList() {
      this.loading = true
      try {
        const res = await getPropertyFeeStatList(this.query)
        // api 层 getPropertyFeeStatList 以 toPageData 包装：data 里是 {list,total}，不是 MP 原始 {records,total}
        this.list = res.data.list || res.data.records || []
        this.total = res.data.total || 0
      } catch (e) {
        this.list = []
        this.total = 0
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.query.page = 1
      this.fetchList()
    },
    handleReset() {
      this.query = { page: 1, size: this.query.size }
      this.fetchList()
    },
    handleSizeChange(size) {
      this.query.size = size
      this.query.page = 1
      this.fetchList()
    },
    async searchRef(field, refTable, label, keyword) {
      this.refLoading[field] = true
      try {
        const res = await getPropertyFeeStatOptions(refTable, label, keyword)
        this.refOptions[field] = res.data || []
      } catch (e) {
        this.refOptions[field] = []
      } finally {
        this.refLoading[field] = false
      }
    },
    initRefs() {
      this.searchRef('projectId', 'property_project', 'project_name', '')
    },
    /**
     * 列表里的 xxxId 显示成名称。
     * 关联表通常是字典/客户/产品这类小表，一次性拉成 { id: 名称 } 比逐行查省得多；
     * 拉不到就退回显示原始 ID，页面不会因为关联表没权限/没数据而白屏。
     */
    loadRefLabels() {
      this.fetchRefLabels('projectId', 'property_project', 'project_name')
    },
    async fetchRefLabels(field, refTable, label) {
      try {
        const res = await getPropertyFeeStatOptions(refTable, label, '')
        const map = {}
        ;(res.data || []).forEach(o => { map[String(o.id)] = o.label })
        this.refLabels[field] = map
      } catch (e) {
        this.refLabels[field] = {}
      }
    },
    /**
     * 把 xxxId 显示成名称：主表列与子表明细列都会用到，定义跟随 hasRefHelper
     * （主表无引用列但子表外键有引用时也必须存在，否则明细行渲染崩溃）。
     */
    refText(field, id) {
      if (id === null || id === undefined || id === '') {
        return ''
      }
      const map = this.refLabels[field]
      return (map && map[String(id)]) || id
    },
    openDetail(row) {
      this.detail = row || {}
      this.detailVisible = true
    },
    openDialog(row) {
      this.form = row ? { ...defaultForm(), ...row } : defaultForm()
      this.dialogVisible = true
      this.initRefs()
      this.$nextTick(() => {
        if (this.$refs.form) this.$refs.form.clearValidate()
      })
    },
    async submitForm() {
      const valid = await this.$refs.form.validate().catch(() => false)
      if (!valid) return
      this.submitting = true
      try {
        if (this.form.id) {
          await updatePropertyFeeStat(this.form.id, this.form)
        } else {
          await createPropertyFeeStat(this.form)
        }
        this.$message.success(this.form.id ? '更新成功' : '创建成功')
        this.dialogVisible = false
        this.fetchList()
      } catch (e) {
        // 拦截器已提示；V9.17 唯一冲突(400)时按 data.field 把红字落到对应表单项，弹窗不关

      } finally {
        this.submitting = false
      }
    },
    handleDelete(row) {
      this.$confirm(`确定删除该收费统计吗？`, '提示', { type: 'warning' })
        .then(async () => {
          await deletePropertyFeeStat(row.id)
          this.$message.success('删除成功')
          if (this.list.length === 1 && this.query.page > 1) this.query.page--
          this.fetchList()
        })
        .catch(() => {})
    },
    async handleExport() {
      try {
        const res = await exportPropertyFeeStat(this.query)
        const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = '收费统计.xlsx'
        a.click()
        window.URL.revokeObjectURL(url)
      } catch (e) { /* 拦截器已提示 */ }
    },

    // <codegen-polish:methods>
    enumText(field, value) {
  const list = (this.enumMap && this.enumMap[field]) || []
  const hit = list.find(d => String(d.value) === String(value))
  return hit ? hit.label : (value === undefined || value === null ? '' : value)
},
    async vvSearchRef(field, refTable, label, keyword) {
  // Vue3 没有 this.$set：对象新增属性直接赋值即可响应
  this.vvRefLoading[field] = true
  try {
    const res = await request({ url: '/' + this.$options.name.replace(/([a-z0-9])([A-Z])/g, '$1_$2').toLowerCase() + '/options', method: 'get', params: { refTable, label, keyword: keyword || '' } })
    this.vvRefOptions[field] = (res && res.data) || []
  } catch (e) {
    this.vvRefOptions[field] = []
  } finally {
    this.vvRefLoading[field] = false
  }
},
    refText(field, value) {
  if (value === undefined || value === null || value === '') return ''
  const hit = (this.vvRefOptions[field] || []).find(o => String(o.id) === String(value))
  return hit ? hit.label : String(value)
},
    vvLoadRefs() {
  const all = {projectId: ['property_project', 'project_name'], ownerId: ['property_owner', 'name']}
  Object.keys(all).forEach(f => this.vvSearchRef(f, all[f][0], all[f][1], ''))
},
    // </codegen-polish:methods>
    // <gen:end key="vue-methods">
    // ===== 以下为手写区：自定义方法写在这里，重新生成不会被覆盖 =====
  }
}
</script>

<style scoped>
/* <gen:begin key="vue-style"> */
/* ===== 语义变量：全局 :global(:root) 兜底 teleport 弹窗，组件根再定义一次保证 scoped 生效 ===== */
:global(:root){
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

/* ===== 页头 ===== */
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
  background: transparent;
  color: var(--app-primary);
  font-family: var(--app-mono);
  font-size: 12px;
  font-weight: 500;
}

/* ===== 卡片：去阴影，1px 边框建层级 ===== */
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
}

.card-title .title {
  font-size: 15px;
  font-weight: 700;
  color: var(--app-text);
}

.card-title .subtitle {
  margin-left: 10px;
  font-size: 12px;
  color: var(--app-text-placeholder);
}

.card-actions :deep(.el-button + .el-button) {
  margin-left: 8px;
}

/* ===== 表格 ===== */
.data-table :deep(.table-head-cell) {
  background: var(--app-bg-hover) !important;
  color: var(--app-text-secondary);
  font-weight: 600;
}

.data-table :deep(td) {
  padding: 10px 0;
}

.data-table :deep(.el-table__row:hover > td) {
  background: var(--app-bg-hover);
}

/* 状态标签：色点 + 文字 + 边框三重编码，色点跟随 currentColor */
.data-table :deep(.el-tag) {
  border-radius: 3px;
  border: 1px solid currentColor;
}

.data-table :deep(.el-tag::before) {
  content: '';
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 5px;
  border-radius: 50%;
  background: currentColor;
  vertical-align: 1px;
}

/* 数据列等宽：ID/数字/日期 */
.data-table :deep(.cell) {
  font-variant-numeric: tabular-nums;
}

.data-table :deep(.el-button--text) {
  padding: 3px 6px;
  color: var(--app-primary);
  font-weight: 400;
}

/* ===== 分页：细边框，选中态实心 ===== */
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

.danger-btn {
  color: var(--app-danger);
}

/* ===== 子表 / 详情 / 导入 ===== */
.child-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.child-tip {
  color: var(--app-text-placeholder);
  font-size: 12px;
}

.import-summary {
  margin-bottom: 8px;
}

.import-tpl-tip {
  margin-bottom: 10px;
  padding: 8px 12px;
  background: var(--app-bg-hover);
  border: 1px solid var(--app-border);
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--app-text-secondary);
}

.import-summary .ok {
  color: var(--app-success);
}

.import-summary .bad {
  color: var(--app-danger);
}

.import-fail-box {
  max-height: 200px;
  overflow: auto;
  padding: 8px;
  background: var(--app-bg-hover);
  border: 1px solid var(--app-border);
  border-radius: 4px;
}

.import-fail-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
  font-weight: 600;
}

.import-fail {
  color: var(--app-danger);
  font-size: 12px;
  line-height: 20px;
}

.import-fail-more {
  color: var(--app-text-placeholder);
  font-size: 12px;
}

.child-table {
  margin-bottom: 8px;
}

.detail-body {
  padding: 0 20px;
}

.detail-row {
  display: flex;
  padding: 8px 0;
  border-bottom: 1px solid var(--app-border);
  font-size: 13px;
}

.detail-label {
  width: 110px;
  color: var(--app-text-secondary);
  flex-shrink: 0;
}

.detail-value {
  color: var(--app-text);
  word-break: break-all;
}

.import-result {
  margin-top: 12px;
  font-size: 13px;
}

</style>
<!-- <gen:end key="vue-style"> -->