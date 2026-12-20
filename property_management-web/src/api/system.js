import request from '@/utils/request'

export const sysUserApi = {
  page: (data) => request.post('/sysUser/page', data),
  save: (data) => request.post('/sysUser/save', data),
  update: (data) => request.post('/sysUser/update', data),
  remove: (data) => request.post('/sysUser/remove', data),
  resetPwd: (data) => request.post('/sysUser/resetPwd', data),
  roles: (data) => request.post('/sysUser/roles', data),
  assignRoles: (data) => request.post('/sysUser/assignRoles', data)
}

export const sysRoleApi = {
  page: (data) => request.post('/sysRole/page', data),
  list: () => request.post('/sysRole/list', {}),
  save: (data) => request.post('/sysRole/save', data),
  update: (data) => request.post('/sysRole/update', data),
  remove: (data) => request.post('/sysRole/remove', data),
  menus: (data) => request.post('/sysRole/menus', data),
  assignMenus: (data) => request.post('/sysRole/assignMenus', data)
}

export const sysMenuApi = {
  list: () => request.post('/sysMenu/list', {}),
  save: (data) => request.post('/sysMenu/save', data),
  update: (data) => request.post('/sysMenu/update', data),
  remove: (data) => request.post('/sysMenu/remove', data)
}
