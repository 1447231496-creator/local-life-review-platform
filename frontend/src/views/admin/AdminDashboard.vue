<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import http from '@/api/http'

const loading = ref(true)
const overview = ref(null)
const categoryStats = ref([])
const ratingStats = ref([])
const trendStats = ref([])

const categoryChartRef = ref()
const ratingChartRef = ref()
const trendChartRef = ref()
let categoryChart
let ratingChart
let trendChart

const overviewCards = computed(() => {
  const data = overview.value || {}
  return [
    { label: '用户总数', value: data.userCount ?? '--', hint: '平台注册用户', tone: 'normal' },
    { label: '商家总数', value: data.merchantCount ?? '--', hint: '包含待审核商家', tone: 'normal' },
    { label: '在线商家', value: data.onlineMerchantCount ?? '--', hint: '已通过并上架', tone: 'success' },
    { label: '待审核商家', value: data.pendingMerchantCount ?? '--', hint: '需要尽快处理', tone: 'warning' },
    { label: '评价总数', value: data.reviewCount ?? '--', hint: '全部评价', tone: 'normal' },
    { label: '待审核评价', value: data.pendingReviewCount ?? '--', hint: '需要审核', tone: 'warning' },
    { label: '收藏总数', value: data.favoriteCount ?? '--', hint: '用户收藏关系', tone: 'normal' },
    { label: '累计浏览', value: data.totalViews ?? '--', hint: '全部商家浏览量', tone: 'normal' }
  ]
})

function emptyGraphic(isEmpty) {
  if (!isEmpty) return []
  return [
    {
      type: 'text',
      left: 'center',
      top: 'middle',
      style: { text: '暂无数据', fill: '#b9aa9b', fontSize: 14 }
    }
  ]
}

function renderCategoryChart() {
  if (!categoryChartRef.value) return
  if (!categoryChart) categoryChart = echarts.init(categoryChartRef.value)

  const data = categoryStats.value || []
  categoryChart.setOption(
    {
      color: ['#e8663d'],
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { top: 24, left: 12, right: 18, bottom: 12, containLabel: true },
      xAxis: {
        type: 'category',
        data: data.map((item) => item.categoryName),
        axisLabel: { interval: 0, rotate: 30, color: '#8b7e71', fontSize: 11 },
        axisTick: { show: false },
        axisLine: { lineStyle: { color: '#eadfd4' } }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: '#9a8d80', fontSize: 11 },
        splitLine: { lineStyle: { color: '#f2ebe3', type: 'dashed' } }
      },
      series: [
        {
          name: '商家数',
          type: 'bar',
          data: data.map((item) => item.merchantCount),
          barMaxWidth: 28,
          itemStyle: {
            borderRadius: [8, 8, 0, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#f4a57f' },
              { offset: 1, color: '#e8663d' }
            ])
          }
        }
      ],
      graphic: emptyGraphic(data.length === 0)
    },
    true
  )
}

function renderRatingChart() {
  if (!ratingChartRef.value) return
  if (!ratingChart) ratingChart = echarts.init(ratingChartRef.value)

  const ratingMap = new Map((ratingStats.value || []).map((item) => [item.rating, item.count]))
  const data = [1, 2, 3, 4, 5].map((rating) => ratingMap.get(rating) || 0)

  ratingChart.setOption(
    {
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { top: 24, left: 12, right: 18, bottom: 12, containLabel: true },
      xAxis: {
        type: 'category',
        data: ['1 星', '2 星', '3 星', '4 星', '5 星'],
        axisLabel: { color: '#8b7e71', fontSize: 11 },
        axisTick: { show: false },
        axisLine: { lineStyle: { color: '#eadfd4' } }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: '#9a8d80', fontSize: 11 },
        splitLine: { lineStyle: { color: '#f2ebe3', type: 'dashed' } }
      },
      series: [
        {
          name: '评价数',
          type: 'bar',
          data,
          barMaxWidth: 30,
          itemStyle: {
            borderRadius: [8, 8, 0, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#f4c77d' },
              { offset: 1, color: '#d88517' }
            ])
          }
        }
      ]
    },
    true
  )
}

function renderTrendChart() {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)

  const data = trendStats.value || []
  trendChart.setOption(
    {
      tooltip: { trigger: 'axis' },
      grid: { top: 24, left: 12, right: 24, bottom: 12, containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: data.map((item) => item.date),
        axisLabel: {
          color: '#8b7e71',
          fontSize: 11,
          formatter: (value) => (value ? value.slice(5) : '')
        },
        axisTick: { show: false },
        axisLine: { lineStyle: { color: '#eadfd4' } }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: '#9a8d80', fontSize: 11 },
        splitLine: { lineStyle: { color: '#f2ebe3', type: 'dashed' } }
      },
      series: [
        {
          name: '新增评价',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 7,
          data: data.map((item) => item.count),
          lineStyle: { width: 3, color: '#e8663d' },
          itemStyle: { color: '#e8663d', borderColor: '#fff', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(232, 102, 61, 0.26)' },
              { offset: 1, color: 'rgba(232, 102, 61, 0)' }
            ])
          }
        }
      ],
      graphic: emptyGraphic(data.length === 0)
    },
    true
  )
}

