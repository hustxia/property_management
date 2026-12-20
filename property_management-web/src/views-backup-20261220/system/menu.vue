<template>
  <div class="app-container">
    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="primary" @click="openDialog()">新增菜单</el-button>
        <el-button @click="load">刷新</el-button>
      </div>
      <el-table v-loading="loading" :data="tree" row-key="id" :tree-props="{ children: 'children' }" default-expand-all>
        <el-table-column prop="name" label="菜单名称" min-width="200" />
        <el-table-column prop="path" label="路由" min-width="180" />
        <el-table-column prop="component" label="组件" min-width="160" />
        <el-table-column prop="perms" label="权限标识" min-width="180" />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">{{ typeText(row.type) }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(null, row.id)">新增子项</el-button>
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑菜单' : '新增菜单'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="上级菜单">
          <el-tree-select v-model="form.parentId" :data="parentOptions" check-strictly
            :props="{ label: 'name', children: 'children' }" node-key="id" placeholder="顶级菜单" style="width:100%" />
        </el-form-item>
        <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">目录</el-radio>
            <el-radio :value="2">菜单</el-radio>
            <el-radio :value="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由"><el-input v-model="form.path" placeholder="/system/user" /></el-form-item>
        <el-form-item label="组件"><el-input v-model="form.component" placeholder="system/user" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="form.perms" placeholder="sys_user:list" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { sysMenuApi } from '@/api/system'

const loading = ref(false)
const saving = ref(false)
const flat = ref([])
const tree = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, parentId: 0, name: '', path: '', component: '', perms: '', type: 2, sort: 0, status: 1 })
const rules = { name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }] }

const parentOptions = computed(() => [{ id: 0, name: '顶级菜单', children: tree.value }])

function typeText(type) {
  return type === 1 ? '目录' : type === 3 ? '按钮' : '菜单'
}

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
    const res = await sysMenuApi.list()
    flat.value = res.data || []
    tree.value = buildTree(flat.value)
  } finally { loading.value = false }
}

function openDialog(row, parentId) {
  Object.assign(form, { id: null, parentId: parentId || 0, name: '', path: '', component: '', perms: '', type: 2, sort: 0, status: 1 })
  if (row) Object.assign(form, { id: row.id, parentId: row.parentId || 0, name: row.name, path: row.path, component: row.component, perms: row.perms, type: row.type, sort: row.sort, status: row.status })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form }
    if (form.id) await sysMenuApi.update(payload)
    else await sysMenuApi.save(payload)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally { saving.value = false }
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除菜单 ' + row.name + '？', '提示', { type: 'warning' })
  await sysMenuApi.remove({ id: row.id })
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; gap: 8px; margin-bottom: 12px; }
</style>
