<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2>图书馆管理系统</h2>
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'
import { saveUser } from '../utils/auth'

const router = useRouter()
const form = reactive({ username: '', password: '' })
const loading = ref(false)

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await request.post('/readers/login', {
      username: form.username,
      password: form.password
    })
    console.log('登录响应:', res)
    // 后端返回格式：{ code, data }
    if (res.code === 200 && res.data) {
      // 保存用户信息时加上密码，用于 Basic Auth
      const userData = { ...res.data, password: form.password }
      saveUser(userData)
      ElMessage.success('登录成功')
      const role = userData.role
      if (role === 'ADMIN' || role === '超级管理员') {
        router.push('/readers')
      } else {
        router.push('/books')
      }
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (error) {
    console.error('登录异常:', error)
    ElMessage.error('登录失败，请检查网络或用户名密码')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: #f0f2f5;
}
.login-card {
  width: 400px;
  text-align: center;
}
</style>