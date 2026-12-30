import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'books', name: 'Books', component: () => import('../views/Books.vue') },
      { path: 'my-borrows', name: 'MyBorrows', component: () => import('../views/MyBorrows.vue') },
      {
        path: 'borrow-manage',
        name: 'BorrowManage',
        component: () => import('../views/BorrowManage.vue'),
        meta: { perm: 'borrow:listAll' },
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/Users.vue'),
        meta: { perm: 'user:list' },
      },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 全局前置守卫：未登录跳登录页
router.beforeEach((to, from, next) => {
  if (to.meta.public) return next()
  if (!getToken()) return next('/login')
  next()
})

export default router
