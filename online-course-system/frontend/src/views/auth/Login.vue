<template>
  <div class="login-page">
    <!-- 左侧品牌区域 -->
    <div class="brand-section">
      <div class="brand-content">
        <div class="logo">
          <el-icon size="48"><Reading /></el-icon>
        </div>
        <h1 class="system-title">计算机在线课程管理系统</h1>
        <p class="system-subtitle">Computer Online Course Management System</p>
        <div class="features">
          <div class="feature-item">
            <el-icon><VideoCamera /></el-icon>
            <span>丰富的课程资源</span>
          </div>
          <div class="feature-item">
            <el-icon><User /></el-icon>
            <span>专业的师资团队</span>
          </div>
          <div class="feature-item">
            <el-icon><DataAnalysis /></el-icon>
            <span>智能的学习分析</span>
          </div>
        </div>
        <div class="illustration">
          <svg width="300" height="200" viewBox="0 0 300 200" xmlns="http://www.w3.org/2000/svg">
            <rect x="40" y="60" width="120" height="80" rx="8" fill="rgba(255,255,255,0.2)"/>
            <rect x="50" y="70" width="100" height="10" rx="2" fill="rgba(255,255,255,0.4)"/>
            <rect x="50" y="90" width="80" height="6" rx="2" fill="rgba(255,255,255,0.3)"/>
            <rect x="50" y="105" width="60" height="6" rx="2" fill="rgba(255,255,255,0.3)"/>
            <rect x="50" y="120" width="40" height="12" rx="4" fill="rgba(255,255,255,0.5)"/>
            <circle cx="220" cy="80" r="40" fill="rgba(255,255,255,0.15)"/>
            <circle cx="240" cy="140" r="25" fill="rgba(255,255,255,0.1)"/>
            <rect x="180" y="130" width="80" height="50" rx="6" fill="rgba(255,255,255,0.2)"/>
            <path d="M200 150 L220 165 L240 145" stroke="rgba(255,255,255,0.5)" stroke-width="3" fill="none"/>
          </svg>
        </div>
      </div>
    </div>

    <!-- 右侧登录区域 -->
    <div class="login-section">
      <div class="login-card">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>登录您的账户，开启学习之旅</p>
        </div>
        
        <el-form ref="formRef" :model="form" :rules="rules" label-width="0" class="login-form">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <div class="login-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <a href="#" class="forgot-password">忘记密码？</a>
          </div>
          
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" @click="handleLogin" class="login-btn">
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="register-link">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
        
        <el-divider>测试账号</el-divider>
        <div class="test-accounts">
          <el-button size="small" @click="fillTestAccount('admin', '123456')">
            <el-icon><Setting /></el-icon> 管理员
          </el-button>
          <el-button size="small" type="success" @click="fillTestAccount('teacher1', '123456')">
            <el-icon><UserFilled /></el-icon> 教师
          </el-button>
          <el-button size="small" type="warning" @click="fillTestAccount('student1', '123456')">
            <el-icon><User /></el-icon> 学生
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Reading, VideoCamera, DataAnalysis, User, Lock, Setting, UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const rememberMe = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const fillTestAccount = (username, password) => {
  form.username = username
  form.password = password
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const user = await userStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    
    const redirect = route.query.redirect
    if (redirect) {
      router.push(redirect)
    } else if (user.role === 'ADMIN') {
      router.push('/admin')
    } else if (user.role === 'TEACHER') {
      router.push('/teacher')
    } else {
      router.push('/student')
    }
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #1e88e5 100%);
}

/* 左侧品牌区域 */
.brand-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: #fff;
}

.brand-content {
  max-width: 500px;
  text-align: center;
}

.logo {
  width: 80px;
  height: 80px;
  background: rgba(255,255,255,0.2);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
  backdrop-filter: blur(10px);
}

.logo .el-icon {
  color: #fff;
}

.system-title {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 12px;
  text-shadow: 0 2px 10px rgba(0,0,0,0.2);
}

.system-subtitle {
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 48px;
  letter-spacing: 1px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 48px;
}

.feature-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  font-size: 16px;
  opacity: 0.9;
}

.feature-item .el-icon {
  font-size: 20px;
}

.illustration {
  max-width: 350px;
  margin: 0 auto;
}

.illustration img {
  width: 100%;
  height: auto;
  opacity: 0.9;
}

/* 右侧登录区域 */
.login-section {
  width: 480px;
  min-width: 480px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
}

.login-card {
  width: 100%;
  max-width: 360px;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h2 {
  font-size: 28px;
  color: #1e3c72;
  margin-bottom: 8px;
  font-weight: 600;
}

.login-header p {
  color: #666;
  font-size: 14px;
}

.login-form {
  margin-bottom: 24px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #409eff inset;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.forgot-password {
  color: #409eff;
  font-size: 14px;
  text-decoration: none;
}

.forgot-password:hover {
  text-decoration: underline;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  border-radius: 8px;
  background: linear-gradient(135deg, #1e88e5 0%, #1565c0 100%);
  border: none;
}

.login-btn:hover {
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
}

.register-link {
  text-align: center;
  margin-bottom: 24px;
  color: #666;
  font-size: 14px;
}

.register-link a {
  color: #1e88e5;
  text-decoration: none;
  font-weight: 500;
  margin-left: 8px;
}

.register-link a:hover {
  text-decoration: underline;
}

.test-accounts {
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

.test-accounts .el-button {
  border-radius: 20px;
}

/* 响应式适配 */
@media (max-width: 960px) {
  .login-page {
    flex-direction: column;
  }
  
  .brand-section {
    padding: 40px 20px;
    flex: none;
  }
  
  .system-title {
    font-size: 24px;
  }
  
  .features {
    display: none;
  }
  
  .illustration {
    display: none;
  }
  
  .login-section {
    width: 100%;
    min-width: auto;
    flex: 1;
    padding: 40px 20px;
  }
}
</style>
