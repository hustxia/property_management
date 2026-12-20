<template>
  <div class="app-container">
    <el-card shadow="never">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="用户名 / 昵称" clearable style="width:220px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="openDialog()">新增用户</el-button>
      </div>
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="140" />
        <el-table-column prop="nickname" label="昵称" min-width="140" />
        <el-table-column prop="roleNames" label="角色" min-width="160" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="primary" @click="openRoles(row)">分配角色</el-button>
            <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
            <el-button link type="danger" :disabled="row.username === 'admin'" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination class="pagination" background layout="total, sizes, prev, pager, next"
        :total="total" :page-sizes="[10, 20, 50]" v-model:page-size="query.pageSize"
        v-model:current-page="query.pageNum" @size-change="load" @current-change="load" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="登录名" />
        </el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item v-if="!form.id" label="初始密码">
          <el-input v-model="form.password" placeholder="留空默认 123456" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleDialog" title="分配角色" width="420px">
      <el-checkbox-group v-model="checkedRoles">
        <el-checkbox v-for="r in roleOptions" :key="r.id" :value="r.id">{{ r.roleName }}</el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitRoles">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { sysUserApi, sysRoleApi } from '@/api/system'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const roleOptions = ref([])
const query = reactive({ keyword: '', pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
const roleDialog = ref(false)
const formRef = ref()
const form = reactive({ id: null, username: '', nickname: '', password: '' })
const rules = { username: [{ required: true, message: '请输入用户名', trigger: 'blur' }] }
const currentUser = ref(null)
const checkedRoles = ref([])

async function load() {
  loading.value = true
  try {
    const res = await sysUserApi.page({ ...query })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function openDialog(row) {
  Object.assign(form, { id: null, username: '', nickname: '', password: '' })
  if (row) Object.assign(form, { id: row.id, username: row.username, nickname: row.nickname })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) await sysUserApi.update({ id: form.id, nickname: form.nickname })
    else await sysUserApi.save({ username: form.username, nickname: form.nickname, password: form.password })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally { saving.value = false }
}

async function openRoles(row) {
  currentUser.value = row
  const res = await sysRoleApi.list()
  roleOptions.value = res.data || []
  const mine = await sysUserApi.roles({ userId: row.id })
  checkedRoles.value = (mine.data || []).map(Number)
  roleDialog.value = true
}

async function submitRoles() {
  saving.value = true
  try {
    await sysUserApi.assignRoles({ userId: currentUser.value.id, roleIds: checkedRoles.value })
    ElMessage.success('授权成功')
    roleDialog.value = false
    load()
  } finally { saving.value = false }
}

async function resetPwd(row) {
  const { value } = await ElMessageBox.prompt('请输入新密码（留空则重置为 123456）', '重置密码', { inputValue: '' })
  await sysUserApi.resetPwd({ id: row.id, password: value || '' })
  ElMessage.success('密码已重置')
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除用户 ' + row.username + '？', '提示', { type: 'warning' })
  await sysUserApi.remove({ id: row.id })
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; gap: 8px; margin-bottom: 12px; }
.pagination { margin-top: 12px; justify-content: flex-end; }
</style>
