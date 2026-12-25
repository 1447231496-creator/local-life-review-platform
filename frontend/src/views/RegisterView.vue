<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '@/components/AuthShell.vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

function validateConfirmPassword(rule, value, callback) {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    {
      pattern: /^[a-zA-Z0-9_]{4,20}$/,
      message: '用户名需为 4-20 位字母、数字或下划线',
      trigger: 'blur'
    }
  ],
  nickname: [{ max: 30, message: '昵称最多 30 个字符', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度需为 6-30 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function revalidateConfirm() {
  if (form.confirmPassword) {
    formRef.value?.validateField('confirmPassword').catch(() => {})
  }
}

async function submit() {
  if (loading.value || !formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const username = form.username.trim()
    const payload = { username, password: form.password }
    const nickname = form.nickname.trim()
    if (nickname) payload.nickname = nickname

    await userStore.register(payload)
    ElMessage.success('注册成功，请登录')
    await router.push({ name: 'login', query: { username } })
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AuthShell>
    <div class="auth-heading">
      <p class="auth-eyebrow">JOIN LOCAL LIFE</p>
      <h2>注册新账号</h2>
      <p>加入本地生活，写下你的第一条真实评价。</p>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      class="auth-form"
      @submit.prevent="submit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="form.username"
          size="large"
          placeholder="4-20 位字母、数字或下划线"
          autocomplete="username"
          clearable
        />
      </el-form-item>
      <el-form-item label="昵称（选填）" prop="nickname">
        <el-input
          v-model="form.nickname"
          size="large"
          placeholder="别人看到的名字"
          maxlength="30"
          clearable
        />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          size="large"
          type="password"
          show-password
          placeholder="6-30 位密码"
          autocomplete="new-password"
          @input="revalidateConfirm"
        />
      </el-form-item>
      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input
          v-model="form.confirmPassword"
          size="large"
          type="password"
          show-password
          placeholder="再次输入密码"
          autocomplete="new-password"
        />
      </el-form-item>
      <el-button
        type="primary"
        size="large"
        native-type="submit"
        class="auth-submit"
        :loading="loading"
      >
        注册
      </el-button>
    </el-form>

    <p class="auth-switch">
      已有账号？<router-link to="/login">返回登录</router-link>
    </p>
  </AuthShell>
</template>
