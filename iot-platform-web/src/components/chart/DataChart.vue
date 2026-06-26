<script setup>
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  option: {
    type: Object,
    required: true
  },
  height: {
    type: String,
    default: '300px'
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const chartRef = ref(null)
let chartInstance = null

const chartStyle = computed(() => ({
  height: props.height
}))

onMounted(() => {
  initChart()
  window.addEventListener('resize', handleResize)
})

// 数据变更时自动刷新图表
watch(() => props.option, (opt) => {
  if (chartInstance && opt) {
    chartInstance.setOption(opt, true)
  }
}, { deep: true })

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
  }
})

function initChart() {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption(props.option)
}

function handleResize() {
  if (chartInstance) {
    chartInstance.resize()
  }
}

function setOption(option) {
  if (chartInstance) {
    chartInstance.setOption(option, true)
  }
}

defineExpose({
  setOption
})
</script>

<template>
  <div class="data-chart" :style="chartStyle" v-loading="loading">
    <div ref="chartRef" class="data-chart__canvas"></div>
  </div>
</template>

<style lang="scss" scoped>
.data-chart {
  width: 100%;
  position: relative;

  &__canvas {
    width: 100%;
    height: 100%;
  }
}
</style>