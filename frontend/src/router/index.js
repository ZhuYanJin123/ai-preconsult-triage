import { createRouter, createWebHashHistory } from 'vue-router'
import { auth, roleHome } from '../store/auth'
import AppLayout from '../layout/AppLayout.vue'
import Landing from '../views/Landing.vue'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/register', component: () => import('../views/Register.vue') },
  {
    path: '/',
    component: AppLayout,
    children: [
      { path: '', component: Landing },
      { path: 'patient/home', component: () => import('../views/PatientHome.vue'), meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: 'patient/new', component: () => import('../views/PatientForm.vue'), meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: 'patient/result/:id', component: () => import('../views/PatientResult.vue'), meta: { requiresAuth: true, roles: ['PATIENT'] } },
      { path: 'doctor/list', component: () => import('../views/DoctorList.vue'), meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: 'doctor/detail/:id', component: () => import('../views/DoctorDetail.vue'), meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: 'admin/dashboard', component: () => import('../views/AdminDashboard.vue'), meta: { requiresAuth: true, roles: ['ADMIN'] } },
      { path: 'admin/rules', component: () => import('../views/RuleList.vue'), meta: { requiresAuth: true, roles: ['ADMIN'] } },
      { path: 'admin/knowledge', component: () => import('../views/KnowledgeList.vue'), meta: { requiresAuth: true, roles: ['ADMIN', 'DOCTOR'] } },
      { path: 'admin/users', component: () => import('../views/UserList.vue'), meta: { requiresAuth: true, roles: ['ADMIN'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  const user = auth.user
  const requiresAuth = to.matched.some((record) => record.meta.requiresAuth)

  if (requiresAuth) {
    if (!auth.token || !user) return '/login'
    const roles = to.meta.roles || to.matched.find((record) => record.meta.roles)?.meta.roles
    if (roles && !roles.includes(user.role)) return roleHome(user.role)
  }

  if ((to.path === '/login' || to.path === '/register') && auth.token && user) {
    return roleHome(user.role)
  }

  return true
})

export default router
