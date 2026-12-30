const { createApp, ref, reactive, computed, onMounted } = Vue
const { createRouter, createWebHashHistory, useRoute, useRouter } = VueRouter
const { ElMessage, ElMessageBox } = ElementPlus

function roleHome(role) {
  if (role === 'ADMIN') return '/admin/dashboard'
  if (role === 'DOCTOR') return '/doctor/list'
  return '/patient/home'
}

const auth = Vue.reactive({
  token: localStorage.getItem('triage_token') || '',
  user: JSON.parse(localStorage.getItem('triage_user') || 'null')
})

function setAuth(data) {
  auth.token = data.token
  auth.user = data.user
  localStorage.setItem('triage_token', data.token)
  localStorage.setItem('triage_user', JSON.stringify(data.user))
}

function clearAuth() {
  auth.token = ''
  auth.user = null
  localStorage.removeItem('triage_token')
  localStorage.removeItem('triage_user')
}

const api = axios.create({ baseURL: '/api', timeout: 30000 })
api.interceptors.request.use((config) => {
  if (auth.token) config.headers.Authorization = `Bearer ${auth.token}`
  return config
})
api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response && error.response.status === 401) {
      clearAuth()
      if (!window.location.hash.includes('/login')) window.location.hash = '#/login'
    }
    return Promise.reject(error)
  }
)

const percent = (value) => (value == null ? '-' : `${(value * 100).toFixed(1)}%`)
const fmt = (value) => (value ? value.replace('T', ' ').slice(0, 16) : '-')
const errMsg = (error) => error.response?.data?.message || '操作失败'

const AppLayout = {
  template: `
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
      <el-main class="app-main"><router-view /></el-main>
      <el-footer class="app-footer">本平台提供就医参考，不构成医疗诊断。© 2026 安诊云</el-footer>
    </el-container>
  `,
  setup() {
    const route = useRoute()
    const router = useRouter()
    const role = computed(() => auth.user?.role)
    const isPatient = computed(() => role.value === 'PATIENT')
    const isDoctorOrAdmin = computed(() => role.value === 'DOCTOR' || role.value === 'ADMIN')
    const isAdmin = computed(() => role.value === 'ADMIN')
    const activeMenu = computed(() => route.path)
    const goHome = () => router.push('/')
    const logout = () => { clearAuth(); router.push('/login') }
    return { auth, isPatient, isDoctorOrAdmin, isAdmin, activeMenu, goHome, logout }
  }
}

const Login = {
  template: `
    <div class="auth-page">
      <el-card class="auth-card">
        <h1 class="auth-brand">安诊云</h1>
        <p class="auth-sub">智能预问诊与分诊建议平台</p>
        <el-form label-position="top">
          <el-form-item label="用户名"><el-input v-model="form.username" placeholder="请输入用户名" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password placeholder="请输入密码" /></el-form-item>
          <el-button type="primary" :loading="loading" class="w-full" @click="submit">登录</el-button>
        </el-form>
        <p class="auth-link">还没有账号？<router-link to="/register">立即注册</router-link></p>
      </el-card>
    </div>
  `,
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const form = reactive({ username: '', password: '' })
    const submit = async () => {
      if (!form.username || !form.password) return ElMessage.warning('请输入用户名和密码')
      loading.value = true
      try {
        const data = await api.post('/auth/login', form)
        setAuth(data)
        ElMessage.success('登录成功')
        router.push(roleHome(data.user.role))
      } catch (error) {
        ElMessage.error(errMsg(error))
      } finally {
        loading.value = false
      }
    }
    return { form, loading, submit }
  }
}

