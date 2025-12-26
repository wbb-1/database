<template>
  <div class="teacher-audit-page">
    <h1>教师审核</h1>

    <el-table :data="teachers" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="realName" label="姓名" width="100" />
      <el-table-column prop="email" label="邮箱" width="180" />
      <el-table-column prop="qualification" label="资质证明" min-width="200">
        <template #default="{ row }">
          <el-tooltip :content="row.qualification" placement="top">
            <span class="qualification-text">{{ row.qualification || '-' }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="160" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" type="success" @click="handleAudit(row, true)">通过</el-button>
          <el-button size="small" type="danger" @click="handleAudit(row, false)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && teachers.length === 0" description="暂无待审核教师" />

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadTeachers"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const loading = ref(false)
const teachers = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const loadTeachers = async () => {
  loading.value = true
  try {
    const res = await api.get('/api/users/teachers/pending', {
      params: { page: page.value, size: size.value }
    })
    if (res.code === 200) {
      teachers.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAudit = async (teacher, approved) => {
  const action = approved ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定${action}该教师的认证申请？`, '提示', { type: 'warning' })
    const res = await api.post(`/api/users/teachers/${teacher.id}/approve`, null, {
      params: { approved }
    })
    if (res.code === 200) {
      ElMessage.success(`已${action}`)
      loadTeachers()
    }
  } catch (e) {
    // 取消操作
  }
}

onMounted(() => {
  loadTeachers()
})
</script>

<style scoped>
.teacher-audit-page {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.teacher-audit-page h1 {
  margin-bottom: 20px;
  font-size: 20px;
}

.qualification-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
