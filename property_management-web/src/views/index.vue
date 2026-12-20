<template>
  <div class="dash" v-loading="loading && !data">
    <!-- 首屏加载失败 -->
    <div v-if="error && !data" class="dash-error">
      <el-empty description="首页数据加载失败，请检查后端服务后重试">
        <el-button type="primary" @click="load(false)">重新加载</el-button>
      </el-empty>
    </div>

    <template v-else-if="data">
      <!-- 顶部横幅 -->
      <section class="hero">
        <div class="hero-main">
          <div class="hero-kicker"><i class="hero-dot"></i>PROPERTY OPERATIONS · 运营总览</div>
          <h1 class="hero-title">{{ greeting }}，欢迎回来</h1>
          <p class="hero-sub">
            当前在管 <b>{{ assets.projectCount || 0 }} 个小区 · {{ assets.buildingCount || 0 }} 栋楼 · {{ fmtInt(assets.houseCount) }} 户房屋</b>，服务 <b>{{ fmtInt(assets.ownerCount) }}</b> 位业主与 <b>{{ fmtInt(assets.residentCount) }}</b> 位同住人
          </p>
          <div class="hero-meta">
            <span class="meta-chip"><el-icon><Calendar /></el-icon>{{ todayText }}</span>
            <span class="meta-chip"><el-icon><Refresh /></el-icon>数据更新于 {{ data.now }}</span>
          </div>
        </div>
        <div class="hero-side">
          <div class="sat-card">
            <div class="sat-top">
              <span>本月满意度</span>
              <span class="sat-trend" :class="satUp ? 'is-up' : 'is-down'">{{ satUp ? '▲' : '▼' }} {{ satDeltaText }}</span>
            </div>
            <div class="sat-score">{{ kpi.satisfactionScore != null ? kpi.satisfactionScore : '--' }}<small>分</small></div>
            <div class="sat-note">{{ kpi.satisfactionPeriod || '' }} · 业主回访评分</div>
          </div>
          <el-button class="refresh-btn" icon="Refresh" :loading="refreshing" @click="load(true)">刷新数据</el-button>
        </div>
      </section>

      <!-- 核心指标 -->
      <section class="kpi-grid">
        <div class="kpi-card" v-for="c in kpiCards" :key="c.key">
          <div class="kpi-head">
            <div class="kpi-icon" :style="{ background: c.bg, color: c.color }">
              <el-icon :size="18"><component :is="c.icon" /></el-icon>
            </div>
            <span class="kpi-label">{{ c.label }}</span>
            <span v-if="c.badge" class="kpi-badge" :class="'is-' + c.badgeType">{{ c.badge }}</span>
          </div>
          <div class="kpi-value">{{ c.value }}<span v-if="c.unit" class="kpi-unit">{{ c.unit }}</span></div>
          <div class="kpi-foot">{{ c.foot }}</div>
          <div v-if="c.progress != null" class="kpi-progress">
            <i :style="{ width: Math.min(100, Number(c.progress) || 0) + '%' }"></i>
          </div>
        </div>
      </section>

      <!-- 资产总览 -->
      <section class="card asset-card">
        <div class="asset-item" v-for="a in assetItems" :key="a.label">
          <div class="asset-icon"><el-icon :size="17"><component :is="a.icon" /></el-icon></div>
          <div class="asset-text">
            <div class="asset-val">{{ a.value }}<small v-if="a.unit">{{ a.unit }}</small></div>
            <div class="asset-label">{{ a.label }}</div>
            <div v-if="a.tag" class="asset-tag">{{ a.tag }}</div>
          </div>
        </div>
      </section>

      <!-- 收费趋势 + 账单状态 -->
      <section class="grid grid-a">
        <div class="card">
          <div class="card-head">
            <div>
              <div class="card-title">收费趋势</div>
              <div class="card-sub">{{ data.year }} 年 1–{{ data.month }} 月应收、实收与收缴率</div>
            </div>
            <div class="legend">
              <span><i class="dot" style="background: #f5c9c4"></i>应收</span>
              <span><i class="dot" style="background: #e1251b"></i>实收</span>
              <span><i class="dot" style="background: #f59e0b"></i>收缴率</span>
            </div>
          </div>
          <div class="trend-wrap">
            <svg :viewBox="'0 0 ' + trendView.W + ' ' + trendView.H" class="trend-svg" preserveAspectRatio="xMidYMid meet">
              <defs>
                <linearGradient id="barGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stop-color="#f2554b" />
                  <stop offset="100%" stop-color="#e1251b" />
                </linearGradient>
              </defs>
              <g v-for="t in trendView.ticks" :key="'tick' + t.v">
                <line :x1="trendView.L" :x2="trendView.W - trendView.R" :y1="t.y" :y2="t.y" stroke="#eef1f6" stroke-width="1" />
                <text :x="trendView.L - 10" :y="t.y + 4" text-anchor="end" class="axis-text">{{ t.label }}</text>
                <text :x="trendView.W - trendView.R + 10" :y="t.y + 4" class="axis-text rate-text">{{ t.rate }}%</text>
              </g>
              <g v-for="g in trendView.groups" :key="g.month">
                <rect :x="g.xDue" :y="g.yDue" :width="trendView.barW" :height="g.hDue" rx="3" fill="#f5c9c4" />
                <rect :x="g.xRecv" :y="g.yRecv" :width="trendView.barW" :height="g.hRecv" rx="3" fill="url(#barGrad)" />
                <text :x="g.cx" :y="trendView.H - 8" text-anchor="middle" class="axis-text">{{ g.label }}</text>
                <rect :x="g.hitX" :y="trendView.T" :width="g.hitW" :height="trendView.ph" fill="transparent">
                  <title>{{ g.tooltip }}</title>
                </rect>
              </g>
              <polyline :points="trendView.points" fill="none" stroke="#f59e0b" stroke-width="2.4" stroke-linejoin="round" stroke-linecap="round" />
              <circle v-for="g in trendView.groups" :key="'dot' + g.month" :cx="g.cx" :cy="g.rateY" r="3.4" fill="#ffffff" stroke="#f59e0b" stroke-width="2" />
              <g v-if="trendView.last">
                <rect :x="trendView.last.tagX" :y="trendView.last.rateY - 27" width="48" height="19" rx="9.5" fill="#fff7e6" stroke="#fde3b0" />
                <text :x="trendView.last.tagX + 24" :y="trendView.last.rateY - 14" text-anchor="middle" class="rate-tag">{{ trendView.last.rate }}%</text>
              </g>
            </svg>
            <div class="trend-foot">
              <div><span>年度应收</span><b>{{ fmtMoney(kpi.yearReceivable) }}</b></div>
              <div><span>年度实收</span><b>{{ fmtMoney(kpi.yearReceived) }}</b></div>
              <div><span>年度收缴率</span><b class="accent">{{ kpi.yearCollectionRate }}%</b></div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-head">
            <div>
              <div class="card-title">账单状态分布</div>
              <div class="card-sub">{{ data.year }} 年度物业费账单 · 共 {{ fmtInt(data.billYearTotal) }} 张</div>
            </div>
          </div>
          <div class="donut-wrap">
            <div class="donut-box">
              <svg viewBox="0 0 190 190" class="donut-svg">
                <circle cx="95" cy="95" r="70" fill="none" stroke="#f1f4f9" stroke-width="24" />
                <circle
                  v-for="s in billDonut"
                  :key="s.status"
                  cx="95" cy="95" r="70" fill="none"
                  :stroke="s.color" stroke-width="24"
                  :stroke-dasharray="s.dash" :stroke-dashoffset="s.offset"
                  transform="rotate(-90 95 95)"
                ><title>{{ s.name }} {{ fmtInt(s.value) }} 张（{{ s.pct }}%）</title></circle>
              </svg>
              <div class="donut-center">
                <b>{{ fmtInt(data.billYearTotal) }}</b>
                <span>年度账单</span>
              </div>
            </div>
            <ul class="donut-legend">
              <li v-for="s in billDonut" :key="'lg' + s.status">
                <i class="dot" :style="{ background: s.color }"></i>
                <span class="lg-name">{{ s.name }}</span>
                <span class="lg-val">{{ fmtInt(s.value) }}</span>
                <span class="lg-pct">{{ s.pct }}%</span>
              </li>
            </ul>
          </div>
        </div>
      </section>

      <!-- 报修 / 缴费方式 / 工单 -->
      <section class="grid grid-b">
        <div class="card">
          <div class="card-head">
            <div>
              <div class="card-title">报修类型分布</div>
              <div class="card-sub">累计 {{ fmtInt(repairTotal) }} 条报修 · 含处理中与已完成</div>
            </div>
          </div>
          <div class="hbar-list">
            <div class="hbar-row" v-for="(r, i) in repairType" :key="r.name">
              <span class="hbar-name"><i class="hbar-rank" :class="{ 'is-top': i < 3 }">{{ i + 1 }}</i>{{ r.name }}</span>
              <div class="hbar-track"><i class="hbar-fill" :style="{ width: barWidth(r.value, repairMax) + '%', background: barColor(i) }"></i></div>
              <span class="hbar-num">{{ r.value }}<small>单</small></span>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-head">
            <div>
              <div class="card-title">缴费方式占比</div>
              <div class="card-sub">{{ data.year }} 年度实收 {{ fmtMoney(kpi.yearReceived) }}</div>
            </div>
          </div>
          <div class="pay-list">
            <div class="pay-row" v-for="p in payMethod" :key="p.method">
              <div class="pay-icon" :style="{ background: payColor(p.method) + '1f', color: payColor(p.method) }">
                <el-icon :size="17"><component :is="payIcon(p.method)" /></el-icon>
              </div>
              <div class="pay-main">
                <div class="pay-line">
                  <span class="pay-name">{{ p.name }}</span>
                  <span class="pay-pct">{{ p.pct }}%</span>
                </div>
                <div class="pay-track"><i :style="{ width: p.pct + '%', background: payColor(p.method) }"></i></div>
                <div class="pay-sub">{{ fmtInt(p.value) }} 笔 · {{ fmtMoney(p.amount) }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-head">
            <div>
              <div class="card-title">服务工单处理</div>
              <div class="card-sub">累计 {{ fmtInt(ticketTotal) }} 张 · 完成率 {{ ticketDonePct }}%</div>
            </div>
          </div>
          <div class="seg-bar">
            <i v-for="t in ticketStatus" :key="t.status" :style="{ width: t.pct + '%', background: ticketColor(t.status) }"></i>
          </div>
          <div class="tile-grid">
            <div class="tile" v-for="t in ticketStatus" :key="'tile' + t.status">
              <span class="tile-dot" :style="{ background: ticketColor(t.status) }"></span>
              <div class="tile-val">{{ t.value }}<small>单</small></div>
              <div class="tile-label">{{ t.name }} · {{ t.pct }}%</div>
            </div>
          </div>
          <div class="mini-note">
            <el-icon><InfoFilled /></el-icon>
            <span>待受理与处理中工单合计 <b>{{ kpi.pendingTicket }}</b> 单{{ kpi.overdueTicket > 0 ? '，其中已超时 ' + kpi.overdueTicket + ' 单' : '' }}</span>
          </div>
        </div>
      </section>

      <!-- 项目排行 + 快捷入口 / 公告 -->
      <section class="grid grid-c">
        <div class="card">
          <div class="card-head">
            <div>
              <div class="card-title">项目收费排行</div>
              <div class="card-sub">{{ data.year }} 年度 · 按收缴率从高到低</div>
            </div>
            <span class="pill">{{ projectRank.length }} 个在管项目</span>
          </div>
          <table class="rank-table">
            <thead>
              <tr>
                <th style="width: 52px">排名</th>
                <th>项目名称</th>
                <th class="num" style="width: 72px">房屋</th>
                <th class="num" style="width: 124px">年度应收</th>
                <th class="num" style="width: 124px">年度实收</th>
                <th style="width: 158px">收缴率</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(p, i) in projectRank" :key="p.projectId">
                <td><span class="rank-badge" :class="'r' + (i + 1)">{{ i + 1 }}</span></td>
                <td class="pname">{{ p.name }}</td>
                <td class="num">{{ p.houseCount }}</td>
                <td class="num muted">{{ fmtMoney(p.receivable) }}</td>
                <td class="num strong">{{ fmtMoney(p.received) }}</td>
                <td>
                  <div class="rate-cell">
                    <div class="rate-track"><i :style="{ width: Math.min(100, p.rate) + '%' }"></i></div>
                    <span>{{ p.rate }}%</span>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="side-col">
          <div class="card">
            <div class="card-head">
              <div class="card-title">快捷入口</div>
            </div>
            <div class="quick-grid">
              <div class="quick-item" v-for="q in quickLinks" :key="q.path" @click="go(q.path)">
                <div class="quick-icon" :style="{ background: q.bg, color: q.color }">
                  <el-icon :size="18"><component :is="q.icon" /></el-icon>
                </div>
                <span>{{ q.label }}</span>
              </div>
            </div>
          </div>

          <div class="card">
            <div class="card-head">
              <div class="card-title">最新公告</div>
              <span class="more-link" @click="go(noticePath)">查看全部<el-icon><ArrowRight /></el-icon></span>
            </div>
            <ul class="notice-list">
              <li v-for="n in notices" :key="n.id" @click="go(noticePath)">
                <span class="n-tag" :class="noticeClass(n.type)">{{ n.type }}</span>
                <span class="n-title">{{ n.title }}</span>
                <span class="n-date">{{ (n.publishTime || '').slice(5, 10) }}</span>
              </li>
              <li v-if="!notices.length" class="n-empty">暂无公告</li>
            </ul>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

<script>
import request from '@/utils/request'

const BILL_COLORS = { 1: '#10b981', 2: '#f59e0b', 0: '#94a3b8', 3: '#ef4444' }
const PAY_COLORS = { 1: '#10b981', 2: '#3b82f6', 3: '#8b5cf6', 0: '#f59e0b' }
const PAY_ICONS = { 1: 'ChatDotRound', 2: 'Wallet', 3: 'CreditCard', 0: 'Money' }
const TICKET_COLORS = { 0: '#f59e0b', 1: '#3b82f6', 2: '#8b5cf6', 3: '#10b981' }
const BAR_COLORS = ['#e1251b', '#f2554b', '#f97316', '#f59e0b', '#fbbf24', '#94a3b8', '#94a3b8', '#94a3b8']

export default {
  name: 'Home',
  data() {
    return {
      loading: true,
      refreshing: false,
      error: '',
      data: null,
      timer: null,
      noticePath: '/property_management/service/property_notice/list'
    }
  },
  computed: {
    kpi() { return (this.data && this.data.kpi) || {} },
    assets() { return (this.data && this.data.assets) || {} },
    feeTrend() { return (this.data && this.data.feeTrend) || [] },
    billStatus() { return (this.data && this.data.billStatus) || [] },
    payMethod() { return (this.data && this.data.payMethod) || [] },
    repairType() { return (this.data && this.data.repairType) || [] },
    repairTotal() { return (this.data && this.data.repairTotal) || 0 },
    repairMax() { return this.repairType.reduce((m, i) => Math.max(m, Number(i.value || 0)), 1) },
    ticketStatus() { return (this.data && this.data.ticketStatus) || [] },
    ticketTotal() { return (this.data && this.data.ticketTotal) || 0 },
    ticketDonePct() {
      const done = this.ticketStatus.find(t => Number(t.status) === 3)
      const total = this.ticketTotal
      return total ? ((Number(done ? done.value : 0) * 100) / total).toFixed(1) : '0.0'
    },
    projectRank() { return (this.data && this.data.projectRank) || [] },
    notices() { return (this.data && this.data.notices) || [] },
    greeting() {
      const h = new Date().getHours()
      if (h < 6) return '夜深了'
      if (h < 9) return '早上好'
      if (h < 12) return '上午好'
      if (h < 14) return '中午好'
      if (h < 18) return '下午好'
      return '晚上好'
    },
    todayText() {
      return new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
    },
    satUp() { return Number(this.kpi.satisfactionDelta || 0) >= 0 },
    satDeltaText() {
      const d = Number(this.kpi.satisfactionDelta || 0)
      return Math.abs(d).toFixed(1)
    },
    kpiCards() {
      const k = this.kpi
      return [
        {
          key: 'income', label: '本月实收金额', icon: 'Wallet', color: '#e1251b', bg: '#fef1f0',
          value: this.fmtMoney(k.monthReceived),
          foot: '应收 ' + this.fmtMoney(k.monthReceivable) + ' · 已缴 ' + (k.monthPaidCount || 0) + '/' + (k.monthBillCount || 0) + ' 户',
          badge: '收缴率 ' + (k.collectionRate != null ? k.collectionRate : 0) + '%', badgeType: 'primary',
          progress: k.collectionRate != null ? k.collectionRate : 0
        },
        {
          key: 'arrears', label: '累计欠费金额', icon: 'Coin', color: '#f59e0b', bg: '#fff7e6',
          value: this.fmtMoney(k.arrearsTotal),
          foot: '涉及 ' + this.fmtInt(k.arrearsCount) + ' 户 · ' + this.fmtInt(k.arrearsRecords) + ' 笔欠费',
          badge: '待催缴', badgeType: 'warn'
        },
        {
          key: 'repair', label: '待处理报修', icon: 'Tools', color: '#3b82f6', bg: '#eff6ff',
          value: this.fmtInt(k.pendingRepair), unit: '单',
          foot: '本月新增 ' + this.fmtInt(k.monthRepairNew) + ' 单 · 已完成 ' + this.fmtInt(k.monthRepairDone) + ' 单',
          badge: '紧急 ' + this.fmtInt(k.urgentRepair) + ' 单', badgeType: 'danger'
        },
        {
          key: 'ticket', label: '待办服务工单', icon: 'Tickets', color: '#8b5cf6', bg: '#f5f3ff',
          value: this.fmtInt(k.pendingTicket), unit: '单',
          foot: '本月新增 ' + this.fmtInt(k.monthTicketNew) + ' 单 · 已超时 ' + this.fmtInt(k.overdueTicket) + ' 单',
          badge: '完成率 ' + this.ticketDonePct + '%', badgeType: 'primary'
        }
      ]
    },
    assetItems() {
      const a = this.assets
      return [
        { label: '在管项目', value: a.projectCount || 0, unit: '个', icon: 'OfficeBuilding' },
        { label: '楼栋', value: a.buildingCount || 0, unit: '栋', icon: 'House' },
        { label: '房屋', value: this.fmtInt(a.houseCount), unit: '户', icon: 'HomeFilled' },
        { label: '业主', value: this.fmtInt(a.ownerCount), unit: '位', icon: 'User' },
        { label: '车位', value: a.parkingCount || 0, unit: '个', icon: 'Van', tag: '使用率 ' + (a.parkingRate != null ? a.parkingRate : 0) + '%' },
        { label: '设备', value: a.equipmentCount || 0, unit: '台', icon: 'Monitor', tag: '完好率 ' + (a.equipmentRate != null ? a.equipmentRate : 0) + '%' },
        { label: '在职员工', value: a.staffCount || 0, unit: '人', icon: 'UserFilled' },
        { label: '本月访客', value: a.monthVisitor || 0, unit: '人次', icon: 'Bell', tag: '今日 ' + (a.todayVisitor || 0) }
      ]
    },
    billDonut() {
      const list = this.billStatus
      const total = list.reduce((s, i) => s + Number(i.value || 0), 0) || 1
      const C = 2 * Math.PI * 70
      let acc = 0
      return list.map(it => {
        const len = (Number(it.value || 0) / total) * C
        const seg = {
          status: it.status,
          name: it.name,
          value: Number(it.value || 0),
          pct: it.pct != null ? it.pct : ((Number(it.value || 0) * 100) / total).toFixed(1),
          color: BILL_COLORS[it.status] || '#cbd5e1',
          dash: len.toFixed(2) + ' ' + (C - len).toFixed(2),
          offset: (-acc).toFixed(2)
        }
        acc += len
        return seg
      })
    },
    trendView() {
      const list = this.feeTrend
      const W = 760
      const H = 276
      const L = 58
      const R = 46
      const T = 18
      const B = 30
      const pw = W - L - R
      const ph = H - T - B
      const maxVal = Math.max(1, ...list.map(r => Math.max(Number(r.receivable || 0), Number(r.received || 0))))
      const step = this.niceStep(maxVal / 4)
      const yMax = step * 4
      const ticks = [0, 1, 2, 3, 4].map(i => ({
        v: i * step,
        y: T + ph - (i * step / yMax) * ph,
        label: this.fmtAxis(i * step),
        rate: i * 25
      }))
      const n = list.length || 12
      const gw = pw / n
      const barW = Math.max(6, Math.min(13, gw * 0.24))
      const groups = list.map((r, i) => {
        const cx = L + gw * i + gw / 2
        const due = Number(r.receivable || 0)
        const recv = Number(r.received || 0)
        const hDue = (due / yMax) * ph
        const hRecv = (recv / yMax) * ph
        return {
          month: r.month,
          label: r.label,
          cx,
          xDue: cx - barW - 1.5,
          xRecv: cx + 1.5,
          yDue: T + ph - hDue,
          yRecv: T + ph - hRecv,
          hDue: Math.max(0, hDue),
          hRecv: Math.max(0, hRecv),
          rateY: T + ph - (Number(r.rate || 0) / 100) * ph,
          rate: r.rate,
          hitX: L + gw * i,
          hitW: gw,
          tooltip: r.month + '  应收 ' + this.fmtMoney(due) + ' / 实收 ' + this.fmtMoney(recv) + ' / 收缴率 ' + r.rate + '%'
        }
      })
      const points = groups.map(g => g.cx.toFixed(1) + ',' + g.rateY.toFixed(1)).join(' ')
      let last = null
      if (groups.length) {
        const g = groups[groups.length - 1]
        const tagX = Math.min(Math.max(g.cx - 24, L), W - R - 48)
        last = { rateY: g.rateY, tagX, rate: g.rate }
      }
      return { W, H, L, R, T, B, ph, ticks, groups, barW, points, last }
    },
    quickLinks() {
      return [
        { label: '报修登记', icon: 'Tools', bg: '#fef1f0', color: '#e1251b', path: '/property_management/owner/property_repair/list' },
        { label: '物业费账单', icon: 'Tickets', bg: '#fff7e6', color: '#d97706', path: '/property_management/fee/property_fee_bill/list' },
        { label: '收款记录', icon: 'Wallet', bg: '#ecfdf5', color: '#059669', path: '/property_management/fee/property_payment/list' },
        { label: '业主档案', icon: 'User', bg: '#eff6ff', color: '#2563eb', path: '/property_management/owner/property_owner/list' },
        { label: '楼栋档案', icon: 'OfficeBuilding', bg: '#f5f3ff', color: '#7c3aed', path: '/property_management/base/property_building/list' },
        { label: '设备台账', icon: 'Monitor', bg: '#ecfeff', color: '#0891b2', path: '/property_management/maintain/property_equipment/list' },
        { label: '服务工单', icon: 'ChatDotRound', bg: '#fff7ed', color: '#ea580c', path: '/property_management/service/property_service_ticket/list' },
        { label: '经营看板', icon: 'DataAnalysis', bg: '#fdf2f8', color: '#db2777', path: '/property_management/analysis/property_business_dashboard/list' }
      ]
    }
  },
  mounted() {
    this.load(false)
    // 60 秒静默刷新一次，看板数据保持新鲜
    this.timer = setInterval(() => this.load(true, true), 60000)
  },
  beforeUnmount() {
    if (this.timer) clearInterval(this.timer)
    this.timer = null
  },
  methods: {
    load(manual, silent) {
      if (manual && !silent) this.refreshing = true
      if (!this.data && !silent) this.loading = true
      request({ url: '/api/demo/home/overview', method: 'get' })
        .then(res => {
          this.data = (res && res.data) || null
          this.error = ''
        })
        .catch(e => {
          if (!this.data) this.error = (e && e.message) || '加载失败'
        })
        .finally(() => {
          this.loading = false
          this.refreshing = false
        })
    },
    go(path) {
      if (path && this.$route.path !== path) this.$router.push(path)
    },
    fmtInt(v) {
      return Number(v || 0).toLocaleString('zh-CN')
    },
    fmtMoney(v) {
      const n = Number(v || 0)
      return '¥' + n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
    },
    fmtAxis(v) {
      if (v >= 10000) {
        const w = v / 10000
        return (Math.round(w * 10) / 10) + '万'
      }
      return String(Math.round(v))
    },
    niceStep(raw) {
      if (!raw || raw <= 0) return 1
      const exp = Math.floor(Math.log10(raw))
      const f = raw / Math.pow(10, exp)
      let nf
      if (f <= 1) nf = 1
      else if (f <= 2) nf = 2
      else if (f <= 2.5) nf = 2.5
      else if (f <= 5) nf = 5
      else nf = 10
      return nf * Math.pow(10, exp)
    },
    barWidth(v, max) {
      const m = Number(max) || 1
      return Math.max(4, Math.round((Number(v || 0) * 100) / m))
    },
    barColor(i) {
      return BAR_COLORS[i] || '#94a3b8'
    },
    payColor(method) {
      return PAY_COLORS[method] || '#94a3b8'
    },
    payIcon(method) {
      return PAY_ICONS[method] || 'Wallet'
    },
    ticketColor(status) {
      return TICKET_COLORS[status] || '#94a3b8'
    },
    noticeClass(type) {
      if (type === '维修') return 'is-repair'
      if (type === '咨询') return 'is-consult'
      if (type === '建议') return 'is-suggest'
      if (type === '投诉') return 'is-complaint'
      return 'is-other'
    }
  }
}
</script>

<style scoped>
.dash {
  min-height: calc(100vh - 130px);
  display: flex;
  flex-direction: column;
  gap: 16px;
  color: #1f2937;
}
.dash-error {
  background: #fff;
  border-radius: 14px;
  padding: 60px 0;
}

/* ---------- 顶部横幅 ---------- */
.hero {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 22px 26px;
  border-radius: 16px;
  border: 1px solid #f6e2e0;
  background: linear-gradient(118deg, #ffffff 0%, #fff8f7 52%, #ffeceb 100%);
  box-shadow: 0 6px 20px rgba(225, 37, 27, 0.05);
}
.hero::after {
  content: '';
  position: absolute;
  right: 180px;
  top: -90px;
  width: 230px;
  height: 230px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(225, 37, 27, 0.10) 0%, rgba(225, 37, 27, 0) 70%);
  pointer-events: none;
}
.hero-kicker {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1.4px;
  color: var(--app-primary);
}
.hero-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--app-primary);
  box-shadow: 0 0 0 3px rgba(225, 37, 27, 0.15);
}
.hero-title {
  margin: 8px 0 6px;
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 0.2px;
  color: #1a2233;
}
.hero-sub {
  margin: 0;
  font-size: 13px;
  color: #6b7688;
  line-height: 1.7;
}
.hero-sub b {
  color: #1f2937;
  font-weight: 600;
}
.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}
.meta-chip {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 26px;
  padding: 0 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid #f2e4e2;
  font-size: 12px;
  color: #6b7688;
}
.meta-chip .el-icon {
  color: var(--app-primary);
  font-size: 13px;
}
.hero-side {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}
.sat-card {
  min-width: 168px;
  padding: 12px 16px;
  border-radius: 13px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #f4e1df;
  box-shadow: 0 4px 12px rgba(225, 37, 27, 0.06);
}
.sat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  font-size: 12px;
  color: #7b8697;
}
.sat-trend {
  font-size: 11px;
  font-weight: 600;
  padding: 1px 6px;
  border-radius: 999px;
}
.sat-trend.is-up { color: #059669; background: #ecfdf5; }
.sat-trend.is-down { color: #dc2626; background: #fef2f2; }
.sat-score {
  margin-top: 2px;
  font-size: 26px;
  font-weight: 700;
  line-height: 1.25;
  color: #1a2233;
}
.sat-score small {
  margin-left: 3px;
  font-size: 12px;
  font-weight: 500;
  color: #8a94a6;
}
.sat-note {
  font-size: 11.5px;
  color: #96a0b1;
}
.refresh-btn {
  border-radius: 10px;
}

/* ---------- KPI ---------- */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}
.kpi-card {
  display: flex;
  flex-direction: column;
  gap: 9px;
  padding: 16px 18px 16px;
  background: #ffffff;
  border: 1px solid #edf0f6;
  border-radius: 14px;
  box-shadow: 0 1px 2px rgba(16, 24, 40, 0.03);
  transition: transform 0.16s ease, box-shadow 0.16s ease;
}
.kpi-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 22px rgba(16, 24, 40, 0.07);
}
.kpi-head {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}
.kpi-icon {
  flex: 0 0 30px;
  width: 30px;
  height: 30px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.kpi-label {
  flex: 1;
  min-width: 0;
  font-size: 12.5px;
  color: #7b8697;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.kpi-value {
  font-size: 25px;
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: -0.3px;
  color: #1a2233;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.kpi-unit {
  margin-left: 3px;
  font-size: 12px;
  font-weight: 500;
  color: #6b7688;
}
.kpi-foot {
  font-size: 12px;
  color: #8a94a6;
  line-height: 1.5;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.kpi-badge {
  display: inline-block;
  padding: 1px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}
.kpi-badge.is-primary { color: var(--app-primary); background: rgba(225, 37, 27, 0.08); }
.kpi-badge.is-warn { color: #b45309; background: #fff7e6; }
.kpi-badge.is-danger { color: #dc2626; background: #fef2f2; }
.kpi-progress {
  margin-top: 1px;
  height: 5px;
  border-radius: 999px;
  background: #f4f1f1;
  overflow: hidden;
}
.kpi-progress i {
  display: block;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #f2554b, #e1251b);
}

/* ---------- 通用卡片 ---------- */
.card {
  background: #ffffff;
  border: 1px solid #edf0f6;
  border-radius: 14px;
  padding: 16px 18px;
  box-shadow: 0 1px 2px rgba(16, 24, 40, 0.03);
  min-width: 0;
}
.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}
.card-title {
  font-size: 15px;
  font-weight: 700;
  color: #1a2233;
}
.card-sub {
  margin-top: 3px;
  font-size: 12px;
  color: #8a94a6;
}

/* ---------- 资产总览 ---------- */
.asset-card {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 4px;
  padding: 14px 12px;
}
.asset-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 7px;
  min-width: 0;
  border-right: 1px dashed #eef1f6;
}
.asset-item:last-child {
  border-right: none;
}
.asset-icon {
  flex: 0 0 32px;
  width: 32px;
  height: 32px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fef3f2;
  color: var(--app-primary);
}
.asset-text {
  min-width: 0;
}
.asset-val {
  font-size: 18px;
  font-weight: 700;
  line-height: 1.25;
  color: #1a2233;
  white-space: nowrap;
}
.asset-val small {
  margin-left: 2px;
  font-size: 11px;
  font-weight: 500;
  color: #8a94a6;
}
.asset-label {
  margin-top: 1px;
  font-size: 11.5px;
  line-height: 1.4;
  color: #8a94a6;
  white-space: normal;
}
.asset-tag {
  margin-top: 1px;
  font-size: 11px;
  line-height: 1.35;
  color: var(--app-primary);
  white-space: nowrap;
}

/* ---------- 栅格 ---------- */
.grid {
  display: grid;
  gap: 16px;
}
.grid-a { grid-template-columns: minmax(0, 1.9fr) minmax(0, 1fr); }
.grid-b { grid-template-columns: repeat(3, minmax(0, 1fr)); }
.grid-c { grid-template-columns: minmax(0, 1.55fr) minmax(0, 1fr); }

/* ---------- 收费趋势 ---------- */
.legend {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 12px;
  color: #6b7688;
  padding-top: 2px;
  white-space: nowrap;
}
.legend span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}
.dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
}
.trend-wrap {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.trend-svg {
  width: 100%;
  height: auto;
  display: block;
}
.axis-text {
  font-size: 11px;
  fill: #8a94a6;
}
.rate-text {
  fill: #c58a2a;
}
.rate-tag {
  font-size: 11px;
  font-weight: 700;
  fill: #b45309;
}
.trend-foot {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  background: #fafbfd;
  border: 1px solid #f1f4f9;
}
.trend-foot div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.trend-foot span {
  font-size: 11.5px;
  color: #8a94a6;
}
.trend-foot b {
  font-size: 14px;
  font-weight: 700;
  color: #1a2233;
}
.trend-foot b.accent {
  color: var(--app-primary);
}

/* ---------- 账单状态环形图 ---------- */
.donut-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}
.donut-box {
  position: relative;
  width: 190px;
  height: 190px;
}
.donut-svg {
  width: 190px;
  height: 190px;
  display: block;
}
.donut-center {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}
.donut-center b {
  font-size: 25px;
  font-weight: 700;
  color: #1a2233;
  line-height: 1.2;
}
.donut-center span {
  margin-top: 2px;
  font-size: 12px;
  color: #8a94a6;
}
.donut-legend {
  list-style: none;
  margin: 0;
  padding: 0;
  width: 100%;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px 18px;
}
.donut-legend li {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  color: #4b5563;
}
.lg-name {
  flex: 1;
  white-space: nowrap;
}
.lg-val {
  font-weight: 600;
  color: #1f2937;
}
.lg-pct {
  width: 44px;
  text-align: right;
  color: #8a94a6;
  font-size: 12px;
}

