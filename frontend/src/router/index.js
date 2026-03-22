import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/users/index.vue'),
        meta: { title: '用户管理', icon: 'UserFilled' }
      },
      {
        path: 'properties',
        name: 'Properties',
        component: () => import('@/views/properties/index.vue'),
        meta: { title: '房产管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'notices',
        name: 'Notices',
        component: () => import('@/views/notices/index.vue'),
        meta: { title: '公告管理', icon: 'BellFilled' }
      },
      {
        path: 'repairs',
        name: 'Repairs',
        component: () => import('@/views/repairs/index.vue'),
        meta: { title: '报修管理', icon: 'Tools' }
      },
      {
        path: 'fees',
        name: 'Fees',
        component: () => import('@/views/fees/index.vue'),
        meta: { title: '费用管理', icon: 'Money' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (!to.meta.public && !userStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router
