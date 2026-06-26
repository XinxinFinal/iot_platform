<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/stores/user'
import { notificationApi } from '@/api/notification'
import { ElDropdown, ElDropdownMenu, ElDropdownItem } from 'element-plus'

const router = useRouter()
const route = useRoute()
const { t, locale } = useI18n()
const userStore = useUserStore()

const notificationCount = ref(0)

const pageTitle = computed(() => route.meta?.title || t('dashboard.title'))

const username = computed(() => {
  return userStore.userInfo?.username || 'Admin'
})

const currentLangLabel = computed(() => {
  return locale.value === 'zh-CN' ? '中文' : 'EN'
})

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      break
    case 'settings':
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLanguageChange = (lang) => {
  locale.value = lang
  localStorage.setItem('iot_language', lang)
  document.title = lang === 'zh-CN' ? 'IoT 平台' : 'IoT Platform'
}

const handleLogout = async () => {
  await userStore.logout()
  router.push('/login')
}

const fetchNotificationCount = async () => {
  try {
    notificationCount.value = await notificationApi.getUnreadCount()
  } catch (error) {
    notificationCount.value = 0
  }
}

onMounted(fetchNotificationCount)
</script>

<template>
  <header class="header">
    <div class="header__left">
      <h1 class="header__title">
        <slot name="title">{{ pageTitle }}</slot>
      </h1>
    </div>

    <div class="header__right">
      <el-dropdown trigger="click" @command="handleLanguageChange">
        <div class="header__lang">
          <el-icon><Connection /></el-icon>
          <span>{{ currentLangLabel }}</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="zh-CN" :class="{ 'is-active': locale === 'zh-CN' }">
              中文
            </el-dropdown-item>
            <el-dropdown-item command="en-US" :class="{ 'is-active': locale === 'en-US' }">
              English
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <el-badge :value="notificationCount" :hidden="notificationCount === 0" :max="99">
        <el-button circle class="header__icon-btn" @click="router.push('/notifications')">
          <el-icon :size="18"><Bell /></el-icon>
        </el-button>
      </el-badge>

      <el-dropdown @command="handleCommand" trigger="click">
        <div class="header__user">
          <el-avatar :size="28">
            {{ username.charAt(0).toUpperCase() }}
          </el-avatar>
          <span class="header__username">{{ username }}</span>
          <el-icon :size="14"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>
              {{ t('header.profile') }}
            </el-dropdown-item>
            <el-dropdown-item command="settings">
              <el-icon><Setting /></el-icon>
              {{ t('header.settings') }}
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>
              {{ t('header.logout') }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<style lang="scss" scoped>
.header {
  height: var(--header-height);
  background: #FFFFFF;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-lg);
  padding-right: var(--spacing-xl);
  position: sticky;
  top: 0;
  z-index: 100;

  &__left {
    display: flex;
    align-items: center;
  }

  &__title {
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
  }

  &__right {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
  }

  &__lang {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 6px 10px;
    border-radius: var(--border-radius);
    cursor: pointer;
    transition: background 0.15s;
    font-size: 13px;
    color: var(--text-secondary);

    &:hover {
      background: var(--bg-hover);
    }

    .el-icon {
      font-size: 14px;
    }
  }

  &__icon-btn {
    border: none;
    background: transparent;
    color: var(--text-secondary);

    &:hover {
      background: var(--bg-hover);
      color: var(--text-primary);
    }
  }

  &__user {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    cursor: pointer;
    padding: 4px 8px;
    border-radius: var(--border-radius);
    transition: background 0.15s;

    &:hover {
      background: var(--bg-hover);
    }
  }

  &__username {
    font-size: 13px;
    color: var(--text-primary);
  }
}

:deep(.el-dropdown-menu__item.is-active) {
  color: var(--primary);
  font-weight: 500;
}

:deep(.el-avatar) {
  background: var(--primary);
  color: #fff;
  font-size: 12px;
}
</style>
