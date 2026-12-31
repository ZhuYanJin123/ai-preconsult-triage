import {
  ChatDotRound,
  EditPen,
  DataAnalysis,
  Collection,
  Tickets,
  User
} from '@element-plus/icons-vue'

export const roleLabels = {
  PATIENT: '患者',
  DOCTOR: '医生',
  ADMIN: '管理员'
}

const patientNav = [
  { index: '/patient/home', label: '我的问诊', icon: ChatDotRound },
  { index: '/patient/new', label: '发起预问诊', icon: EditPen }
]

const doctorNav = [
  { index: '/doctor/list', label: '医生工作台', icon: Tickets },
  { index: '/admin/knowledge', label: '知识库', icon: Collection }
]

const adminNav = [
  { index: '/admin/dashboard', label: '数据看板', icon: DataAnalysis },
  { index: '/admin/rules', label: '分诊规则', icon: Collection },
  { index: '/admin/users', label: '用户管理', icon: User }
]

/**
 * 按角色返回侧栏导航项，顺序与既有顶部 tab 一致。
 */
export function navForRole(role) {
  if (role === 'PATIENT') return patientNav
  if (role === 'ADMIN') return [...doctorNav, ...adminNav]
  if (role === 'DOCTOR') return doctorNav
  return []
}

/**
 * 子页面没有独立导航项时（如问诊结果、医生详情），回落到所属模块的导航项，
 * 保证侧栏始终有且只有一个高亮项。
 */
export function resolveActiveIndex(path, items) {
  const exact = items.find((item) => item.index === path)
  if (exact) return exact.index
  const nested = items.find((item) => path.startsWith(`${item.index}/`))
  if (nested) return nested.index
  const detail = path.match(/^\/patient\/result\//)
  if (detail && items.some((item) => item.index === '/patient/home')) return '/patient/home'
  const doctorDetail = path.match(/^\/doctor\/detail\//)
  if (doctorDetail && items.some((item) => item.index === '/doctor/list')) return '/doctor/list'
  return items[0]?.index || ''
}