const Register = {
  template: `
    <div class="auth-page">
      <el-card class="auth-card">
        <h1 class="auth-brand">患者注册</h1>
        <p class="auth-sub">注册后即可发起预问诊</p>
        <el-form label-position="top">
          <el-form-item label="用户名"><el-input v-model="form.username" placeholder="3-64 位用户名" /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="form.displayName" placeholder="真实姓名" /></el-form-item>
          <el-form-item label="手机号"><el-input v-model="form.phone" placeholder="11 位手机号" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password placeholder="至少 8 位" /></el-form-item>
          <el-button type="primary" :loading="loading" class="w-full" @click="submit">注册</el-button>
        </el-form>
        <p class="auth-link">已有账号？<router-link to="/login">去登录</router-link></p>
      </el-card>
    </div>
  `,
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const form = reactive({ username: '', displayName: '', phone: '', password: '' })
    const submit = async () => {
      loading.value = true
      try {
        await api.post('/auth/register', form)
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } catch (error) {
        ElMessage.error(errMsg(error))
      } finally {
        loading.value = false
      }
    }
    return { form, loading, submit }
  }
}

const Landing = {
  template: `
    <main class="landing">
      <div class="mascot">
        <svg viewBox="0 0 220 150" role="img" aria-label="AI 助理小云">
          <defs>
            <linearGradient id="cloudGrad" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stop-color="#7dd3fc"/>
              <stop offset="100%" stop-color="#a5b4fc"/>
            </linearGradient>
          </defs>
          <circle cx="82" cy="92" r="34" fill="url(#cloudGrad)"/>
          <circle cx="132" cy="78" r="42" fill="url(#cloudGrad)"/>
          <circle cx="168" cy="102" r="26" fill="url(#cloudGrad)"/>
          <rect x="62" y="94" width="128" height="38" rx="19" fill="url(#cloudGrad)"/>
          <circle cx="112" cy="104" r="5.5" fill="#0b1220"/>
          <circle cx="142" cy="104" r="5.5" fill="#0b1220"/>
          <circle cx="114" cy="102" r="1.8" fill="#ffffff"/>
          <circle cx="144" cy="102" r="1.8" fill="#ffffff"/>
          <path d="M114 116 Q128 130 142 116" stroke="#0b1220" stroke-width="4" fill="none" stroke-linecap="round"/>
          <circle cx="86" cy="118" r="7" fill="#fda4af" opacity="0.55"/>
          <circle cx="172" cy="120" r="7" fill="#fda4af" opacity="0.55"/>
        </svg>
        <div class="mascot-name">小云</div>
        <div class="mascot-tip">你的 AI 就医助手</div>
      </div>
      <div class="hero-badge">ANZHEN CLOUD · AI PRE-CONSULTATION</div>
      <h1>安诊云</h1>
      <p class="subtitle">把病情提前说清楚，就医更高效</p>
      <p class="subtitle note">智能预问诊与分诊建议平台，在线整理病情摘要，为你推荐就诊科室。</p>
      <div class="hero-actions">
        <el-button type="primary" size="large" @click="$router.push('/login')">开始使用</el-button>
      </div>
      <p class="landing-note">本平台提供就医参考，不构成医疗诊断</p>
    </main>
  `
}

const PatientHome = {
  template: `
    <div>
      <div class="page-head">
        <h2 class="page-title">我的问诊</h2>
        <el-button type="primary" @click="$router.push('/patient/new')">发起预问诊</el-button>
      </div>
      <el-card>
        <el-table :data="consults" v-loading="loading" empty-text="还没有问诊记录">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column prop="mainComplaint" label="症状摘要" min-width="180" show-overflow-tooltip />
          <el-table-column label="建议科室" width="150">
            <template #default="{ row }">{{ row.suggestedDepartment }} <el-tag v-if="row.manualTriage" type="warning" size="small">需人工分诊</el-tag></template>
          </el-table-column>
          <el-table-column label="匹配度" width="100"><template #default="{ row }">{{ percent(row.confidence) }}</template></el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }"><el-tag :type="row.status === 'CONFIRMED' ? 'success' : 'warning'">{{ row.status === 'CONFIRMED' ? '医生已确认' : '待医生确认' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="提交时间" width="160"><template #default="{ row }">{{ fmt(row.createdAt) }}</template></el-table-column>
          <el-table-column label="操作" width="90" fixed="right">
            <template #default="{ row }"><el-button link type="primary" @click="$router.push('/patient/result/' + row.id)">查看</el-button></template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  `,
  setup() {
    const loading = ref(false)
    const consults = ref([])
    onMounted(async () => {
      loading.value = true
      try { consults.value = await api.get('/patient/consults') } finally { loading.value = false }
    })
    return { consults, loading, percent, fmt }
  }
}

