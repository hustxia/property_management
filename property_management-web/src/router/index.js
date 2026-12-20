import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'
import genRoutes from './gen-routes'

const routes = [
  {
    path: '/login',
    name: 'Login',
    hidden: true,
    component: () => import('@/views/login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/index.vue'),
        meta: { title: '首页' }
      }
    ]
  },
  ...genRoutes,
  {
    path: '/print',
    component: Layout,
    meta: { title: '打印中心', icon: 'Printer' },
    children: [
      {
        path: 'ticket',
        name: 'PrintTicket',
        component: () => import('@/views/print/ticket/index.vue'),
        meta: { title: '单据打印' }
      },
      {
        path: 'template',
        name: 'PrintTemplate',
        component: () => import('@/views/print/template/index.vue'),
        meta: { title: '打印模板' }
      },
      {
        path: 'log',
        name: 'PrintLog',
        component: () => import('@/views/print/log/index.vue'),
        meta: { title: '打印日志' }
      },
      {
        path: 'setting',
        name: 'PrintSetting',
        component: () => import('@/views/print/setting/index.vue'),
        meta: { title: '打印参数' }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'SysUser',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'role',
        name: 'SysRole',
        component: () => import('@/views/system/role.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'menu',
        name: 'SysMenu',
        component: () => import('@/views/system/menu.vue'),
        meta: { title: '菜单管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录守卫：未登录统一跳转登录页，登录后回到原访问地址
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next(token ? { path: '/home' } : undefined)
    return
  }
  if (!token) {
    const redirect = to.fullPath && to.fullPath !== '/' ? { redirect: to.fullPath } : {}
    next({ path: '/login', query: redirect })
    return
  }
  next()
})

export default router
