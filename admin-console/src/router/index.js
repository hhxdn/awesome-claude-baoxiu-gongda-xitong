import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'work-orders',
        name: 'WorkOrderList',
        component: () => import('@/views/WorkOrderList.vue'),
        meta: { title: '工单管理', icon: 'Document' }
      },
      {
        path: 'work-orders/:id',
        name: 'WorkOrderDetail',
        component: () => import('@/views/WorkOrderDetail.vue'),
        meta: { title: '工单详情', hidden: true }
      },
      {
        path: 'dispatch',
        name: 'Dispatch',
        component: () => import('@/views/Dispatch.vue'),
        meta: { title: '派单管理', icon: 'Connection' }
      },
      {
        path: 'fault-categories',
        name: 'FaultCategories',
        component: () => import('@/views/FaultCategories.vue'),
        meta: { title: '故障分类', icon: 'Grid' }
      },
      {
        path: 'areas',
        name: 'Areas',
        component: () => import('@/views/Areas.vue'),
        meta: { title: '区域管理', icon: 'Location' }
      },
      {
        path: 'departments',
        name: 'Departments',
        component: () => import('@/views/Departments.vue'),
        meta: { title: '组织管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/Users.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/Statistics.vue'),
        meta: { title: '数据统计', icon: 'DataAnalysis' }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('@/views/Notifications.vue'),
        meta: { title: '通知管理', icon: 'Bell' }
      },
      {
        path: 'evaluations',
        name: 'Evaluations',
        component: () => import('@/views/Evaluations.vue'),
        meta: { title: '评价管理', icon: 'Star' }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/Settings.vue'),
        meta: { title: '系统设置', icon: 'Setting' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (!token && !to.meta.noAuth) {
    next('/login')
  } else if (token && to.path === '/login') {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
