<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <el-button @click="$router.back()">返回</el-button>
            <span style="margin-left: 15px; font-size: 18px;">题目管理 - {{ assignment?.title }}</span>
            <el-tag :type="assignment?.type === 'EXAM' ? 'danger' : 'primary'" style="margin-left: 10px;">
              {{ assignment?.type === 'EXAM' ? '考试' : '作业' }}
            </el-tag>
          </div>
          <el-button type="primary" @click="showAddDialog">添加题目</el-button>
        </div>
      </template>

      <el-table :data="questions" v-loading="loading">
        <el-table-column type="index" width="60" label="序号" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="score" label="分值" width="80" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="editQuestion(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteQuestion(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="!loading && questions.length === 0" description="暂无题目，请添加题目" />

      <div class="total-score">
        总分：{{ totalScore }} / {{ assignment?.totalScore }}
      </div>
    </el-card>

    <!-- 添加/编辑题目对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑题目' : '添加题目'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="题目类型">
          <el-select v-model="form.type" style="width: 100%;">
            <el-option label="单选题" value="CHOICE" />
            <el-option label="多选题" value="MULTI_CHOICE" />
            <el-option label="填空题" value="FILL" />
            <el-option label="简答题" value="SHORT_ANSWER" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="选项" v-if="form.type === 'CHOICE' || form.type === 'MULTI_CHOICE'">
          <div v-for="(opt, index) in options" :key="index" class="option-item">
            <el-input v-model="options[index]" :placeholder="`选项 ${String.fromCharCode(65 + index)}`">
              <template #append>
                <el-button @click="removeOption(index)" :disabled="options.length <= 2">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-input>
          </div>
          <el-button @click="addOption" size="small" style="margin-top: 10px;">添加选项</el-button>
        </el-form-item>
        <el-form-item label="正确答案">
          <el-select v-if="form.type === 'CHOICE'" v-model="form.answer" style="width: 100%;">
            <el-option v-for="(opt, index) in options" :key="index" :label="opt" :value="opt" />
          </el-select>
          <el-checkbox-group v-else-if="form.type === 'MULTI_CHOICE'" v-model="multiAnswers">
            <el-checkbox v-for="(opt, index) in options" :key="index" :label="opt">{{ opt }}</el-checkbox>
          </el-checkbox-group>
          <el-input v-else v-model="form.answer" :type="form.type === 'SHORT_ANSWER' ? 'textarea' : 'text'" />
        </el-form-item>
        <el-form-item label="分值">
          <el-input-number v-model="form.score" :min="1" :max="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveQuestion" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import api from '@/utils/api'

const route = useRoute()
const assignmentId = route.params.id

const loading = ref(false)
const saving = ref(false)
const assignment = ref(null)
const questions = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)

const form = ref({
  type: 'CHOICE',
  content: '',
  answer: '',
  score: 10
})
const options = ref(['', '', '', ''])
const multiAnswers = ref([])

const totalScore = computed(() => questions.value.reduce((sum, q) => sum + q.score, 0))

const getTypeName = (type) => {
  const types = { CHOICE: '单选题', MULTI_CHOICE: '多选题', FILL: '填空题', SHORT_ANSWER: '简答题' }
  return types[type] || type
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await api.get(`/api/assignments/${assignmentId}`)
    if (res.code === 200) {
      assignment.value = res.data.assignment
      questions.value = res.data.questions || []
    }
  } catch (e) {
    console.error(e)
    // 添加测试数据
    assignment.value = {
      id: assignmentId,
      title: 'JavaScript基础练习',
      type: 'HOMEWORK',
      totalScore: 100
    }
    questions.value = [
      {
        id: 1,
        type: 'CHOICE',
        content: '以下哪个是JavaScript的数据类型？',
        options: JSON.stringify(['string', 'number', 'boolean', 'all of the above']),
        answer: 'all of the above',
        score: 20
      },
      {
        id: 2,
        type: 'FILL',
        content: 'JavaScript中声明变量使用关键字______',
        answer: 'var/let/const',
        score: 15
      },
      {
        id: 3,
        type: 'SHORT_ANSWER',
        content: '请简述JavaScript闭包的概念及作用',
        answer: '闭包是指函数能够访问其外部作用域的变量，即使外部函数已经执行完毕',
        score: 25
      }
    ]
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  isEdit.value = false
  editingId.value = null
  form.value = { type: 'CHOICE', content: '', answer: '', score: 10 }
  options.value = ['', '', '', '']
  multiAnswers.value = []
  dialogVisible.value = true
}

const editQuestion = (row) => {
  isEdit.value = true
  editingId.value = row.id
  form.value = { ...row }
  if (row.options) {
    try {
      options.value = JSON.parse(row.options)
    } catch {
      options.value = row.options.split(',')
    }
  }
  if (row.type === 'MULTI_CHOICE' && row.answer) {
    try {
      multiAnswers.value = JSON.parse(row.answer)
    } catch {
      multiAnswers.value = row.answer.split(',')
    }
  }
  dialogVisible.value = true
}

const addOption = () => options.value.push('')
const removeOption = (index) => options.value.splice(index, 1)

const saveQuestion = async () => {
  if (!form.value.content) {
    ElMessage.warning('请填写题目内容')
    return
  }
  
  saving.value = true
  try {
    const data = { ...form.value }
    if (form.value.type === 'CHOICE' || form.value.type === 'MULTI_CHOICE') {
      data.options = JSON.stringify(options.value.filter(o => o))
      if (form.value.type === 'MULTI_CHOICE') {
        data.answer = JSON.stringify(multiAnswers.value)
      }
    }

    if (isEdit.value) {
      await api.put(`/api/assignments/questions/${editingId.value}`, null, { params: data })
    } else {
      await api.post(`/api/assignments/${assignmentId}/questions`, null, { params: data })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const deleteQuestion = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除此题目？', '确认')
    await api.delete(`/api/assignments/questions/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

onMounted(loadData)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.option-item {
  margin-bottom: 10px;
}
.total-score {
  margin-top: 20px;
  text-align: right;
  font-size: 16px;
  color: #409eff;
}
</style>
