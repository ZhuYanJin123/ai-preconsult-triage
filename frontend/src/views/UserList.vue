<template>
  <div>
    <div class="page-head">
      <h2 class="page-title">用户管理</h2>
      <el-button type="primary" @click="openDialog">新建账号</el-button>
    </div>
    <el-card class="card-pad-sm">
      <div v-if="narrow" class="mini-list" v-loading="loading">
        <p v-if="!users.length" class="empty-text">暂无用户</p>
        <article v-for="row in users" :key="row.id" class="mini-item">
          <div class="mini-item-head">
            <span class="mini-item-title">{{ row.displayName }}</span>
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : row.role === 'DOCTOR' ? 'primary' : 'info'" size="small">
              {{ roleName(row.role) }}
            </el-tag>
          </div>
          <p class="mini-item-body">{{ row.username }}</p>
          <div class="mini-meta">
            <span>#{{ row.id }}</span>
            <span>{{ row.enabled ? '启用' : '禁用' }}</span>
            <span>{{ formatTime(row.createdAt) }}</span>
          </div>
          <div class="mini-actions">
            <el-button link :type="row.enabled ? 'warning' : 'success'" @click="toggle(row)">
              {{ row.enabled ? '禁用' : '启用' }}
            </el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </div>
        </article>
      </div>

      <el-table v-else :data="users" v-loading="loading" empty-text="暂无用户">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="displayName" label="姓名" width="120" />
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : row.role === 'DOCTOR' ? 'primary' : 'info'">
              {{ roleName(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'warning'">{{ row.enabled ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link :type="row.enabled ? 'warning' : 'success'" @click="toggle(row)">
              {{ row.enabled ? '禁用' : '启用' }}
            </el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建账号" width="500px">
      <el-form label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.displayName" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" class="w-full">
            <el-option label="医生" value="DOCTOR" />
            <el-option label="管理员" value="ADMIN" />
            <el-option label="患者" value="PATIENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="初始密码">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'
import { useIsNarrow } from '../composables/useIsNarrow'

const narrow = useIsNarrow()
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const users = ref([])
const form = reactive({ username: '', displayName: '', role: 'DOCTOR', password: '' })

function roleName(role) {
  return role === 'ADMIN' ? '管理员' : role === 'DOCTOR' ? '医生' : '患者'
}

function formatTime(value) {
  return value ? value.replace('T', ' ').slice(0, 16) : '-'
}

function openDialog() {
  Object.assign(form, { username: '', displayName: '', role: 'DOCTOR', password: '' })
  dialogVisible.value = true
}

async function load() {
  loading.value = true
  try {
    users.value = await api.get('/users')
  } finally {
    loading.value = false
  }
}

async function save() {
  saving.value = true
  try {
    await api.post('/users', form)
    ElMessage.success('账号已创建')
    dialogVisible.value = false
    await load()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '创建失败')
  } finally {
    saving.value = false
  }
}

async function toggle(row) {
  await api.patch(`/users/${row.id}/toggle`)
  ElMessage.success('已更新')
  await load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除账号 ${row.username} 吗？`, '提示', { type: 'warning' })
  await api.delete(`/users/${row.id}`)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

