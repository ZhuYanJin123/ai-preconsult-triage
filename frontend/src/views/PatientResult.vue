<template>
  <div v-loading="loading">
    <h2 class="page-title">问诊结果</h2>
    <el-card class="mb">
      <h3 class="card-title">分诊建议</h3>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="建议科室">
          {{ consult.suggestedDepartment }}
          <el-tag v-if="consult.manualTriage" type="warning">需人工分诊</el-tag>
        </el-descriptions-item>
        <el-descriptions-item v-if="consult.manualTriage" label="最接近科室">
          {{ consult.candidateDepartment || '-' }}
        </el-descriptions-item>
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
      <h3 class="card-title">智能预问诊摘要</h3>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="主诉">{{ consult.mainComplaint }}</el-descriptions-item>
        <el-descriptions-item label="现病史">{{ consult.presentIllness }}</el-descriptions-item>
        <el-descriptions-item label="持续时间">{{ consult.duration }}</el-descriptions-item>
        <el-descriptions-item label="既往史">{{ consult.pastHistory }}</el-descriptions-item>
        <el-descriptions-item label="过敏史">{{ consult.allergyHistory }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-alert
      type="info"
      :closable="false"
      title="本结果仅供就医参考，不构成医疗诊断，请以医生诊断为准。"
    />
    <div class="actions">
      <el-button type="primary" @click="$router.push('/patient/new')">再次问诊</el-button>
      <el-button @click="$router.push('/patient/home')">返回列表</el-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import api from '../api'

const route = useRoute()
const loading = ref(false)
const consult = ref({})

function percent(value) {
  return value == null ? '-' : `${(value * 100).toFixed(1)}%`
}

onMounted(async () => {
  loading.value = true
  try {
    const data = await api.get(`/patient/consults/${route.params.id}`)
    consult.value = data.consult
  } finally {
    loading.value = false
  }
})
</script>

