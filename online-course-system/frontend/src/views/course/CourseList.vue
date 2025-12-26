<template>
  <div class="course-list-page">
    <div class="page-header">
      <h1>课程中心</h1>
    </div>
    
    <!-- 筛选区 -->
    <div class="filter-section card">
      <div class="filter-row">
        <span class="filter-label">课程分类：</span>
        <el-radio-group v-model="filters.categoryId" @change="loadCourses">
          <el-radio-button :value="null">全部</el-radio-button>
          <el-radio-button v-for="cat in categories" :key="cat.id" :value="cat.id">
            {{ cat.name }}
          </el-radio-button>
        </el-radio-group>
      </div>
      <div class="search-row">
        <el-input 
          v-model="filters.keyword" 
          placeholder="搜索课程名称" 
          clearable
          @keyup.enter="loadCourses"
          style="width: 300px"
        >
          <template #append>
            <el-button @click="loadCourses">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 课程列表 -->
    <div class="courses-grid" v-loading="loading">
      <div 
        v-for="course in courses" 
        :key="course.id" 
        class="course-card"
        @click="router.push(`/course/${course.id}`)"
      >
        <div class="course-cover">
          <img 
            :src="getCoverImage(course.title, course.coverImage)" 
            :alt="course.title" 
            @error="handleImageError"
          />
        </div>
        <div class="course-info">
          <h3 class="course-title">{{ course.title }}</h3>
          <p class="course-desc">{{ course.description }}</p>
          <div class="course-teacher">
            <el-icon><User /></el-icon>
            <span>{{ course.teacherName }}</span>
          </div>
          <div class="course-meta">
            <span class="course-price" v-if="course.price > 0">¥{{ course.price }}</span>
            <span class="course-price free" v-else>免费</span>
            <span class="course-stats">
              <el-icon><User /></el-icon>{{ course.enrollCount }}人学习
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && courses.length === 0" description="暂无课程" />

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="total"
        :page-sizes="[8, 12, 16, 24]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadCourses"
        @current-change="loadCourses"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const categories = ref([])
const courses = ref([])
const total = ref(0)

const filters = reactive({
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : null,
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 12
})

const loadCategories = async () => {
  try {
    const res = await api.get('/api/public/categories')
    if (res.code === 200) {
      categories.value = res.data
    }
  } catch (e) {
    console.error(e)
  }
}

const loadCourses = async () => {
  loading.value = true
  try {
    const res = await api.get('/api/public/courses', {
      params: {
        categoryId: filters.categoryId,
        keyword: filters.keyword,
        page: pagination.page,
        size: pagination.size
      }
    })
    if (res.code === 200) {
      courses.value = res.data.records
      total.value = res.data.total
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const getCoverImage = (title, coverImage) => {
  // 根据课程标题映射本地图片
  const imageMap = {
    'Vue3前端开发实战': '/images/vue.png',
    'Java从入门到精通': '/images/java.png', 
    'MySQL数据库设计与优化': '/images/mysql.png'
  }
  
  // 优先使用标题映射的图片，其次使用coverImage，最后使用默认图片
  return imageMap[title] || coverImage || 'https://via.placeholder.com/400x240?text=课程封面'
}

const handleImageError = (event) => {
  event.target.src = 'https://via.placeholder.com/400x240/f0f0f0/999999?text=课程封面'
}

onMounted(() => {
  loadCategories()
  loadCourses()
})
</script>

<style scoped>
.course-list-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 28px;
  color: #333;
}

.filter-section {
  margin-bottom: 24px;
}

.filter-row {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.filter-label {
  color: #666;
  margin-right: 16px;
  white-space: nowrap;
}

.search-row {
  display: flex;
  align-items: center;
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  min-height: 200px;
}

.course-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.course-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}

.course-cover {
  height: 160px;
  overflow: hidden;
  background: #f5f5f5;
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

.course-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  height: 36px;
}

.course-teacher {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #666;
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

.course-price.free {
  color: #67c23a;
}

.course-stats {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
