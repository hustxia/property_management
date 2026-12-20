<template>
  <div class="app-container">
    <!-- <gen:begin key="vue-template"> -->
    <!-- 页头：一眼看清「我在哪个页面、这页能干什么」 -->
    <div class="page-head">
      <div class="page-head__main">
        <h2 class="page-title">业主报修</h2>
        <p class="page-desc">维护业主报修数据，可按条件筛选、编辑与导出</p>
      </div>
      <div class="page-head__meta">
        <span class="meta-pill">{{ total }} 条记录</span>
      </div>
    </div>
    <!-- 筛选卡：查询条件与导出共用同一份，保证「看到多少条、导出多少条」 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="filters" @submit.prevent>
        <el-form-item label="报修单号">
          <el-input v-model="filters.repairNo" placeholder="单号模糊匹配" clearable style="width: 160px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="关键字">
          <el-input v-model="filters.keyword" placeholder="描述/备注" clearable style="width: 160px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="报修类型">
          <el-select v-model="filters.repairType" clearable placeholder="全部" style="width: 140px">
            <el-option v-for="d in enumMap.repairType || []" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="filters.handleStatus" clearable placeholder="全部" style="width: 130px">
            <el-option v-for="d in enumMap.handleStatus || []" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="紧急程度">
          <el-select v-model="filters.urgency" clearable placeholder="全部" style="width: 120px">
            <el-option v-for="d in enumMap.urgency || []" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="房屋">
          <el-select v-model="filters.houseId" clearable filterable remote placeholder="输入关键字搜索" style="width: 180px"
            :remote-method="kw => vvSearchRef('houseId', 'property_house', 'house_no', kw)" :loading="vvRefLoading['houseId']">
            <el-option v-for="o in vvRefOptions['houseId'] || []" :key="o.id" :label="o.label" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card shadow="never" class="table-card">
      <template #header><div class="card-header">
        <div class="card-title">
          <span class="title">业主报修</span>
          <span class="subtitle">共 {{ total }} 条</span>
        </div>
        <div class="card-actions">
          <el-button v-hasPermi="['property_management_property_repair:add']" type="primary" icon="Plus" size="small" @click="openDialog()">新增业主报修</el-button>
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
        <el-table-column prop="repairNo" label="报修单号" min-width="140" show-overflow-tooltip />
        <el-table-column prop="houseId" label="房屋" width="110" align="right" show-overflow-tooltip  :formatter="(r)=>refText('houseId', r.houseId)" />
        <el-table-column prop="repairType" label="报修类型" min-width="140" show-overflow-tooltip  :formatter="(r)=>enumText('repairType', r.repairType)" />
        <el-table-column prop="description" label="描述" min-width="140" show-overflow-tooltip />
        <el-table-column prop="urgency" label="紧急程度" width="110" align="right" show-overflow-tooltip  :formatter="(r)=>enumText('urgency', r.urgency)" />
        <el-table-column prop="handleStatus" label="处理状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="handleStatusTag(row.handleStatus)" size="small" effect="plain">
              {{ enumText('handleStatus', handleStatusValue(row.handleStatus)) }}
            </el-tag>
          </template>
        </el-table-column>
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
        <el-table-column label="操作" width="300" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="text" @click="openDetail(row)">详情</el-button>
            <el-button v-if="handleStatusValue(row.handleStatus) === 0" v-hasPermi="['property_management_property_repair:edit']" type="text" @click="handleAccept(row)">受理</el-button>
            <el-button v-if="handleStatusValue(row.handleStatus) === 1" v-hasPermi="['property_management_property_repair:edit']" type="text" @click="handleFinish(row)">完成</el-button>
            <el-button v-if="handleStatusValue(row.handleStatus) === 2" v-hasPermi="['property_management_property_repair:edit']" type="text" @click="handleReview(row)">复核</el-button>
            <el-button v-hasPermi="['property_management_property_repair:edit']" type="text" @click="openDialog(row)">编辑</el-button>
            <el-button v-hasPermi="['property_management_property_repair:remove']" type="text" class="danger-btn" @click="handleDelete(row)">删除</el-button>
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
    <el-dialog :title="form.id ? '编辑业主报修' : '新增业主报修'" v-model="dialogVisible" width="760px" top="6vh" class="form-dialog">
      <el-form ref="form" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="20">
          <el-col :span="12">
        <el-form-item label="报修单号" prop="repairNo">
          <el-input v-model="form.repairNo" placeholder="请输入报修单号" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="房屋" prop="houseId">
          <el-select v-model="form.houseId" clearable filterable remote style="width: 100%" placeholder="输入关键字搜索" :remote-method="kw => vvSearchRef('houseId', 'property_house', 'house_no', kw)" :loading="vvRefLoading['houseId']"><el-option v-for="o in vvRefOptions['houseId'] || []" :key="o.id" :label="o.label" :value="o.id" /></el-select>
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="报修类型" prop="repairType">
          <el-select v-model="form.repairType" clearable filterable style="width: 100%" placeholder="请选择"><el-option v-for="d in enumMap.repairType || []" :key="d.value" :label="d.label" :value="d.value" /></el-select>
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" placeholder="请输入描述" />
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="紧急程度" prop="urgency">
          <el-select v-model="form.urgency" clearable filterable style="width: 100%" placeholder="请选择"><el-option v-for="d in enumMap.urgency || []" :key="d.value" :label="d.label" :value="d.value" /></el-select>
        </el-form-item>
          </el-col>
          <el-col :span="12">
        <el-form-item label="处理状态" prop="handleStatus">
          <el-select v-model="form.handleStatus" placeholder="请选择处理状态" clearable style="width: 100%">
            <el-option v-for="d in enumMap.handleStatus || []" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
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
    <el-drawer title="业主报修详情" v-model="detailVisible" size="420px">
      <div class="detail-body">
        <div class="detail-row">
          <span class="detail-label">报修单号</span>
          <span class="detail-value">{{ detail.repairNo }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">房屋</span>
          <span class="detail-value">{{ refText('houseId', detail.houseId) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">报修类型</span>
          <span class="detail-value">{{ enumText('repairType', detail.repairType) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">描述</span>
          <span class="detail-value">{{ detail.description }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">紧急程度</span>
          <span class="detail-value">{{ enumText('urgency', detail.urgency) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">处理状态</span>
          <span class="detail-value">{{ enumText('handleStatus', detail.handleStatus) }}</span>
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
  getPropertyRepairList,
  exportPropertyRepair,
  createPropertyRepair,
  updatePropertyRepair,
  deletePropertyRepair,
  acceptPropertyRepair,
  finishPropertyRepair,
  reviewPropertyRepair
} from '@/api/property_repair'
// 字典兜底、唯一性查重、导入失败明细下载都直接用通用 request，不依赖宿主是否提供专用 api 模块
import request from '@/utils/request'

const defaultForm = () => ({
  id: undefined,
  repairNo: '',
  houseId: undefined,
  repairType: '',
  description: '',
  urgency: undefined,
  handleStatus: '',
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
  name: 'PropertyRepair',
  data() {
    return {
      // <gen:begin key="vue-data">
      loading: false,
      list: [],
      total: 0,
      query: { page: 1, size: 10 },
      // 筛选条件独立存放：handleReset 只清这里，不动分页大小
      filters: {
        repairNo: '',
        keyword: '',
        repairType: undefined,
        handleStatus: undefined,
        urgency: undefined,
        houseId: undefined
      },
      dialogVisible: false,
      submitting: false,
      detailVisible: false,
      detail: {},
      dicts: { sys_status: [] },
      // <codegen-polish:data>
      enumMap: {
        status: [{ value: 0, label: '停用' }, { value: 1, label: '正常' }],
        priority: [{ value: 0, label: '低' }, { value: 1, label: '中' }, { value: 2, label: '高' }, { value: 3, label: '紧急' }],
        handleStatus: [{ value: 0, label: '待受理' }, { value: 1, label: '处理中' }, { value: 2, label: '待复核' }, { value: 3, label: '已完成' }],
        urgency: [{ value: 0, label: '普通' }, { value: 1, label: '较急' }, { value: 2, label: '紧急' }],
        source: [{ value: 0, label: '电话' }, { value: 1, label: '网络' }, { value: 2, label: '现场' }],
        repairType: [{ value: '水电维修', label: '水电维修' }, { value: '家电维修', label: '家电维修' }, { value: '门窗维修', label: '门窗维修' }, { value: '管道疏通', label: '管道疏通' }, { value: '墙面修补', label: '墙面修补' }, { value: '空调维修', label: '空调维修' }, { value: '锁具维修', label: '锁具维修' }, { value: '其他维修', label: '其他维修' }]
      },
      vvRefOptions: {},
      vvRefLoading: {},
      // </codegen-polish:data>


      rules: {
        repairNo: [{ max: 64, message: '报修单号长度不能超过64个字符', trigger: 'blur' }],
        repairType: [{ max: 64, message: '报修类型长度不能超过64个字符', trigger: 'blur' }],
        description: [{ max: 512, message: '描述长度不能超过512个字符', trigger: 'blur' }],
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
        const res = await getPropertyRepairList({ ...this.query, ...this.filters })
        // api 层 getPropertyRepairList 以 toPageData 包装：data 里是 {list,total}，不是 MP 原始 {records,total}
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
      this.filters = {
        repairNo: '',
        keyword: '',
        repairType: undefined,
        handleStatus: undefined,
        urgency: undefined,
        houseId: undefined
      }
      this.fetchList()
    },
    handleSizeChange(size) {
      this.query.size = size
      this.query.page = 1
      this.fetchList()
    },
    openDetail(row) {
      this.detail = row || {}
      this.detailVisible = true
    },
    openDialog(row) {
      this.form = row ? { ...defaultForm(), ...row } : defaultForm()
      this.dialogVisible = true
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
          await updatePropertyRepair(this.form.id, this.form)
        } else {
          await createPropertyRepair(this.form)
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
      this.$confirm(`确定删除该业主报修吗？`, '提示', { type: 'warning' })
        .then(async () => {
          await deletePropertyRepair(row.id)
          this.$message.success('删除成功')
          if (this.list.length === 1 && this.query.page > 1) this.query.page--
          this.fetchList()
        })
        .catch(() => {})
    },
    async handleExport() {
      try {
        const res = await exportPropertyRepair({ ...this.query, ...this.filters })
        const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = '业主报修.xlsx'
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
  const all = {houseId: ['property_house', 'house_no'], ownerId: ['property_owner', 'name']}
  Object.keys(all).forEach(f => this.vvSearchRef(f, all[f][0], all[f][1], ''))
},
    // </codegen-polish:methods>
    // <gen:end key="vue-methods">
    // ===== 以下为手写区：自定义方法写在这里，重新生成不会被覆盖 =====
    // 历史数据 handle_status 可能为空，统一按「待受理」看待
    handleStatusValue(value) {
      return value === undefined || value === null || value === '' ? 0 : Number(value)
    },
    handleStatusTag(value) {
      return ['info', '', 'warning', 'success'][this.handleStatusValue(value)] || 'info'
    },
    async handleAccept(row) {
      try {
        await this.$confirm(`确认受理报修单「${row.repairNo || row.id}」吗？受理后状态变为处理中`, '受理确认', { type: 'info' })
      } catch (e) { return }
      try {
        await acceptPropertyRepair(row.id, { ownerId: row.ownerId })
        this.$message.success('已受理')
        this.fetchList()
      } catch (e) { /* 拦截器已提示 */ }
    },
    async handleFinish(row) {
      try {
        await this.$confirm(`确认报修单「${row.repairNo || row.id}」已处理完成吗？确认后进入待复核`, '提交完成', { type: 'warning' })
      } catch (e) { return }
      try {
        await finishPropertyRepair(row.id)
        this.$message.success('已提交完成，等待复核')
        this.fetchList()
      } catch (e) { /* 拦截器已提示 */ }
    },
    async handleReview(row) {
      try {
        await this.$confirm(`报修单「${row.repairNo || row.id}」处理完成，请确认复核结果`, '复核', {
          confirmButtonText: '复核通过',
          cancelButtonText: '退回处理',
          distinguishCancelAndClose: true,
          type: 'warning'
        })
      } catch (action) {
        // 点右上角关闭不做任何事；只有明确点「退回处理」才走退回
        if (action !== 'cancel') return
        await this.reviewReject(row)
        return
      }
      try {
        await reviewPropertyRepair(row.id, { pass: true })
        this.$message.success('复核通过，报修单已完成')
        this.fetchList()
      } catch (e) { /* 拦截器已提示 */ }
    },
    async reviewReject(row) {
      let reason = ''
      try {
        const res = await this.$prompt('请填写退回原因', '退回处理', {
          confirmButtonText: '退回',
          cancelButtonText: '取消',
          inputValidator: v => (v && v.trim() ? true : '退回原因必填')
        })
        reason = res.value
      } catch (e) { return }
      try {
        await reviewPropertyRepair(row.id, { pass: false, remark: reason })
        this.$message.success('已退回处理中')
        this.fetchList()
      } catch (e) { /* 拦截器已提示 */ }
    },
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
  /* 流转痕迹写在备注里，按行展示才看得清时间轴 */
  white-space: pre-line;
}

.import-result {
  margin-top: 12px;
  font-size: 13px;
}

</style>
<!-- <gen:end key="vue-style"> -->