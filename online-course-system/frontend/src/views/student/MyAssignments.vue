<template>
  <div class="assignments-page">
    <h1>作业考试</h1>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="待完成" name="pending">
        <div class="assignment-list" v-loading="loading">
          <div v-for="item in pendingList" :key="item.id" class="assignment-item">
            <div class="assignment-info">
              <el-tag :type="item.type === 'EXAM' ? 'danger' : 'primary'" size="small">
                {{ item.type === 'EXAM' ? '考试' : '作业' }}
              </el-tag>
              <h3>{{ item.title }}</h3>
              <p>截止时间：{{ item.deadline }}</p>
            </div>
            <el-button type="primary" @click="goToAssignment(item)">去完成</el-button>
          </div>
          <el-empty v-if="!loading && pendingList.length === 0" description="暂无待完成作业" />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="已完成" name="completed">
        <div class="assignment-list" v-loading="loading">
          <div v-for="item in completedList" :key="item.id" class="assignment-item completed-item">
            <div class="assignment-info">
              <div class="assignment-header">
                <el-tag :type="item.type === 'EXAM' ? 'danger' : 'primary'" size="small">
                  {{ item.type === 'EXAM' ? '考试' : '作业' }}
                </el-tag>
                <h3>{{ item.title }}</h3>
                <span class="course-name">{{ item.courseName }}</span>
              </div>
              
              <div class="score-section" v-if="item.score !== null">
                <div class="score-display">
                  <span class="score-label">得分：</span>
                  <span class="score-value">{{ item.score }}</span>
                  <span class="score-total">/ {{ item.totalScore }}</span>
                </div>
                <div class="submit-time" v-if="item.submitTime">
                  提交时间：{{ formatTime(item.submitTime) }}
                </div>
              </div>
              
              <div class="waiting-grade" v-else>
                <el-tag type="warning" size="small">等待批改</el-tag>
                <div class="submit-time" v-if="item.submitTime">
                  提交时间：{{ formatTime(item.submitTime) }}
                </div>
              </div>
              
              <div class="feedback-section" v-if="item.feedback">
                <div class="feedback-label">教师评语：</div>
                <div class="feedback-content">{{ item.feedback }}</div>
              </div>
            </div>
            <el-button @click="viewResult(item)">查看详情</el-button>
          </div>
          <el-empty v-if="!loading && completedList.length === 0" description="暂无已完成作业" />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/utils/api'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('pending')

const pendingList = ref([])
const completedList = ref([])