const PatientForm = {
  template: `
    <el-card class="narrow-card">
      <h2 class="page-title">智能预问诊</h2>
      <p class="hint">请描述清楚：哪里不舒服、持续多久、既往病史、过敏史。</p>
      <el-input v-model="freeText" type="textarea" :rows="7" maxlength="2000" show-word-limit
        placeholder="例如：咳嗽 3 天，伴咽痛、发热，有过敏性鼻炎史，对青霉素过敏" />
      <div class="actions"><el-button type="primary" :loading="loading" @click="submit">提交问诊</el-button></div>
    </el-card>
  `,
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const freeText = ref('')
    const submit = async () => {
      const text = freeText.value.trim()
      if (text.length < 5) return ElMessage.warning('症状描述请至少填写 5 个字')
      loading.value = true
      try {
        const data = await api.post('/patient/consults', { freeText: text })
        router.push(`/patient/result/${data.id}`)
      } catch (error) {
        ElMessage.error(errMsg(error))
      } finally {
        loading.value = false
      }
    }
    return { freeText, loading, submit }
  }
}

const PatientResult = {
  template: `
    <div v-loading="loading">
      <el-card class="mb">
        <h3>分诊建议</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="建议科室">{{ consult.suggestedDepartment }} <el-tag v-if="consult.manualTriage" type="warning">需人工分诊</el-tag></el-descriptions-item>
          <el-descriptions-item v-if="consult.manualTriage" label="最接近科室">{{ consult.candidateDepartment || '-' }}</el-descriptions-item>
          <el-descriptions-item label="匹配度">{{ percent(consult.confidence) }}</el-descriptions-item>
        </el-descriptions>
        <el-alert v-if="consult.triageExplanation" class="mt" type="info" :closable="false" title="匹配依据" :description="consult.triageExplanation" />
      </el-card>
      <el-card class="mb">
        <h3>智能预问诊摘要</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="主诉">{{ consult.mainComplaint }}</el-descriptions-item>
          <el-descriptions-item label="现病史">{{ consult.presentIllness }}</el-descriptions-item>
          <el-descriptions-item label="持续时间">{{ consult.duration }}</el-descriptions-item>
          <el-descriptions-item label="既往史">{{ consult.pastHistory }}</el-descriptions-item>
          <el-descriptions-item label="过敏史">{{ consult.allergyHistory }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
      <el-alert type="success" :closable="false" title="本结果仅供就医参考，不构成医疗诊断，请以医生诊断为准。" />
      <div class="actions">
        <el-button type="primary" @click="$router.push('/patient/new')">再次问诊</el-button>
        <el-button @click="$router.push('/patient/home')">返回列表</el-button>
      </div>
    </div>
  `,
  setup() {
    const route = useRoute()
    const loading = ref(false)
    const consult = ref({})
    onMounted(async () => {
      loading.value = true
      try {
        const data = await api.get(`/patient/consults/${route.params.id}`)
        consult.value = data.consult
      } finally {
        loading.value = false
      }
    })
    return { consult, loading, percent }
  }
}

const DoctorList = {
  template: `
    <div>
      <h2 class="page-title">医生工作台</h2>
      <el-card>
        <el-table :data="consults" v-loading="loading" empty-text="暂无待处理问诊">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column prop="patientName" label="患者" width="110" />
          <el-table-column prop="patientPhone" label="手机号" width="140" />
          <el-table-column label="分诊建议" width="150">
            <template #default="{ row }">{{ row.suggestedDepartment }} <el-tag v-if="row.manualTriage" type="warning" size="small">人工分诊</el-tag></template>
          </el-table-column>
          <el-table-column label="匹配度" width="100"><template #default="{ row }">{{ percent(row.confidence) }}</template></el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }"><el-tag :type="row.status === 'CONFIRMED' ? 'success' : 'warning'">{{ row.status === 'CONFIRMED' ? '已确认' : '待确认' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="提交时间" width="160"><template #default="{ row }">{{ fmt(row.createdAt) }}</template></el-table-column>
          <el-table-column label="操作" width="110" fixed="right">
            <template #default="{ row }"><el-button link type="primary" @click="$router.push('/doctor/detail/' + row.id)">查看 / 确认</el-button></template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  `,
  setup() {
    const loading = ref(false)
    const consults = ref([])
    onMounted(async () => {
      loading.value = true
      try { consults.value = await api.get('/doctor/consults') } finally { loading.value = false }
    })
    return { consults, loading, percent, fmt }
  }
}

