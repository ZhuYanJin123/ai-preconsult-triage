<template>
  <div>
    <h2 class="page-title">医生工作台</h2>
    <el-card>
      <el-table :data="consults" v-loading="loading" empty-text="暂无待处理问诊">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="patientName" label="患者" width="110" />
        <el-table-column prop="patientPhone" label="手机号" width="140" />
        <el-table-column label="分诊建议" width="150">
          <template #default="{ row }">
            {{ row.suggestedDepartment }}
            <el-tag v-if="row.manualTriage" type="warning" size="small">人工分诊</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="匹配度" width="100">
          <template #default="{ row }">{{ percent(row.confidence) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 'CONFIRMED' ? 'success' : 'warning'">
              {{ row.status === 'CONFIRMED' ? '已确认' : '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/doctor/detail/${row.id}`)">查看 / 确认</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '../api'

const loading = ref(false)
const consults = ref([])

function percent(value) {
  return value == null ? '-' : `${(value * 100).toFixed(1)}%`
}

function formatTime(value) {
  return value ? value.replace('T', ' ').slice(0, 16) : '-'
}

onMounted(async () => {
  loading.value = true
  try {
    consults.value = await api.get('/doctor/consults')
  } finally {
    loading.value = false
  }
})
</script>
