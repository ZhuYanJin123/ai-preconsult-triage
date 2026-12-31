<template>
  <div>
    <div class="page-head">
      <h2 class="page-title">我的问诊</h2>
      <el-button type="primary" @click="$router.push('/patient/new')">发起预问诊</el-button>
    </div>
    <el-card class="card-pad-sm">
      <div v-if="narrow" class="record-list" v-loading="loading">
        <p v-if="!consults.length" class="empty-text">还没有问诊记录</p>
        <article v-for="row in consults" :key="row.id" class="record">
          <div class="record-head">
            <span class="record-dept">
              {{ row.suggestedDepartment }}
              <el-tag v-if="row.manualTriage && row.suggestedDepartment !== '人工分诊'" type="warning" size="small">需人工分诊</el-tag>
            </span>
            <el-tag :type="row.status === 'CONFIRMED' ? 'success' : 'warning'" size="small">
              {{ row.status === 'CONFIRMED' ? '医生已确认' : '待医生确认' }}
            </el-tag>
          </div>
          <p class="record-complaint">{{ row.mainComplaint }}</p>
          <div class="record-foot">
            <span>匹配度 {{ percent(row.confidence) }}</span>
            <span>{{ formatTime(row.createdAt) }}</span>
            <button class="record-link" type="button" @click="$router.push(`/patient/result/${row.id}`)">
              查看
            </button>
          </div>
        </article>
      </div>

      <el-table v-else :data="consults" v-loading="loading" empty-text="还没有问诊记录">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="mainComplaint" label="症状摘要" min-width="180" show-overflow-tooltip />
        <el-table-column label="建议科室" width="150">
          <template #default="{ row }">
            {{ row.suggestedDepartment }}
            <el-tag v-if="row.manualTriage && row.suggestedDepartment !== '人工分诊'" type="warning" size="small">需人工分诊</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="匹配度" width="100">
          <template #default="{ row }">{{ percent(row.confidence) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 'CONFIRMED' ? 'success' : 'warning'">
              {{ row.status === 'CONFIRMED' ? '医生已确认' : '待医生确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/patient/result/${row.id}`)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '../api'
import { useIsNarrow } from '../composables/useIsNarrow'

const narrow = useIsNarrow()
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
    consults.value = await api.get('/patient/consults')
  } finally {
    loading.value = false
  }
})
</script>
