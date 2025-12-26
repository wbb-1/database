<template>
  <div class="home-page">
    <!-- Banner区域 -->
    <section class="banner">
      <div class="banner-content">
        <h1>在线课程管理系统</h1>
        <p>专业的在线教育平台，助力学习成长</p>
        <el-button type="primary" size="large" @click="router.push('/courses')">
          浏览课程
        </el-button>
      </div>
    </section>

    <!-- 数据统计 -->
    <section class="stats-section">
      <div class="stats-container">
        <div class="stat-item">
          <div class="stat-number">1000+</div>
          <div class="stat-label">优质课程</div>
        </div>
        <div class="stat-item">
          <div class="stat-number">50+</div>
          <div class="stat-label">专业讲师</div>
        </div>
        <div class="stat-item">
          <div class="stat-number">10000+</div>
          <div class="stat-label">学员数量</div>
        </div>
        <div class="stat-item">
          <div class="stat-number">98%</div>
          <div class="stat-label">好评率</div>
        </div>
      </div>
    </section>

    <!-- 课程分类 -->
    <section class="category-section">
      <h2 class="section-title">课程分类</h2>
      <div class="category-grid">
        <div 
          v-for="cat in categories" 
          :key="cat.id" 
          class="category-card"
          @click="router.push(`/courses?categoryId=${cat.id}`)"
        >
          <el-icon size="40"><Folder /></el-icon>
          <span>{{ cat.name }}</span>
        </div>
      </div>
    </section>

    <!-- 热门课程 -->
    <section class="courses-section">
      <h2 class="section-title">热门课程</h2>
      <div class="courses-grid">
        <div v-for="course in courses" :key="course.id" class="course-card" @click="router.push(`/course/${course.id}`)">
          <div class="course-cover">
            <img :src="getCoverImage(course.title, course.coverImage)" :alt="course.title" @error="handleImageError"/>
          </div>
          <div class="course-info">
            <h3 class="course-title">{{ course.title }}</h3>
            <p class="course-teacher">{{ course.teacherName }}</p>
            <div class="course-meta">
              <span class="course-price">¥{{ course.price }}</span>
              <span class="course-enroll">{{ course.enrollCount }}人学习</span>
            </div>
          </div>
        </div>
      </div>
      <div class="view-more">
        <el-button @click="router.push('/courses')">查看更多课程</el-button>
      </div>
    </section>

    <!-- 平台特色 -->
    <section class="features-section">
      <h2 class="section-title">平台特色</h2>
      <div class="features-grid">
        <div class="feature-item">
          <el-icon size="48" color="#409eff"><VideoCamera /></el-icon>
          <h3>高清视频</h3>
          <p>专业录制的高清教学视频，随时随地学习</p>
        </div>
        <div class="feature-item">
          <el-icon size="48" color="#67c23a"><Document /></el-icon>
          <h3>丰富资料</h3>
          <p>配套课件、习题、源码等学习资料</p>
        </div>
        <div class="feature-item">
          <el-icon size="48" color="#e6a23c"><ChatLineRound /></el-icon>
          <h3>互动讨论</h3>
          <p>课程讨论区，师生互动答疑解惑</p>
        </div>
        <div class="feature-item">
          <el-icon size="48" color="#f56c6c"><TrendCharts /></el-icon>
          <h3>学习跟踪</h3>
          <p>智能记录学习进度，掌握学习情况</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/utils/api'

const router = useRouter()
const categories = ref([])
const courses = ref([])

const getCoverImage = (title, coverImage) => {
  const imageMap = {
    'Vue3前端开发实战': '/images/vue.png',
    'Java从入门到精通': '/images/java.png', 
    'MySQL数据库设计与优化': '/images/mysql.png'
  }
  return imageMap[title] || coverImage || '/images/default-cover.jpg'
}

const handleImageError = (event) => {
  event.target.src = '/images/default-cover.jpg'
}

onMounted(async () => {
  try {
    const [catRes, courseRes] = await Promise.all([
      api.get('/api/public/categories'),
      api.get('/api/public/courses', { params: { page: 1, size: 8 } })
    ])
    if (catRes.code === 200) {
      categories.value = catRes.data
    }
    if (courseRes.code === 200) {
      courses.value = courseRes.data.records
    }
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 80px 40px;
  text-align: center;
  color: #fff;
  margin-bottom: 40px;
}

.banner h1 {
  font-size: 42px;
  margin-bottom: 16px;
}

.banner p {
  font-size: 18px;
  margin-bottom: 32px;
  opacity: 0.9;
}

.stats-section {
  margin-bottom: 60px;
}

.stats-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-item {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  color: #409eff;
  margin-bottom: 8px;
}

.stat-label {
  color: #666;
  font-size: 16px;
}

.section-title {
  font-size: 28px;
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.category-section {
  margin-bottom: 60px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
}

.category-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.category-card span {
  display: block;
  margin-top: 12px;
  font-size: 16px;
  color: #333;
}

.courses-section {
  margin-bottom: 60px;
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 30px;
}

.course-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.course-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.course-cover {
  height: 160px;
  overflow: hidden;
}

.course-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.course-info {
  padding: 16px;
}

.course-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.course-teacher {
  font-size: 14px;
  color: #999;
  margin-bottom: 12px;
}

.course-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.course-price {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.course-enroll {
  font-size: 12px;
  color: #999;
}

.view-more {
  text-align: center;
}

.features-section {
  margin-bottom: 60px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.feature-item {
  background: #fff;
  border-radius: 12px;
  padding: 40px 24px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.feature-item h3 {
  margin: 16px 0 12px;
  font-size: 18px;
  color: #333;
}

.feature-item p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}
</style>
