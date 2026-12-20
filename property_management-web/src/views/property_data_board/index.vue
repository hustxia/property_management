<template>
  <div class="app-container board">
    <!-- 页头 -->
    <div class="page-head">
      <div class="page-head__main">
        <h2 class="page-title">数据看板与报表</h2>
        <p class="page-desc">收费收缴趋势、欠费账龄与工单时效，指标可下钻到明细并导出 Excel</p>
      </div>
      <div class="page-head__meta">
        <span v-if="overview.now" class="meta-pill">数据更新于 {{ overview.now }}</span>
      </div>
    </div>

    <!-- 筛选 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="时间范围">
          <el-select v-model="months" style="width: 130px" @change="fetchOverview">
            <el-option label="近 6 个月" :value="6" />
            <el-option label="近 12 个月" :value="12" />
            <el-option label="近 24 个月" :value="24" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目">
          <el-select v-model="projectId" clearable filterable placeholder="全部项目" style="width: 220px" @change="fetchOverview">
            <el-option v-for="p in projects" :key="p.id" :label="p.label" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Refresh" :loading="loading" @click="fetchOverview">刷新</el-button>
          <el-button icon="Download" @click="handleExport('trend')">导出收费趋势</el-button>
          <el-button icon="Download" @click="handleExport('aging')">导出账龄汇总</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- KPI -->
    <section class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">应收合计</div>
        <div class="kpi-value">{{ fmtMoney(fee.receivable) }}<small>元</small></div>
        <div class="kpi-foot">所选区间物业费账单应收</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">实收合计</div>
        <div class="kpi-value accent">{{ fmtMoney(fee.received) }}<small>元</small></div>
        <div class="kpi-foot">同期收款记录实收</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">收缴率</div>
        <div class="kpi-value">{{ fee.rate }}<small>%</small></div>
        <div class="kpi-progress"><i :style="{ width: Math.min(100, Number(fee.rate) || 0) + '%' }"></i></div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">欠费总额</div>
        <div class="kpi-value danger">{{ fmtMoney(arrears.total) }}<small>元</small></div>
        <div class="kpi-foot">{{ fmtInt(arrears.records) }} 笔 · {{ fmtInt(arrears.houses) }} 户</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">报修完成率</div>
        <div class="kpi-value">{{ repair.doneRate }}<small>%</small></div>
        <div class="kpi-progress"><i :style="{ width: Math.min(100, Number(repair.doneRate) || 0) + '%' }"></i></div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">报修平均处理时长</div>
        <div class="kpi-value">{{ repair.avgHours == null ? '--' : repair.avgHours }}<small>小时</small></div>
        <div class="kpi-foot">48 小时内完成占比 {{ repair.sla48Rate }}%</div>
      </div>
      <div class="kpi-card clickable" @click="openTicketDetail('overdue')">
        <div class="kpi-label">超期服务工单</div>
        <div class="kpi-value danger">{{ fmtInt(ticket.overdue) }}<small>单</small></div>
        <div class="kpi-foot">点击查看超期工单明细</div>
      </div>
      <div class="kpi-card clickable" @click="openTicketDetail('pending')">
        <div class="kpi-label">待办服务工单</div>
        <div class="kpi-value">{{ fmtInt(ticket.pending) }}<small>单</small></div>
        <div class="kpi-foot">累计 {{ fmtInt(ticket.total) }} 单 · 完成 {{ fmtInt(ticket.done) }} 单</div>
      </div>
    </section>

    <!-- 收费趋势 + 欠费账龄 -->
    <section class="grid grid-a">
      <el-card shadow="never" class="card">
        <template #header>
          <div class="card-header">
            <div class="card-title">
              <span class="title">收费收缴趋势</span>
              <span class="subtitle">点击任意月份下钻账单明细</span>
            </div>
            <div class="legend">
              <span><i class="dot due"></i>应收</span>
              <span><i class="dot recv"></i>实收</span>
              <span><i class="dot rate"></i>收缴率</span>
            </div>
          </div>
        </template>
        <div v-loading="loading" class="chart-scroll">
          <div class="trend" :style="{ minWidth: Math.max(360, trend.length * 54) + 'px' }">
            <div v-for="t in trend" :key="t.month" class="trend-col" @click="openFeeDetail(t)">
              <div class="trend-rate">{{ t.rate }}%</div>
              <div class="trend-bars">
                <i class="bar due" :style="{ height: pct(t.receivable, trendMax) }" :title="'应收 ' + fmtMoney(t.receivable)"></i>
                <i class="bar recv" :style="{ height: pct(t.received, trendMax) }" :title="'实收 ' + fmtMoney(t.received)"></i>
              </div>
              <div class="trend-label">{{ t.label }}</div>
            </div>
            <el-empty v-if="!trend.length" description="暂无数据" :image-size="60" />
          </div>
        </div>
        <div class="chart-foot">
          <span>区间应收 <b>{{ fmtMoney(fee.receivable) }}</b></span>
          <span>区间实收 <b>{{ fmtMoney(fee.received) }}</b></span>
          <span>欠收差额 <b class="danger">{{ fmtMoney(fee.gap) }}</b></span>
        </div>
      </el-card>

      <el-card shadow="never" class="card">
        <template #header>
          <div class="card-header">
            <div class="card-title">
              <span class="title">欠费账龄</span>
              <span class="subtitle">点击账龄区间下钻欠费清单</span>
            </div>
          </div>
        </template>
        <div v-loading="loading" class="hbar-list">
          <div v-for="(b, i) in buckets" :key="b.key" class="hbar-row clickable" @click="openAgingDetail(b)">
            <span class="hbar-name"><i class="hbar-rank" :class="{ 'is-top': i >= 2 }">{{ i + 1 }}</i>{{ b.label }}</span>
            <div class="hbar-track"><i class="hbar-fill" :class="'lv' + i" :style="{ width: hbarWidth(b.amount, agingMax) }"></i></div>
            <span class="hbar-num">{{ fmtMoney(b.amount) }}<small>元 · {{ fmtInt(b.count) }} 笔</small></span>
          </div>
          <el-empty v-if="!buckets.length" description="暂无欠费" :image-size="60" />
        </div>
        <div class="chart-foot">
          <span>欠费总额 <b class="danger">{{ fmtMoney(arrears.total) }}</b></span>
          <span>涉及 <b>{{ fmtInt(arrears.houses) }}</b> 户</span>
          <span>90 天以上 <b class="danger">{{ fmtInt(arrears.worstBucketCount) }}</b> 笔</span>
        </div>
      </el-card>
    </section>

    <!-- 工单时效 -->
    <section class="grid grid-b">
      <el-card shadow="never" class="card">
        <template #header>
          <div class="card-header">
            <div class="card-title">
              <span class="title">报修处理时效</span>
              <span class="subtitle">点击状态行下钻报修单</span>
            </div>
            <span class="meta-inline">累计 {{ fmtInt(repair.total) }} 单</span>
          </div>
        </template>
        <div v-loading="loading" class="hbar-list">
          <div v-for="(s, i) in repair.statuses" :key="s.status" class="hbar-row clickable" @click="openRepairDetail(s)">
            <span class="hbar-name"><i class="hbar-rank" :class="{ 'is-top': s.status === 0 }">{{ i + 1 }}</i>{{ s.name }}</span>
            <div class="hbar-track"><i class="hbar-fill" :class="'st' + s.status" :style="{ width: hbarWidth(s.count, repairMax) }"></i></div>
            <span class="hbar-num">{{ fmtInt(s.count) }}<small>单 · {{ s.avgHours == null ? '--' : s.avgHours }}h</small></span>
          </div>
          <el-empty v-if="!repair.statuses || !repair.statuses.length" description="暂无报修" :image-size="60" />
        </div>
        <div class="chart-foot">
          <span>完成率 <b>{{ repair.doneRate }}%</b></span>
          <span>平均耗时 <b>{{ repair.avgHours == null ? '--' : repair.avgHours }}</b> 小时</span>
          <span>48h 达标率 <b>{{ repair.sla48Rate }}%</b></span>
        </div>
      </el-card>

      <el-card shadow="never" class="card">
        <template #header>
          <div class="card-header">
            <div class="card-title">
              <span class="title">报修月度时效</span>
              <span class="subtitle">按创建月份统计新增、完成与平均耗时</span>
            </div>
          </div>
        </template>
        <el-table :data="repair.trend || []" size="small" class="mini-table" max-height="260">
          <el-table-column prop="label" label="月份" width="70" align="center" />
          <el-table-column prop="created" label="新增" width="70" align="right" />
          <el-table-column prop="done" label="完成" width="70" align="right" />
          <el-table-column label="平均耗时(h)" align="right">
            <template #default="{ row }">{{ row.avgHours == null ? '--' : row.avgHours }}</template>
          </el-table-column>
          <el-table-column label="完成率" align="right">
            <template #default="{ row }">
              {{ row.created ? Math.round((row.done / row.created) * 1000) / 10 : 0 }}%
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </section>

    <!-- 明细抽屉 -->
    <el-drawer v-model="drawer.visible" :title="drawer.title" size="720px">
      <div class="drawer-bar">
        <span class="drawer-tip">共 {{ drawer.rows.length }} 行 · 导出明细可获取完整数据</span>
        <el-button size="small" icon="Download" @click="exportDrawer">导出明细</el-button>
      </div>
      <el-table v-loading="drawer.loading" :data="drawer.rows" size="small" class="data-table" border max-height="calc(100vh - 180px)">
        <el-table-column
          v-for="col in drawer.columns"
          :key="col.prop"
          :prop="col.prop"
          :label="col.label"
          :width="col.width"
          :min-width="col.minWidth || 110"
          :align="col.align || 'left'"
          show-overflow-tooltip
        />
        <template #empty><el-empty description="暂无明细" :image-size="60" /></template>
      </el-table>
    </el-drawer>
  </div>
