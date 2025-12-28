<template>
  <div class="course-detail-page" v-loading="loading">
    <div class="course-header">
      <div class="header-content">
        <div class="course-cover">
          <img :src="getCoverImage(course.title, course.coverImage)" :alt="course.title" @error="handleImageError"/>
        </div>
        <div class="course-info">
          <el-tag v-if="course.categoryName">{{ course.categoryName }}</el-tag>
          <h1>{{ course.title }}</h1>
          <p class="description">{{ course.description }}</p>
          <div class="meta-info">
            <span><el-icon><User /></el-icon>讲师：{{ course.teacherName }}</span>
            <span><el-icon><View /></el-icon>{{ course.viewCount }} 次浏览</span>
            <span><el-icon><UserFilled /></el-icon>{{ course.enrollCount }} 人学习</span>
          </div>
          <div class="price-area">
            <span class="price" v-if="course.price > 0">¥{{ course.price }}</span>
            <span class="price free" v-else>免费</span>
          </div>
          <div class="action-area">
            <template v-if="enrolled">
              <el-button type="primary" size="large" @click="goLearn">
                <el-icon><VideoPlay /></el-icon>继续学习
              </el-button>
            </template>
            <template v-else>
              <el-button type="primary" size="large" @click="handleEnroll" :loading="enrolling">
                <el-icon><ShoppingCart /></el-icon>立即报名
              </el-button>
            </template>
          </div>
        </div>
      </div>
    </div>

    <div class="course-body">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="课程目录" name="chapters">
          <div class="chapter-list">
            <el-collapse v-model="activeChapters">
              <el-collapse-item 
                v-for="chapter in chapters" 
                :key="chapter.id" 
                :name="chapter.id"
              >
                <template #title>
                  <div class="chapter-title">
                    <el-icon><Folder /></el-icon>
                    <span>{{ chapter.title }}</span>
                    <el-tag size="small" type="info">{{ chapter.lessons?.length || 0 }} 课时</el-tag>
                  </div>
                </template>
                <div class="lesson-list">
                  <div 
                    v-for="lesson in chapter.lessons" 
                    :key="lesson.id" 
                    class="lesson-item"
                    @click="handleLessonClick(lesson.id)"
                  >
                    <el-icon v-if="lesson.resourceType === 'VIDEO'"><VideoPlay /></el-icon>
                    <el-icon v-else><Document /></el-icon>
                    <span class="lesson-title">{{ lesson.title }}</span>
                    <span class="lesson-duration" v-if="lesson.duration">
                      {{ formatDuration(lesson.duration) }}
                    </span>
                    <el-icon v-if="lesson.completed" color="#67c23a"><CircleCheck /></el-icon>
                  </div>
                </div>
              </el-collapse-item>
            </el-collapse>
            <el-empty v-if="chapters.length === 0" description="暂无课程内容" />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="讨论区" name="discussions">
          <div class="discussion-section">
            <div class="discussion-actions">
              <el-button type="primary" @click="showPostDialog = true" v-if="enrolled || isTeacher">
                <el-icon><EditPen /></el-icon>发表帖子
              </el-button>
              <el-button v-if="isTeacher" type="warning" @click="showAnnouncementDialog = true">
                <el-icon><Bell /></el-icon>发布公告
              </el-button>
            </div>
            <div class="discussion-list">
              <div v-for="post in discussions" :key="post.id" class="discussion-item">
                <div class="post-header">
                  <span class="post-title" @click="viewPostDetail(post.id)" style="cursor: pointer;">{{ post.title }}</span>
                  <el-tag v-if="post.pinned" size="small" type="danger">置顶</el-tag>
                  <el-tag v-if="post.isAnnouncement" size="small" type="warning">公告</el-tag>
                </div>
                <div class="post-content">{{ post.content }}</div>
                <div class="post-meta">
                  <span>{{ post.replyCount || 0 }} 回复</span>
                  <span>{{ post.viewCount || 0 }} 浏览</span>
                  <div class="post-actions">
                    <el-button 
                      v-if="enrolled || isTeacher" 
                      type="text" 
                      size="small" 
                      @click="showReplyDialogFunc(post)"
                    >
                      回复
                    </el-button>
                    <!-- 教师管理按钮 -->
                    <template v-if="isTeacher">
                      <el-button 
                        type="text" 
                        size="small" 
                        @click="togglePin(post)"
                        :class="{ 'pinned': post.pinned }"
                      >
                        {{ post.pinned ? '取消置顶' : '置顶' }}
                      </el-button>
                      <el-button 
                        type="text" 
                        size="small" 
                        @click="deletePost(post)"
                        style="color: #f56c6c"
                      >
                        删除
                      </el-button>
                    </template>
                  </div>
                </div>
              </div>
              <el-empty v-if="discussions.length === 0" description="暂无讨论" />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 发帖对话框 -->
    <el-dialog v-model="showPostDialog" title="发表帖子" width="500px">
      <el-form :model="postForm">
        <el-form-item label="标题">
          <el-input v-model="postForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="postForm.content" type="textarea" :rows="4" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPostDialog = false">取消</el-button>
        <el-button type="primary" @click="submitPost" :loading="posting">发表</el-button>
      </template>
    </el-dialog>

    <!-- 回复对话框 -->
    <el-dialog v-model="showReplyDialog" title="回复帖子" width="500px">
      <div class="reply-context">
        <h4>{{ currentPost?.title }}</h4>
        <p>{{ currentPost?.content }}</p>
      </div>
      <el-form :model="replyForm">
        <el-form-item label="回复内容">
          <el-input v-model="replyForm.content" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReplyDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReply" :loading="replying">回复</el-button>
      </template>
    </el-dialog>

    <!-- 发布公告对话框 -->
    <el-dialog v-model="showAnnouncementDialog" title="发布公告" width="600px">
      <el-form :model="announcementForm">
        <el-form-item label="公告标题">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告内容">
          <el-input v-model="announcementForm.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAnnouncementDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAnnouncement" :loading="posting">发布公告</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const courseId = route.params.id
