import { useAuthStore } from '@/stores/auth'
import { isTokenExpired } from '@/utils/jwt'

// Danh sách các trang Public (Ai cũng vào được)
const PUBLIC_PATHS = [
  '/auth/login',
  '/auth/register',
  '/auth/forgot-password',
  '/auth/verify-email',
  '/auth/reset-password',
  '/admin/login',
  '/teacher/login',
  '/',
  '/welcome',
  '/about',
  '/forbidden',
  '/404',
]

export const roleGuard = async (to, from, next) => {
  const authStore = useAuthStore()
  // 1. Chuẩn hóa path (khử trailing slash)
  const path = to.path.replace(/\/$/, '') || '/'
  const targetName = to.name

  // ==============================================================
  // 2. ƯU TIÊN KIỂM TRA TRANG PUBLIC (TRÁNH LOOP)
  // ==============================================================
  if (PUBLIC_PATHS.includes(path) || to.meta.public) {
    authStore.checkAuth()
    
    // Nếu đã login "đầy đủ" role tương ứng thì không cho vào trang login nữa
    const isFullyAdmin = authStore.isAdminAuthenticated && authStore.admin
    const isFullyTeacher = authStore.isTeacherAuthenticated && authStore.teacher
    const isFullyUser = authStore.isUserAuthenticated && authStore.user

    if (targetName === 'admin-login' && isFullyAdmin) return next({ name: 'admin-dashboard' })
    if (targetName === 'teacher-login' && isFullyTeacher) return next({ name: 'teacher-dashboard' })
    if ((targetName === 'login' || targetName === 'register') && isFullyUser) return next({ name: 'home' })

    // Nếu là trang Public thì cho qua luôn, không check Role bên dưới nữa
    return next()
  }

  // ==============================================================
  // 3. XÁC ĐỊNH YÊU CẦU CỦA TRANG (ROLE-BASED)
  // ==============================================================
  let requiredRole = null
  let tokenKey = null
  let loginRouteName = 'login'

  if (path.startsWith('/admin')) {
    requiredRole = 'ADMIN'
    tokenKey = 'adminToken'
    loginRouteName = 'admin-login'
  } else if (path.startsWith('/teacher')) {
    requiredRole = 'TEACHER'
    tokenKey = 'teacherToken'
    loginRouteName = 'teacher-login'
  } else {
    // Mặc định là User Zone
    requiredRole = 'USER'
    tokenKey = 'userToken'
    loginRouteName = 'login'
  }

  // ==============================================================
  // 4. KIỂM TRA QUYỀN TRUY CẬP (PROTECTED ROUTES)
  // ==============================================================
  
  // 4.1. Check Token
  const token = localStorage.getItem(tokenKey)
  if (!token || isTokenExpired(token)) {
    console.log(`🚫 Unauthenticated: Missing token for ${requiredRole}`)
    localStorage.removeItem(tokenKey)
    return next({ name: loginRouteName, query: { redirect: to.fullPath } })
  }

  // 4.2. Check Data User
  authStore.checkAuth()
  let specificUser = null
  if (requiredRole === 'ADMIN') specificUser = authStore.admin
  else if (requiredRole === 'TEACHER') specificUser = authStore.teacher
  else specificUser = authStore.user

  if (!specificUser) {
    console.warn(`⚠️ Security check failed: Missing data for ${requiredRole}`)
    localStorage.removeItem(tokenKey)
    return next({ name: loginRouteName })
  }

  // 4.3. Check Role (Ngăn chặn USER vào ADMIN)
  if (specificUser.role !== requiredRole) {
    console.warn(`⚠️ Permission denied: ${specificUser.role} cannot access ${requiredRole}. Clearing token.`)
    
    // Tự chữa lành: Xóa token gây xung đột này đi
    localStorage.removeItem(tokenKey)
    if (requiredRole === 'ADMIN') authStore.clearAdmin()
    else if (requiredRole === 'TEACHER') authStore.clearTeacher()
    else authStore.clearUser()

    return next({ name: loginRouteName, query: { reason: 'unauthorized' } })
  }

  // Mọi thứ OK
  next()
}
