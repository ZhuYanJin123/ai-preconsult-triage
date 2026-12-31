<template>
  <div v-loading="loading">
    <h2 class="page-title">问诊详情</h2>
    <el-card class="mb">
      <h3 class="card-title">原始症状描述</h3>
      <p>{{ consult.freeText }}</p>
      <el-descriptions :column="narrow ? 1 : 2" border>
        <el-descriptions-item label="姓名">{{ consult.patientName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ consult.patientPhone }}</el-descriptions-item>
        <el-descriptions-item label="分诊建议">{{ consult.suggestedDepartment }}</el-descriptions-item>
        <el-descriptions-item label="匹配度">{{ percent(consult.confidence) }}</el-descriptions-item>
      </el-descriptions>
      <el-alert
        v-if="consult.triageExplanation"
        class="mt"
        type="info"
        :closable="false"
        title="匹配依据"
        :description="consult.triageExplanation"
      />
    </el-card>

    <el-card class="mb">
      <h3 class="card-title">智能预问诊摘要（确认或修正）</h3>
      <el-form label-position="top">
        <el-form-item label="主诉">
          <el-input v-model="form.mainComplaint" />
        </el-form-item>
        <el-form-item label="现病史">
          <el-input v-model="form.presentIllness" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="持续时间">
          <el-input v-model="form.duration" />
        </el-form-item>
        <el-form-item label="既往史">
          <el-input v-model="form.pastHistory" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="过敏史">
          <el-input v-model="form.allergyHistory" type="textarea" :rows="2" />
        </el-form-item>
        <el-button type="primary" :loading="saving" @click="confirm">确认 / 保存修正</el-button>
      </el-form>
    </el-card>

    <el-card class="mb">
      <h3 class="card-title">版本记录</h3>
      <el-table :data="versions" empty-text="暂无版本记录">
        <el-table-column label="版本" width="90">
          <template #default="{ row }">v{{ row.version }}</template>
        </el-table-column>
        <el-table-column prop="updatedBy" label="修改人" width="140" />
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="是否当前" width="100">
          <template #default="{ row }">
            <el-tag :type="row.active ? 'success' : 'info'">{{ row.active ? '当前' : '历史' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <h3 class="card-title">修改记录</h3>
      <el-table :data="logs" empty-text="暂无修正记录">
        <el-table-column label="版本" width="90">
          <template #default="{ row }">v{{ row.version }}</template>
        </el-table-column>
        <el-table-column prop="fieldName" label="字段" width="120" />
        <el-table-column prop="oldValue" label="修改前" min-width="140" show-overflow-tooltip />
        <el-table-column prop="newValue" label="修改后" min-width="140" show-overflow-tooltip />
        <el-table-column prop="correctedBy" label="修改人" width="120" />
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'
import { useIsNarrow } from '../composables/useIsNarrow'

const route = useRoute()
const narrow = useIsNarrow()
const loading = ref(false)
const saving = ref(false)
const consult = ref({})
const versions = ref([])
const logs = ref([])
const form = reactive({
  mainComplaint: '',
  presentIllness: '',
  duration: '',
  pastHistory: '',
  allergyHistory: ''
})

function percent(value) {
  return value == null ? '-' : `${(value * 100).toFixed(1)}%`
}

function formatTime(value) {
  return value ? value.replace('T', ' ').slice(0, 16) : '-'
}

function fillForm(data) {
  Object.assign(form, {
    mainComplaint: data.consult.mainComplaint,
    presentIllness: data.consult.presentIllness,
    duration: data.consult.duration,
    pastHistory: data.consult.pastHistory,
    allergyHistory: data.consult.allergyHistory
  })
}

async function load() {
  loading.value = true
  try {
    const data = await api.get(`/doctor/consults/${route.params.id}`)
    consult.value = data.consult
    versions.value = data.versions
    logs.value = data.logs
    fillForm(data)
  } finally {
    loading.value = false
  }
}

async function confirm() {
  saving.value = true
  try {
    const data = await api.post(`/doctor/consults/${route.params.id}/confirm`, form)
    ElMessage.success(data.message)
    await load()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '确认失败')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>


