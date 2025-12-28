<template>
  <div class="dashboard-page">
    <h1>教学概览</h1>
    
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: #409eff;">
          <el-icon size="24"><Collection /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalCourses }}</div>
          <div class="stat-label">我的课程</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #67c23a;">
          <el-icon size="24"><Check /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.publishedCourses }}</div>
          <div class="stat-label">已发布</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #e6a23c;">
          <el-icon size="24"><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalEnrollments }}</div>
          <div class="stat-label">总学员数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #f56c6c;">
          <el-icon size="24"><Money /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">¥{{ stats.totalIncome }}</div>
          <div class="stat-label">总收入</div>
        </div>
      </div>
    </div>

    <div class="section">
      <div class="section-header">
        <h2>我的课程</h2>
        <el-button type="primary" @click="router.push('/teacher/courses')">管理课程</el-button>
      </div>
      <el-table :data="courses" v-loading="loading">
        <el-table-column prop="title" label="课程名称" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enrollCount" label="学员数" width="100" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="router.push(`/teacher/course/${row.id}/content`)">管理内容</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/utils/api'

const router = useRouter()
const loading = ref(false)

const stats = ref({
  totalCourses: 0,
  publishedCourses: 0,
  totalEnrollments: 0,
  totalIncome: 0
})

const courses = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const [statsRes, coursesRes] = await Promise.all([
      api.get('/api/statistics/teacher/dashboard'),
      api.get('/api/courses/my', { params: { page: 1, size: 10 } })
    ])
    
    if (statsRes.code === 200) {
      stats.value = statsRes.data
    }
    if (coursesRes.code === 200) {
      courses.value = coursesRes.data.records || []
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const map = {
    DRAFT: 'info',
    PENDING: 'warning',
    PUBLISHED: 'success',
    REJECTED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    DRAFT: '草稿',
    PENDING: '待审核',
    PUBLISHED: '已发布',
    REJECTED: '已拒绝'
  }
  return map[status] || status
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard-page h1 {
  margin-bottom: 24px;
  color: #1e3c72;
  font-size: 24px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.06);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0,0,0,0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1e3c72;
}

.stat-label {
  font-size: 14px;
  color: #888;
  margin-top: 4px;
}

.section {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.06);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 18px;
  margin: 0;
  color: #1e3c72;
}

.section-header .el-button {
  border-radius: 8px;
}
</style>
