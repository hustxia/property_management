import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import store from './store'
import listPageMixin from './mixins/listPage'

const app = createApp(App)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}
app.use(ElementPlus, { size: 'small', locale: zhCn })
// 列表页通用体验：分页条数记忆、筛选条件记忆、页码越界回退（只对具备 query+filters+list 的页面生效）
app.mixin(listPageMixin)
// V6.4 按钮级权限：v-hasPermi="['demo_fee:add']"，命中任一即显示；超管 *:*:* 直通
app.directive('hasPermi', {
  mounted(el, binding) {
    let perms = []
    try { perms = JSON.parse(localStorage.getItem('perms') || '[]') } catch (e) { perms = [] }
    const need = binding.value || []
    const ok = perms.includes('*:*:*') || need.some(p => perms.includes(p)
      || perms.includes(p.replace(/:[^:]*$/, ':*')))
    if (!ok) {
      // Element Plus 固定列会克隆一份表格 DOM，克隆节点挂载时 parentNode 可能不是
      // 原父节点，removeChild 抛 NotFoundError 会中断整表渲染（表现为「暂无数据」）。
      try { el.parentNode && el.parentNode.removeChild(el) } catch (e) { el.style && (el.style.display = 'none') }
    }
  }
})

// 登录改由 /login 页面完成（真实账号登录 + 一键演示登录），启动时不再自动签发会话
app.use(router)
app.use(store)
app.mount('#app')
