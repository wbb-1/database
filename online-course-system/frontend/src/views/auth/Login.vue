<template>
  <div class="auth-page">
    <div class="auth-container">
      <div class="auth-card">
        <h2>用户登录</h2>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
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
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" @click="handleLogin" class="submit-btn">
              登录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="auth-footer">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
        <el-divider>测试账号</el-divider>
        <div class="test-accounts">
          <el-tag @click="fillTestAccount('admin', '123456')">管理员: admin</el-tag>
          <el-tag type="success" @click="fillTestAccount('teacher1', '123456')">教师: teacher1</el-tag>
          <el-tag type="warning" @click="fillTestAccount('student1', '123456')">学生: student1</el-tag>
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

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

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
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.auth-container {
  width: 100%;
  max-width: 420px;
  padding: 20px;
}

.auth-card {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}

.auth-card h2 {
  text-align: center;
  margin-bottom: 32px;
  font-size: 24px;
  color: #333;
}

.submit-btn {
  width: 100%;
}

.auth-footer {
  text-align: center;
  margin-top: 20px;
  color: #666;
}

.auth-footer a {
  color: #409eff;
  text-decoration: none;
  margin-left: 8px;
}

.test-accounts {
  display: flex;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
}

.test-accounts .el-tag {
  cursor: pointer;
}
</style>
