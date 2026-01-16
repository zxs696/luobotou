import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { title: '打地鼠游戏' }
  },
  {
    path: '/game',
    name: 'Game',
    component: () => import('../views/Game.vue'),
    meta: { title: '游戏', requiresAuth: true }
  },
  {
    path: '/leaderboard',
    name: 'Leaderboard',
    component: () => import('../views/Leaderboard.vue'),
    meta: { title: '排行榜' }
  },
  {
    path: '/user',
    name: 'UserCenter',
    component: () => import('../views/UserCenter.vue'),
    meta: { title: '用户中心', requiresAuth: true }
  },
  {
    // Catch all 404 - redirect to home
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title || '打地鼠游戏'

  if (to.meta.requiresAuth) {
    const { useUserStore } = await import('../stores/user')
    const { useAuthStore } = await import('../stores/auth')
    const userStore = useUserStore()
    const authStore = useAuthStore()
    
    if (!userStore.isLoggedIn) {
      // Open auth modal and redirect to home page
      authStore.openAuthModal('login')
      next('/')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
