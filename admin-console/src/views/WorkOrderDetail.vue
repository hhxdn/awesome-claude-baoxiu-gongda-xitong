<template>
  <div class="page-container" v-loading="loading">
    <el-page-header @back="$router.back()" :content="'工单详情 - ' + detail.workOrderNo" />

    <el-descriptions :column="2" border style="margin-top:20px">
      <el-descriptions-item label="工单号">{{ detail.workOrderNo }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="statusType(detail.status)">{{ statusLabel(detail.status) }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="报修人">{{ detail.reporterName }}</el-descriptions-item>
      <el-descriptions-item label="区域">{{ detail.areaName }}</el-descriptions-item>
      <el-descriptions-item label="故障分类">{{ detail.categoryName }}</el-descriptions-item>
      <el-descriptions-item label="优先级">
        <el-tag :type="detail.priority >= 3 ? 'danger' : detail.priority >= 2 ? 'warning' : ''" size="small">
          {{ detail.priority >= 3 ? '紧急' : detail.priority >= 2 ? '一般' : '普通' }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="维修人员">{{ detail.assignedUserName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="2">{{ detail.description }}</el-descriptions-item>
    </el-descriptions>

    <!-- 附件 -->
    <div v-if="detail.attachmentUrls?.length" style="margin-top:20px">
      <h4>附件</h4>
      <div style="display:flex;gap:10px;flex-wrap:wrap">
        <el-image
          v-for="(url, idx) in detail.attachmentUrls"
          :key="idx"
          :src="url"
          style="width:100px;height:100px"
          fit="cover"
          :preview-src-list="detail.attachmentUrls"
        />
      </div>
    </div>

    <!-- 派单操作 -->
    <div v-if="detail.status === 'pending_dispatch'" style="margin-top:20px">
      <h4>派单操作</h4>
      <el-form :inline="true">
        <el-form-item label="维修人员">
          <el-select v-model="dispatchForm.assignedUserId" placeholder="选择维修人员" filterable>
            <el-option v-for="u in repairers" :key="u.id" :label="u.realName" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleDispatch">手动派单</el-button>
          <el-button @click="handleIntelligentDispatch">智能派单</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 状态历史 -->
    <div style="margin-top:20px">
      <h4>状态变更历史</h4>
      <el-timeline>
        <el-timeline-item
          v-for="h in history"
          :key="h.id"
          :timestamp="h.createdAt"
        >
          {{ h.oldStatus ? statusLabel(h.oldStatus) + ' → ' : '' }}{{ statusLabel(h.newStatus) }}
          <span v-if="h.remark" style="color:#909399"> - {{ h.remark }}</span>
        </el-timeline-item>
      </el-timeline>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const detail = ref({})
const history = ref([])
const repairers = ref([])

const dispatchForm = reactive({
  assignedUserId: null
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
  const id = route.params.id
  loading.value = true
  try {
    const [d, h] = await Promise.all([
      api.get(`/work-orders/${id}`),
      api.get(`/work-orders/${id}/history`)
    ])
    detail.value = d.data
    history.value = h.data || []
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }

  // Load repairers
  try {
    const res = await api.get('/users', { params: { pageSize: 100 } })
    repairers.value = res.data?.records || []
  } catch (e) {}
})

async function handleDispatch() {
  if (!dispatchForm.assignedUserId) {
    ElMessage.warning('请选择维修人员')
    return
  }
  try {
    await api.post('/dispatch/manual', {
      workOrderId: route.params.id,
      assignedUserId: dispatchForm.assignedUserId,
      operatorId: userStore.userInfo?.userId
    })
    ElMessage.success('派单成功')
    router.go(0)
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '派单失败')
  }
}

async function handleIntelligentDispatch() {
  try {
    await api.post('/dispatch/intelligent', {
      workOrderId: route.params.id,
      operatorId: userStore.userInfo?.userId
    })
    ElMessage.success('智能派单成功')
    router.go(0)
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '智能派单失败')
  }
}
</script>
