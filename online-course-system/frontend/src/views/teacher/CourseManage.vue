<template>
  <div class="course-manage-page">
    <div class="page-header">
      <h1>课程管理</h1>
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>创建课程
      </el-button>
    </div>

    <div class="filter-bar">
      <el-radio-group v-model="filterStatus" @change="loadCourses">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="PUBLISHED">已发布</el-radio-button>
        <el-radio-button value="PENDING">待审核</el-radio-button>
        <el-radio-button value="REJECTED">已拒绝</el-radio-button>
      </el-radio-group>
    </div>

    <el-table :data="courses" v-loading="loading" class="course-table">
      <el-table-column prop="title" label="课程名称" min-width="200" />
      <el-table-column prop="categoryName" label="分类" width="120" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="enrollCount" label="学员数" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="router.push(`/teacher/course/${row.id}/edit`)">编辑</el-button>
          <el-button size="small" type="primary" @click="router.push(`/teacher/course/${row.id}/content`)">内容</el-button>
          <el-button size="small" @click="router.push(`/teacher/course/${row.id}/students`)">学员</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadCourses"
      />
    </div>

    <!-- 创建课程对话框 -->
    <el-dialog v-model="showCreateDialog" title="创建课程" width="600px">
      <el-form :model="courseForm" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="课程名称" prop="title">
          <el-input v-model="courseForm.title" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程分类" prop="categoryId">
          <el-select v-model="courseForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程价格" prop="price">
          <el-input-number v-model="courseForm.price" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-input v-model="courseForm.description" type="textarea" :rows="4" placeholder="请输入课程描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const loading = ref(false)
const creating = ref(false)

const filterStatus = ref('')
const courses = ref([])
const categories = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const showCreateDialog = ref(false)
const formRef = ref()

const courseForm = reactive({
  title: '',
  categoryId: null,
  price: 0,
  description: ''
})

const rules = {
  title: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择课程分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入课程价格', trigger: 'blur' }],
  description: [{ required: true, message: '请输入课程描述', trigger: 'blur' }]
}

const loadCategories = async () => {
  try {
    const res = await api.get('/api/categories')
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
    const res = await api.get('/api/courses/my', {
      params: { status: filterStatus.value, page: page.value, size: size.value }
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

const handleCreate = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  creating.value = true
  try {
    const res = await api.post('/api/courses', courseForm)
    if (res.code === 200) {
      ElMessage.success('课程创建成功，请添加课程内容后提交审核')
      showCreateDialog.value = false
      router.push(`/teacher/course/${res.data}/content`)
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('创建失败')
  } finally {
    creating.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该课程吗？', '提示', { type: 'warning' })
    const res = await api.delete(`/api/courses/${row.id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadCourses()
    }
  } catch (e) {
    // 取消删除
  }
}

const getStatusType = (status) => {
  const map = { DRAFT: 'info', PENDING: 'warning', PUBLISHED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { DRAFT: '草稿', PENDING: '待审核', PUBLISHED: '已发布', REJECTED: '已拒绝' }
  return map[status] || status
}

onMounted(() => {
  loadCategories()
  loadCourses()
})
</script>

<style scoped>
.course-manage-page {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  font-size: 20px;
  margin: 0;
}

.filter-bar {
  margin-bottom: 20px;
}

.course-table {
  margin-bottom: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
}
</style>