const loading = ref(true)
const enrolling = ref(false)
const posting = ref(false)
const replying = ref(false)

const course = ref({})
const chapters = ref([])
const enrolled = ref(false)
const discussions = ref([])

const activeTab = ref('chapters')
const activeChapters = ref([])
const isTeacher = ref(false)
const showPostDialog = ref(false)
const showReplyDialog = ref(false)
const showAnnouncementDialog = ref(false)
const currentPost = ref(null)

const postForm = reactive({
  title: '',
  content: ''
})

const replyForm = reactive({
  content: ''
})

const announcementForm = reactive({
  title: '',
  content: ''
})

const loadCourseDetail = async () => {
  try {
    const res = await api.get(`/api/courses/${courseId}`)
    if (res.code === 200) {
      course.value = res.data.course
      chapters.value = res.data.chapters || []
      enrolled.value = res.data.enrolled || false
      activeChapters.value = chapters.value.map(c => c.id)
    }
  } catch (e) {
    ElMessage.error('加载课程失败')
  } finally {
    loading.value = false
  }
}

const loadDiscussions = async () => {
  try {
    const res = await api.get(`/api/discussions/course/${courseId}`)
    if (res.code === 200) {
      discussions.value = res.data.records || []
    }
  } catch (e) {
    console.error(e)
  }
}

const handleEnroll = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push(`/login?redirect=/course/${courseId}`)
    return
  }
  
  if (!userStore.isStudent) {
    ElMessage.warning('只有学生可以报名课程')
    return
  }

  // 如果课程有费用，跳转到支付页面
  if (course.value.price > 0) {
    router.push(`/payment/${courseId}`)
    return
  }

  // 免费课程直接报名
  enrolling.value = true
  try {
    const res = await api.post(`/api/enrollments/enroll/${courseId}`)
    if (res.code === 200) {
      ElMessage.success('报名成功！')
      enrolled.value = true
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('报名失败')
  } finally {
    enrolling.value = false
  }
}

const handleLessonClick = (lessonId) => {
  if (!enrolled.value) {
    ElMessage.warning('请先报名该课程')
    return
  }
  goLearn(lessonId)
}

const goLearn = (lessonId) => {
  if (lessonId) {
    router.push(`/learn/${courseId}?lesson=${lessonId}`)
  } else {
    router.push(`/learn/${courseId}`)
  }
}