const DoctorDetail = {
  template: `
    <div v-loading="loading">
      <el-card class="mb">
        <h3>原始症状描述</h3>
        <p>{{ consult.freeText }}</p>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ consult.patientName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ consult.patientPhone }}</el-descriptions-item>
          <el-descriptions-item label="分诊建议">{{ consult.suggestedDepartment }}</el-descriptions-item>
          <el-descriptions-item label="匹配度">{{ percent(consult.confidence) }}</el-descriptions-item>
        </el-descriptions>
        <el-alert v-if="consult.triageExplanation" class="mt" type="info" :closable="false" title="匹配依据" :description="consult.triageExplanation" />
      </el-card>
      <el-card class="mb">
        <h3>智能预问诊摘要（确认或修正）</h3>
        <el-form label-position="top">
          <el-form-item label="主诉"><el-input v-model="form.mainComplaint" /></el-form-item>
          <el-form-item label="现病史"><el-input v-model="form.presentIllness" type="textarea" :rows="2" /></el-form-item>
          <el-form-item label="持续时间"><el-input v-model="form.duration" /></el-form-item>
          <el-form-item label="既往史"><el-input v-model="form.pastHistory" type="textarea" :rows="2" /></el-form-item>
          <el-form-item label="过敏史"><el-input v-model="form.allergyHistory" type="textarea" :rows="2" /></el-form-item>
          <el-button type="primary" :loading="saving" @click="confirm">确认 / 保存修正</el-button>
        </el-form>
      </el-card>
      <el-card class="mb">
        <h3>版本记录</h3>
        <el-table :data="versions" empty-text="暂无版本记录">
          <el-table-column label="版本" width="90"><template #default="{ row }">v{{ row.version }}</template></el-table-column>
          <el-table-column prop="updatedBy" label="修改人" width="140" />
          <el-table-column label="时间" width="180"><template #default="{ row }">{{ fmt(row.createdAt) }}</template></el-table-column>
          <el-table-column label="是否当前" width="100"><template #default="{ row }"><el-tag :type="row.active ? 'success' : 'info'">{{ row.active ? '当前' : '历史' }}</el-tag></template></el-table-column>
        </el-table>
      </el-card>
      <el-card>
        <h3>修改记录</h3>
        <el-table :data="logs" empty-text="暂无修正记录">
          <el-table-column label="版本" width="90"><template #default="{ row }">v{{ row.version }}</template></el-table-column>
          <el-table-column prop="fieldName" label="字段" width="120" />
          <el-table-column prop="oldValue" label="修改前" min-width="140" show-overflow-tooltip />
          <el-table-column prop="newValue" label="修改后" min-width="140" show-overflow-tooltip />
          <el-table-column prop="correctedBy" label="修改人" width="120" />
          <el-table-column label="时间" width="160"><template #default="{ row }">{{ fmt(row.createdAt) }}</template></el-table-column>
        </el-table>
      </el-card>
    </div>
  `,
  setup() {
    const route = useRoute()
    const loading = ref(false)
    const saving = ref(false)
    const consult = ref({})
    const versions = ref([])
    const logs = ref([])
    const form = reactive({ mainComplaint: '', presentIllness: '', duration: '', pastHistory: '', allergyHistory: '' })
    const fillForm = (data) => Object.assign(form, {
      mainComplaint: data.consult.mainComplaint, presentIllness: data.consult.presentIllness,
      duration: data.consult.duration, pastHistory: data.consult.pastHistory, allergyHistory: data.consult.allergyHistory
    })
    const load = async () => {
      loading.value = true
      try {
        const data = await api.get(`/doctor/consults/${route.params.id}`)
        consult.value = data.consult; versions.value = data.versions; logs.value = data.logs; fillForm(data)
      } finally { loading.value = false }
    }
    const confirm = async () => {
      saving.value = true
      try {
        const data = await api.post(`/doctor/consults/${route.params.id}/confirm`, form)
        ElMessage.success(data.message)
        await load()
      } catch (error) {
        ElMessage.error(errMsg(error))
      } finally { saving.value = false }
    }
    onMounted(load)
    return { consult, versions, logs, form, loading, saving, confirm, percent, fmt }
  }
}

