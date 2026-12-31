import { createRouter, createWebHashHistory } from 'vue-router'
import { auth, roleHome } from '../store/auth'
import AppLayout from '../layout/AppLayout.vue'

// 首页同时承担未登录的表单与已登录的入口，登录 / 注册为同一页面的不同形态
// 应用内子路由以绝对路径挂在根 layout 上，URL 保持 /patient/home 这类原有形态
const routes = [
  { path: '/', component: () => import('../views/AuthHome.vue') },
  { path: '/login', component: () => import('../views/AuthHome.vue') },
  { path: '/register', component: () => import('../views/AuthHome.vue') },
  { path: '/welcome', redirect: '/' },
  {
    path: '/',
    component: AppLayout,
    children: [
      { path: '/patient/home', component: () => import('../views/PatientHome.vue'), meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: '/patient/new', component: () => import('../views/PatientForm.vue'), meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: '/patient/result/:id', component: () => import('../views/PatientResult.vue'), meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: '/doctor/list', component: () => import('../views/DoctorList.vue'), meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: '/doctor/detail/:id', component: () => import('../views/DoctorDetail.vue'), meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: '/admin/dashboard', component: () => import('../views/AdminDashboard.vue'), meta: { requiresAuth: true, roles: ['ADMIN'] } },
      { path: '/admin/rules', component: () => import('../views/RuleList.vue'), meta: { requiresAuth: true, roles: ['ADMIN'] } },
      { path: '/admin/knowledge', component: () => import('../views/KnowledgeList.vue'), meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: '/admin/users', component: () => import('../views/UserList.vue'), meta: { requiresAuth: true, roles: ['ADMIN'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  const user = auth.user
  const requiresAuth = to.matched.some((record) => record.meta.requiresAuth)
  const authed = Boolean(auth.token && user)

  if (!requiresAuth) return true
  if (!authed) return '/login'

  const roles = to.meta.roles || to.matched.find((record) => record.meta.roles)?.meta.roles
  if (roles && !roles.includes(user.role)) return roleHome(user.role)
  return true
})

export default router
