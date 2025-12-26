<template>
  <div class="category-manage-page">
    <div class="page-header">
      <h1>分类管理</h1>
      <el-button type="primary" @click="showDialog()">
        <el-icon><Plus /></el-icon>添加分类
      </el-button>
    </div>

    <el-table :data="categories" v-loading="loading" row-key="id">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="showDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '添加分类'" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const loading = ref(false)
const categories = ref([])
const dialogVisible = ref(false)

const form = reactive({
  id: null,
  name: '',
  sortOrder: 0
})

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await api.get('/api/categories')
    if (res.code === 200) {
      categories.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showDialog = (category = null) => {
  if (category) {
    form.id = category.id
    form.name = category.name
    form.sortOrder = category.sortOrder
  } else {
    form.id = null
    form.name = ''
    form.sortOrder = 0
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.name) {
    ElMessage.warning('请输入分类名称')
    return
  }
  try {
    if (form.id) {
      await api.put(`/api/categories/${form.id}`, null, {
        params: { name: form.name, sortOrder: form.sortOrder }
      })
    } else {
      await api.post('/api/categories', null, {
        params: { name: form.name, sortOrder: form.sortOrder }
      })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadCategories()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const handleDelete = async (category) => {
  try {
    await ElMessageBox.confirm('确定删除该分类？', '提示', { type: 'warning' })
    await api.delete(`/api/categories/${category.id}`)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (e) {
    // 取消删除
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.category-manage-page {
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
</style>
