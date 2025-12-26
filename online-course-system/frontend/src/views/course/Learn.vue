<template>
  <div class="learn-page">
    <div class="learn-header">
      <el-button text @click="router.back()">
        <el-icon><Back /></el-icon>返回
      </el-button>
      <h2>{{ course.title }}</h2>
      <div class="progress-info">
        学习进度：{{ progress }}%
      </div>
    </div>
    
    <div class="learn-content">
      <div class="video-area">
        <div class="video-player" v-if="currentLesson">
          <div class="video-placeholder" v-if="currentLesson.resourceType === 'VIDEO'">
            <el-icon size="80" color="#409eff"><VideoPlay /></el-icon>
            <p>{{ currentLesson.title }}</p>
            <p class="video-url">视频地址: {{ currentLesson.resourceUrl }}</p>
            <el-button type="primary" @click="markComplete">标记为已学习</el-button>
          </div>
          <div class="doc-viewer" v-else>
            <el-icon size="60" color="#409eff"><Document /></el-icon>
            <p>{{ currentLesson.title }}</p>
            <el-button type="primary" @click="downloadResource">下载资料</el-button>
            <el-button @click="markComplete">标记为已学习</el-button>
          </div>
        </div>
        <el-empty v-else description="请选择课时" />
      </div>
      
      <div class="chapter-sidebar">
        <h3>课程目录</h3>
        <el-scrollbar height="calc(100vh - 200px)">
          <div class="chapter-list">
            <div v-for="chapter in chapters" :key="chapter.id" class="chapter-item">
              <div class="chapter-header">
                <el-icon><Folder /></el-icon>
                {{ chapter.title }}
              </div>
              <div class="lesson-list">
                <div 
                  v-for="lesson in chapter.lessons" 
                  :key="lesson.id" 
                  class="lesson-item"
                  :class="{ active: currentLesson?.id === lesson.id, completed: lesson.completed }"
                  @click="selectLesson(lesson)"
                >
                  <el-icon v-if="lesson.resourceType === 'VIDEO'"><VideoPlay /></el-icon>
                  <el-icon v-else><Document /></el-icon>
                  <span class="lesson-title">{{ lesson.title }}</span>
                  <el-icon v-if="lesson.completed" class="check-icon"><CircleCheck /></el-icon>
                </div>
              </div>
            </div>
          </div>
        </el-scrollbar>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()

const courseId = route.params.courseId
const course = ref({})
const chapters = ref([])
const currentLesson = ref(null)

const progress = computed(() => {
  const allLessons = chapters.value.flatMap(c => c.lessons || [])
  if (allLessons.length === 0) return 0
  const completed = allLessons.filter(l => l.completed).length
  return Math.round(completed * 100 / allLessons.length)
})

const loadCourse = async () => {
  try {
    const res = await api.get(`/api/courses/${courseId}`)
    if (res.code === 200) {
      course.value = res.data.course
      chapters.value = res.data.chapters || []
      
      // 自动选择课时
      const lessonId = route.query.lesson
      if (lessonId) {
        for (const chapter of chapters.value) {
          const lesson = chapter.lessons?.find(l => l.id == lessonId)
          if (lesson) {
            currentLesson.value = lesson
            break
          }
        }
      } else {
        // 选择第一个未完成的课时
        for (const chapter of chapters.value) {
          const lesson = chapter.lessons?.find(l => !l.completed)
          if (lesson) {
            currentLesson.value = lesson
            break
          }
        }
        // 如果都完成了，选第一个
        if (!currentLesson.value && chapters.value.length > 0 && chapters.value[0].lessons?.length > 0) {
          currentLesson.value = chapters.value[0].lessons[0]
        }
      }
    }
  } catch (e) {
    ElMessage.error('加载课程失败')
  }
}

const selectLesson = (lesson) => {
  currentLesson.value = lesson
}

const markComplete = async () => {
  if (!currentLesson.value) return
  
  try {
    await api.post('/api/progress/update', null, {
      params: {
        lessonId: currentLesson.value.id,
        position: 0,
        completed: true
      }
    })
    currentLesson.value.completed = true
    ElMessage.success('已标记为完成')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const downloadResource = () => {
  if (currentLesson.value?.resourceUrl) {
    window.open(currentLesson.value.resourceUrl, '_blank')
  }
}

onMounted(() => {
  loadCourse()
})
</script>

<style scoped>
.learn-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #1a1a2e;
}

.learn-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 12px 20px;
  background: #16213e;
  color: #fff;
}

.learn-header h2 {
  flex: 1;
  font-size: 18px;
  margin: 0;
}

.progress-info {
  font-size: 14px;
  color: #67c23a;
}

.learn-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.video-area {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #000;
}

.video-player {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.video-placeholder,
.doc-viewer {
  text-align: center;
  color: #fff;
}

.video-placeholder p,
.doc-viewer p {
  margin: 20px 0;
  font-size: 18px;
}

.video-url {
  font-size: 12px !important;
  color: #999;
}

.chapter-sidebar {
  width: 320px;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.chapter-sidebar h3 {
  padding: 16px;
  margin: 0;
  border-bottom: 1px solid #eee;
  font-size: 16px;
}

.chapter-list {
  padding: 8px;
}

.chapter-item {
  margin-bottom: 8px;
}

.chapter-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  font-weight: 600;
  color: #333;
  background: #f5f7fa;
  border-radius: 6px;
}

.lesson-list {
  padding: 4px 0 4px 20px;
}

.lesson-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
  color: #666;
  transition: all 0.2s;
}

.lesson-item:hover {
  background: #f5f7fa;
}

.lesson-item.active {
  background: #ecf5ff;
  color: #409eff;
}

.lesson-item.completed {
  color: #67c23a;
}

.lesson-title {
  flex: 1;
  font-size: 14px;
}

.check-icon {
  color: #67c23a;
}
</style>
