<template>
  <div class="page-container">
    <div class="table-container">
      <div class="toolbar">
        <span>故障分类管理</span>
        <div>
          <el-button @click="showTemplateDialog = true">应用模板</el-button>
          <el-button type="primary" @click="handleAdd(null)">添加分类</el-button>
        </div>
      </div>
      <el-table :data="treeData" border row-key="id" default-expand-all v-loading="loading">
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button size="small" @click="handleAdd(row)">添加子类</el-button>
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggle(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 编辑/添加弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '添加分类'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 模板弹窗 -->
    <el-dialog v-model="showTemplateDialog" title="选择分类模板" width="600px">
      <el-card v-for="t in templates" :key="t.id" style="margin-bottom:12px;cursor:pointer" @click="applyTemplate(t.id)" shadow="hover">
        <h4>{{ t.name }}</h4>
        <p style="color:#909399">{{ t.description }}</p>
      </el-card>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const treeData = ref([])
const templates = ref([])
const dialogVisible = ref(false)
const showTemplateDialog = ref(false)
const editingId = ref(null)
const parentId = ref(null)

const form = reactive({
  name: '',
  description: '',
  sortOrder: 0
})

onMounted(() => { loadData() })

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/fault-categories')
    treeData.value = res.data || []
  } finally {
    loading.value = false
  }
}

function handleAdd(row) {
  editingId.value = null
  parentId.value = row?.id || 0
  form.name = ''
  form.description = ''
  form.sortOrder = 0
  dialogVisible.value = true
}

function handleEdit(row) {
  editingId.value = row.id
  form.name = row.name
  form.description = row.description
  form.sortOrder = row.sortOrder
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.name) {
    ElMessage.warning('请输入名称')
    return
  }
  try {
    if (editingId.value) {
      await api.put(`/fault-categories/${editingId.value}`, { ...form, parentId: parentId.value })
    } else {
      await api.post('/fault-categories', { ...form, parentId: parentId.value })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '保存失败')
  }
}

async function handleToggle(row) {
  try {
    await api.put(`/fault-categories/${row.id}/toggle`)
    ElMessage.success('操作成功')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确认删除该分类？', '提示', { type: 'warning' })
    await api.delete(`/fault-categories/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

async function applyTemplate(templateId) {
  try {
    await api.post(`/fault-categories/templates/${templateId}/apply`)
    ElMessage.success('模板应用成功')
    showTemplateDialog.value = false
    loadData()
  } catch (e) {
    ElMessage.error('应用失败')
  }
}

async function loadTemplates() {
  try {
    const res = await api.get('/fault-categories/templates')
    templates.value = res.data || []
  } catch (e) {}
}
</script>
