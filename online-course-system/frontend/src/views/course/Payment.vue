<template>
  <div class="payment-page">
    <div class="payment-container">
      <div class="payment-card">
        <h2>课程支付</h2>
        
        <!-- 课程信息 -->
        <div class="course-info">
          <div class="course-cover">
            <img :src="getCoverImage(course.title)" :alt="course.title" @error="handleImageError" />
          </div>
          <div class="course-details">
            <h3>{{ course.title }}</h3>
            <p class="teacher">讲师：{{ course.teacherName }}</p>
            <p class="description">{{ course.description }}</p>
          </div>
        </div>

        <!-- 价格信息 -->
        <div class="price-section">
          <div class="price-row">
            <span>课程原价</span>
            <span class="original-price">¥{{ course.price }}</span>
          </div>
          <div class="price-row total">
            <span>应付金额</span>
            <span class="final-price">¥{{ course.price }}</span>
          </div>
        </div>

        <!-- 支付方式 -->
        <div class="payment-methods">
          <h4>选择支付方式</h4>
          <div class="method-list">
            <div 
              class="method-item" 
              :class="{ active: selectedMethod === 'wechat' }"
              @click="selectedMethod = 'wechat'"
            >
              <img src="/images/wechat.png" alt="微信支付" @error="handlePayIconError($event, 'wechat')" />
              <span>微信支付</span>
              <el-icon v-if="selectedMethod === 'wechat'" class="check-icon"><CircleCheck /></el-icon>
            </div>
            <div 
              class="method-item" 
              :class="{ active: selectedMethod === 'alipay' }"
              @click="selectedMethod = 'alipay'"
            >
              <img src="/images/alipay.png" alt="支付宝" @error="handlePayIconError($event, 'alipay')" />
              <span>支付宝</span>
              <el-icon v-if="selectedMethod === 'alipay'" class="check-icon"><CircleCheck /></el-icon>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button size="large" @click="router.back()">取消</el-button>
          <el-button type="primary" size="large" @click="handlePay" :loading="paying">
            确认支付 ¥{{ course.price }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const courseId = route.params.id
const course = ref({})
const selectedMethod = ref('wechat')
const paying = ref(false)

const loadCourse = async () => {
  try {
    const res = await api.get(`/api/courses/${courseId}`)
    if (res.code === 200) {
      course.value = res.data.course || res.data
    }
  } catch (e) {
    ElMessage.error('加载课程信息失败')
    router.back()
  }
}

const getCoverImage = (title) => {
  const t = title?.toLowerCase() || ''
  if (t.includes('vue') || t.includes('前端') || t.includes('软工') || t.includes('软件')) return '/images/vue.png'
  if (t.includes('java')) return '/images/java.png'
  if (t.includes('mysql') || t.includes('数据库')) return '/images/mysql.png'
  if (t.includes('python')) return '/images/python.png'
  return null
}

const handleImageError = (event) => {
  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c']
  const randomColor = colors[Math.floor(Math.random() * colors.length)]
  event.target.src = `data:image/svg+xml,${encodeURIComponent(`<svg width="120" height="80" xmlns="http://www.w3.org/2000/svg"><rect width="120" height="80" fill="${randomColor}"/><text x="50%" y="50%" font-size="16" fill="#fff" text-anchor="middle" dy=".3em">课程</text></svg>`)}`
}

const handlePayIconError = (event, type) => {
  const colors = { wechat: '#07c160', alipay: '#1677ff' }
  const labels = { wechat: '微信', alipay: '支付宝' }
  event.target.src = `data:image/svg+xml,${encodeURIComponent(`<svg width="40" height="40" xmlns="http://www.w3.org/2000/svg"><rect width="40" height="40" rx="8" fill="${colors[type]}"/><text x="50%" y="50%" font-size="10" fill="#fff" text-anchor="middle" dy=".3em">${labels[type]}</text></svg>`)}`
}

const handlePay = async () => {
  if (!selectedMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }

  paying.value = true
  
  try {
    // 模拟支付过程
    await new Promise(resolve => setTimeout(resolve, 1500))
    
    // 显示支付中提示
    const payMethodName = selectedMethod.value === 'wechat' ? '微信支付' : '支付宝'
    
    await ElMessageBox.confirm(
      `正在使用${payMethodName}支付 ¥${course.value.price}，是否确认完成支付？`,
      '支付确认',
      {
        confirmButtonText: '已完成支付',
        cancelButtonText: '支付遇到问题',
        type: 'info'
      }
    )

    // 调用报名接口
    const res = await api.post(`/api/enrollments/enroll/${courseId}`, null, {
      params: {
        paymentMethod: selectedMethod.value.toUpperCase(),
        paidAmount: course.value.price
      }
    })
    
    if (res.code === 200) {
      ElMessage.success('支付成功！已成功报名课程')
      router.push(`/learn/${courseId}`)
    } else {
      throw new Error(res.message)
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('支付失败:', e)
      ElMessage.error(e.message || '支付失败，请重试')
    }
  } finally {
    paying.value = false
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push(`/login?redirect=/payment/${courseId}`)
    return
  }
  loadCourse()
})
</script>

<style scoped>
.payment-page {
  min-height: calc(100vh - 120px);
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #1e88e5 100%);
  padding: 40px 20px;
}

.payment-container {
  max-width: 600px;
  margin: 0 auto;
}

.payment-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}

.payment-card h2 {
  text-align: center;
  margin-bottom: 24px;
  font-size: 24px;
  color: #333;
}

.course-info {
  display: flex;
  gap: 16px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  margin-bottom: 24px;
}

.course-cover {
  width: 120px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.course-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.course-details h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.course-details .teacher {
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
}

.course-details .description {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.price-section {
  padding: 16px 0;
  border-bottom: 1px solid #eee;
  margin-bottom: 24px;
}

.price-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
}

.price-row.total {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #eee;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.final-price {
  color: #f56c6c;
  font-size: 24px;
}

.payment-methods h4 {
  font-size: 16px;
  color: #333;
  margin-bottom: 16px;
}

.method-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.method-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border: 2px solid #eee;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.method-item:hover {
  border-color: #c0c4cc;
}

.method-item.active {
  border-color: #409eff;
  background: #f0f7ff;
}

.method-item img {
  width: 40px;
  height: 40px;
  border-radius: 8px;
}

.method-item span {
  flex: 1;
  font-size: 16px;
  color: #333;
}

.check-icon {
  color: #409eff;
  font-size: 20px;
}

.action-buttons {
  display: flex;
  gap: 16px;
  margin-top: 32px;
}

.action-buttons .el-button {
  flex: 1;
}
</style>
