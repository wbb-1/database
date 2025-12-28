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

// 课程封面图片映射（支持模糊匹配）
const getCoverImage = (course) => {
  const title = course.title?.toLowerCase() || ''
  
  // 根据关键词匹配图片
  if (title.includes('vue') || title.includes('前端') || title.includes('软工') || title.includes('软件')) return '/images/vue.png'
  if (title.includes('java')) return '/images/java.png'
  if (title.includes('mysql') || title.includes('数据库')) return '/images/mysql.png'
  if (title.includes('python')) return '/images/python.png'
  
  // 使用课程自带封面或默认占位图
  return course.coverImage || null
}

const handleImageError = (e) => {
  // 生成带课程名首字的彩色占位图
  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  const randomColor = colors[Math.floor(Math.random() * colors.length)]
  e.target.src = `data:image/svg+xml,${encodeURIComponent(`<svg width="200" height="120" xmlns="http://www.w3.org/2000/svg"><rect width="200" height="120" fill="${randomColor}"/><text x="50%" y="50%" font-size="20" fill="#fff" text-anchor="middle" dy=".3em">课程</text></svg>`)}`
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
  color: #0d47a1;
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
  color: #0d47a1;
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
  color: #0d47a1;
}

.course-list {
  min-height: 100px;
}

.course-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  border: 1px solid #e8f4fd;
  border-radius: 12px;
  margin-bottom: 12px;
  transition: all 0.3s;
  background: #fafcff;
}

.course-item:hover {
  border-color: #1976d2;
  box-shadow: 0 4px 15px rgba(25, 118, 210, 0.1);
}

.course-cover {
  width: 120px;
  height: 80px;
  border-radius: 8px;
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
  color: #1a237e;
}

.course-info p {
  font-size: 13px;
  color: #888;
  margin: 0 0 12px;
}

.course-item .el-button {
  border-radius: 8px;
}
</style>
