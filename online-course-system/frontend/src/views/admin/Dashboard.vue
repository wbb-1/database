<template>
  <div class="dashboard-page">
    <h1>系统概览</h1>
    
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: #409eff;">
          <el-icon size="24"><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalStudents }}</div>
          <div class="stat-label">学生总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #67c23a;">
          <el-icon size="24"><Avatar /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalTeachers }}</div>
          <div class="stat-label">教师总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #e6a23c;">
          <el-icon size="24"><Collection /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalCourses }}</div>
          <div class="stat-label">课程总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #f56c6c;">
          <el-icon size="24"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalEnrollments }}</div>
          <div class="stat-label">报名总数</div>
        </div>
      </div>
    </div>

    <div class="row">
      <div class="card pending-card">
        <h3>待审核教师 ({{ stats.pendingTeachers }})</h3>
        <el-button type="primary" @click="router.push('/admin/teachers')">去审核</el-button>
      </div>
      <div class="card pending-card">
        <h3>待审核课程 ({{ stats.pendingCourses }})</h3>
        <el-button type="primary" @click="router.push('/admin/courses')">去审核</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/utils/api'

const router = useRouter()

const stats = ref({
  totalStudents: 0,
  totalTeachers: 0,
  totalCourses: 0,
  totalEnrollments: 0,
  pendingTeachers: 0,
  pendingCourses: 0
})

const loadStats = async () => {
  try {
    const res = await api.get('/api/statistics/admin/dashboard')
    if (res.code === 200) {
      stats.value = res.data
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.dashboard-page h1 {
  margin-bottom: 24px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.pending-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pending-card h3 {
  margin: 0;
  font-size: 16px;
}
</style>
