<template>
  <el-container class="app-shell">
    <el-header class="app-header">
      <div class="brand" @click="goHome">安诊云</div>
      <el-menu mode="horizontal" :default-active="activeMenu" router class="nav-menu" :ellipsis="false">
          <el-menu-item index="/">首页</el-menu-item>
        <template v-if="isPatient">
          <el-menu-item index="/patient/home">我的问诊</el-menu-item>
          <el-menu-item index="/patient/new">发起预问诊</el-menu-item>
        </template>
        <template v-if="isDoctorOrAdmin">
          <el-menu-item index="/doctor/list">医生工作台</el-menu-item>
          <el-menu-item index="/admin/knowledge">知识库</el-menu-item>
        </template>
        <template v-if="isAdmin">
          <el-menu-item index="/admin/dashboard">数据看板</el-menu-item>
          <el-menu-item index="/admin/rules">分诊规则</el-menu-item>
          <el-menu-item index="/admin/users">用户管理</el-menu-item>
        </template>
      </el-menu>
        <div class="user-area" v-if="auth.user">
        <span class="username">{{ auth.user?.displayName || auth.user?.username }}</span>
        <el-button link type="primary" @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-main class="app-main">
      <router-view />
    </el-main>
    <el-footer class="app-footer">
      本平台提供就医参考，不构成医疗诊断。© 2026 安诊云
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { auth, clearAuth } from '../store/auth'

const route = useRoute()
const router = useRouter()

const role = computed(() => auth.user?.role)
const isPatient = computed(() => role.value === 'PATIENT')
const isDoctorOrAdmin = computed(() => role.value === 'DOCTOR' || role.value === 'ADMIN')
const isAdmin = computed(() => role.value === 'ADMIN')
const activeMenu = computed(() => route.path)

function goHome() {
  router.push('/')
}

function logout() {
  clearAuth()
  router.push('/login')
}
</script>

