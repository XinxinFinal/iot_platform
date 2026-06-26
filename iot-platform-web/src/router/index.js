// Vue Router Configuration
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'devices',
        name: 'DeviceList',
        component: () => import('@/views/device/index.vue'),
        meta: { title: '设备管理', icon: 'Cpu' }
      },
      {
        path: 'devices/:id',
        name: 'DeviceDetail',
        component: () => import('@/views/device/detail.vue'),
        meta: { title: '设备详情', icon: 'Cpu', hidden: true }
      },
      {
        path: 'products',
        name: 'ProductList',
        component: () => import('@/views/product/index.vue'),
        meta: { title: '产品管理', icon: 'Goods' }
      },
      {
        path: 'products/:id',
        name: 'ProductDetail',
        component: () => import('@/views/product/detail.vue'),
        meta: { title: '产品详情', icon: 'Goods', hidden: true }
      },
      {
        path: 'products/:id/thing-model',
        name: 'ThingModel',
        component: () => import('@/views/product/thing-model.vue'),
        meta: { title: '物模型', icon: 'Goods', hidden: true }
      },
      {
        path: 'products/category',
        name: 'ProductCategory',
        component: () => import('@/views/product/category.vue'),
        meta: { title: '产品分类', icon: 'FolderOpened' }
      },
      {
        path: 'device-groups',
        name: 'DeviceGroup',
        component: () => import('@/views/device/group.vue'),
        meta: { title: '设备分组', icon: 'FolderOpened' }
      },
      {
        path: 'data',
        name: 'DataCollection',
        redirect: '/data/points',
        meta: { title: '数据采集', icon: 'DatabaseOutlined' },
        children: [
          {
            path: 'points',
            name: 'DataPoints',
            component: () => import('@/views/data/points.vue'),
            meta: { title: '设备数据点', icon: 'LineChartOutlined' }
          },
          {
            path: 'events',
            name: 'DataEvents',
            component: () => import('@/views/data/events.vue'),
            meta: { title: '设备事件', icon: 'AlertOutlined' }
          }
        ]
      },
      {
        path: 'scenes',
        name: 'SceneList',
        component: () => import('@/views/scene/index.vue'),
        meta: { title: '场景联动', icon: 'MagicStick' }
      },
      {
        path: 'scenes/create',
        name: 'SceneCreate',
        component: () => import('@/views/scene/editor.vue'),
        meta: { title: '创建场景', icon: 'MagicStick', hidden: true }
      },
      {
        path: 'scenes/:id/edit',
        name: 'SceneEdit',
        component: () => import('@/views/scene/editor.vue'),
        meta: { title: '编辑场景', icon: 'MagicStick', hidden: true }
      },
      {
        path: 'notifications',
        name: 'NotificationList',
        component: () => import('@/views/notification/index.vue'),
        meta: { title: '通知管理', icon: 'Bell' }
      },
      {
        path: 'ai-diagnosis',
        name: 'AiDiagnosis',
        component: () => import('@/views/ai-diagnosis/index.vue'),
        meta: { title: '智能诊断', icon: 'Service' }
      },
      {
        path: 'developer-docs',
        name: 'DeveloperDocs',
        component: () => import('@/views/developer-docs/index.vue'),
        meta: { title: '开发者文档', icon: 'Reading' }
      },
      {
        path: 'virtual-devices',
        name: 'VirtualDevice',
        component: () => import('@/views/virtual-device/index.vue'),
        meta: { title: '虚拟设备', icon: 'Monitor' }
      },
      {
        path: 'production',
        name: 'Production',
        redirect: '/production/devices',
        meta: { title: '生产管理', icon: 'SetUp' },
        children: [
          {
            path: 'devices',
            name: 'ProductionDevices',
            component: () => import('@/views/production/index.vue'),
            meta: { title: '生产设备', icon: 'Tool' }
          }
        ]
      },
      {
        path: 'system',
        name: 'System',
        redirect: '/system/menu',
        meta: { title: '系统管理', icon: 'Setting' },
        children: [
          {
            path: 'menu',
            name: 'MenuManagement',
            component: () => import('@/views/system/menu/index.vue'),
            meta: { title: '菜单管理', icon: 'Menu' }
          },
          {
            path: 'ai-models',
            name: 'AiModelConfig',
            component: () => import('@/views/system/ai-model/index.vue'),
            meta: { title: '模型配置', icon: 'Setting' }
          }
        ]
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  // Set page title
  document.title = to.meta.title ? `${to.meta.title} - IoT Platform` : 'IoT Platform'

  // Check if route requires auth
  if (to.meta.requiresAuth !== false) {
    if (!userStore.token) {
      next('/login')
      return
    }
  }

  // If already logged in and trying to access login, redirect to dashboard
  if (to.path === '/login' && userStore.token) {
    next('/dashboard')
    return
  }

  next()
})

export default router
