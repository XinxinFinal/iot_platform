<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const count = ref(5)
let interval = null

onMounted(() => {
  interval = setInterval(() => {
    count.value--
    if (count.value <= 0) {
      clearInterval(interval)
      router.push('/')
    }
  }, 1000)
})
</script>

<template>
  <div class="error-page">
    <div class="error-page__content">
      <h1 class="error-page__code">404</h1>
      <h2 class="error-page__title">Page Not Found</h2>
      <p class="error-page__description">
        The page you are looking for does not exist.
      </p>
      <p class="error-page__redirect">
        Redirecting in {{ count }} seconds...
      </p>
      <el-button type="primary" @click="router.push('/')">
        Back to Home
      </el-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.error-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-page);

  &__content {
    text-align: center;
  }

  &__code {
    font-size: 120px;
    font-weight: 700;
    color: var(--primary);
    line-height: 1;
    margin: 0;
    text-shadow: 4px 4px 0 var(--primary-bg);
  }

  &__title {
    font-size: 24px;
    color: var(--text-primary);
    margin: 16px 0;
  }

  &__description {
    font-size: 14px;
    color: var(--text-secondary);
    margin: 0 0 24px;
  }

  &__redirect {
    font-size: 14px;
    color: var(--text-placeholder);
    margin: 0 0 24px;
  }
}
</style>