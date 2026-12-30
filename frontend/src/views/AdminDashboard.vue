<template>
  <div v-loading="loading">
    <h2 class="page-title">数据看板</h2>
    <el-row :gutter="16" class="stats">
      <el-col :span="6">
        <el-card><div class="stat-value">{{ data.total }}</div><div class="stat-label">问诊总量</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card><div class="stat-value">{{ data.pending }}</div><div class="stat-label">待医生确认</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card><div class="stat-value">{{ data.confirmed }}</div><div class="stat-label">已确认</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card><div class="stat-value">{{ data.manual }}</div><div class="stat-label">需人工分诊</div></el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <h3>建议科室分布</h3>
          <el-table :data="deptRows" empty-text="暂无数据">
            <el-table-column prop="name" label="科室 / 去向" />
            <el-table-column prop="value" label="数量" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <h3>最近问诊</h3>
          <el-table :data="data.recent" empty-text="暂无数据">
            <el-table-column prop="id" label="编号" width="70" />
            <el-table-column prop="suggestedDepartment" label="建议科室" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'CONFIRMED' ? 'success' : 'warning'">
                  {{ row.status === 'CONFIRMED' ? '已确认' : '待确认' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="时间" width="150">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import api from '../api'

const loading = ref(false)
const data = ref({ total: 0, pending: 0, confirmed: 0, manual: 0, deptDist: {}, recent: [] })

const deptRows = computed(() => Object.entries(data.value.deptDist || {}).map(([name, value]) => ({ name, value })))

function formatTime(value) {
  return value ? value.replace('T', ' ').slice(0, 16) : '-'
}

onMounted(async () => {
  loading.value = true
  try {
    data.value = await api.get('/admin/dashboard')
  } finally {
    loading.value = false
  }
})
</script>

