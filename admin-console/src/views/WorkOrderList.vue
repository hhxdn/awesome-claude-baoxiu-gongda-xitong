<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:150px">
            <el-option label="待派单" value="pending_dispatch" />
            <el-option label="已派单" value="dispatched" />
            <el-option label="维修中" value="in_progress" />
            <el-option label="待验收" value="pending_acceptance" />
            <el-option label="已完成" value="completed" />
            <el-option label="已关闭" value="closed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item label="区域">
          <el-select v-model="searchForm.areaId" placeholder="全部" clearable filterable style="width:180px">
            <el-option v-for="a in areas" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="工单号/描述" clearable style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <div class="toolbar">
        <span>共 {{ total }} 条记录</span>
        <el-button type="primary" @click="exportData">导出Excel</el-button>
      </div>
      <el-table :data="list" border stripe v-loading="loading" @row-click="goDetail" style="cursor:pointer">
        <el-table-column prop="workOrderNo" label="工单号" width="180" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reporterName" label="报修人" width="100" />
        <el-table-column prop="areaName" label="区域" width="120" />
        <el-table-column prop="categoryName" label="故障分类" width="120" />
        <el-table-column prop="assignedUserName" label="维修人员" width="100" />
        <el-table-column label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="row.priority >= 3 ? 'danger' : row.priority >= 2 ? 'warning' : ''" size="small">
              {{ row.priority >= 3 ? '紧急' : row.priority >= 2 ? '一般' : '普通' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const areas = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  status: '',
  areaId: null,
  keyword: ''
})

const statusMap = {
  pending_dispatch: { label: '待派单', type: 'warning' },
  dispatched: { label: '已派单', type: 'primary' },
  accepted: { label: '已接单', type: 'info' },
  in_progress: { label: '维修中', type: '' },
  pending_acceptance: { label: '待验收', type: 'warning' },
  completed: { label: '已完成', type: 'success' },
  closed: { label: '已关闭', type: 'info' },
  cancelled: { label: '已取消', type: 'danger' }
}

function statusLabel(s) { return statusMap[s]?.label || s }
function statusType(s) { return statusMap[s]?.type || '' }

onMounted(async () => {
  try { areas.value = (await api.get('/areas')).data || [] } catch (e) {}
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/work-orders', {
      params: {
        status: searchForm.status || undefined,
        areaId: searchForm.areaId,
        keyword: searchForm.keyword || undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function resetSearch() {
  searchForm.status = ''
  searchForm.areaId = null
  searchForm.keyword = ''
  handleSearch()
}

function goDetail(row) {
  router.push(`/work-orders/${row.id}`)
}

async function exportData() {
  try {
    const res = await api.get('/work-orders/export', {
      params: { status: searchForm.status, areaId: searchForm.areaId }
    })
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  }
}
</script>
