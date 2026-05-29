<template>
  <div class="page-container">
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-value">{{ stats.totalWorkOrders || 0 }}</div>
        <div class="stat-label">总工单数</div>
      </div>
      <div class="stat-card">
        <div class="stat-value" style="color:#e6a23c">{{ stats.pendingCount || 0 }}</div>
        <div class="stat-label">待派单</div>
      </div>
      <div class="stat-card">
        <div class="stat-value" style="color:#409eff">{{ stats.inProgressCount || 0 }}</div>
        <div class="stat-label">维修中</div>
      </div>
      <div class="stat-card">
        <div class="stat-value" style="color:#67c23a">{{ stats.completedCount || 0 }}</div>
        <div class="stat-label">已完成</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.todayCount || 0 }}</div>
        <div class="stat-label">今日新增</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.averageResolutionTime || 0 }}<span style="font-size:14px"> 分钟</span></div>
        <div class="stat-label">平均处理时间</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.averageSatisfaction || 0 }}</div>
        <div class="stat-label">平均满意度</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ stats.completionRate || 0 }}%</div>
        <div class="stat-label">完成率</div>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="table-container">
          <h3 style="margin-bottom:16px">故障分类分布</h3>
          <div ref="categoryChartRef" style="height:300px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="table-container">
          <h3 style="margin-bottom:16px">工单趋势（近30天）</h3>
          <div ref="trendChartRef" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import api from '@/api'

const stats = ref({})
const categoryChartRef = ref()
const trendChartRef = ref()

onMounted(async () => {
  try {
    const res = await api.get('/statistics/dashboard')
    stats.value = res.data
  } catch (e) {
    console.error('Failed to load dashboard', e)
  }

  await nextTick()
  renderCategoryChart()
  renderTrendChart()
})

async function renderCategoryChart() {
  try {
    const res = await api.get('/statistics/category-analysis')
    const { distribution } = res.data
    if (!distribution || !window.echarts) return

    const chart = window.echarts.init(categoryChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: distribution.map(d => ({ name: d.categoryName, value: d.count }))
      }]
    })
  } catch (e) { console.error('Chart error', e) }
}

async function renderTrendChart() {
  try {
    const res = await api.get('/statistics/time-analysis')
    const { dailyTrend } = res.data
    if (!dailyTrend || !window.echarts) return

    const chart = window.echarts.init(trendChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: dailyTrend.map(d => d.date) },
      yAxis: { type: 'value' },
      series: [
        { name: '创建', type: 'line', data: dailyTrend.map(d => d.created), smooth: true },
        { name: '完成', type: 'line', data: dailyTrend.map(d => d.completed), smooth: true }
      ]
    })
  } catch (e) { console.error('Chart error', e) }
}
</script>
