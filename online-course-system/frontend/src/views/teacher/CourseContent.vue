<template>
  <div class="course-content-page">
    <div class="page-header">
      <el-button @click="router.back()"><el-icon><Back /></el-icon>返回</el-button>
      <h1>{{ course.title }} - 内容管理</h1>
    </div>

    <div class="content-layout">
      <div class="chapter-panel">
        <div class="panel-header">
          <h3>章节目录</h3>
          <el-button type="primary" size="small" @click="showChapterDialog()">
            <el-icon><Plus /></el-icon>添加章节
          </el-button>
        </div>
        
        <div class="chapter-list" v-loading="loading">
          <div v-for="chapter in chapters" :key="chapter.id" class="chapter-item">
            <div class="chapter-header" @click="selectChapter(chapter)">
              <el-icon><Folder /></el-icon>
              <span class="chapter-title">{{ chapter.title }}</span>
              <span class="lesson-count">{{ chapter.lessons?.length || 0 }} 课时</span>
              <el-dropdown @command="handleChapterCommand($event, chapter)">
                <el-button text size="small"><el-icon><More /></el-icon></el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="edit">编辑</el-dropdown-item>
                    <el-dropdown-item command="delete">删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            <div class="lesson-list" v-if="selectedChapter?.id === chapter.id">
              <div v-for="lesson in chapter.lessons" :key="lesson.id" class="lesson-item">
                <el-icon v-if="lesson.resourceType === 'VIDEO'"><VideoPlay /></el-icon>
                <el-icon v-else><Document /></el-icon>
                <span>{{ lesson.title }}</span>
                <el-dropdown @command="handleLessonCommand($event, lesson)">
                  <el-button text size="small"><el-icon><More /></el-icon></el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="edit">编辑</el-dropdown-item>
                      <el-dropdown-item command="delete">删除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              <el-button text type="primary" @click="showLessonDialog()">
                <el-icon><Plus /></el-icon>添加课时
              </el-button>
            </div>
          </div>
          <el-empty v-if="!loading && chapters.length === 0" description="暂无章节" />
        </div>
      </div>
    </div>

    <!-- 章节对话框 -->
    <el-dialog v-model="chapterDialogVisible" :title="chapterForm.id ? '编辑章节' : '添加章节'" width="500px">
      <el-form :model="chapterForm" label-width="80px">
        <el-form-item label="章节标题">
          <el-input v-model="chapterForm.title" placeholder="请输入章节标题" />
        </el-form-item>
        <el-form-item label="章节描述">
          <el-input v-model="chapterForm.description" type="textarea" :rows="3" placeholder="请输入章节描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="chapterDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveChapter">保存</el-button>
      </template>
    </el-dialog>

    <!-- 课时对话框 -->
    <el-dialog v-model="lessonDialogVisible" :title="lessonForm.id ? '编辑课时' : '添加课时'" width="600px">
      <el-form :model="lessonForm" label-width="80px">
        <el-form-item label="课时标题">
          <el-input v-model="lessonForm.title" placeholder="请输入课时标题" />
        </el-form-item>
        <el-form-item label="资源类型">
          <el-select v-model="lessonForm.resourceType" style="width: 100%">
            <el-option label="视频" value="VIDEO" />
            <el-option label="文档" value="DOC" />
            <el-option label="PDF" value="PDF" />
            <el-option label="PPT" value="PPT" />
          </el-select>
        </el-form-item>
        <el-form-item label="资源地址">
          <el-tabs v-model="uploadTab" type="card">
            <el-tab-pane label="URL链接" name="url">
              <el-input v-model="lessonForm.resourceUrl" placeholder="请输入资源URL" />
            </el-tab-pane>
            <el-tab-pane label="文件上传" name="upload">
              <el-upload
                ref="uploadRef"
                :action="`/api/files/upload`"
                :headers="{ Authorization: `Bearer ${userStore.token}` }"
                :before-upload="beforeUpload"
                :on-success="handleUploadSuccess"
                :on-error="handleUploadError"
                :show-file-list="false"
                :auto-upload="true"
                drag
              >
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                  将文件拖到此处，或<em>点击上传</em>
                </div>
                <template #tip>
                  <div class="el-upload__tip">
                    支持视频(mp4,avi,mov)、文档(pdf,doc,docx)、演示文稿(ppt,pptx)等格式，文件大小不超过100MB
                  </div>
                </template>
              </el-upload>
              <div v-if="uploadProgress > 0 && uploadProgress < 100" class="upload-progress">
                <el-progress :percentage="uploadProgress" />
              </div>
              <div v-if="lessonForm.resourceUrl" class="uploaded-file">
                <el-icon><Document /></el-icon>
                <span>{{ getFileName(lessonForm.resourceUrl) }}</span>
                <el-button type="text" @click="lessonForm.resourceUrl = ''">删除</el-button>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-form-item>
        <el-form-item label="时长(秒)" v-if="lessonForm.resourceType === 'VIDEO'">
          <el-input-number v-model="lessonForm.duration" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="lessonDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveLesson">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const courseId = route.params.id

const loading = ref(true)
const course = ref({})
const chapters = ref([])
const selectedChapter = ref(null)

