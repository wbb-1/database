<template>
  <div class="student-list-page">
    <div class="page-header">
      <el-button @click="router.back()"><el-icon><Back /></el-icon>返回</el-button>
      <h1>学员管理</h1>
    </div>

    <el-table :data="students" v-loading="loading">
      <el-table-column prop="studentId" label="学员ID" width="100" />
      <el-table-column prop="progress" label="学习进度" width="200">
        <template #default="{ row }">
          <el-progress :percentage="row.progress || 0" :stroke-width="10" />
        </template>
      </el-table-column>
      <el-table-column prop="enrollTime" label="报名时间" width="180" />
      <el-table-column prop="completeTime" label="完成时间" width="180">
        <template #default="{ row }">
          {{ row.completeTime || '-' }}
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && students.length === 0" description="暂无学员" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const courseId = route.params.id

const loading = ref(false)
const students = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.get(`/api/enrollments/course/${courseId}`)
    if (res.code === 200) {
      students.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.student-list-page {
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
</style>
