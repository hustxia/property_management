<template>
  <div class="app-container">
    <el-card shadow="never">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="角色名 / 标识" clearable style="width:220px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="openDialog()">新增角色</el-button>
      </div>
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleName" label="角色名称" min-width="160" />
        <el-table-column prop="roleKey" label="角色标识" min-width="160" />
        <el-table-column prop="remark" label="备注" min-width="200" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="primary" :disabled="row.id === 1" @click="openMenus(row)">分配菜单</el-button>
            <el-button link type="danger" :disabled="row.id === 1" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination class="pagination" background layout="total, sizes, prev, pager, next"
        :total="total" :page-sizes="[10, 20, 50]" v-model:page-size="query.pageSize"
        v-model:current-page="query.pageNum" @size-change="load" @current-change="load" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '新增角色'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色名称" prop="roleName"><el-input v-model="form.roleName" /></el-form-item>
        <el-form-item label="角色标识" prop="roleKey"><el-input v-model="form.roleKey" :disabled="!!form.id" placeholder="如 village_admin" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="menuDialog" title="分配菜单与权限点" width="520px">
      <el-tree ref="treeRef" :data="menuTree" node-key="id" show-checkbox default-expand-all
        :props="{ label: 'name', children: 'children' }" />
      <template #footer>
        <el-button @click="menuDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitMenus">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { sysRoleApi, sysMenuApi } from '@/api/system'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ keyword: '', pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
const menuDialog = ref(false)
const formRef = ref()
const treeRef = ref()
const form = reactive({ id: null, roleName: '', roleKey: '', remark: '' })
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}
const menuTree = ref([])
const currentRole = ref(null)

function buildTree(rows) {
  const map = new Map()
  rows.forEach(r => map.set(r.id, { ...r, children: [] }))
  const roots = []
  map.forEach(node => {
    const parent = map.get(node.parentId)
    if (parent) parent.children.push(node)
    else roots.push(node)
  })
  return roots
}

async function load() {
  loading.value = true
  try {
    const res = await sysRoleApi.page({ ...query })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function openDialog(row) {
  Object.assign(form, { id: null, roleName: '', roleKey: '', remark: '' })
  if (row) Object.assign(form, { id: row.id, roleName: row.roleName, roleKey: row.roleKey, remark: row.remark })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) await sysRoleApi.update({ id: form.id, roleName: form.roleName, remark: form.remark })
    else await sysRoleApi.save({ roleName: form.roleName, roleKey: form.roleKey, remark: form.remark })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally { saving.value = false }
}

async function openMenus(row) {
  currentRole.value = row
  const menus = await sysMenuApi.list()
  menuTree.value = buildTree(menus.data || [])
  const owned = await sysRoleApi.menus({ roleId: row.id })
  menuDialog.value = true
  await nextTick()
  // 只回显叶子节点：父节点由级联自动推导，避免整棵子树被误勾选
  const ownedSet = new Set((owned.data || []).map(Number))
  treeRef.value.setCheckedKeys(leafIds(menuTree.value).filter(id => ownedSet.has(id)), false)
}

function leafIds(nodes, acc) {
  const out = acc || []
  nodes.forEach(n => {
    if (n.children && n.children.length) leafIds(n.children, out)
    else out.push(n.id)
  })
  return out
}

async function submitMenus() {
  saving.value = true
  try {
    const checked = treeRef.value.getCheckedKeys()
    const half = treeRef.value.getHalfCheckedKeys()
    await sysRoleApi.assignMenus({ roleId: currentRole.value.id, menuIds: checked.concat(half) })
    ElMessage.success('授权成功')
    menuDialog.value = false
  } finally { saving.value = false }
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除角色 ' + row.roleName + '？', '提示', { type: 'warning' })
  await sysRoleApi.remove({ id: row.id })
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; gap: 8px; margin-bottom: 12px; }
.pagination { margin-top: 12px; justify-content: flex-end; }
</style>