/* ---------- 报修类型横向条 ---------- */
.hbar-list {
  display: flex;
  flex-direction: column;
  gap: 9px;
}
.hbar-row {
  display: grid;
  grid-template-columns: 104px minmax(0, 1fr) 46px;
  align-items: center;
  gap: 8px;
  font-size: 12.5px;
}
.hbar-name {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #4b5563;
  white-space: nowrap;
}
.hbar-rank {
  font-style: normal;
  width: 17px;
  height: 17px;
  border-radius: 5px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 10.5px;
  font-weight: 700;
  color: #8a94a6;
  background: #f3f5f9;
}
.hbar-rank.is-top {
  color: #fff;
  background: var(--app-primary);
}
.hbar-track {
  height: 8px;
  border-radius: 999px;
  background: #f3f5f9;
  overflow: hidden;
}
.hbar-fill {
  display: block;
  height: 100%;
  border-radius: 999px;
  transition: width 0.5s ease;
}
.hbar-num {
  text-align: right;
  font-weight: 700;
  color: #1f2937;
}
.hbar-num small {
  margin-left: 1px;
  font-size: 10.5px;
  font-weight: 500;
  color: #9aa4b5;
}

/* ---------- 缴费方式 ---------- */
.pay-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.pay-row {
  display: flex;
  align-items: center;
  gap: 11px;
}
.pay-icon {
  flex: 0 0 36px;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.pay-main {
  flex: 1;
  min-width: 0;
}
.pay-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12.5px;
}
.pay-name {
  font-weight: 600;
  color: #1f2937;
}
.pay-pct {
  font-weight: 700;
  color: #1f2937;
}
.pay-track {
  margin: 5px 0 4px;
  height: 7px;
  border-radius: 999px;
  background: #f3f5f9;
  overflow: hidden;
}
.pay-track i {
  display: block;
  height: 100%;
  border-radius: 999px;
  transition: width 0.5s ease;
}
.pay-sub {
  font-size: 11.5px;
  color: #8a94a6;
}

