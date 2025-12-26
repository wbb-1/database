<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>作业批改 - {{ assignment?.title }}</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-table :data="submissions" v-loading="loading">
        <el-table-column prop="studentId" label="学生ID" width="100" />
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="submitTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.submitTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'GRADED' ? 'success' : 'warning'">
              {{ row.status === 'GRADED' ? '已批改' : '待批改' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="得分" width="100">
          <template #default="{ row }">
            {{ row.score ?? '-' }} / {{ assignment?.totalScore }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openGradeDialog(row)">
              {{ row.status === 'GRADED' ? '修改评分' : '批改' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && submissions.length === 0" description="暂无学生提交" />

      <el-pagination
        v-if="submissions.length > 0"
        v-model:current-page="page"
        :page-size="10"
        :total="total"
        @current-change="loadSubmissions"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: center;"
      />
    </el-card>

    <!-- 批改对话框 -->
    <el-dialog v-model="gradeDialogVisible" title="批改作业" width="800px">
      <div v-if="currentSubmission">
        <div class="submission-info">
          <p><strong>学生：</strong>{{ currentSubmission.studentName }}</p>
          <p><strong>提交时间：</strong>{{ formatTime(currentSubmission.submitTime) }}</p>
        </div>
        
        <el-divider />
        
        <div class="questions-review">
          <div v-for="(question, index) in questions" :key="question.id" class="question-block">
            <div class="question-header">
              <span class="question-number">第{{ index + 1 }}题</span>
              <span class="question-score">({{ question.score || 10 }}分)</span>
            </div>
            
            <div class="question-content">
              <strong>题目：</strong>{{ question.content }}
            </div>
            
            <div class="answers-section">
              <div class="student-answer-section">
                <div class="answer-label">学生答案：</div>
                <div class="answer-content student">
                  {{ formatAnswer(parsedAnswers[index], question.type) }}
                </div>
              </div>
              
              <div class="correct-answer-section">
                <div class="answer-label">正确答案：</div>
                <div class="answer-content correct">
                  {{ formatCorrectAnswer(question) }}
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <el-divider />
        
        <el-form label-width="80px">
          <el-form-item label="得分">
            <el-input-number v-model="gradeForm.score" :min="0" :max="assignment?.totalScore" />
            <span style="margin-left: 10px;">/ {{ assignment?.totalScore }}</span>
          </el-form-item>
          <el-form-item label="评语">
            <el-input v-model="gradeForm.feedback" type="textarea" :rows="4" placeholder="请输入评语和反馈" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="gradeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitGrade" :loading="grading">提交评分</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const route = useRoute()
const assignmentId = route.params.id

const loading = ref(false)
const grading = ref(false)
const assignment = ref(null)
const questions = ref([])
const submissions = ref([])
const page = ref(1)
const total = ref(0)

const gradeDialogVisible = ref(false)
const currentSubmission = ref(null)
const gradeForm = ref({ score: 0, feedback: '' })

const parsedAnswers = computed(() => {
  if (!currentSubmission.value?.answers) return []
  
  console.log('🔍 原始答案数据:', currentSubmission.value.answers, '数据类型:', typeof currentSubmission.value.answers)
  
  let answerData = currentSubmission.value.answers
  
  // 如果答案是字符串，尝试解析JSON
  if (typeof answerData === 'string') {
    try {
      answerData = JSON.parse(answerData)
      console.log('📝 JSON解析后:', answerData)
    } catch (e) {
      console.log('❌ JSON解析失败，使用原始字符串')
      return [answerData]
    }
  }
  
  // 如果是数组，直接返回
  if (Array.isArray(answerData)) {
    console.log('📋 答案是数组:', answerData)
    return answerData
  }
  
  // 如果是对象，尝试提取answers属性
  if (typeof answerData === 'object' && answerData !== null) {
    console.log('📦 答案是对象:', answerData)
    if (answerData.answers && Array.isArray(answerData.answers)) {
      console.log('✅ 找到answers数组:', answerData.answers)
      return answerData.answers
    }
    // 如果没有answers属性，将整个对象作为单个答案
    return [answerData]
  }
  
  // 其他情况，包装为数组
  console.log('🔧 包装为数组:', [answerData])
  return [answerData]
})

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const formatAnswer = (answer, questionType) => {
  console.log('🔧 格式化答案 - 输入:', answer, '类型:', typeof answer)
  
  // 空值检查
  if (answer === null || answer === undefined) return '未作答'
  if (answer === '' || (typeof answer === 'string' && answer.trim() === '')) return '未作答'
  
  // 字符串 - 直接返回
  if (typeof answer === 'string') {
    const result = answer.trim()
    console.log('✅ 字符串答案:', result)
    return result
  }
  
  // 数字 - 转换为字符串
  if (typeof answer === 'number') {
    const result = String(answer)
    console.log('✅ 数字答案:', result)
    return result
  }
  
  // 布尔值 - 转换为字符串
  if (typeof answer === 'boolean') {
    const result = answer ? '是' : '否'
    console.log('✅ 布尔答案:', result)
    return result
  }
  
  // 数组 - 用逗号连接
  if (Array.isArray(answer)) {
    const result = answer.map(item => {
      if (typeof item === 'object' && item !== null) {
        return JSON.stringify(item)
      }
      return String(item)
    }).join(', ')
    console.log('✅ 数组答案:', result)
    return result || '空数组'
  }
  
  // 对象 - 特殊处理
  if (typeof answer === 'object' && answer !== null) {
    console.log('⚠️ 检测到对象，尝试提取值:', Object.keys(answer))
    
    // 尝试常见的值字段
    const valueFields = ['value', 'text', 'answer', 'content', 'label']
    for (const field of valueFields) {
      if (answer[field] !== undefined && answer[field] !== null) {
        console.log(`✅ 找到字段 ${field}:`, answer[field])
        return formatAnswer(answer[field], questionType) // 递归处理
      }
    }
    
    // 如果是简单对象，尝试获取第一个有意义的属性
    const keys = Object.keys(answer).filter(key => 
      typeof answer[key] !== 'function' && 
      typeof answer[key] !== 'undefined' &&
      answer[key] !== null
    )
    
    if (keys.length > 0) {
      const firstValue = answer[keys[0]]
      console.log('🔍 使用第一个属性:', keys[0], '=', firstValue)
      return formatAnswer(firstValue, questionType) // 递归处理
    }
    
    // 最后尝试JSON.stringify，但限制深度
    try {
      const result = JSON.stringify(answer)
      if (result === '{}') return '空对象'
      if (result.length > 100) return '[复杂对象数据]'
      console.log('📝 JSON序列化结果:', result)
      return result
    } catch (e) {
      console.error('❌ 对象序列化失败:', e)
      return '[无法显示的对象]'
    }
  }
  
  // 兜底处理
  const fallback = String(answer)
  console.log('⚡ 兜底转换:', fallback)
  return fallback === '[object Object]' ? '[数据格式错误]' : fallback
}

const formatCorrectAnswer = (question) => {
  if (!question.answer && !question.correctAnswer) return '未设置正确答案'
  
  const correctAnswer = question.answer || question.correctAnswer
  
  // 如果是选择题，尝试解析选项
  if (question.type === 'CHOICE' || question.type === 'MULTI_CHOICE') {
    if (question.options) {
      try {
        const options = JSON.parse(question.options)
        if (Array.isArray(options)) {
          return correctAnswer
        }
      } catch (e) {
        // 解析失败，直接返回答案
      }
    }
  }
  
  return correctAnswer
}

const loadAssignment = async () => {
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
      totalScore: 100
    }
    questions.value = [
      { id: 1, content: '以下哪个是JavaScript的数据类型？', answer: 'all of the above' },
      { id: 2, content: 'JavaScript中声明变量使用关键字______', answer: 'var/let/const' },
      { id: 3, content: '请简述JavaScript闭包的概念及作用', answer: '闭包是指函数能够访问其外部作用域的变量' }
    ]
  }
}

const loadSubmissions = async () => {
  loading.value = true
  try {
    const res = await api.get(`/api/assignments/${assignmentId}/submissions`, {
      params: { page: page.value, size: 10 }
    })
    if (res.code === 200) {
      submissions.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error(e)
    // 从本地存储获取实际的学生提交数据
    const localSubmissions = []
    
    // 检查通用的提交记录格式
    const submissionKey = `submission_${assignmentId}`
    const localSubmission = localStorage.getItem(submissionKey)
    
    console.log('查找提交记录:', submissionKey, localSubmission)
    
    if (localSubmission) {
      try {
        const data = JSON.parse(localSubmission)
        localSubmissions.push({
          id: 1,
          studentId: 'S001',
          studentName: '当前学生',
          submitTime: data.submitTime || new Date().toISOString(),
          status: 'SUBMITTED',
          score: data.score || null,
          answers: typeof data.answers === 'string' ? data.answers : JSON.stringify(data.answers),
          feedback: data.feedback || null
        })
        console.log('找到学生提交:', data)
      } catch (e) {
        console.warn('解析本地提交数据失败:', e)
      }
    }
    
    // 也检查其他可能的键名格式
    for (let i = 1; i <= 5; i++) {
      const altKey = `submission_${assignmentId}_${i}`
      const altSubmission = localStorage.getItem(altKey)
      if (altSubmission && !localSubmissions.find(s => s.id === i)) {
        try {
          const data = JSON.parse(altSubmission)
          localSubmissions.push({
            id: i + 10,
            studentId: `S00${i}`,
            studentName: `学生${i}`,
            submitTime: data.submitTime || new Date().toISOString(),
            status: 'SUBMITTED',
            score: data.score || null,
            answers: typeof data.answers === 'string' ? data.answers : JSON.stringify(data.answers),
            feedback: data.feedback || null
          })
        } catch (e) {
          console.warn('解析备用提交数据失败:', e)
        }
      }
    }
    
    // 如果没有本地提交数据，使用默认测试数据
    if (localSubmissions.length === 0) {
      // 创建简化的测试数据，模拟真实的学生答案
      const simpleAnswers = ['1', '选项A', '这是一个文字答案']
      
      localSubmissions.push(
        {
          id: 1,
          studentId: 'S001',
          studentName: '当前学生',
          submitTime: '2025-12-26 01:13:01',
          status: 'SUBMITTED',
          score: null,
          answers: JSON.stringify(simpleAnswers),
          feedback: null
        }
      )
      console.log('🧪 创建测试数据，答案:', simpleAnswers)
    }
    
    submissions.value = localSubmissions
    console.log('加载的提交数据:', localSubmissions)
    total.value = 3
  } finally {
    loading.value = false
  }
}

const openGradeDialog = (submission) => {
  currentSubmission.value = submission
  gradeForm.value = {
    score: submission.score || 0,
    feedback: submission.feedback || ''
  }
  gradeDialogVisible.value = true
}

const submitGrade = async () => {
  grading.value = true
  try {
    const res = await api.post(`/api/assignments/submissions/${currentSubmission.value.id}/grade`, null, {
      params: gradeForm.value
    })
    if (res.code === 200) {
      ElMessage.success('批改成功')
      gradeDialogVisible.value = false
      loadSubmissions()
    } else {
      ElMessage.error(res.message)
    }
  } finally {
    grading.value = false
  }
}

onMounted(() => {
  loadAssignment()
  loadSubmissions()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.submission-info {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.submission-info p {
  margin: 4px 0;
  color: #606266;
}

.questions-review {
  max-height: 500px;
  overflow-y: auto;
}

.question-block {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 20px;
  background: #fff;
}

.question-header {
  background: #f0f2f5;
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-number {
  font-weight: 600;
  color: #303133;
}

.question-score {
  color: #909399;
  font-size: 14px;
}

.question-content {
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
  background: #fafafa;
}

.question-content strong {
  color: #303133;
}

.answers-section {
  padding: 16px;
}

.student-answer-section, .correct-answer-section {
  margin-bottom: 16px;
}

.correct-answer-section {
  margin-bottom: 0;
}

.answer-label {
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
  font-size: 14px;
}

.answer-content {
  padding: 12px;
  border-radius: 6px;
  min-height: 20px;
  line-height: 1.5;
}

.answer-content.student {
  background: #e8f4fd;
  border-left: 4px solid #409eff;
  color: #303133;
}

.answer-content.correct {
  background: #f0f9ff;
  border-left: 4px solid #67c23a;
  color: #303133;
}

.answer-content:empty::before {
  content: '未作答';
  color: #c0c4cc;
  font-style: italic;
}

.answers-container {
  max-height: 300px;
  overflow-y: auto;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.answer-item {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}
.question-title {
  font-weight: bold;
  margin-bottom: 5px;
}
.student-answer {
  color: #409eff;
  margin: 5px 0;
}
.correct-answer {
  color: #67c23a;
}
</style>
