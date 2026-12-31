<template>
  <main class="authhome">
    <div class="authhome-deco" aria-hidden="true">
      <div class="authhome-cone"></div>
      <div
        v-for="beam in beams"
        :key="beam.left"
        class="authhome-beam"
        :style="{
          left: beam.left,
          opacity: beam.opacity,
          animationDelay: beam.delay,
          animationDuration: beam.duration,
          '--r0': beam.from,
          '--r1': beam.to,
          '--dx': beam.shift
        }"
      ></div>
    </div>

    <div class="authhome-grid">
      <section class="authhome-left">
        <div class="authhome-brand">
          <BrandMark />
          <span>安诊云</span>
        </div>

        <div class="authhome-mascot">
          <svg viewBox="0 0 220 150" role="img" aria-label="AI 助理小云">
            <defs>
              <linearGradient id="cloudFill" gradientUnits="userSpaceOnUse" x1="0" y1="14" x2="0" y2="142">
                <stop offset="0%" stop-color="#c98cf8" />
                <stop offset="55%" stop-color="#a855f7" />
                <stop offset="100%" stop-color="#9c46f1" />
              </linearGradient>
              <radialGradient id="blushTint" cx="0.5" cy="0.5" r="0.5">
                <stop offset="0%" stop-color="#e9d5ff" stop-opacity="0.8" />
                <stop offset="55%" stop-color="#e9d5ff" stop-opacity="0.4" />
                <stop offset="100%" stop-color="#e9d5ff" stop-opacity="0" />
              </radialGradient>
            </defs>
            <g transform="translate(7.5 7.4) scale(0.132)">
              <path
                d="M1253.371767 1023.986347H379.831501v-0.969387a359.778987 359.778987 0 0 1-26.466987 0.969387 352.938667 352.938667 0 0 1-9.728-705.754454 393.728 393.728 0 0 1 49.281707-126.13632 397.018453 397.018453 0 0 1 736.925013 205.4144 403.060053 403.060053 0 0 1-2.382507 43.731627 311.507627 311.507627 0 0 1 125.917867-26.084693 290.577067 290.577067 0 0 1 115.944107 23.988906 299.588267 299.588267 0 0 1 95.429973 65.72032 307.459413 307.459413 0 0 1 64.75776 98.071894 314.784427 314.784427 0 0 1 23.852373 121.043626 292.864 292.864 0 0 1-23.852373 115.944107 306.476373 306.476373 0 0 1-160.208213 160.208213 292.864 292.864 0 0 1-115.930454 23.852374z"
                fill="url(#cloudFill)"
              />
              <path
                d="M945.448141 219.3408a35.293867 35.293867 0 0 0-4.908374 49.670827 252.197547 252.197547 0 0 1 25.634134 37.74464 35.293867 35.293867 0 0 0 61.754026-34.2016 323.9936 323.9936 0 0 0-32.768-48.31232 35.293867 35.293867 0 0 0-49.677653-4.89472zM746.437154 176.919893a251.26912 251.26912 0 0 1 115.418453 28.20096 35.293867 35.293867 0 1 0 32.570027-62.621013 320.853333 320.853333 0 0 0-148.411733-36.181333 35.293867 35.293867 0 1 0 0 70.587733z"
                fill="#f0f0f0"
                opacity="0.5"
              />
            </g>
            <circle cx="64" cy="108" r="11" fill="url(#blushTint)" />
            <circle cx="156" cy="110" r="11" fill="url(#blushTint)" />
            <circle cx="87" cy="94" r="5.4" fill="#0f0f10" />
            <circle cx="133" cy="94" r="5.4" fill="#0f0f10" />
            <circle cx="89" cy="92" r="1.9" fill="#f0f0f0" />
            <circle cx="135" cy="92" r="1.9" fill="#f0f0f0" />
            <path
              d="M88 106.5 Q110 122.5 132 106.5"
              stroke="#0f0f10"
              stroke-width="4.2"
              fill="none"
              stroke-linecap="round"
            />
          </svg>
          <div class="authhome-mascot-name">小云</div>
        </div>

        <div class="authhome-hero">
          <h1>把病情<em>提前</em><br />说清楚</h1>
          <p>结构化预问诊，让医生在见到你之前，已经知道重点在哪。</p>
        </div>
      </section>

      <section class="authhome-right">
        <ConstellationBg v-if="authed" />

        <div v-if="authed" class="authhome-enter">
          <h2 class="authhome-formtitle">{{ displayName }}</h2>
          <p class="authhome-role">{{ roleLabel }}</p>
          <el-button type="primary" size="large" class="authhome-submit" @click="enterSystem">
            进入系统
          </el-button>
          <div class="authhome-links">
            <button type="button" @click="signOut">退出登录</button>
          </div>
        </div>

        <div v-else class="authhome-form">
          <h2 class="authhome-formtitle">{{ isRegister ? '注册' : '登录' }}</h2>

          <el-form v-if="isRegister" label-position="top" @submit.prevent="submitRegister">
            <el-form-item label="用户名">
              <el-input v-model="registerForm.username" placeholder="3-64 位用户名" />
            </el-form-item>
            <el-form-item label="姓名">
              <el-input v-model="registerForm.displayName" placeholder="真实姓名" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="registerForm.phone" placeholder="11 位手机号" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="registerForm.password" type="password" show-password placeholder="至少 8 位" />
            </el-form-item>
            <el-button
              type="primary"
              native-type="submit"
              :loading="loading"
              class="authhome-submit"
            >
              注册
            </el-button>
          </el-form>

          <el-form v-else label-position="top" @submit.prevent="submitLogin">
            <el-form-item label="用户名">
              <el-input v-model="loginForm.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="loginForm.password" type="password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-button
              type="primary"
              native-type="submit"
              :loading="loading"
              class="authhome-submit"
            >
              登录
            </el-button>
          </el-form>

          <div class="authhome-links">
            <router-link v-if="isRegister" to="/login">返回登录</router-link>
            <router-link v-else to="/register">注册患者账号</router-link>
          </div>
        </div>
      </section>
    </div>

    <p class="authhome-foot">本平台提供就医参考，不构成医疗诊断</p>
  </main>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'
