<template>
  <div class="page-container">
    <div class="table-container">
      <div class="toolbar">
        <span>区域管理</span>
        <el-button type="primary" @click="handleAdd(null)">添加区域</el-button>
      </div>
      <el-table :data="treeData" border row-key="id" default-expand-all v-loading="loading">
        <el-table-column prop="name" label="区域名称" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" @click="handleAdd(row)">添加子区域</el-button>
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggle(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑区域' : '添加区域'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width:100%">
            <el-option label="楼栋" value="building" />
            <el-option label="楼层" value="floor" />
            <el-option label="房间" value="room" />
            <el-option label="公共区域" value="public_area" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactPerson" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" />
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
const treeData = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const parentId = ref(null)

const form = reactive({
  name: '',
  type: 'room',
  address: '',
  contactPerson: '',
  contactPhone: '',
  notes: ''
})

onMounted(() => { loadData() })

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/areas')
    treeData.value = res.data || []
  } finally {
    loading.value = false
  }
}

function handleAdd(row) {
  editingId.value = null
  parentId.value = row?.id || 0
  form.name = ''; form.type = 'room'; form.address = ''
  form.contactPerson = ''; form.contactPhone = ''; form.notes = ''
  dialogVisible.value = true
}

function handleEdit(row) {
  editingId.value = row.id
  form.name = row.name; form.type = row.type; form.address = row.address || ''
  form.contactPerson = row.contactPerson || ''; form.contactPhone = row.contactPhone || ''
  form.notes = row.notes || ''
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.name) { ElMessage.warning('请输入名称'); return }
  try {
    const data = { ...form, parentId: parentId.value }
    if (editingId.value) {
      await api.put(`/areas/${editingId.value}`, data)
    } else {
      await api.post('/areas', data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) { ElMessage.error(e.response?.data?.message || '保存失败') }
}

async function handleToggle(row) {
  try {
    await api.put(`/areas/${row.id}/toggle`)
    ElMessage.success('操作成功')
    loadData()
  } catch (e) { ElMessage.error(e.response?.data?.message || '操作失败') }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
    await api.delete(`/areas/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.response?.data?.message || '删除失败')
  }
}
</script>