/* ---------- 工单处理 ---------- */
.seg-bar {
  display: flex;
  height: 10px;
  border-radius: 999px;
  overflow: hidden;
  background: #f3f5f9;
  margin-bottom: 14px;
}
.seg-bar i {
  display: block;
  height: 100%;
  transition: width 0.5s ease;
}
.tile-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}
.tile {
  position: relative;
  padding: 11px 12px;
  border-radius: 11px;
  background: #fafbfd;
  border: 1px solid #f1f4f9;
}
.tile-dot {
  position: absolute;
  right: 11px;
  top: 11px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
}
.tile-val {
  font-size: 20px;
  font-weight: 700;
  color: #1a2233;
  line-height: 1.25;
}
.tile-val small {
  margin-left: 2px;
  font-size: 11px;
  font-weight: 500;
  color: #8a94a6;
}
.tile-label {
  margin-top: 3px;
  font-size: 12px;
  color: #7b8697;
}
.mini-note {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin-top: 12px;
  padding: 9px 11px;
  border-radius: 9px;
  background: #fff8f7;
  border: 1px solid #fbe7e4;
  font-size: 12px;
  line-height: 1.5;
  color: #7b6a68;
}
.mini-note .el-icon {
  margin-top: 2px;
  color: var(--app-primary);
  flex-shrink: 0;
}
.mini-note b {
  color: var(--app-primary);
}

