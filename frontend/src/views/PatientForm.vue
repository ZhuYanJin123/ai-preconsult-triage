<template>
  <el-card class="narrow-card">
    <h2 class="page-title">智能预问诊</h2>
    <p class="hint">请描述清楚：哪里不舒服、持续多久、既往病史、过敏史。</p>
    <el-input
      v-model="freeText"
      type="textarea"
      :rows="7"
      maxlength="2000"
      show-word-limit
      placeholder="例如：咳嗽 3 天，伴咽痛、发热，有过敏性鼻炎史，对青霉素过敏"
    />
    <div class="actions">
      <el-button type="primary" :loading="loading" @click="submit">提交问诊</el-button>
    </div>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'

const router = useRouter()
const loading = ref(false)
const freeText = ref('')

async function submit() {
  const text = freeText.value.trim()
  if (text.length < 5) {
    ElMessage.warning('症状描述请至少填写 5 个字')
    return
  }
  loading.value = true
  try {
    const data = await api.post('/patient/consults', { freeText: text })
    router.push(`/patient/result/${data.id}`)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '提交失败')
  } finally {
    loading.value = false
  }
}
</script>

