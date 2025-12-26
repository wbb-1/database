<template>
  <div class="page-container">
    <h2>统计报表</h2>
    
    <!-- 概览卡片 -->
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="用户总数" :value="overview.totalUsers" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="课程总数" :value="overview.totalCourses" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="报名总数" :value="overview.totalEnrollments" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="总收入" :value="overview.totalIncome" prefix="¥" :precision="2" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 课程报名统计 -->
    <el-card class="section-card">
      <template #header>
        <div class="card-header">
          <span>课程报名统计</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="loadEnrollmentStats"
          />
        </div>
      </template>
      <el-table :data="enrollmentStats" v-loading="loadingEnrollment">
        <el-table-column prop="courseTitle" label="课程名称" />
        <el-table-column prop="teacherName" label="教师" width="120" />
        <el-table-column prop="enrollCount" label="报名人数" width="100" sortable />
        <el-table-column prop="totalIncome" label="收入(元)" width="120" sortable>
          <template #default="{ row }">
            ¥{{ row.totalIncome?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="avgProgress" label="平均进度" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.avgProgress || 0" :stroke-width="10" />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 学习情况统计 -->
    <el-card class="section-card">
      <template #header>学生学习情况统计</template>
      <el-table :data="learningStats" v-loading="loadingLearning">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="enrolledCourses" label="报名课程数" width="120" />
        <el-table-column prop="completedCourses" label="完成课程数" width="120" />
        <el-table-column prop="avgProgress" label="平均进度" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.avgProgress || 0" />
          </template>
        </el-table-column>
        <el-table-column prop="totalStudyTime" label="总学习时长" width="120">
          <template #default="{ row }">
            {{ formatDuration(row.totalStudyTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="avgScore" label="平均成绩" width="100">
          <template #default="{ row }">
            {{ row.avgScore?.toFixed(1) || '-' }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 活跃度统计 -->
    <el-card class="section-card">
      <template #header>用户活跃度统计</template>
      <el-row :gutter="20">
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-label">今日登录用户</div>
            <div class="stat-value">{{ activityStats.todayLogins || 0 }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-label">本周活跃用户</div>
            <div class="stat-value">{{ activityStats.weeklyActive || 0 }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-label">本月新增用户</div>
            <div class="stat-value">{{ activityStats.monthlyNewUsers || 0 }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'

const dateRange = ref([])
const overview = ref({})
const enrollmentStats = ref([])
const learningStats = ref([])
const activityStats = ref({})
const loadingEnrollment = ref(false)
const loadingLearning = ref(false)

const formatDuration = (seconds) => {
  if (!seconds) return '0分钟'
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  if (hours > 0) return `${hours}小时${minutes}分钟`
  return `${minutes}分钟`
}

const loadOverview = async () => {
  try {
    const res = await api.get('/api/statistics/overview')
    if (res.code === 200) {
      overview.value = res.data || {}
    }
  } catch (e) {
    console.log('加载概览失败', e)
  }
}

const loadEnrollmentStats = async () => {
  loadingEnrollment.value = true
  try {
    const params = {}
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0].toISOString().split('T')[0]
      params.endDate = dateRange.value[1].toISOString().split('T')[0]
    }
    const res = await api.get('/api/statistics/enrollments', { params })
    if (res.code === 200) {
      enrollmentStats.value = res.data || []
    }
  } finally {
    loadingEnrollment.value = false
  }
}

const loadLearningStats = async () => {
  loadingLearning.value = true
  try {
    const res = await api.get('/api/statistics/learning')
    if (res.code === 200) {
      learningStats.value = res.data || []
    }
  } finally {
    loadingLearning.value = false
  }
}

const loadActivityStats = async () => {
  try {
    const res = await api.get('/api/statistics/activity')
    if (res.code === 200) {
      activityStats.value = res.data || {}
    }
  } catch (e) {
    console.log('加载活跃度统计失败', e)
  }
}


onMounted(() => {
  loadOverview()
  loadEnrollmentStats()
  loadLearningStats()
  loadActivityStats()
})
</script>

<style scoped>
.stats-cards {
  margin-bottom: 20px;
}
.section-card {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stat-item {
  text-align: center;
  padding: 30px;
  background: #f5f7fa;
  border-radius: 8px;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}
.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #409eff;
}

</style>
