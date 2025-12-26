<template>
  <div class="course-edit-page">
    <div class="page-header">
      <el-button @click="router.back()"><el-icon><Back /></el-icon>返回</el-button>
      <h1>编辑课程</h1>
    </div>

    <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="edit-form" v-loading="loading">
      <el-form-item label="课程名称" prop="title">
        <el-input v-model="form.title" placeholder="请输入课程名称" />
      </el-form-item>
      <el-form-item label="课程分类" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="课程价格" prop="price">
        <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 200px" />
      </el-form-item>
      <el-form-item label="封面图片">
        <el-upload
          class="cover-uploader"
          action="/api/files/upload/image"
          :headers="{ Authorization: `Bearer ${token}` }"
          :show-file-list="false"
          :on-success="handleCoverSuccess"
        >
          <img v-if="form.coverImage" :src="form.coverImage" class="cover-preview" />
          <el-icon v-else class="cover-icon"><Plus /></el-icon>
        </el-upload>
      </el-form-item>
      <el-form-item label="课程描述" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="6" placeholder="请输入课程描述" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
        <el-button @click="router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const courseId = route.params.id

const loading = ref(true)
const saving = ref(false)
const formRef = ref()
const token = localStorage.getItem('token')

const categories = ref([])
const form = reactive({
  title: '',
  categoryId: null,
  price: 0,
  coverImage: '',
  description: ''
})

const rules = {
  title: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择课程分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入课程价格', trigger: 'blur' }],
  description: [{ required: true, message: '请输入课程描述', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const [catRes, courseRes] = await Promise.all([
      api.get('/api/categories'),
      api.get(`/api/courses/${courseId}`)
    ])
    
    if (catRes.code === 200) {
      categories.value = catRes.data
    }
    if (courseRes.code === 200) {
      const course = courseRes.data.course
      form.title = course.title
      form.categoryId = course.categoryId
      form.price = course.price
      form.coverImage = course.coverImage
      form.description = course.description
    }
  } catch (e) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleCoverSuccess = (res) => {
  if (res.code === 200) {
    form.coverImage = res.data
  } else {
    ElMessage.error('上传失败')
  }
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res = await api.put(`/api/courses/${courseId}`, form)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      router.back()
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.course-edit-page {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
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

.edit-form {
  max-width: 800px;
}

.cover-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  width: 200px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>