const AdminDashboard = {
  template: `
    <div v-loading="loading">
      <h2 class="page-title">数据看板</h2>
      <el-row :gutter="16" class="stats">
        <el-col :span="6"><el-card><div class="stat-value">{{ data.total }}</div><div class="stat-label">问诊总量</div></el-card></el-col>
        <el-col :span="6"><el-card><div class="stat-value">{{ data.pending }}</div><div class="stat-label">待医生确认</div></el-card></el-col>
        <el-col :span="6"><el-card><div class="stat-value">{{ data.confirmed }}</div><div class="stat-label">已确认</div></el-card></el-col>
        <el-col :span="6"><el-card><div class="stat-value">{{ data.manual }}</div><div class="stat-label">需人工分诊</div></el-card></el-col>
      </el-row>
      <el-row :gutter="16">
        <el-col :span="12">
          <el-card><h3>建议科室分布</h3>
            <el-table :data="deptRows" empty-text="暂无数据">
              <el-table-column prop="name" label="科室 / 去向" /><el-table-column prop="value" label="数量" width="100" />
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card><h3>最近问诊</h3>
            <el-table :data="data.recent" empty-text="暂无数据">
              <el-table-column prop="id" label="编号" width="70" />
              <el-table-column prop="suggestedDepartment" label="建议科室" />
              <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag :type="row.status === 'CONFIRMED' ? 'success' : 'warning'">{{ row.status === 'CONFIRMED' ? '已确认' : '待确认' }}</el-tag></template></el-table-column>
              <el-table-column label="时间" width="150"><template #default="{ row }">{{ fmt(row.createdAt) }}</template></el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>
  `,
  setup() {
    const loading = ref(false)
    const data = ref({ total: 0, pending: 0, confirmed: 0, manual: 0, deptDist: {}, recent: [] })
    const deptRows = computed(() => Object.entries(data.value.deptDist || {}).map(([name, value]) => ({ name, value })))
    onMounted(async () => {
      loading.value = true
      try { data.value = await api.get('/admin/dashboard') } finally { loading.value = false }
    })
    return { loading, data, deptRows, fmt }
  }
}

