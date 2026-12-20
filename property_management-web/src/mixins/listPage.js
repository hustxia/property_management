/**
 * 列表页通用体验（全局 mixin）
 *
 * 生成出来的列表页都遵循同一套结构：query{page,size} + filters{} + list[] + total，
 * 所以这里统一在外面包一层通用能力，页面不用改一行模板：
 *
 *  1. 每页条数记忆：改过「50 条/页」后，其它列表页也按 50 条打开（localStorage）
 *  2. 筛选条件 + 页码记忆：刷新、切模块回来，查询条件与页码还在（sessionStorage，2 小时过期）
 *  3. 页码越界自动回退：筛选后结果不足一页，自动回到最后一页，不再看到空表
 *  4. 翻页后表格滚回可视区，避免在页面底部翻页看不到新数据
 *
 * 只对「列表页」生效：必须同时具备 filters / query / list 三个字段。
 */
const PAGE_SIZE_KEY = 'pm.list.pageSize'
const MEMORY_PREFIX = 'pm.list.memory.'
const MEMORY_TTL = 2 * 60 * 60 * 1000
const ALLOWED_SIZES = [10, 20, 50]

function isListPage(vm) {
  // 生成页有两种：带筛选区的（query + filters）和不带筛选的（只有 query），都算列表页
  return !!(vm && vm.query && typeof vm.query.size === 'number' && Array.isArray(vm.list))
}

function memoryKey(vm) {
  const path = vm.$route && vm.$route.path ? vm.$route.path : (vm.$options.name || '')
  return MEMORY_PREFIX + path
}

function readMemory(key) {
  try {
    const raw = sessionStorage.getItem(key)
    if (!raw) return null
    const saved = JSON.parse(raw)
    if (!saved || !saved.at || Date.now() - saved.at > MEMORY_TTL) {
      sessionStorage.removeItem(key)
      return null
    }
    return saved
  } catch (e) {
    return null
  }
}

export default {
  created() {
    if (!isListPage(this)) return
    this.__isListPage = true

    // 1) 每页条数记忆（全站共用）
    const savedSize = Number(localStorage.getItem(PAGE_SIZE_KEY))
    if (ALLOWED_SIZES.includes(savedSize)) {
      this.query.size = savedSize
    }

    // 2) 筛选条件与页码记忆（按路由隔离）
    const saved = readMemory(memoryKey(this))
    if (!saved) return

    const savedFilters = saved.filters || {}
    let restored = 0
    if (this.filters && typeof this.filters === 'object') {
      Object.keys(this.filters).forEach(key => {
        if (Object.prototype.hasOwnProperty.call(savedFilters, key)) {
          this.filters[key] = savedFilters[key]
          const value = savedFilters[key]
          if (value !== '' && value !== null && value !== undefined) restored++
        }
      })
    }
    if (ALLOWED_SIZES.includes(saved.size)) this.query.size = saved.size
    if (saved.page > 1) this.query.page = saved.page

    if (restored > 0) {
      // created 里 this.$message 尚未挂载完成，放到下一轮事件循环提示
      setTimeout(() => {
        if (this.$message) {
          this.$message({ message: '已恢复上次的查询条件', type: 'info', duration: 1800, offset: 60 })
        }
      }, 300)
    }
  },
  mounted() {
    if (!this.__isListPage) return
    this.__lastPage = this.query.page
  },
  watch: {
    query: {
      deep: true,
      handler() {
        if (!this.__isListPage) return
        this.persistListState()
        const page = this.query.page
        if (this.__lastPage !== page) {
          this.__lastPage = page
          this.scrollToTable()
        }
      }
    },
    filters: {
      deep: true,
      handler() {
        if (!this.__isListPage) return
        this.persistListState()
      }
    },
    list() {
      if (!this.__isListPage) return
      this.guardPageRange()
    }
  },
  methods: {
    persistListState() {
      if (!this.__isListPage) return
      if (this.__saveTimer) clearTimeout(this.__saveTimer)
      this.__saveTimer = setTimeout(() => {
        try {
          if (ALLOWED_SIZES.includes(Number(this.query.size))) {
            localStorage.setItem(PAGE_SIZE_KEY, String(this.query.size))
          }
          sessionStorage.setItem(memoryKey(this), JSON.stringify({
            at: Date.now(),
            filters: this.filters || {},
            page: this.query.page,
            size: this.query.size
          }))
        } catch (e) {
          // 存储不可用（隐私模式/配额满）时静默降级
        }
      }, 200)
    },
    guardPageRange() {
      const total = Number(this.total) || 0
      const size = Number(this.query.size) || 10
      if (!total) return
      const maxPage = Math.max(1, Math.ceil(total / size))
      if (this.query.page > maxPage) {
        this.query.page = maxPage
        if (typeof this.fetchList === 'function') this.fetchList()
      }
    },
    scrollToTable() {
      const el = this.$el && this.$el.querySelector ? this.$el.querySelector('.data-table') : null
      if (el && el.scrollIntoView) {
        el.scrollIntoView({ behavior: 'smooth', block: 'start' })
      }
    }
  }
}
