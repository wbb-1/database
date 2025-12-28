<template>
  <div class="page-container">
    <h2>系统设置</h2>
    
    <el-tabs v-model="activeTab">
      <!-- 基本设置 -->
      <el-tab-pane label="基本设置" name="basic">
        <el-card>
          <el-form :model="basicSettings" label-width="150px">
            <el-form-item label="系统名称">
              <el-input v-model="basicSettings.siteName" placeholder="计算机在线课程管理系统" />
            </el-form-item>
            <el-form-item label="系统Logo">
              <el-input v-model="basicSettings.logoUrl" placeholder="Logo图片URL" />
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="basicSettings.contactEmail" placeholder="admin@example.com" />
            </el-form-item>
            <el-form-item label="备案号">
              <el-input v-model="basicSettings.icpNumber" placeholder="ICP备案号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveBasicSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- 课程设置 -->
      <el-tab-pane label="课程设置" name="course">
        <el-card>
          <el-form :model="courseSettings" label-width="150px">
            <el-form-item label="新课程需审核">
              <el-switch v-model="courseSettings.requireAudit" />
            </el-form-item>
            <el-form-item label="允许免费课程">
              <el-switch v-model="courseSettings.allowFreeCourse" />
            </el-form-item>
            <el-form-item label="最大上传文件(MB)">
              <el-input-number v-model="courseSettings.maxFileSize" :min="1" :max="1024" />
            </el-form-item>
            <el-form-item label="支持的视频格式">
              <el-input v-model="courseSettings.videoFormats" placeholder="mp4,avi,mov" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveCourseSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- 用户设置 -->
      <el-tab-pane label="用户设置" name="user">
        <el-card>
          <el-form :model="userSettings" label-width="150px">
            <el-form-item label="开放注册">
              <el-switch v-model="userSettings.allowRegister" />
            </el-form-item>
            <el-form-item label="教师需要认证">
              <el-switch v-model="userSettings.teacherNeedCert" />
            </el-form-item>
            <el-form-item label="默认头像">
              <el-input v-model="userSettings.defaultAvatar" placeholder="默认头像URL" />
            </el-form-item>
            <el-form-item label="密码最小长度">
              <el-input-number v-model="userSettings.minPasswordLength" :min="6" :max="20" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveUserSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- 数据备份 -->
      <el-tab-pane label="数据备份" name="backup">
        <el-card>
          <div class="backup-section">
            <h4>数据库备份</h4>
            <p class="tip">备份数据库可以防止数据丢失，建议定期备份。</p>
            <el-button type="primary" @click="createBackup" :loading="backingUp">
              <el-icon><Download /></el-icon> 创建备份
            </el-button>
          </div>
          
          <el-divider />
          
          <div class="backup-section">
            <h4>备份历史</h4>
            <el-table :data="backupList" v-loading="loadingBackups">
              <el-table-column prop="filename" label="文件名" />
              <el-table-column prop="size" label="大小" width="100">
                <template #default="{ row }">
                  {{ formatSize(row.size) }}
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="{ row }">
                  <el-button size="small" @click="downloadBackup(row)">下载</el-button>
                  <el-button size="small" type="warning" @click="restoreBackup(row)">恢复</el-button>
                  <el-button size="small" type="danger" @click="deleteBackup(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          
          <el-divider />
          
          <div class="backup-section">
            <h4>导入备份</h4>
            <el-upload
              action="/api/admin/backup/upload"
              :headers="uploadHeaders"
              :on-success="onUploadSuccess"
              :before-upload="beforeUpload"
              accept=".sql,.zip"
            >
              <el-button type="success">
                <el-icon><Upload /></el-icon> 上传备份文件
              </el-button>
            </el-upload>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Upload } from '@element-plus/icons-vue'
import api from '@/utils/api'

const activeTab = ref('basic')
const backingUp = ref(false)
const loadingBackups = ref(false)

const basicSettings = ref({
  siteName: '计算机在线课程管理系统',
  logoUrl: '',
  contactEmail: '',
  icpNumber: ''
})

const courseSettings = ref({
  requireAudit: true,
  allowFreeCourse: true,
  maxFileSize: 500,
  videoFormats: 'mp4,avi,mov'
})

const userSettings = ref({
  allowRegister: true,
  teacherNeedCert: true,
  defaultAvatar: '',
  minPasswordLength: 6
})

const backupList = ref([])

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

const formatSize = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const loadSettings = async () => {
  try {
    const res = await api.get('/api/admin/settings')
    if (res?.code === 200 && res.data) {
      Object.assign(basicSettings.value, res.data.basic || {})
      Object.assign(courseSettings.value, res.data.course || {})
      Object.assign(userSettings.value, res.data.user || {})
    }
  } catch (e) {
    console.log('加载设置失败', e)
  }
}

const saveBasicSettings = async () => {
  const res = await api.post('/api/admin/settings/basic', basicSettings.value)
  if (res.code === 200) {
    ElMessage.success('保存成功')
  } else {
    ElMessage.error(res.message || '保存失败')
  }
}

const saveCourseSettings = async () => {
  const res = await api.post('/api/admin/settings/course', courseSettings.value)
  if (res.code === 200) {
    ElMessage.success('保存成功')
  } else {
    ElMessage.error(res.message || '保存失败')
  }
}

const saveUserSettings = async () => {
  const res = await api.post('/api/admin/settings/user', userSettings.value)
  if (res.code === 200) {
    ElMessage.success('保存成功')
  } else {
    ElMessage.error(res.message || '保存失败')
  }
}

const loadBackups = async () => {
  loadingBackups.value = true
  try {
    const res = await api.get('/api/admin/backup/list')
    if (res.code === 200) {
      backupList.value = res.data || []
    }
  } finally {
    loadingBackups.value = false
  }
}

const createBackup = async () => {
  backingUp.value = true
  try {
    const res = await api.post('/api/admin/backup/create')
    if (res.code === 200) {
      ElMessage.success('备份创建成功')
      loadBackups()
    } else {
      ElMessage.error(res.message || '备份失败')
    }
  } finally {
    backingUp.value = false
  }
}

const downloadBackup = (backup) => {
  window.open(`/api/admin/backup/download/${backup.filename}`)
}

const restoreBackup = async (backup) => {
  try {
    await ElMessageBox.confirm('恢复备份将覆盖当前数据，确定要继续吗？', '警告', { type: 'warning' })
    const res = await api.post(`/api/admin/backup/restore/${backup.filename}`)
    if (res.code === 200) {
      ElMessage.success('恢复成功')
    } else {
      ElMessage.error(res.message || '恢复失败')
    }
  } catch {}
}

const deleteBackup = async (backup) => {
  try {
    await ElMessageBox.confirm('确定要删除此备份吗？', '确认删除')
    const res = await api.delete(`/api/admin/backup/${backup.filename}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadBackups()
    }
  } catch {}
}

const beforeUpload = (file) => {
  const isValid = file.name.endsWith('.sql') || file.name.endsWith('.zip')
  if (!isValid) {
    ElMessage.error('只支持 .sql 或 .zip 格式的备份文件')
  }
  return isValid
}

const onUploadSuccess = (res) => {
  if (res.code === 200) {
    ElMessage.success('上传成功')
    loadBackups()
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

onMounted(() => {
  loadSettings()
  loadBackups()
})
</script>

<style scoped>
.backup-section {
  margin-bottom: 20px;
}
.backup-section h4 {
  margin-bottom: 10px;
}
.tip {
  color: #909399;
  font-size: 14px;
  margin-bottom: 15px;
}
</style>