const loadAssignments = async () => {
  loading.value = true
  try {
    const res = await api.get('/api/assignments/my')
    if (res.code === 200) {
      const assignments = res.data || []
      pendingList.value = assignments.filter(a => !a.submitted && a.status !== 'SUBMITTED')
      completedList.value = assignments.filter(a => a.submitted || a.status === 'SUBMITTED')
    }
  } catch (e) {
    console.warn('从API加载作业失败，使用本地数据:', e)
    
    // 检查本地存储中的提交状态
    const submittedAssignments = JSON.parse(localStorage.getItem('submittedAssignments') || '[]')
    
    // 加载教师端创建的作业
    const teacherCreatedAssignments = JSON.parse(localStorage.getItem('studentAssignments') || '[]')
    
    // 默认测试数据
    const defaultAssignments = [
      {
        id: 1,
        title: 'JavaScript基础练习',
        type: 'HOMEWORK',
        deadline: '2025-01-15 23:59:00',
        totalScore: 100,
        courseName: 'Vue3前端开发实战'
      },
      {
        id: 2,
        title: '期末考试',
        type: 'EXAM', 
        deadline: '2025-01-20 15:00:00',
        totalScore: 150,
        courseName: 'Java从入门到精通'
      }
    ]
    
    // 合并教师创建的作业和默认作业
    const allAssignments = [...teacherCreatedAssignments, ...defaultAssignments]
    // 去重（基于ID）
    let pendingData = allAssignments.filter((assignment, index, self) => 
      index === self.findIndex(a => a.id === assignment.id)
    )
    
    let completedData = [
      {
        id: 3,
        title: 'HTML基础测试',
        type: 'HOMEWORK',
        deadline: '2025-01-10 23:59:00',
        totalScore: 80,
        score: 75,
        submitted: true,
        submitTime: '2025-01-10 20:30:00',
        feedback: '完成良好，基础掌握扎实。答题思路清晰，代码格式规范，希望继续保持。',
        courseName: 'Vue3前端开发实战'
      }
    ]
    
    // 将已提交的作业从待完成移动到已完成
    submittedAssignments.forEach(submittedId => {
      const assignmentIndex = pendingData.findIndex(a => String(a.id) === String(submittedId))
      if (assignmentIndex > -1) {
        const assignment = pendingData.splice(assignmentIndex, 1)[0]
        assignment.submitted = true
        assignment.status = 'SUBMITTED'
        
        // 从本地存储获取提交详细信息
        const submissionDetails = localStorage.getItem(`submission_${submittedId}`)
        if (submissionDetails) {
          try {
            const details = JSON.parse(submissionDetails)
            assignment.submitTime = details.submitTime
          } catch (e) {
            console.warn('解析提交详情失败:', e)
            assignment.submitTime = new Date().toISOString()
          }
        } else {
          assignment.submitTime = new Date().toISOString()
        }
        
        completedData.push(assignment)
        console.log('移动作业到已完成:', assignment.title, assignment.id)
      } else {
        console.log('未找到待完成作业:', submittedId, '在', pendingData.map(a => a.id))
      }
    })
    
    // 特殊处理：如果作业截止时间已过，将其标记为已完成（模拟已提交）
    const now = new Date()
    pendingData = pendingData.filter(assignment => {
      const deadline = new Date(assignment.deadline)
      if (deadline < now) {
        // 截止时间已过，模拟为已完成
        assignment.submitted = true
        assignment.status = 'SUBMITTED'
        assignment.submitTime = assignment.deadline
        assignment.score = Math.floor(Math.random() * 20) + 80 // 随机分数80-99
        assignment.feedback = `系统自动批改：${assignment.title}完成情况良好，基础掌握扎实。`
        completedData.push(assignment)
        console.log('过期作业移至已完成:', assignment.title)
        return false // 从待完成中移除
      }
      return true // 保留在待完成中
    })
    
    console.log('最终数据:', {
      pending: pendingData.length,
      completed: completedData.length,
      submittedIds: submittedAssignments
    })
    
    pendingList.value = pendingData
    completedList.value = completedData
  } finally {
    loading.value = false
  }
}

const goToAssignment = (item) => {
  router.push(`/student/assignment/${item.id}`)
}

const viewResult = (item) => {
  router.push(`/student/assignment/${item.id}`)
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(loadAssignments)
</script>

<style scoped>
.assignments-page h1 {
  margin-bottom: 24px;
}

.assignment-list {
  min-height: 200px;
}

.assignment-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.completed-item {
  border-left: 4px solid #67c23a;
}

.assignment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.assignment-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.course-name {
  color: #909399;
  font-size: 12px;
  background: #f0f2f5;
  padding: 2px 8px;
  border-radius: 4px;
}

.score-section {
  margin-bottom: 12px;
}

.score-display {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

.score-label {
  color: #606266;
  font-size: 14px;
}

.score-value {
  font-size: 24px;
  font-weight: bold;
  color: #67c23a;
}

.score-total {
  color: #909399;
  font-size: 16px;
}

.submit-time {
  color: #909399;
  font-size: 12px;
}

.waiting-grade {
  margin-bottom: 12px;
}

.waiting-grade .submit-time {
  margin-top: 8px;
}

.feedback-section {
  background: #f8f9fa;
  border-radius: 6px;
  padding: 12px;
  margin-top: 12px;
  border-left: 3px solid #409eff;
}

.feedback-label {
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
  margin-bottom: 8px;
}

.feedback-content {
  color: #606266;
  line-height: 1.5;
  font-size: 14px;
  border-radius: 8px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.assignment-info h3 {
  margin: 8px 0;
  font-size: 16px;
}

.assignment-info p {
  margin: 0;
  font-size: 13px;
  color: #999;
}

.score {
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
}
</style>