const submitPost = async () => {
  if (!postForm.title || !postForm.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  
  posting.value = true
  try {
    const res = await api.post('/api/discussions', null, {
      params: {
        courseId,
        title: postForm.title,
        content: postForm.content
      }
    })
    if (res.code === 200) {
      ElMessage.success('发表成功')
      showPostDialog.value = false
      postForm.title = ''
      postForm.content = ''
      loadDiscussions()
    }
  } catch (e) {
    ElMessage.error('发表失败')
  } finally {
    posting.value = false
  }
}

const showReplyDialogFunc = (post) => {
  currentPost.value = post
  showReplyDialog.value = true
}

const submitReply = async () => {
  if (!replyForm.content) {
    ElMessage.warning('请填写回复内容')
    return
  }
  
  replying.value = true
  try {
    const res = await api.post(`/api/discussions/${currentPost.value.id}/reply`, null, {
      params: {
        content: replyForm.content
      }
    })
    if (res.code === 200) {
      ElMessage.success('回复成功')
      showReplyDialog.value = false
      replyForm.content = ''
      loadDiscussions()
    }
  } catch (e) {
    ElMessage.error('回复失败')
  } finally {
    replying.value = false
  }
}

const submitAnnouncement = async () => {
  if (!announcementForm.title || !announcementForm.content) {
    ElMessage.warning('请填写公告标题和内容')
    return
  }
  
  posting.value = true
  try {
    const res = await api.post('/api/discussions', null, {
      params: {
        courseId,
        title: announcementForm.title,
        content: announcementForm.content,
        isAnnouncement: true
      }
    })
    if (res.code === 200) {
      ElMessage.success('公告发布成功')
      showAnnouncementDialog.value = false
      announcementForm.title = ''
      announcementForm.content = ''
      loadDiscussions()
    }
  } catch (e) {
    ElMessage.error('公告发布失败')
  } finally {
    posting.value = false
  }
}

const viewPostDetail = async (postId) => {
  try {
    const res = await api.get(`/api/discussions/${postId}`)
    if (res.code === 200) {
      const post = res.data.post
      const replies = res.data.replies || []
      
      ElMessageBox({
        title: post.title,
        message: h('div', { style: 'max-height: 400px; overflow-y: auto;' }, [
          h('div', { style: 'padding: 16px; border-bottom: 1px solid #eee; margin-bottom: 16px;' }, [
            h('p', { style: 'margin: 0; color: #333; line-height: 1.6;' }, post.content),
            h('div', { style: 'margin-top: 8px; font-size: 12px; color: #999;' }, [
              `发布时间: ${post.createTime || ''} | 浏览: ${post.viewCount || 0} 次`
            ])
          ]),
          h('div', [
            h('h4', { style: 'margin: 0 0 12px 0; font-size: 14px; color: #333;' }, `回复 (${replies.length})`),
            ...replies.map(reply => 
              h('div', { 
                style: 'padding: 12px; background: #f8f9fa; border-radius: 6px; margin-bottom: 8px;',
                key: reply.id 
              }, [
                h('div', { style: 'color: #333; line-height: 1.5; margin-bottom: 8px;' }, reply.content),
                h('div', { style: 'font-size: 12px; color: #999;' }, 
                  `${reply.authorName || '匿名用户'} · ${reply.createTime || ''}`
                )
              ])
            )
          ])
        ]),
        showCancelButton: false,
        confirmButtonText: '关闭',
        customStyle: { width: '600px' }
      })
    }
  } catch (e) {
    ElMessage.error('加载帖子详情失败')
  }
}

const getCoverImage = (title, coverImage) => {
  const t = title?.toLowerCase() || ''
  
  // 根据关键词模糊匹配图片
  if (t.includes('vue') || t.includes('前端') || t.includes('软工') || t.includes('软件')) return '/images/vue.png'
  if (t.includes('java')) return '/images/java.png'
  if (t.includes('mysql') || t.includes('数据库')) return '/images/mysql.png'
  if (t.includes('python')) return '/images/python.png'
  
  return coverImage || null
}

const handleImageError = (event) => {
  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  const randomColor = colors[Math.floor(Math.random() * colors.length)]
  event.target.src = `data:image/svg+xml,${encodeURIComponent(`<svg width="400" height="240" xmlns="http://www.w3.org/2000/svg"><rect width="400" height="240" fill="${randomColor}"/><text x="50%" y="50%" font-size="24" fill="#fff" text-anchor="middle" dy=".3em">课程</text></svg>`)}`
}

const formatDuration = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// 教师管理功能
const togglePin = async (post) => {
  try {
    const res = await api.post(`/api/discussions/${post.id}/pin`, null, {
      params: { pinned: !post.pinned }
    })
    if (res.code === 200) {
      post.pinned = !post.pinned
      ElMessage.success(post.pinned ? '置顶成功' : '取消置顶成功')
      loadDiscussions() // 重新加载以更新排序
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const deletePost = async (post) => {
  try {
    await ElMessageBox.confirm('确定删除此帖子？此操作不可撤销', '确认删除', {
      type: 'warning'
    })
    
    const res = await api.delete(`/api/discussions/${post.id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadDiscussions()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadCourseDetail()
  loadDiscussions()
  
  // 检查用户角色
  if (userStore.isTeacher || userStore.isAdmin) {
    isTeacher.value = true
  }
})
</script>

<style scoped>
.course-detail-page {
  max-width: 1200px;
  margin: 0 auto;
}

.course-header {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #1e88e5 100%);
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 24px;
}

.header-content {
  display: flex;
  gap: 40px;
}

.course-cover {
  width: 400px;
  height: 240px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.course-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.course-info {
  flex: 1;
  color: #fff;
}

.course-info h1 {
  font-size: 28px;
  margin: 12px 0;
}

.description {
  font-size: 15px;
  opacity: 0.9;
  margin-bottom: 16px;
  line-height: 1.6;
}

.meta-info {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;
  font-size: 14px;
  opacity: 0.9;
}

.meta-info span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.price-area {
  margin-bottom: 20px;
}

.price {
  font-size: 32px;
  font-weight: 700;
}

.price.free {
  color: #67c23a;
}

.course-body {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.chapter-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.lesson-list {
  padding-left: 24px;
}

.lesson-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
}

.lesson-item:hover {
  background: #f5f7fa;
}

.lesson-title {
  flex: 1;
}

.lesson-duration {
  color: #999;
  font-size: 13px;
}

.discussion-section {
  padding: 16px 0;
}

.discussion-list {
  margin-top: 20px;
}

.discussion-item {
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 12px;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.post-title {
  font-weight: 600;
  color: #333;
}

.post-content {
  color: #666;
  font-size: 14px;
  margin-bottom: 12px;
}

.post-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
}
</style>
