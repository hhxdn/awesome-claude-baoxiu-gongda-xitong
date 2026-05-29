<template>
  <div class="page-container">
    <div class="stat-grid">
      <div class="stat-card"><div class="stat-value">{{ stats.totalWorkOrders || 0 }}</div><div class="stat-label">总工单数</div></div>
      <div class="stat-card"><div class="stat-value">{{ stats.completedCount || 0 }}</div><div class="stat-label">已完成</div></div>
      <div class="stat-card"><div class="stat-value">{{ stats.averageResolutionTime || 0 }}<span style="font-size:14px"> 分钟</span></div><div class="stat-label">平均处理时间</div></div>
      <div class="stat-card"><div class="stat-value">{{ stats.averageSatisfaction || 0 }}</div><div class="stat-label">平均满意度</div></div>
    </div>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <div class="table-container">
          <h3>故障分类分析</h3>
          <div ref="catChartRef" style="height:300px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="table-container">
          <h3>区域报修排行</h3>
          <el-table :data="areaRanking" border size="small" max-height="300">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="areaName" label="区域" />
            <el-table-column prop="count" label="工单数" width="100" />
          </el-table>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <div class="table-container">
          <h3>人员工作量</h3>
          <el-table :data="workload" border size="small" max-height="300">
            <el-table-column prop="userName" label="姓名" />
            <el-table-column prop="totalAssigned" label="分配总数" width="80" />
            <el-table-column prop="completed" label="已完成" width="80" />
            <el-table-column label="完成率" width="100">
              <template #default="{ row }">{{ row.completionRate }}%</template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="table-container">
          <h3>响应时间分布</h3>
          <div ref="timeChartRef" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import api from '@/api'

const stats = ref({})
const areaRanking = ref([])
const workload = ref([])
const catChartRef = ref()
const timeChartRef = ref()

onMounted(async () => {
  try { stats.value = (await api.get('/statistics/dashboard')).data } catch (e) {}
  try { areaRanking.value = (await api.get('/statistics/area-analysis')).data?.ranking || [] } catch (e) {}
  try { workload.value = (await api.get('/statistics/personnel-workload')).data?.workload || [] } catch (e) {}

  await nextTick()
  renderCategoryChart()
  renderTimeChart()
})

async function renderCategoryChart() {
  try {
    const res = await api.get('/statistics/category-analysis')
    if (!res.data?.distribution || !window.echarts) return
    const chart = window.echarts.init(catChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{ type: 'pie', radius: '60%', data: res.data.distribution.map(d => ({ name: d.categoryName, value: d.count })) }]
    })
  } catch (e) {}
}

async function renderTimeChart() {
  try {
    const res = await api.get('/statistics/response-time')
    if (!res.data?.timeDistribution || !window.echarts) return
    const chart = window.echarts.init(timeChartRef.value)
    const dist = res.data.timeDistribution
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: Object.keys(dist) },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', data: Object.values(dist), itemStyle: { color: '#409eff' } }]
    })
  } catch (e) {}
}
</script>
