<template>
  <div class="app-container">
    <div class="page-head">
      <div class="page-head__main">
        <h2 class="page-title">打印日志</h2>
        <p class="page-desc">每次打印、补打、批量与下载都会留痕，可按单号反查打印历史</p>
      </div>
      <div class="page-head__meta">
        <span class="meta-pill">{{ total }} 条日志</span>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" label-width="76px">
        <el-form-item label="业务单号">
          <el-input v-model="query.bizNo" clearable style="width: 170px" placeholder="模糊搜索" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="模板编码">
          <el-input v-model="query.templateCode" clearable style="width: 170px" placeholder="如 FEE_BILL_A5" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="动作">
          <el-select v-model="query.action" clearable style="width: 120px" placeholder="全部">
            <el-option v-for="a in actionOptions" :key="a.value" :label="a.label" :value="a.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="query.operator" clearable style="width: 140px" placeholder="模糊搜索" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select v-model="query.bizType" clearable style="width: 150px" placeholder="全部">
            <el-option v-for="b in bizOptions" :key="b.value" :label="b.label" :value="b.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="range"
            type="datetimerange"
            value-format="YYYY-MM-DD HH:mm:ss"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 340px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-title">
          <span class="title">打印记录</span>
          <span class="subtitle">共 {{ total }} 条</span>
        </div>
      </template>

      <el-table v-loading="loading" :data="list" stripe header-cell-class-name="table-head-cell" empty-text="暂无打印记录">
        <el-table-column prop="id" label="ID" width="80" align="right" />
        <el-table-column prop="templateCode" label="模板编码" min-width="160" show-overflow-tooltip />
        <el-table-column prop="bizType" label="业务类型" width="120" :formatter="row => bizLabel(row.bizType)" />
        <el-table-column prop="bizId" label="业务ID" width="90" align="right" />
        <el-table-column prop="bizNo" label="业务单号" min-width="140" show-overflow-tooltip />
        <el-table-column label="动作" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="actionTag(row.action)" size="small" effect="plain">{{ actionLabel(row.action) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="copies" label="联数" width="70" align="right" />
        <el-table-column prop="operator" label="操作人" width="110" show-overflow-tooltip />
        <el-table-column prop="clientIp" label="客户端 IP" width="130" show-overflow-tooltip />
        <el-table-column label="结果" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.result === 1 ? 'success' : 'danger'" size="small">{{ row.result === 1 ? '成功' : '失败' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="costMs" label="耗时" width="90" align="right" :formatter="row => `${row.costMs || 0} ms`" />
        <el-table-column prop="createTime" label="打印时间" width="170" align="center" />
        <el-table-column label="失败原因" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span :class="{ 'err-text': row.errorMsg }">{{ row.errorMsg || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="query.pageSize"
        v-model:current-page="query.pageNum"
        @size-change="handleSizeChange"
        @current-change="fetchList"
      />
    </el-card>
  </div>
</template>

<script>
import { getPrintLogPage } from '@/api/print'

const ACTION_OPTIONS = [
  { value: 'PRINT', label: '打印' },
  { value: 'REPRINT', label: '补打' },
  { value: 'BATCH', label: '批量' },
  { value: 'DOWNLOAD', label: '下载' }
]

const BIZ_OPTIONS = [
  { value: 'FEE_BILL', label: '物业费账单' },
  { value: 'PAYMENT', label: '收款记录' },
  { value: 'REPAIR', label: '报修记录' },
  { value: 'TICKET', label: '服务工单' },
  { value: 'ARREARS', label: '欠费台账' },
  { value: 'HOUSE', label: '房屋档案' },
  { value: 'OWNER', label: '业主档案' },
  { value: 'NOTICE', label: '通知公告' }
]

export default {
  name: 'PrintLog',
  data() {
    return {
      actionOptions: ACTION_OPTIONS,
      bizOptions: BIZ_OPTIONS,
      query: { bizNo: '', templateCode: '', action: '', operator: '', bizType: '', pageNum: 1, pageSize: 10 },
      range: [],
      list: [],
      total: 0,
      loading: false
    }
  },
  created() {
    this.fetchList()
  },
  methods: {
    actionLabel(code) {
      const hit = ACTION_OPTIONS.find(a => a.value === code)
      return hit ? hit.label : code
    },
    actionTag(code) {
      if (code === 'REPRINT') return 'warning'
      if (code === 'BATCH') return ''
      if (code === 'DOWNLOAD') return 'info'
      return 'success'
    },
    bizLabel(code) {
      const hit = BIZ_OPTIONS.find(b => b.value === code)
      return hit ? hit.label : (code || '-')
    },
    async fetchList() {
      this.loading = true
      try {
        const params = { ...this.query }
        if (!params.action) delete params.action
        if (!params.bizType) delete params.bizType
        if (this.range && this.range.length === 2) {
          params.startTime = this.range[0]
          params.endTime = this.range[1]
        }
        const res = await getPrintLogPage(params)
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
      this.query = { bizNo: '', templateCode: '', action: '', operator: '', bizType: '', pageNum: 1, pageSize: 10 }
      this.range = []
      this.fetchList()
    },
    handleSizeChange(size) {
      this.query.pageSize = size
      this.query.pageNum = 1
      this.fetchList()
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

.table-card :deep(.el-table) {
  font-variant-numeric: tabular-nums;
}

.err-text {
  color: var(--app-danger);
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
</style>
