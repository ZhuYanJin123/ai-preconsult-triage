<template>
  <div class="shell">
    <div
      v-if="drawerOpen"
      class="sidebar-overlay open"
      @click="drawerOpen = false"
    ></div>

    <aside class="sidebar" :class="{ open: drawerOpen }">
      <div class="sidebar-head">
        <div class="brand">
          <BrandMark />
          <span>安诊云</span>
        </div>
      </div>

      <nav class="side-nav">
        <a
          v-for="item in items"
          :key="item.index"
          class="nav-item"
          :class="{ active: item.index === activeIndex }"
          :href="`#${item.index}`"
          @click="drawerOpen = false"
        >
          <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </a>
      </nav>

      <div class="side-user">
        <span class="avatar">{{ initials }}</span>
        <div class="user-meta">
          <div class="user-name">{{ displayName }}</div>
          <div class="user-role">{{ roleLabel }}</div>
        </div>
        <button class="logout-btn" type="button" @click="logout">退出</button>
      </div>
    </aside>

    <div class="main">
      <div class="topbar">
        <button class="icon-btn" type="button" aria-label="打开导航" @click="drawerOpen = true">
          <el-icon class="nav-icon"><Menu /></el-icon>
        </button>
      </div>

      <div class="main-scroll">
        <div class="page-wrap">
          <router-view />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Menu } from '@element-plus/icons-vue'
import BrandMark from './BrandMark.vue'
import { navForRole, resolveActiveIndex, roleLabels } from './navConfig'
import { auth, clearAuth } from '../store/auth'

const route = useRoute()
const router = useRouter()
const drawerOpen = ref(false)

const role = computed(() => auth.user?.role)
const items = computed(() => navForRole(role.value))
const activeIndex = computed(() => resolveActiveIndex(route.path, items.value))
const displayName = computed(() => auth.user?.displayName || auth.user?.username || '')
const roleLabel = computed(() => roleLabels[role.value] || '')
const initials = computed(() => {
  const name = displayName.value
  return name ? name.trim().slice(0, 1) : '?'
})

watch(() => route.fullPath, () => {
  drawerOpen.value = false
})

function logout() {
  clearAuth()
  router.push('/login')
}
</script>
