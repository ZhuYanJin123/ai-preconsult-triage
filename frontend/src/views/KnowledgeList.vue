<template>
  <div>
    <h2 class="page-title">知识库</h2>
    <el-card>
      <div class="search">
        <el-input v-model="q" placeholder="输入症状进行相似检索，例如：咳嗽发热" clearable @keyup.enter="load" />
        <el-button type="primary" @click="load">检索</el-button>
        <el-button @click="q = ''; load()">查看全部</el-button>
      </div>
      <el-table :data="entries" v-loading="loading" empty-text="知识库为空">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="symptomText" label="症状" min-width="200" show-overflow-tooltip />
        <el-table-column prop="mainComplaint" label="智能摘要" min-width="160" show-overflow-tooltip />
        <el-table-column prop="department" label="建议科室" width="120" />
        <el-table-column prop="source" label="来源" width="110" />
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '../api'

const loading = ref(false)
const q = ref('')
const entries = ref([])

function formatTime(value) {
  return value ? value.replace('T', ' ').slice(0, 16) : '-'
}

async function load() {
  loading.value = true
  try {
    entries.value = await api.get('/knowledge', { params: q.value ? { q: q.value } : {} })
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