/* ---------- 项目排行 ---------- */
.pill {
  flex-shrink: 0;
  padding: 2px 10px;
  border-radius: 999px;
  background: #fef3f2;
  color: var(--app-primary);
  font-size: 11.5px;
  font-weight: 600;
}
.rank-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12.5px;
}
.rank-table th {
  padding: 6px 8px 9px;
  text-align: left;
  font-weight: 500;
  font-size: 12px;
  color: #8a94a6;
  border-bottom: 1px solid #eef1f6;
  white-space: nowrap;
}
.rank-table td {
  padding: 8px 8px;
  border-bottom: 1px solid #f6f8fb;
  color: #374151;
  white-space: nowrap;
}
.rank-table tr:last-child td {
  border-bottom: none;
}
.rank-table tbody tr:hover td {
  background: #fcfcfd;
}
.rank-table .num {
  text-align: right;
  font-variant-numeric: tabular-nums;
}
.rank-table .muted {
  color: #7b8697;
}
.rank-table .strong {
  font-weight: 600;
  color: #1f2937;
}
.pname {
  font-weight: 600;
  color: #1a2233;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
}
.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 21px;
  height: 21px;
  border-radius: 7px;
  font-size: 11px;
  font-weight: 700;
  color: #7b8697;
  background: #f3f5f9;
}
.rank-badge.r1 { color: #fff; background: linear-gradient(135deg, #f2554b, #e1251b); }
.rank-badge.r2 { color: #fff; background: linear-gradient(135deg, #fb923c, #f97316); }
.rank-badge.r3 { color: #fff; background: linear-gradient(135deg, #fbbf24, #f59e0b); }
.rate-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-variant-numeric: tabular-nums;
  font-weight: 600;
  color: #1f2937;
}
.rate-track {
  flex: 1;
  height: 7px;
  border-radius: 999px;
  background: #f3f5f9;
  overflow: hidden;
}
.rate-track i {
  display: block;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #f2554b, #e1251b);
}

/* ---------- 右侧栏 ---------- */
.side-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px 6px;
}
.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  padding: 8px 2px;
  border-radius: 10px;
  font-size: 12px;
  color: #4b5563;
  cursor: pointer;
  transition: background 0.15s ease, color 0.15s ease;
}
.quick-item:hover {
  background: #fafbfd;
  color: var(--app-primary);
}
.quick-icon {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.more-link {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  color: #8a94a6;
  cursor: pointer;
  white-space: nowrap;
}
.more-link:hover {
  color: var(--app-primary);
}
.notice-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
}
.notice-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 2px;
  border-bottom: 1px dashed #f0f2f6;
  cursor: pointer;
  min-width: 0;
}
.notice-list li:last-child {
  border-bottom: none;
}
.notice-list li:hover .n-title {
  color: var(--app-primary);
}
.n-tag {
  flex-shrink: 0;
  padding: 1px 7px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
  line-height: 1.6;
}
.n-tag.is-repair { color: #c2410c; background: #fff7ed; }
.n-tag.is-consult { color: #1d4ed8; background: #eff6ff; }
.n-tag.is-suggest { color: #047857; background: #ecfdf5; }
.n-tag.is-complaint { color: #dc2626; background: #fef2f2; }
.n-tag.is-other { color: #6b7280; background: #f3f4f6; }
.n-title {
  flex: 1;
  min-width: 0;
  font-size: 12.5px;
  color: #374151;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.15s ease;
}
.n-date {
  flex-shrink: 0;
  font-size: 11.5px;
  color: #9aa4b5;
  font-variant-numeric: tabular-nums;
}
.n-empty {
  justify-content: center;
  color: #9aa4b5;
  font-size: 12px;
  cursor: default;
}

/* ---------- 响应式 ---------- */
@media (max-width: 1280px) {
  .asset-card { grid-template-columns: repeat(4, minmax(0, 1fr)); row-gap: 10px; }
  .asset-item:nth-child(4n) { border-right: none; }
}
@media (max-width: 1180px) {
  .kpi-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .grid-a, .grid-c { grid-template-columns: minmax(0, 1fr); }
  .grid-b { grid-template-columns: minmax(0, 1fr); }
}
@media (max-width: 760px) {
  .hero { flex-direction: column; align-items: flex-start; }
  .kpi-grid { grid-template-columns: minmax(0, 1fr); }
  .asset-card { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .asset-item:nth-child(even) { border-right: none; }
}
</style>
