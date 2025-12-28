<template>
  <div class="my-courses-page">
    <h1>我的课程</h1>
    
    <div class="courses-grid" v-loading="loading">
      <div v-for="course in courses" :key="course.id" class="course-card">
        <div class="course-cover">
          <img :src="getCoverImage(course)" @error="handleImageError" />
          <div class="progress-badge">{{ course.progress || 0 }}%</div>
        </div>
        <div class="course-info">
          <h3>{{ course.title }}</h3>
          <p>{{ course.teacherName }}</p>
          <el-progress :percentage="course.progress || 0" :stroke-width="6" :show-text="false" />
        </div>
        <div class="course-actions">
          <el-button type="primary" @click="router.push(`/learn/${course.id}`)">继续学习</el-button>
          <el-button @click="router.push(`/course/${course.id}`)">课程详情</el-button>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && courses.length === 0" description="还没有报名课程">
      <el-button type="primary" @click="router.push('/courses')">去选课</el-button>
    </el-empty>

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadCourses"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/utils/api'

const router = useRouter()
const loading = ref(false)
const courses = ref([])
const page = ref(1)
const size = ref(12)
const total = ref(0)

// 课程封面图片映射（支持模糊匹配）
const getCoverImage = (course) => {
  const title = course.title?.toLowerCase() || ''
  
  // 根据关键词匹配图片
  if (title.includes('vue') || title.includes('前端') || title.includes('软工') || title.includes('软件')) return '/images/vue.png'
  if (title.includes('java')) return '/images/java.png'
  if (title.includes('mysql') || title.includes('数据库')) return '/images/mysql.png'
  if (title.includes('python')) return '/images/python.png'
  
  return course.coverImage || null
}

const handleImageError = (e) => {
  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  const randomColor = colors[Math.floor(Math.random() * colors.length)]
  e.target.src = `data:image/svg+xml,${encodeURIComponent(`<svg width="200" height="120" xmlns="http://www.w3.org/2000/svg"><rect width="200" height="120" fill="${randomColor}"/><text x="50%" y="50%" font-size="20" fill="#fff" text-anchor="middle" dy=".3em">课程</text></svg>`)}`
}

const loadCourses = async () => {
  loading.value = true
  try {
    const res = await api.get('/api/enrollments/my', { 
      params: { page: page.value, size: size.value } 
    })
    if (res.code === 200) {
      courses.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCourses()
})
</script>

<style scoped>
.my-courses-page h1 {
  margin-bottom: 24px;
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  min-height: 200px;
}

.course-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.course-cover {
  position: relative;
  height: 160px;
}

.course-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.progress-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(0,0,0,0.7);
  color: #fff;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 13px;
}

.course-info {
  padding: 16px;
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

.course-actions {
  padding: 0 16px 16px;
  display: flex;
  gap: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
