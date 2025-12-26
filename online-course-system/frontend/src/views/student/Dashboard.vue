<template>
  <div class="dashboard-page">
    <h1>我的学习</h1>
    
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: #409eff;">
          <el-icon size="24"><Collection /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.enrolledCourses }}</div>
          <div class="stat-label">已报名课程</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #67c23a;">
          <el-icon size="24"><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.completedCourses }}</div>
          <div class="stat-label">已完成课程</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #e6a23c;">
          <el-icon size="24"><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.studyHours }}</div>
          <div class="stat-label">学习时长(小时)</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #f56c6c;">
          <el-icon size="24"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.pendingAssignments }}</div>
          <div class="stat-label">待完成作业</div>
        </div>
      </div>
    </div>

    <div class="section">
      <div class="section-header">
        <h2>继续学习</h2>
        <el-button text type="primary" @click="router.push('/student/courses')">查看全部</el-button>
      </div>
      <div class="course-list" v-loading="loading">
        <div v-for="course in recentCourses" :key="course.id" class="course-item">
          <div class="course-cover">
            <img :src="getCoverImage(course)" @error="handleImageError" />
          </div>
          <div class="course-info">
            <h3>{{ course.title }}</h3>
            <p>{{ course.teacherName }}</p>
            <el-progress :percentage="course.progress || 0" :stroke-width="8" />
          </div>
          <el-button type="primary" @click="router.push(`/learn/${course.id}`)">继续学习</el-button>
        </div>
        <el-empty v-if="!loading && recentCourses.length === 0" description="暂无课程，去浏览课程吧">
          <el-button type="primary" @click="router.push('/courses')">浏览课程</el-button>
        </el-empty>
      </div>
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
  enrolledCourses: 0,
  completedCourses: 0,
  studyHours: 0,
  pendingAssignments: 0
})

const recentCourses = ref([])

// 课程封面图片映射
const getCoverImage = (course) => {
  const imageMap = {
    'Vue3前端开发实战': '/images/vue.png',
    'Java从入门到精通': '/images/java.png',
    'MySQL数据库设计与优化': '/images/mysql.png'
  }
  return imageMap[course.title] || course.coverImage || '/images/default-cover.jpg'
}

const handleImageError = (e) => {
  e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjEyMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjEyMCIgZmlsbD0iIzQwOWVmZiIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE2IiBmaWxsPSIjZmZmIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+6K++56iLPC90ZXh0Pjwvc3ZnPg=='
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.get('/api/enrollments/my', { params: { page: 1, size: 5 } })
    if (res.code === 200) {
      recentCourses.value = res.data.records || []
      stats.value.enrolledCourses = res.data.total || 0
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard-page h1 {
  margin-bottom: 24px;
  font-size: 24px;
  color: #333;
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

.section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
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
}

.course-list {
  min-height: 100px;
}

.course-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 12px;
}

.course-cover {
  width: 120px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
}

.course-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.course-info {
  flex: 1;
}

.course-info h3 {
  font-size: 16px;
  margin: 0 0 8px;
}

.course-info p {
  font-size: 13px;
  color: #999;
  margin: 0 0 12px;
}
</style>