const RuleList = {
  template: `
    <div>
      <div class="page-head"><h2 class="page-title">分诊规则</h2><el-button type="primary" @click="openDialog()">新增规则</el-button></div>
      <el-card>
        <p class="hint">当前匹配阈值：{{ threshold }}（匹配度低于该值时建议人工分诊）</p>
        <el-table :data="rules" v-loading="loading" empty-text="暂无分诊规则">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column label="科室" width="140"><template #default="{ row }">{{ deptName(row.departmentCode) }}</template></el-table-column>
          <el-table-column prop="keywords" label="关键词" min-width="220" show-overflow-tooltip />
          <el-table-column prop="weight" label="权重" width="80" />
          <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }"><el-button link type="primary" @click="openDialog(row)">编辑</el-button><el-button link type="danger" @click="remove(row)">删除</el-button></template>
          </el-table-column>
        </el-table>
      </el-card>
      <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分诊规则' : '新增分诊规则'" width="520px">
        <el-form label-position="top">
          <el-form-item label="科室"><el-select v-model="form.departmentCode" placeholder="请选择科室" class="w-full"><el-option v-for="d in departments" :key="d.code" :label="d.name" :value="d.code" /></el-select></el-form-item>
          <el-form-item label="关键词（逗号分隔）"><el-input v-model="form.keywords" placeholder="咳嗽,咳痰,发热" /></el-form-item>
          <el-form-item label="权重"><el-input-number v-model="form.weight" :min="1" /></el-form-item>
          <el-form-item><el-switch v-model="form.enabled" active-text="启用该规则" /></el-form-item>
        </el-form>
        <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="save">保存</el-button></template>
      </el-dialog>
    </div>
  `,
  setup() {
    const loading = ref(false)
    const saving = ref(false)
    const dialogVisible = ref(false)
    const rules = ref([])
    const departments = ref([])
    const threshold = ref(0.3)
    const form = reactive({ id: null, departmentCode: '', keywords: '', weight: 1, enabled: true })
    const deptName = (code) => departments.value.find((d) => d.code === code)?.name || code
    const openDialog = (row) => {
      Object.assign(form, row ? { id: row.id, departmentCode: row.departmentCode, keywords: row.keywords, weight: row.weight, enabled: row.enabled } : { id: null, departmentCode: '', keywords: '', weight: 1, enabled: true })
      dialogVisible.value = true
    }
    const load = async () => {
      loading.value = true
      try {
        const data = await api.get('/rules')
        rules.value = data.rules; departments.value = data.departments; threshold.value = data.threshold
      } finally { loading.value = false }
    }
    const save = async () => {
      saving.value = true
      try {
        if (form.id) await api.put(`/rules/${form.id}`, form)
        else await api.post('/rules', form)
        ElMessage.success('保存成功'); dialogVisible.value = false; await load()
      } catch (error) { ElMessage.error(errMsg(error)) } finally { saving.value = false }
    }
    const remove = async (row) => {
      await ElMessageBox.confirm('确定删除这条规则吗？', '提示', { type: 'warning' })
      await api.delete(`/rules/${row.id}`)
      ElMessage.success('已删除'); await load()
    }
    onMounted(load)
    return { rules, departments, threshold, form, loading, saving, dialogVisible, deptName, openDialog, save, remove }
  }
}

const KnowledgeList = {
  template: `
    <div>
      <h2 class="page-title">知识库</h2>
      <el-card>
        <div class="search"><el-input v-model="q" placeholder="输入症状进行相似检索，例如：咳嗽发热" clearable @keyup.enter="load" /><el-button type="primary" @click="load">检索</el-button><el-button @click="q = ''; load()">查看全部</el-button></div>
        <el-table :data="entries" v-loading="loading" empty-text="知识库为空">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column prop="symptomText" label="症状" min-width="200" show-overflow-tooltip />
          <el-table-column prop="mainComplaint" label="智能摘要" min-width="160" show-overflow-tooltip />
          <el-table-column prop="department" label="建议科室" width="120" />
          <el-table-column prop="source" label="来源" width="110" />
          <el-table-column label="时间" width="160"><template #default="{ row }">{{ fmt(row.createdAt) }}</template></el-table-column>
        </el-table>
      </el-card>
    </div>
  `,
  setup() {
    const loading = ref(false)
    const q = ref('')
    const entries = ref([])
    const load = async () => {
      loading.value = true
      try { entries.value = await api.get('/knowledge', { params: q.value ? { q: q.value } : {} }) } finally { loading.value = false }
    }
    onMounted(load)
    return { q, entries, loading, load, fmt }
  }
}

