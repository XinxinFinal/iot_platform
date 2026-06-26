<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { getMenuTree } from '@/api/menu'

const router = useRouter()
const route = useRoute()
const appStore = useAppStore()

const isCollapsed = ref(false)
const menuTree = ref([])
const defaultOpeneds = ref([])

const validIcons = [
  'Odometer', 'Cpu', 'Goods', 'FolderOpened', 'DataAnalysis', 'SetUp',
  'Bell', 'Monitor', 'Setting', 'List', 'Menu', 'User', 'Key',
  'OfficeBuilding', 'Folder', 'HomeFilled', 'Guide', 'Tools', 'Check', 'MagicStick', 'Service',
  'Reading', 'Document', 'Files'
]

const activeMenu = ref('')

const isValidIcon = (iconName) => {
  return iconName && validIcons.includes(iconName)
}

function collectOpenedMenus(menus) {
  if (!menus || !Array.isArray(menus)) return
  for (const menu of menus) {
    if (menu.menuType === 'DIRECTORY') {
      defaultOpeneds.value.push(String(menu.id))
      if (menu.children && menu.children.length > 0) {
        collectOpenedMenus(menu.children)
      }
    }
  }
}

const handleMenuSelect = (index) => {
  router.push(index)
}

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
  appStore.setSidebarCollapsed(isCollapsed.value)
}

const loadMenus = async () => {
  try {
    const res = await getMenuTree()
    menuTree.value = Array.isArray(res) ? res : []
    defaultOpeneds.value = []
    collectOpenedMenus(menuTree.value)
  } catch (error) {
    console.error('Failed to load menu tree:', error)
    menuTree.value = []
  }
}

const updateActiveMenu = () => {
  const path = route.path
  if (path.startsWith('/devices/')) activeMenu.value = '/devices'
  else if (path.startsWith('/products/')) activeMenu.value = '/products'
  else if (path.startsWith('/scenes/')) activeMenu.value = '/scenes'
  else if (path.startsWith('/system/')) activeMenu.value = '/system'
  else activeMenu.value = path
}

onMounted(() => {
  loadMenus()
  updateActiveMenu()
  router.afterEach(() => updateActiveMenu())
})
</script>

<template>
  <aside class="sidebar" :class="{ 'sidebar--collapsed': isCollapsed }">
    <!-- Logo -->
    <div class="sidebar__logo">
      <div class="sidebar__logo-icon">
        <svg viewBox="0 0 32 32" width="28" height="28">
          <circle cx="16" cy="16" r="14" fill="#2563EB"/>
          <path d="M10 16 L14 20 L22 12" stroke="#fff" stroke-width="2.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
      <transition name="fade">
        <span v-if="!isCollapsed" class="sidebar__logo-text">IoT Platform</span>
      </transition>
    </div>

    <!-- Menu -->
    <el-menu
      :default-active="activeMenu"
      :default-openeds="defaultOpeneds"
      :collapse="isCollapsed"
      :collapse-transition="false"
      class="sidebar__menu"
      background-color="#FFFFFF"
      text-color="#6B7280"
      active-text-color="#2563EB"
      @select="handleMenuSelect"
    >
      <template v-for="menu in menuTree" :key="menu.id">
        <el-sub-menu v-if="menu.menuType === 'DIRECTORY'" :index="menu.id != null ? String(menu.id) : menu.path">
          <template #title>
            <el-icon><component :is="menu.icon && isValidIcon(menu.icon) ? menu.icon : 'Folder'" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </template>
          <el-menu-item
            v-for="child in menu.children"
            :key="child.id"
            :index="child.path"
          >
            <el-icon><component :is="child.icon && isValidIcon(child.icon) ? child.icon : 'Folder'" /></el-icon>
            <span>{{ child.menuName }}</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item v-else-if="menu.menuType === 'MENU' && menu.visible === 1" :index="menu.path">
          <el-icon><component :is="menu.icon && isValidIcon(menu.icon) ? menu.icon : 'Folder'" /></el-icon>
          <span>{{ menu.menuName }}</span>
        </el-menu-item>
      </template>
    </el-menu>

    <!-- Collapse Toggle -->
    <div class="sidebar__toggle" @click="toggleCollapse">
      <el-icon :size="18">
        <Fold v-if="!isCollapsed" />
        <Expand v-else />
      </el-icon>
    </div>
  </aside>
</template>

<style lang="scss" scoped>
.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: var(--sidebar-width);
  background: #FFFFFF;
  display: flex;
  flex-direction: column;
  z-index: 90;
  transition: width 0.2s ease;
  border-right: 1px solid var(--border-color);

  &--collapsed {
    width: var(--sidebar-collapsed-width);

    .sidebar__logo-text {
      display: none;
    }

    .sidebar__menu {
      :deep(.el-sub-menu__title) {
        padding: 0 !important;
        justify-content: center;
      }
    }
  }

  &__logo {
    height: var(--header-height);
    display: flex;
    align-items: center;
    padding: 0 var(--spacing-md);
    border-bottom: 1px solid var(--border-color);
    gap: var(--spacing-sm);

    &-icon {
      flex-shrink: 0;
    }

    &-text {
      font-size: 14px;
      font-weight: 600;
      color: var(--text-primary);
      white-space: nowrap;
      overflow: hidden;
    }
  }

  &__menu {
    flex: 1;
    border-right: none;
    overflow: visible;

    :deep(.el-sub-menu__title) {
      height: 44px;
      line-height: 44px;
      display: flex;
      align-items: center;
      padding-left: var(--spacing-md) !important;

      &:hover {
        background-color: var(--bg-hover) !important;
      }
    }

    :deep(.el-menu-item) {
      height: 44px;
      line-height: 44px;
      display: flex;
      align-items: center;
      padding-left: var(--spacing-md) !important;

      &:hover {
        background-color: var(--bg-hover) !important;
      }

      &.is-active {
        background-color: var(--primary-bg) !important;
        color: var(--primary);
      }
    }

    :deep(.el-sub-menu__title .el-icon),
    :deep(.el-menu-item .el-icon) {
      margin-right: 10px;
      font-size: 16px;
    }

    :deep(.el-sub-menu__icon-arrow) {
      right: 12px;
    }
  }

  &__toggle {
    height: 44px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--text-secondary);
    cursor: pointer;
    border-top: 1px solid var(--border-color);
    transition: color 0.15s, background 0.15s;

    &:hover {
      color: var(--text-primary);
      background: var(--bg-hover);
    }
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
