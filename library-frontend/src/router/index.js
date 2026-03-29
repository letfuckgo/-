import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Readers from '../views/Readers.vue'
import Profile from '../views/Profile.vue'
import BorrowRecords from '../views/BorrowRecords.vue'  // 新增管理员借阅记录页面
import { getUser } from '../utils/auth'

const routes = [
  { path: '/login', component: Login },
  {
    path: '/readers',
    component: Readers,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/profile',
    component: Profile,
    meta: { requiresAuth: true }
  },
  {
    path: '/books',
    name: 'Books',
    component: () => import('../views/Books.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/borrows',
    name: 'BorrowRecords',
    component: BorrowRecords,
    meta: { requiresAuth: true, requiresAdmin: true }   // 只有管理员能访问
  },
  { path: '/', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = getUser()
  if (to.meta.requiresAuth && !user) {
    next('/login')
  } else if (to.meta.requiresAdmin && user?.role !== 'ADMIN' && user?.role !== '超级管理员') {
    next('/profile')
  } else {
    next()
  }
})

export default router