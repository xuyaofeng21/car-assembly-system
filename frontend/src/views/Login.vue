<template>
  <div class="login-page">
    <div class="login-shell">
      <section class="visual-panel">
        <div class="visual-content">
          <p class="visual-kicker">Modern Workshop SaaS</p>
          <h1>汽车组装生产协同平台</h1>
          <p class="visual-desc">
            清晰、轻盈、可读性优先的车间管理体验。
            从模板到任务执行，全流程状态一目了然。
          </p>
        </div>
        <div class="illustration" aria-hidden="true">
          <div class="line line-a"></div>
          <div class="line line-b"></div>
          <div class="node node-1"></div>
          <div class="node node-2"></div>
          <div class="node node-3"></div>
          <div class="card card-a"></div>
          <div class="card card-b"></div>
          <div class="card card-c"></div>
        </div>
      </section>

      <section class="form-panel">
        <div class="form-card">
          <div class="form-head">
            <h2>欢迎登录</h2>
            <p>请输入账号密码访问系统</p>
          </div>

          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
            @keyup.enter="handleLogin"
          >
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="用户名" size="large" :prefix-icon="User" />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="密码"
                size="large"
                :prefix-icon="Lock"
                show-password
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="handleLogin">
                登录
              </el-button>
            </el-form-item>
          </el-form>

          <div class="account-tip">
            <el-icon><InfoFilled /></el-icon>
            <span>默认账号：admin / 123456</span>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, InfoFilled } from '@element-plus/icons-vue'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(loginForm)
      userStore.setToken(res.token)
      userStore.setUserInfo(res)
      ElMessage.success('登录成功')
      router.push('/')
    } catch (error) {
      console.error('登录失败:', error)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 24px;
  background: linear-gradient(135deg, #edf3ff 0%, #f5f7fb 40%, #f7f8fa 100%);
}

.login-shell {
  width: min(1100px, 100%);
  min-height: 620px;
  border-radius: 12px;
  overflow: hidden;
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  background: #fff;
  box-shadow: 0 24px 48px rgba(31, 35, 41, 0.08);
}

.visual-panel {
  position: relative;
  padding: 52px 48px;
  background: linear-gradient(140deg, #f7fbff 0%, #eef4ff 52%, #e9f0ff 100%);
}

.visual-kicker {
  margin: 0;
  color: #3370ff;
  font-size: 13px;
  font-weight: 600;
}

.visual-content h1 {
  margin-top: 12px;
  font-size: 36px;
  line-height: 46px;
  font-weight: 700;
  color: #1f2329;
}

.visual-desc {
  margin-top: 16px;
  max-width: 420px;
  color: #4e5969;
  font-size: 15px;
  line-height: 26px;
}

.illustration {
  position: absolute;
  left: 48px;
  right: 48px;
  bottom: 44px;
  height: 260px;
  border-radius: 12px;
  background: #ffffff;
  box-shadow: 0 10px 24px rgba(51, 112, 255, 0.08);
  overflow: hidden;
}

.line {
  position: absolute;
  height: 2px;
  border-radius: 999px;
  background: linear-gradient(90deg, rgba(51, 112, 255, 0.35), rgba(51, 112, 255, 0.05));
}

.line-a {
  left: 58px;
  top: 86px;
  width: 240px;
}

.line-b {
  left: 92px;
  top: 150px;
  width: 190px;
}

.node {
  position: absolute;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #3370ff;
  box-shadow: 0 0 0 5px rgba(51, 112, 255, 0.12);
}

.node-1 {
  left: 52px;
  top: 80px;
}

.node-2 {
  left: 200px;
  top: 80px;
}

.node-3 {
  left: 280px;
  top: 144px;
}

.card {
  position: absolute;
  border-radius: 10px;
  background: #f8faff;
  border: 1px solid #e6ecf5;
}

.card-a {
  left: 76px;
  top: 34px;
  width: 118px;
  height: 44px;
}

.card-b {
  left: 230px;
  top: 116px;
  width: 150px;
  height: 56px;
}

.card-c {
  right: 46px;
  bottom: 34px;
  width: 126px;
  height: 50px;
}

.form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28px;
  background: #fff;
}

.form-card {
  width: min(400px, 100%);
}

.form-head h2 {
  font-size: 28px;
  line-height: 36px;
  color: #1f2329;
  font-weight: 700;
}

.form-head p {
  margin-top: 8px;
  color: #8f959e;
  font-size: 13px;
}

.login-form {
  margin-top: 24px;
}

.login-btn {
  width: 100%;
}

.account-tip {
  margin-top: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #8f959e;
  font-size: 12px;
}

@media (max-width: 992px) {
  .login-shell {
    grid-template-columns: 1fr;
    min-height: auto;
  }

  .visual-panel {
    min-height: 300px;
    padding: 30px 24px;
  }

  .visual-content h1 {
    font-size: 28px;
    line-height: 38px;
  }

  .illustration {
    position: relative;
    left: 0;
    right: 0;
    bottom: 0;
    margin-top: 20px;
    height: 180px;
  }

  .form-panel {
    padding: 24px;
  }
}

@media (max-width: 768px) {
  .login-page {
    padding: 10px;
  }

  .visual-panel {
    padding: 24px 16px;
  }

  .illustration {
    display: none;
  }
}
</style>