const chapterDialogVisible = ref(false)
const lessonDialogVisible = ref(false)
const uploadTab = ref('url')
const uploadProgress = ref(0)

const chapterForm = reactive({ id: null, title: '', description: '' })
const lessonForm = reactive({ id: null, title: '', resourceType: 'VIDEO', resourceUrl: '', duration: 0 })

const loadData = async () => {
  try {
    const res = await api.get(`/api/courses/${courseId}`)
    if (res.code === 200) {
      course.value = res.data.course
      chapters.value = res.data.chapters || []
    }
  } catch (e) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const selectChapter = (chapter) => {
  selectedChapter.value = selectedChapter.value?.id === chapter.id ? null : chapter
}

const showChapterDialog = (chapter = null) => {
  if (chapter) {
    chapterForm.id = chapter.id
    chapterForm.title = chapter.title
    chapterForm.description = chapter.description
  } else {
    chapterForm.id = null
    chapterForm.title = ''
    chapterForm.description = ''
  }
  chapterDialogVisible.value = true
}

const showLessonDialog = (lesson = null) => {
  if (lesson) {
    lessonForm.id = lesson.id
    lessonForm.title = lesson.title
    lessonForm.resourceType = lesson.resourceType
    lessonForm.resourceUrl = lesson.resourceUrl
    lessonForm.duration = lesson.duration
  } else {
    lessonForm.id = null
    lessonForm.title = ''
    lessonForm.resourceType = 'VIDEO'
    lessonForm.resourceUrl = ''
    lessonForm.duration = 0
  }
  lessonDialogVisible.value = true
}

const saveChapter = async () => {
  if (!chapterForm.title) {
    ElMessage.warning('请输入章节标题')
    return
  }
  try {
    if (chapterForm.id) {
      await api.put(`/api/chapters/${chapterForm.id}`, null, {
        params: { title: chapterForm.title, description: chapterForm.description }
      })
    } else {
      await api.post('/api/chapters', null, {
        params: { courseId, title: chapterForm.title, description: chapterForm.description }
      })
    }
    ElMessage.success('保存成功')
    chapterDialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const saveLesson = async () => {
  if (!lessonForm.title || !lessonForm.resourceUrl) {
    ElMessage.warning('请填写完整信息')
    return
  }
  try {
    if (lessonForm.id) {
      await api.put(`/api/lessons/${lessonForm.id}`, null, { params: lessonForm })
    } else {
      await api.post('/api/lessons', null, {
        params: { ...lessonForm, chapterId: selectedChapter.value.id, courseId }
      })
    }
    ElMessage.success('保存成功')
    lessonDialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const handleChapterCommand = async (command, chapter) => {
  if (command === 'edit') {
    showChapterDialog(chapter)
  } else if (command === 'delete') {
    await ElMessageBox.confirm('确定删除该章节？', '提示', { type: 'warning' })
    await api.delete(`/api/chapters/${chapter.id}`)
    ElMessage.success('删除成功')
    loadData()
  }
}

const handleLessonCommand = async (command, lesson) => {
  if (command === 'edit') {
    showLessonDialog(lesson)
  } else if (command === 'delete') {
    await ElMessageBox.confirm('确定删除该课时？', '提示', { type: 'warning' })
    await api.delete(`/api/lessons/${lesson.id}`)
    ElMessage.success('删除成功')
    loadData()
  }
}

const beforeUpload = (file) => {
  const allowedTypes = {
    'VIDEO': ['video/mp4', 'video/avi', 'video/mov', 'video/wmv'],
    'DOC': ['application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'text/plain'],
    'PDF': ['application/pdf'],
    'PPT': ['application/vnd.ms-powerpoint', 'application/vnd.openxmlformats-officedocument.presentationml.presentation']
  }
  
  const maxSize = 100 * 1024 * 1024 // 100MB
  
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过100MB')
    return false
  }
  
  const resourceType = lessonForm.resourceType
  if (allowedTypes[resourceType] && !allowedTypes[resourceType].includes(file.type)) {
    ElMessage.error(`请上传${resourceType}格式的文件`)
    return false
  }
  
  uploadProgress.value = 0
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    lessonForm.resourceUrl = response.data.url
    uploadProgress.value = 100
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  uploadProgress.value = 0
  ElMessage.error('文件上传失败')
}

const getFileName = (url) => {
  if (!url) return ''
  return url.split('/').pop() || url
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.course-content-page {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  min-height: calc(100vh - 140px);
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 20px;
  margin: 0;
}

.chapter-panel {
  border: 1px solid #eee;
  border-radius: 8px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #eee;
}

.panel-header h3 {
  margin: 0;
  font-size: 16px;
}

.chapter-list {
  padding: 12px;
  min-height: 300px;
}

.chapter-item {
  margin-bottom: 8px;
}

.chapter-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  cursor: pointer;
}

.chapter-title {
  flex: 1;
  font-weight: 500;
}

.lesson-count {
  font-size: 12px;
  color: #999;
}

.lesson-list {
  padding: 8px 8px 8px 32px;
}

.lesson-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 4px;
}

.lesson-item:hover {
  background: #f5f7fa;
}

.lesson-item span {
  flex: 1;
}
</style>
