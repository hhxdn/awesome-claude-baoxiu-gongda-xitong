<template>
  <div class="page-container">
    <div class="table-container">
      <div class="toolbar">
        <span>评价管理</span>
        <span>平均评分: {{ stats.averageRating || 0 }} / 5</span>
      </div>
      <el-table :data="list" border v-loading="loading">
        <el-table-column prop="workOrderId" label="工单ID" width="100" />
        <el-table-column label="评分" width="200">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column prop="timelinessRating" label="时效" width="80" />
        <el-table-column prop="qualityRating" label="质量" width="80" />
        <el-table-column prop="attitudeRating" label="态度" width="80" />
        <el-table-column prop="comments" label="评价内容" show-overflow-tooltip />
        <el-table-column label="匿名" width="60">
          <template #default="{ row }">
            <el-tag size="small" :type="row.isAnonymous ? 'warning' : 'info'">{{ row.isAnonymous ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="评价时间" width="170" />
      </el-table>
      <el-pagination
        v-model:current-page="pageNum" v-model:page-size="pageSize"
        :total="total" :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next" @change="loadData"
        style="margin-top:16px;text-align:right"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'

const loading = ref(false)
const list = ref([])
const stats = ref({})
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(async () => {
  try { stats.value = (await api.get('/acceptance/statistics')).data } catch (e) {}
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/acceptance/evaluations', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value }
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}
</script>
