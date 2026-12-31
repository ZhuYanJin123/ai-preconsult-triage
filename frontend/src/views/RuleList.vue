<template>
  <div>
    <div class="page-head">
      <h2 class="page-title">分诊规则</h2>
      <el-button type="primary" @click="openDialog()">新增规则</el-button>
    </div>
    <el-card class="card-pad-sm">
      <p class="hint">当前匹配阈值：{{ threshold }}（匹配度低于该值时建议人工分诊）</p>
      <div v-if="narrow" class="mini-list" v-loading="loading">
        <p v-if="!rules.length" class="empty-text">暂无分诊规则</p>
        <article v-for="row in rules" :key="row.id" class="mini-item">
          <div class="mini-item-head">
            <span class="mini-item-title">{{ deptName(row.departmentCode) }}</span>
            <el-tag :type="row.enabled ? 'success' : 'info'" size="small">{{ row.enabled ? '启用' : '停用' }}</el-tag>
          </div>
          <p class="mini-item-body">{{ row.keywords }}</p>
          <div class="mini-meta">
            <span>#{{ row.id }}</span>
            <span>权重 {{ row.weight }}</span>
          </div>
          <div class="mini-actions">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </div>
        </article>
      </div>

      <el-table v-else :data="rules" v-loading="loading" empty-text="暂无分诊规则">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column label="科室" width="140">
          <template #default="{ row }">{{ deptName(row.departmentCode) }}</template>
        </el-table-column>
        <el-table-column prop="keywords" label="关键词" min-width="220" show-overflow-tooltip />
        <el-table-column prop="weight" label="权重" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分诊规则' : '新增分诊规则'" width="520px">
      <el-form label-position="top">
        <el-form-item label="科室">
          <el-select v-model="form.departmentCode" placeholder="请选择科室" class="w-full">
            <el-option v-for="d in departments" :key="d.code" :label="d.name" :value="d.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词（逗号分隔）">
          <el-input v-model="form.keywords" placeholder="咳嗽,咳痰,发热" />
        </el-form-item>
        <el-form-item label="权重">
          <el-input-number v-model="form.weight" :min="1" />
        </el-form-item>
        <el-form-item>
          <el-switch v-model="form.enabled" active-text="启用该规则" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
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
const rules = ref([])
const departments = ref([])
const threshold = ref(0.3)
const form = reactive({ id: null, departmentCode: '', keywords: '', weight: 1, enabled: true })

function deptName(code) {
  return departments.value.find((d) => d.code === code)?.name || code
}

function openDialog(row) {
  Object.assign(form, row
    ? { id: row.id, departmentCode: row.departmentCode, keywords: row.keywords, weight: row.weight, enabled: row.enabled }
    : { id: null, departmentCode: '', keywords: '', weight: 1, enabled: true })
  dialogVisible.value = true
}

async function load() {
  loading.value = true
  try {
    const data = await api.get('/rules')
    rules.value = data.rules
    departments.value = data.departments
    threshold.value = data.threshold
  } finally {
    loading.value = false
  }
}

async function save() {
  saving.value = true
  try {
    if (form.id) {
      await api.put(`/rules/${form.id}`, form)
    } else {
      await api.post('/rules', form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await load()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除这条规则吗？', '提示', { type: 'warning' })
  await api.delete(`/rules/${row.id}`)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

