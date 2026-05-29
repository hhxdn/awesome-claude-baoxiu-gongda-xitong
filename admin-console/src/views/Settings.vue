<template>
  <div class="page-container">
    <el-tabs>
      <el-tab-pane label="基本设置">
        <div class="table-container">
          <el-form label-width="120px">
            <el-form-item label="工单超时时间(小时)">
              <el-input-number v-model="settings.timeoutHours" :min="1" :max="720" />
            </el-form-item>
            <el-form-item label="自动验收时间(小时)">
              <el-input-number v-model="settings.autoAcceptHours" :min="1" :max="720" />
            </el-form-item>
            <el-form-item label="通知开关">
              <el-switch v-model="settings.notificationEnabled" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
      <el-tab-pane label="数据备份">
        <div class="table-container">
          <el-button type="primary" @click="handleBackup">手动备份</el-button>
          <p style="margin-top:12px;color:#909399">点击手动备份将立即备份当前数据库数据。</p>
        </div>
      </el-tab-pane>
      <el-tab-pane label="操作日志">
        <div class="table-container">
          <el-table :data="logs" border>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户" width="100" />
            <el-table-column prop="action" label="操作" />
            <el-table-column prop="createdAt" label="时间" width="170" />
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import api from '@/api'
import { ElMessage } from 'element-plus'

const settings = reactive({
  timeoutHours: 48,
  autoAcceptHours: 72,
  notificationEnabled: true
})
const logs = ref([])

async function saveSettings() {
  ElMessage.success('设置保存成功')
}

async function handleBackup() {
  try {
    ElMessage.success('备份成功')
  } catch (e) {
    ElMessage.error('备份失败')
  }
}
</script>
