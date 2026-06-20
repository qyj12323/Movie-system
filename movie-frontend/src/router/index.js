import { createRouter, createWebHistory } from 'vue-router'
import { getAdminEntryPath } from '@/utils/adminRoute'

const SCROLL_STORE_KEY = 'routeScrollPositions'

const readScrollPositions = () => {
  try {
    return JSON.parse(sessionStorage.getItem(SCROLL_STORE_KEY) || '{}')
  } catch (_) {
    return {}
  }
}

const writeScrollPosition = (fullPath, y) => {
  if (!fullPath) return
  const positions = readScrollPositions()
  positions[fullPath] = y
  sessionStorage.setItem(SCROLL_STORE_KEY, JSON.stringify(positions))
}

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/admin',
    name: 'AdminEntry',
    redirect: () => {
      if (!localStorage.getItem('token')) return '/login'
      try {
        const role = JSON.parse(localStorage.getItem('userInfo') || '{}').role
        return getAdminEntryPath(role)
      } catch {
        return '/'
      }
    }
  },
  {
    path: '/admin/cinema',
    name: 'AdminCinema',
    component: () => import('@/views/AdminCinema.vue'),
    meta: { roles: [2] }
  },
  {
    path: '/admin/system',
    name: 'AdminSystem',
    component: () => import('@/views/AdminSystem.vue'),
    meta: { roles: [3] }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/views/ForgotPassword.vue')
  },
  {
    path: '/movies',
    name: 'Movies',
    component: () => import('@/views/Movies.vue')
  },
  {
    path: '/movies/:id',
    name: 'MovieDetail',
    component: () => import('@/views/MovieDetail.vue')
  },
  {
    path: '/schedules',
    name: 'Schedules',
    component: () => import('@/views/Schedules.vue')
  },
  {
    path: '/cinemas',
    name: 'Cinemas',
    component: () => import('@/views/Cinemas.vue')
  },
  {
    path: '/cinemas/:id',
    name: 'CinemaDetail',
    component: () => import('@/views/CinemaDetail.vue')
  },
  {
    path: '/seats/:id',
    name: 'SeatSelection',
    component: () => import('@/views/SeatSelection.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('@/views/Orders.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('@/views/OrderDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/wishes',
    name: 'MyWishes',
    component: () => import('@/views/MyWishes.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/news',
    name: 'News',
    component: () => import('@/views/News.vue')
  },
  {
    path: '/news/:id',
    name: 'NewsDetail',
    component: () => import('@/views/NewsDetail.vue')
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    const positions = readScrollPositions()
    const y = positions[to.fullPath]
    if (typeof y === 'number' && y >= 0) {
      return { left: 0, top: y }
    }
    return { left: 0, top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  writeScrollPosition(from.fullPath, window.scrollY || 0)

  if (to.meta?.requiresAuth && !localStorage.getItem('token')) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  const requiredRoles = to.meta?.roles
  if (!requiredRoles || requiredRoles.length === 0) return next()

  const token = localStorage.getItem('token')
  if (!token) return next('/login')

  const userInfoStr = localStorage.getItem('userInfo')
  const role = userInfoStr ? JSON.parse(userInfoStr).role : null
  if (!requiredRoles.includes(role)) return next('/')

  return next()
})

export default router
