<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'

const route = useRoute()
const appStore = useAppStore()

const showSidebar = computed(() => route.path !== '/login')
const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
</script>

<template>
  <div class="main-layout">
    <Sidebar v-if="showSidebar" />
    <div
      class="main-layout__content"
      :class="{
        'main-layout__content--full': !showSidebar,
        'main-layout__content--collapsed': sidebarCollapsed
      }"
    >
      <Header v-if="showSidebar" />
      <main class="main-layout__main">
        <RouterView v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </RouterView>
      </main>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.main-layout {
  display: flex;
  min-height: 100vh;
  background-color: var(--bg-page);

  &__content {
    flex: 1;
    margin-left: var(--sidebar-width);
    display: flex;
    flex-direction: column;
    min-width: 0;
    transition: margin-left 0.2s ease;

    &--full {
      margin-left: 0;
    }

    &--collapsed {
      margin-left: var(--sidebar-collapsed-width);
    }
  }

  &__main {
    flex: 1;
    padding: var(--spacing-lg);
    overflow: auto;
  }
}

// Page transition
.page-enter-active,
.page-leave-active {
  transition: opacity 0.15s ease;
}

.page-enter-from,
.page-leave-to {
  opacity: 0;
}
</style>
