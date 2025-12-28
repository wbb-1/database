<template>
  <div class="home-page">
    <!-- Banner区域 -->
    <section class="banner">
      <div class="banner-content">
        <h1>计算机在线课程管理系统</h1>
        <p>专业的计算机在线教育平台，助力学习成长</p>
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
          <el-icon size="48"><VideoCamera /></el-icon>
          <h3>高清视频</h3>
          <p>专业录制的高清教学视频，随时随地学习</p>
        </div>
        <div class="feature-item">
          <el-icon size="48"><Document /></el-icon>
          <h3>丰富资料</h3>
          <p>配套课件、习题、源码等学习资料</p>
        </div>
        <div class="feature-item">
          <el-icon size="48"><ChatLineRound /></el-icon>
          <h3>互动讨论</h3>
          <p>课程讨论区，师生互动答疑解惑</p>
        </div>
        <div class="feature-item">
          <el-icon size="48"><TrendCharts /></el-icon>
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
  const t = title?.toLowerCase() || ''
  
  // 根据关键词模糊匹配图片
  if (t.includes('vue') || t.includes('前端') || t.includes('软工') || t.includes('软件')) return '/images/vue.png'
  if (t.includes('java')) return '/images/java.png'
  if (t.includes('mysql') || t.includes('数据库')) return '/images/mysql.png'
  if (t.includes('python')) return '/images/python.png'
  
  return coverImage || '/images/default-cover.jpg'
}

const handleImageError = (event) => {
  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  const randomColor = colors[Math.floor(Math.random() * colors.length)]
  event.target.src = `data:image/svg+xml,${encodeURIComponent(`<svg width="200" height="120" xmlns="http://www.w3.org/2000/svg"><rect width="200" height="120" fill="${randomColor}"/><text x="50%" y="50%" font-size="20" fill="#fff" text-anchor="middle" dy=".3em">课程</text></svg>`)}`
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
  padding: 0 20px;
}

/* Banner - 蓝色主题 */
.banner {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #1e88e5 100%);
  border-radius: 16px;
  padding: 80px 60px;
  text-align: center;
  color: #fff;
  margin-bottom: 50px;
  position: relative;
  overflow: hidden;
}

.banner::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 500px;
  height: 500px;
  background: rgba(255,255,255,0.05);
  border-radius: 50%;
}

.banner::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 300px;
  height: 300px;
  background: rgba(255,255,255,0.03);
  border-radius: 50%;
}

.banner-content {
  position: relative;
  z-index: 1;
}

.banner h1 {
  font-size: 44px;
  margin-bottom: 16px;
  font-weight: 600;
  text-shadow: 0 2px 10px rgba(0,0,0,0.2);
}

.banner p {
  font-size: 18px;
  margin-bottom: 32px;
  opacity: 0.9;
}

.banner .el-button {
  padding: 14px 36px;
  font-size: 16px;
  border-radius: 25px;
  background: #fff;
  color: #1e88e5;
  border: none;
  font-weight: 500;
}

.banner .el-button:hover {
  background: rgba(255,255,255,0.9);
  transform: translateY(-2px);
}

/* 统计数据 */
.stats-section {
  margin-bottom: 60px;
  margin-top: -30px;
  position: relative;
  z-index: 2;
}

.stats-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.stat-item {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  text-align: center;
  box-shadow: 0 8px 30px rgba(0,0,0,0.08);
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0,0,0,0.12);
}

.stat-number {
  font-size: 40px;
  font-weight: 700;
  background: linear-gradient(135deg, #1e88e5, #1565c0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}

.stat-label {
  color: #666;
  font-size: 15px;
}

/* 标题样式 */
.section-title {
  font-size: 28px;
  text-align: center;
  margin-bottom: 40px;
  color: #1e3c72;
  font-weight: 600;
  position: relative;
}

.section-title::after {
  content: '';
  display: block;
  width: 60px;
  height: 4px;
  background: linear-gradient(90deg, #1e88e5, #42a5f5);
  margin: 16px auto 0;
  border-radius: 2px;
}

/* 课程分类 */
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
  border-radius: 16px;
  padding: 32px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  border: 2px solid transparent;
}

.category-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 30px rgba(30, 136, 229, 0.15);
  border-color: #1e88e5;
}

.category-card:hover .el-icon {
  color: #1e88e5;
}

.category-card .el-icon {
  color: #64b5f6;
  transition: color 0.3s;
}

.category-card span {
  display: block;
  margin-top: 14px;
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

/* 热门课程 */
.courses-section {
  margin-bottom: 60px;
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 40px;
}

.course-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}

.course-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 40px rgba(0,0,0,0.12);
}

.course-cover {
  height: 160px;
  overflow: hidden;
  position: relative;
}

.course-cover::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, transparent 60%, rgba(0,0,0,0.3));
}

.course-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.course-card:hover .course-cover img {
  transform: scale(1.1);
}

.course-info {
  padding: 18px;
}

.course-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e3c72;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.course-teacher {
  font-size: 13px;
  color: #888;
  margin-bottom: 14px;
}

.course-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.course-price {
  font-size: 20px;
  font-weight: 700;
  color: #e53935;
}

.course-enroll {
  font-size: 12px;
  color: #999;
  background: #f5f5f5;
  padding: 4px 10px;
  border-radius: 12px;
}

.view-more {
  text-align: center;
}

.view-more .el-button {
  padding: 12px 40px;
  border-radius: 25px;
  font-size: 15px;
  border: 2px solid #1e88e5;
  color: #1e88e5;
  background: transparent;
}

.view-more .el-button:hover {
  background: #1e88e5;
  color: #fff;
}

/* 平台特色 */
.features-section {
  margin-bottom: 60px;
  background: linear-gradient(180deg, #f8fafc 0%, #fff 100%);
  padding: 60px 0;
  margin-left: -20px;
  margin-right: -20px;
  padding-left: 20px;
  padding-right: 20px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  max-width: 1360px;
  margin: 0 auto;
}

.feature-item {
  background: #fff;
  border-radius: 16px;
  padding: 40px 24px;
  text-align: center;
  box-shadow: 0 8px 30px rgba(0,0,0,0.06);
  transition: all 0.3s;
  border: 1px solid #eef2f7;
}

.feature-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 40px rgba(30, 136, 229, 0.1);
  border-color: #e3f2fd;
}

.feature-item .el-icon {
  padding: 16px;
  background: linear-gradient(135deg, #e3f2fd, #bbdefb);
  border-radius: 16px;
  color: #1e88e5 !important;
}

.feature-item h3 {
  margin: 20px 0 12px;
  font-size: 18px;
  color: #1e3c72;
  font-weight: 600;
}

.feature-item p {
  font-size: 14px;
  color: #666;
  line-height: 1.7;
}

/* 响应式 */
@media (max-width: 1200px) {
  .courses-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .category-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 900px) {
  .stats-container {
    grid-template-columns: repeat(2, 1fr);
  }
  .courses-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .category-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .banner h1 {
    font-size: 32px;
  }
}

@media (max-width: 600px) {
  .stats-container {
    grid-template-columns: 1fr 1fr;
  }
  .courses-grid {
    grid-template-columns: 1fr;
  }
  .features-grid {
    grid-template-columns: 1fr;
  }
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
