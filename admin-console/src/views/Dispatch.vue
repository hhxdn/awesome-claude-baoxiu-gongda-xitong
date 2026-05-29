<template>
  <div class="page-container">
    <div class="table-container">
      <div class="toolbar">
        <span>待派单工单列表</span>
        <el-button @click="loadData">刷新</el-button>
      </div>
      <el-table :data="list" border v-loading="loading">
        <el-table-column prop="workOrderNo" label="工单号" width="180" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="areaName" label="区域" width="120" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="row.priority >= 3 ? 'danger' : row.priority >= 2 ? 'warning' : ''" size="small">
              {{ row.priority >= 3 ? '紧急' : row.priority >= 2 ? '一般' : '普通' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-select v-model="dispatchUsers[row.id]" placeholder="选择维修人员" size="small" style="width:140px">
              <el-option v-for="u in repairers" :key="u.id" :label="u.realName" :value="u.id" />
            </el-select>
            <el-button type="primary" size="small" @click="handleDispatch(row)" style="margin-left:8px">派单</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top:16px;text-align:right">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </div>

    <!-- 派单历史 -->
    <div class="table-container" style="margin-top:20px">
      <h4>派单历史</h4>
      <el-table :data="dispatchHistory" border>
        <el-table-column prop="workOrderId" label="工单ID" width="100" />
        <el-table-column prop="assignedUserId" label="维修人员" width="100" />
        <el-table-column prop="dispatchType" label="派单类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.dispatchType === 'intelligent' ? 'success' : ''" size="small">
              {{ row.dispatchType === 'intelligent' ? '智能' : row.dispatchType === 'reassignment' ? '改派' : '手动' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dispatchNotes" label="备注" show-overflow-tooltip />
        <el-table-column prop="dispatchTime" label="派单时间" width="170" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '@/api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const repairers = ref([])
const dispatchUsers = reactive({})
const dispatchHistory = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(async () => {
  try {
    const res = await api.get('/users', { params: { pageSize: 200 } })
    repairers.value = res.data?.records || []
  } catch (e) {}
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/work-orders', {
      params: { status: 'pending_dispatch', pageNum: pageNum.value, pageSize: pageSize.value }
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }

  try {
    const res = await api.get('/dispatch/history', { params: { pageSize: 50 } })
    dispatchHistory.value = res.data?.records || []
  } catch (e) {}
}

async function handleDispatch(row) {
  const userId = dispatchUsers[row.id]
  if (!userId) {
    ElMessage.warning('请选择维修人员')
    return
  }
  try {
    await api.post('/dispatch/manual', {
      workOrderId: row.id,
      assignedUserId: userId,
      operatorId: userStore.userInfo?.userId
    })
    ElMessage.success('派单成功')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '派单失败')
  }
}
</script>