import { auth, clearAuth, roleHome, setAuth } from '../store/auth'
import BrandMark from '../layout/BrandMark.vue'
import { roleLabels } from '../layout/navConfig'
import ConstellationBg from '../components/ConstellationBg.vue'

const route = useRoute()
const router = useRouter()

const beams = [
  { left: '18%', from: '-14deg', to: '-9deg', shift: '12px', delay: '0s', duration: '13s', opacity: 1 },
  { left: '30%', from: '-19deg', to: '-13deg', shift: '-14px', delay: '-3s', duration: '17s', opacity: 0.75 },
  { left: '44%', from: '-11deg', to: '-16deg', shift: '9px', delay: '-6s', duration: '21s', opacity: 0.6 },
  { left: '58%', from: '-22deg', to: '-15deg', shift: '-11px', delay: '-9s', duration: '15s', opacity: 0.45 }
]

const isRegister = computed(() => route.path === '/register')
const authed = computed(() => Boolean(auth.token && auth.user))
const displayName = computed(() => auth.user?.displayName || auth.user?.username || '')
const roleLabel = computed(() => roleLabels[auth.user?.role] || '')

const loading = ref(false)
const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', displayName: '', phone: '', password: '' })

async function submitLogin() {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await api.post('/auth/login', loginForm)
    setAuth(data)
    ElMessage.success('登录成功')
    router.push(roleHome(data.user.role))
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '登录失败')
  } finally {
    loading.value = false
  }
}

async function submitRegister() {
  loading.value = true
  try {
    await api.post('/auth/register', registerForm)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '注册失败')
  } finally {
    loading.value = false
  }
}

function enterSystem() {
  router.push(roleHome(auth.user?.role))
}

function signOut() {
  clearAuth()
  ElMessage.success('已退出登录')
}
</script>