</template>

<script>
import {
  getDataBoardOverview,
  getDataBoardProjects,
  getFeeTrendDetail,
  getArrearsAgingDetail,
  getRepairTimelinessDetail,
  getTicketTimelinessDetail,
  exportDataBoard
} from '@/api/property_data_board'

const emptyOverview = () => ({
  now: '',
  fee: { receivable: 0, received: 0, rate: 0, gap: 0 },
  arrears: { total: 0, records: 0, houses: 0, worstBucketCount: 0, buckets: [] },
  repair: { total: 0, done: 0, pending: 0, doneRate: 0, avgHours: null, sla48Rate: 0, statuses: [], trend: [] },
  ticket: { total: 0, done: 0, pending: 0, overdue: 0, doneRate: 0, avgHours: null },
  trend: []
})

export default {
  name: 'PropertyDataBoard',
  data() {
    return {
      loading: false,
      months: 12,
      projectId: null,
      projects: [],
      overview: emptyOverview(),
      drawer: { visible: false, title: '', columns: [], rows: [], loading: false, exportType: '', exportParams: {} }
    }
  },
  computed: {
    fee() {
      return this.overview.fee || {}
    },
    arrears() {
      return this.overview.arrears || {}
    },
    repair() {
      return this.overview.repair || {}
    },
    ticket() {
      return this.overview.ticket || {}
    },
    trend() {
      return this.overview.trend || []
    },
    buckets() {
      return this.arrears.buckets || []
    },
    trendMax() {
      return Math.max(1, ...this.trend.map(t => Math.max(Number(t.receivable) || 0, Number(t.received) || 0)))
    },
    agingMax() {
      return Math.max(1, ...this.buckets.map(b => Number(b.amount) || 0))
    },
    repairMax() {
      return Math.max(1, ...(this.repair.statuses || []).map(s => Number(s.count) || 0))
    }
  },
  created() {
    this.fetchProjects()
    this.fetchOverview()
  },
  methods: {
    async fetchProjects() {
      try {
        const res = await getDataBoardProjects()
        this.projects = res.data || []
      } catch (e) {
        this.projects = []
      }
    },
    async fetchOverview() {
      this.loading = true
      try {
        const res = await getDataBoardOverview({ months: this.months, projectId: this.projectId || undefined })
        this.overview = res.data || emptyOverview()
      } catch (e) {
        this.overview = emptyOverview()
      } finally {
        this.loading = false
      }
    },
    /* ---------- 钻取 ---------- */
    async openFeeDetail(row) {
      this.drawer = {
        visible: true,
        loading: true,
        title: row.month + ' 账单明细',
        columns: [
          { prop: 'billNo', label: '账单号', minWidth: 140 },
          { prop: 'billPeriod', label: '账期', minWidth: 110 },
          { prop: 'houseLabel', label: '房屋', minWidth: 180 },
          { prop: 'amountDue', label: '应收金额', width: 110, align: 'right' },
          { prop: 'amountPaid', label: '实收金额', width: 110, align: 'right' },
          { prop: 'billStatusText', label: '账单状态', width: 100 }
        ],
        rows: [],
        exportType: 'feeDetail',
        exportParams: { month: row.month }
      }
      try {
        const res = await getFeeTrendDetail({ month: row.month, projectId: this.projectId || undefined })
        this.drawer.rows = res.data || []
      } finally {
        this.drawer.loading = false
      }
    },
    async openAgingDetail(bucket) {
      this.drawer = {
        visible: true,
        loading: true,
        title: '欠费明细 · ' + bucket.label,
        columns: [
          { prop: 'houseLabel', label: '房屋', minWidth: 200 },
          { prop: 'arrearsAmount', label: '欠费金额', width: 110, align: 'right' },
          { prop: 'overdueDays', label: '逾期天数', width: 100, align: 'right' },
          { prop: 'dunStatusText', label: '催缴状态', width: 100 },
          { prop: 'dunCount', label: '催缴次数', width: 100, align: 'right' },
          { prop: 'updateTime', label: '更新时间', minWidth: 160 }
        ],
        rows: [],
        exportType: 'agingDetail',
        exportParams: { bucket: bucket.key }
      }
      try {
        const res = await getArrearsAgingDetail({ bucket: bucket.key, projectId: this.projectId || undefined, limit: 200 })
        this.drawer.rows = res.data || []
      } finally {
        this.drawer.loading = false
      }
    },
    async openRepairDetail(status) {
      this.drawer = {
        visible: true,
        loading: true,
        title: '报修明细 · ' + status.name,
        columns: [
          { prop: 'repairNo', label: '报修单号', minWidth: 140 },
          { prop: 'houseLabel', label: '房屋', minWidth: 190 },
          { prop: 'repairType', label: '报修类型', width: 100 },
          { prop: 'urgencyText', label: '紧急程度', width: 90 },
          { prop: 'handleStatusText', label: '状态', width: 90 },
          { prop: 'createTime', label: '创建时间', minWidth: 160 },
          { prop: 'hours', label: '耗时(h)', width: 90, align: 'right' }
        ],
        rows: [],
        exportType: 'repairDetail',
        exportParams: { status: status.status }
      }
      try {
        const res = await getRepairTimelinessDetail({ status: status.status, limit: 200 })
        this.drawer.rows = res.data || []
      } finally {
        this.drawer.loading = false
      }
    },
    async openTicketDetail(scope) {
      const titleMap = { overdue: '超期服务工单', pending: '待办服务工单' }
      this.drawer = {
        visible: true,
        loading: true,
        title: titleMap[scope] || '服务工单',
        columns: [
          { prop: 'ticketNo', label: '工单号', minWidth: 140 },
          { prop: 'type', label: '类型', width: 100 },
          { prop: 'content', label: '内容', minWidth: 200 },
          { prop: 'handleStatusText', label: '状态', width: 90 },
          { prop: 'deadline', label: '时限', minWidth: 160 },
          { prop: 'createTime', label: '创建时间', minWidth: 160 }
        ],
        rows: [],
        exportType: 'ticketDetail',
        exportParams: { scope }
      }
      try {
        const res = await getTicketTimelinessDetail({ scope, limit: 200 })
        this.drawer.rows = res.data || []
      } finally {
        this.drawer.loading = false
      }
    },
    /* ---------- 导出 ---------- */
    async exportDrawer() {
      this.handleExport(this.drawer.exportType, this.drawer.exportParams)
    },
    async handleExport(type, extra) {
      const nameMap = {
        trend: '收费趋势',
        aging: '欠费账龄汇总',
        feeDetail: '账单明细',
        agingDetail: '欠费明细',
        repairDetail: '报修时效明细',
        ticketDetail: '服务工单明细'
      }
      try {
        const res = await exportDataBoard({
          type,
          months: this.months,
          projectId: this.projectId || undefined,
          ...(extra || {})
        })
        const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = (nameMap[type] || '报表') + '.xlsx'
        a.click()
        window.URL.revokeObjectURL(url)
      } catch (e) {
        /* 拦截器已提示 */
      }
    },
    /* ---------- 展示工具 ---------- */
    pct(value, max) {
      const v = Number(value) || 0
      if (v <= 0) return '0%'
      return Math.max(3, Math.round((v / max) * 100)) + '%'
    },
    hbarWidth(value, max) {
      return this.pct(value, max)
    },
    fmtMoney(value) {
      const v = Number(value) || 0
      return v.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
    },
    fmtInt(value) {
      return (Number(value) || 0).toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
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

.board {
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
  padding: 0;
}

/* 页头 */
.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--app-border);
}
.page-title { margin: 0; font-size: 21px; font-weight: 700; color: var(--app-text); letter-spacing: 0.2px; }
.page-desc { margin: 6px 0 0; font-size: 12px; color: var(--app-text-secondary); }
.page-head__meta { display: flex; align-items: center; gap: 8px; padding-top: 4px; }
.meta-pill {
  padding: 3px 10px; border: 1px solid var(--app-border); border-radius: 4px;
  color: var(--app-primary); font-family: var(--app-mono); font-size: 12px;
}

/* 卡片骨架 */
.filter-card, .card {
  border: 1px solid var(--app-border); border-radius: 6px; box-shadow: none;
}
.filter-card { margin-bottom: 14px; }
.filter-card :deep(.el-card__body) { padding: 14px 18px 0; }
.filter-form :deep(.el-form-item) { margin-right: 16px; margin-bottom: 14px; }
.filter-form :deep(.el-form-item__label) { color: var(--app-text-secondary); font-size: 13px; }

.card :deep(.el-card__header) { padding: 12px 18px; border-bottom: 1px solid var(--app-border); }
.card-header { display: flex; justify-content: space-between; align-items: center; gap: 12px; }
.card-title { display: flex; align-items: baseline; }
.card-title .title { font-size: 15px; font-weight: 700; color: var(--app-text); }
.card-title .subtitle { margin-left: 10px; font-size: 12px; color: var(--app-text-placeholder); }
.meta-inline { font-size: 12px; color: var(--app-text-secondary); }

/* KPI */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 14px;
}
.kpi-card {
  padding: 14px 16px 12px;
  border: 1px solid var(--app-border);
  border-radius: 6px;
  background: #fff;
}
.kpi-card.clickable { cursor: pointer; transition: border-color 0.15s, box-shadow 0.15s; }
.kpi-card.clickable:hover { border-color: var(--app-primary); box-shadow: 0 2px 10px rgba(61, 109, 245, 0.08); }
.kpi-label { font-size: 12px; color: var(--app-text-secondary); }
.kpi-value {
  margin-top: 6px;
  font-size: 22px;
  font-weight: 700;
  color: var(--app-text);
  font-family: var(--app-mono);
  font-variant-numeric: tabular-nums;
}
.kpi-value small { margin-left: 4px; font-size: 12px; font-weight: 400; color: var(--app-text-placeholder); }
.kpi-value.accent { color: var(--app-success); }
.kpi-value.danger { color: var(--app-danger); }
.kpi-foot { margin-top: 6px; font-size: 12px; color: var(--app-text-placeholder); }
.kpi-progress {
  margin-top: 10px; height: 5px; border-radius: 3px; background: var(--app-bg-hover); overflow: hidden;
}
.kpi-progress i { display: block; height: 100%; background: var(--app-primary); }

