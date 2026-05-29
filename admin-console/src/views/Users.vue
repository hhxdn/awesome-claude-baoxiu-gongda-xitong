<template>
  <div class="page-container">
    <div class="table-container">
      <div class="toolbar">
        <span>用户管理</span>
        <el-button type="primary" @click="handleAdd">添加用户</el-button>
      </div>
      <el-table :data="list" border v-loading="loading">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleDeactivate(row)">
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pageNum" v-model:page-size="pageSize"
        :total="total" :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next" @change="loadData"
        style="margin-top:16px;text-align:right"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : '添加用户'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="form.username" :disabled="!!editingId" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="部门">
          <el-select v-model="form.departmentId" style="width:100%" filterable>
            <el-option v-for="d in deptList" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleId" style="width:100%">
            <el-option label="管理员" :value="1" />
            <el-option label="维修人员" :value="2" />
            <el-option label="普通用户" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const deptList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const editingId = ref(null)
const form = reactive({ username: '', realName: '', phone: '', email: '', departmentId: null, roleId: 3 })

onMounted(async () => {
  try { deptList.value = (await api.get('/departments/tree')).data || [] } catch (e) {}
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/users', { params: { pageNum: pageNum.value, pageSize: pageSize.value } })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function handleAdd() {
  editingId.value = null
  form.username = ''; form.realName = ''; form.phone = ''; form.email = ''
  form.departmentId = null; form.roleId = 3
  dialogVisible.value = true
}

function handleEdit(row) {
  editingId.value = row.id
  form.username = row.username; form.realName = row.realName
  form.phone = row.phone; form.email = row.email
  form.departmentId = row.departmentId; form.roleId = row.roleId
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.username || !form.realName) { ElMessage.warning('请填写必要信息'); return }
  try {
    if (editingId.value) {
      await api.put(`/users/${editingId.value}`, { ...form })
    } else {
      await api.post('/users', { ...form })
    }
    ElMessage.success('保存成功'); dialogVisible.value = false; loadData()
  } catch (e) { ElMessage.error(e.response?.data?.message || '保存失败') }
}

async function handleDeactivate(row) {
  if (row.status === 1) {
    try {
      await ElMessageBox.confirm('确认停用该用户？', '提示', { type: 'warning' })
      await api.put(`/users/${row.id}/deactivate`)
      ElMessage.success('操作成功'); loadData()
    } catch (e) { if (e !== 'cancel') ElMessage.error(e.response?.data?.message || '操作失败') }
  }
}
</script>