const UserList = {
  template: `
    <div>
      <div class="page-head"><h2 class="page-title">用户管理</h2><el-button type="primary" @click="openDialog">新建账号</el-button></div>
      <el-card>
        <el-table :data="users" v-loading="loading" empty-text="暂无用户">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column prop="username" label="用户名" width="140" />
          <el-table-column prop="displayName" label="姓名" width="120" />
          <el-table-column label="角色" width="110"><template #default="{ row }"><el-tag :type="row.role === 'ADMIN' ? 'danger' : row.role === 'DOCTOR' ? 'primary' : 'info'">{{ roleName(row.role) }}</el-tag></template></el-table-column>
          <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'warning'">{{ row.enabled ? '启用' : '禁用' }}</el-tag></template></el-table-column>
          <el-table-column label="创建时间" width="180"><template #default="{ row }">{{ fmt(row.createdAt) }}</template></el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }"><el-button link :type="row.enabled ? 'warning' : 'success'" @click="toggle(row)">{{ row.enabled ? '禁用' : '启用' }}</el-button><el-button link type="danger" @click="remove(row)">删除</el-button></template>
          </el-table-column>
        </el-table>
      </el-card>
      <el-dialog v-model="dialogVisible" title="新建账号" width="500px">
        <el-form label-position="top">
          <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="form.displayName" /></el-form-item>
          <el-form-item label="角色"><el-select v-model="form.role" class="w-full"><el-option label="医生" value="DOCTOR" /><el-option label="管理员" value="ADMIN" /><el-option label="患者" value="PATIENT" /></el-select></el-form-item>
          <el-form-item label="初始密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        </el-form>
        <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="save">创建</el-button></template>
      </el-dialog>
    </div>
  `,
  setup() {
    const loading = ref(false)
    const saving = ref(false)
    const dialogVisible = ref(false)
    const users = ref([])
    const form = reactive({ username: '', displayName: '', role: 'DOCTOR', password: '' })
    const roleName = (role) => (role === 'ADMIN' ? '管理员' : role === 'DOCTOR' ? '医生' : '患者')
    const openDialog = () => { Object.assign(form, { username: '', displayName: '', role: 'DOCTOR', password: '' }); dialogVisible.value = true }
    const load = async () => {
      loading.value = true
      try { users.value = await api.get('/users') } finally { loading.value = false }
    }
    const save = async () => {
      saving.value = true
      try { await api.post('/users', form); ElMessage.success('账号已创建'); dialogVisible.value = false; await load() }
      catch (error) { ElMessage.error(errMsg(error)) } finally { saving.value = false }
    }
    const toggle = async (row) => { await api.patch(`/users/${row.id}/toggle`); ElMessage.success('已更新'); await load() }
    const remove = async (row) => {
      await ElMessageBox.confirm(`确定删除账号 ${row.username} 吗？`, '提示', { type: 'warning' })
      await api.delete(`/users/${row.id}`); ElMessage.success('已删除'); await load()
    }
    onMounted(load)
    return { users, form, loading, saving, dialogVisible, roleName, openDialog, save, toggle, remove, fmt }
  }
}

const routes = [
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  {
    path: '/',
    component: AppLayout,
    children: [
      { path: '', component: Landing },
      { path: 'patient/home', component: PatientHome, meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: 'patient/new', component: PatientForm, meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: 'patient/result/:id', component: PatientResult, meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: 'doctor/list', component: DoctorList, meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: 'doctor/detail/:id', component: DoctorDetail, meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: 'admin/dashboard', component: AdminDashboard, meta: { requiresAuth: true, roles: ['ADMIN'] } },
      { path: 'admin/rules', component: RuleList, meta: { requiresAuth: true, roles: ['ADMIN'] } },
      { path: 'admin/knowledge', component: KnowledgeList, meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: 'admin/users', component: UserList, meta: { requiresAuth: true, roles: ['ADMIN'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({ history: createWebHashHistory(), routes })

router.beforeEach((to) => {
  const user = auth.user
  const requiresAuth = to.matched.some((record) => record.meta.requiresAuth)
  if (requiresAuth) {
    if (!auth.token || !user) return '/login'
    const roles = to.meta.roles || to.matched.find((record) => record.meta.roles)?.meta.roles
    if (roles && !roles.includes(user.role)) return roleHome(user.role)
  }
  if ((to.path === '/login' || to.path === '/register') && auth.token && user) return roleHome(user.role)
  return true
})

const app = createApp({ template: '<router-view />' })
app.use(ElementPlus)
app.use(router)
app.mount('#app')