/* 图表区 */
.grid { display: grid; gap: 14px; margin-bottom: 14px; }
.grid-a { grid-template-columns: 1.5fr 1fr; }
.grid-b { grid-template-columns: 1fr 1fr; }
.chart-scroll { overflow-x: auto; }
.trend { display: flex; align-items: flex-end; gap: 10px; padding: 6px 4px 0; min-height: 190px; }
.trend-col { flex: 1; display: flex; flex-direction: column; align-items: center; cursor: pointer; }
.trend-col:hover .bar.recv { filter: brightness(1.12); }
.trend-rate { font-size: 11px; color: var(--app-warn); font-family: var(--app-mono); margin-bottom: 4px; }
.trend-bars { display: flex; align-items: flex-end; justify-content: center; gap: 4px; height: 132px; width: 100%; }
.bar { display: block; width: 14px; border-radius: 3px 3px 0 0; transition: filter 0.15s; }
.bar.due { background: #dfe6f5; }
.bar.recv { background: var(--app-primary); }
.trend-label { margin-top: 6px; font-size: 11px; color: var(--app-text-secondary); }
.chart-foot {
  display: flex; gap: 24px; padding: 12px 4px 2px; margin-top: 8px;
  border-top: 1px dashed var(--app-border); font-size: 12px; color: var(--app-text-secondary);
}
.chart-foot b { color: var(--app-text); font-family: var(--app-mono); }
.chart-foot b.danger { color: var(--app-danger); }

/* 横向条形 */
.hbar-list { padding: 4px 2px; }
.hbar-row {
  display: flex; align-items: center; gap: 12px; padding: 9px 6px; border-radius: 4px;
}
.hbar-row.clickable { cursor: pointer; }
.hbar-row.clickable:hover { background: var(--app-bg-hover); }
.hbar-name { display: flex; align-items: center; gap: 8px; width: 96px; flex-shrink: 0; font-size: 13px; color: var(--app-text); }
.hbar-rank {
  width: 16px; height: 16px; line-height: 16px; text-align: center; border-radius: 3px;
  background: var(--app-bg-hover); color: var(--app-text-secondary); font-size: 11px; font-style: normal;
}
.hbar-rank.is-top { background: #fdecea; color: var(--app-danger); }
.hbar-track { flex: 1; height: 10px; background: var(--app-bg-hover); border-radius: 5px; overflow: hidden; }
.hbar-fill { display: block; height: 100%; border-radius: 5px; background: var(--app-primary); }
.hbar-fill.lv2, .hbar-fill.lv3 { background: var(--app-warn); }
.hbar-fill.lv4 { background: var(--app-danger); }
.hbar-fill.st0 { background: var(--app-danger); }
.hbar-fill.st1 { background: var(--app-warn); }
.hbar-fill.st2 { background: #7aa7f0; }
.hbar-fill.st3 { background: var(--app-success); }
.hbar-num {
  width: 150px; flex-shrink: 0; text-align: right; font-size: 13px;
  font-family: var(--app-mono); color: var(--app-text); font-variant-numeric: tabular-nums;
}
.hbar-num small { margin-left: 4px; font-size: 11px; color: var(--app-text-placeholder); }

/* 图例 */
.legend { display: flex; gap: 14px; font-size: 12px; color: var(--app-text-secondary); }
.legend .dot { display: inline-block; width: 8px; height: 8px; border-radius: 2px; margin-right: 5px; }
.legend .dot.due { background: #dfe6f5; }
.legend .dot.recv { background: var(--app-primary); }
.legend .dot.rate { background: var(--app-warn); }

/* 明细抽屉 */
.drawer-bar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.drawer-tip { font-size: 12px; color: var(--app-text-placeholder); }
.mini-table { width: 100%; }

@media (max-width: 1280px) {
  .kpi-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .grid-a, .grid-b { grid-template-columns: 1fr; }
}
</style>