function renderCharts() {
  renderCategoryChart()
  renderRatingChart()
  renderTrendChart()
}

async function loadData() {
  loading.value = true
  try {
    const [overviewResult, categoryResult, ratingResult, trendResult] = await Promise.all([
      http.get('/admin/stats/overview'),
      http.get('/admin/stats/categories'),
      http.get('/admin/stats/ratings'),
      http.get('/admin/stats/reviews/trend', { params: { days: 7 } })
    ])
    overview.value = overviewResult.data
    categoryStats.value = Array.isArray(categoryResult.data) ? categoryResult.data : []
    ratingStats.value = Array.isArray(ratingResult.data) ? ratingResult.data : []
    trendStats.value = Array.isArray(trendResult.data) ? trendResult.data : []
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    loading.value = false
    await nextTick()
    renderCharts()
  }
}

function handleResize() {
  categoryChart?.resize()
  ratingChart?.resize()
  trendChart?.resize()
}

onMounted(async () => {
  window.addEventListener('resize', handleResize)
  await loadData()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  categoryChart?.dispose()
  ratingChart?.dispose()
  trendChart?.dispose()
})
</script>

<template>
  <div class="admin-dashboard" v-loading="loading">
    <header class="admin-page-heading">
      <div>
        <p class="admin-eyebrow">DASHBOARD</p>
        <h1>数据概览</h1>
        <p class="admin-page-subtitle">了解平台商家、评价和用户的最新运营情况。</p>
      </div>
      <el-button round :loading="loading" @click="loadData">刷新数据</el-button>
    </header>

    <div class="stat-grid">
      <div v-for="card in overviewCards" :key="card.label" class="stat-card" :class="card.tone">
        <div class="stat-label">{{ card.label }}</div>
        <div class="stat-value">{{ card.value }}</div>
        <div class="stat-hint">{{ card.hint }}</div>
      </div>
    </div>

    <div class="chart-grid">
      <el-card shadow="never" class="chart-card">
        <template #header>
          <div class="chart-card-head">
            <span>分类商家分布</span>
            <small>已通过且上架</small>
          </div>
        </template>
        <div ref="categoryChartRef" class="chart-box"></div>
      </el-card>

      <el-card shadow="never" class="chart-card">
        <template #header>
          <div class="chart-card-head">
            <span>评分分布</span>
            <small>已通过的评价</small>
          </div>
        </template>
        <div ref="ratingChartRef" class="chart-box"></div>
      </el-card>

      <el-card shadow="never" class="chart-card chart-wide">
        <template #header>
          <div class="chart-card-head">
            <span>近 7 天评价趋势</span>
            <small>全部评价</small>
          </div>
        </template>
        <div ref="trendChartRef" class="chart-box"></div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.admin-dashboard {
  min-height: 420px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 20px;
}

.stat-card {
  padding: 19px 20px 17px;
  border: 1px solid var(--color-line);
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 8px 22px rgba(75, 52, 28, 0.045);
}

.stat-label {
  color: #827467;
  font-size: 13px;
}

.stat-value {
  margin-top: 8px;
  color: var(--color-ink);
  font-size: 31px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: 0.01em;
}

.stat-hint {
  margin-top: 9px;
  color: #a79b8e;
  font-size: 12px;
}

.stat-card.success .stat-value {
  color: #3e9168;
}

.stat-card.warning .stat-value {
  color: #d18b17;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.chart-card {
  border: 1px solid var(--color-line);
  border-radius: 20px;
  box-shadow: 0 10px 26px rgba(75, 52, 28, 0.05);
}

.chart-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #f1eae2;
}

.chart-card :deep(.el-card__body) {
  padding: 10px 12px 14px;
}

.chart-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.chart-card-head span {
  color: var(--color-ink);
  font-size: 15px;
  font-weight: 700;
}

.chart-card-head small {
  color: #a19588;
  font-size: 12px;
}

.chart-box {
  width: 100%;
  height: 300px;
}

.chart-wide {
  grid-column: 1 / -1;
}

@media (max-width: 1050px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }

  .chart-wide {
    grid-column: auto;
  }
}

@media (max-width: 480px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
