<template>
  <div class="page-container">
    <div class="table-container">
      <div class="toolbar">
        <span>通知列表</span>
        <el-button @click="loadData">刷新</el-button>
      </div>
      <el-table :data="list" border v-loading="loading">
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ typeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'unread' ? 'warning' : 'info'" size="small">
              {{ row.status === 'unread' ? '未读' : '已读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="170" />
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
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const typeLabels = {
  new_work_order: '新工单', dispatch: '派单', status_change: '状态变更',
  acceptance: '验收', support_request: '支援请求'
}
function typeLabel(t) { return typeLabels[t] || t }

onMounted(() => { loadData() })

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/notifications', {
      params: { userId: userStore.userInfo?.userId, pageNum: pageNum.value, pageSize: pageSize.value }
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}
</script>
