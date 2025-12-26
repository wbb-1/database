<template>
  <div class="course-audit-page">
    <h1>课程审核</h1>

    <el-table :data="courses" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="课程名称" min-width="200" />
      <el-table-column prop="teacherName" label="讲师" width="100" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="160" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="previewCourse(row)">预览</el-button>
          <el-button size="small" type="success" @click="handleAudit(row, true)">通过</el-button>
          <el-button size="small" type="danger" @click="handleAudit(row, false)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && courses.length === 0" description="暂无待审核课程" />

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadCourses"
      />
    </div>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="400px">
      <el-input v-model="rejectComment" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const loading = ref(false)
const courses = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const rejectDialogVisible = ref(false)
const rejectComment = ref('')
const currentCourse = ref(null)

const loadCourses = async () => {
  loading.value = true
  try {
    const res = await api.get('/api/courses/pending', {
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

const previewCourse = (course) => {
  window.open(`/course/${course.id}`, '_blank')
}

const handleAudit = async (course, approved) => {
  if (approved) {
    try {
      await ElMessageBox.confirm('确定通过该课程的审核？', '提示', { type: 'warning' })
      const res = await api.post(`/api/courses/${course.id}/audit`, null, {
        params: { approved: true }
      })
      if (res.code === 200) {
        ElMessage.success('已通过')
        loadCourses()
      }
    } catch (e) {
      // 取消操作
    }
  } else {
    currentCourse.value = course
    rejectComment.value = ''
    rejectDialogVisible.value = true
  }
}

const confirmReject = async () => {
  try {
    const res = await api.post(`/api/courses/${currentCourse.value.id}/audit`, null, {
      params: { approved: false, comment: rejectComment.value }
    })
    if (res.code === 200) {
      ElMessage.success('已拒绝')
      rejectDialogVisible.value = false
      loadCourses()
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadCourses()
})
</script>

<style scoped>
.course-audit-page {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.course-audit-page h1 {
  margin-bottom: 20px;
  font-size: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
