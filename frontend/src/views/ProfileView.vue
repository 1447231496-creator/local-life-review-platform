<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const user = computed(() => userStore.user)
const displayName = computed(
  () => user.value?.nickname || user.value?.username || '本地生活用户'
)
const initial = computed(() => displayName.value.slice(0, 1))
const roleLabels = { USER: '普通用户', ADMIN: '管理员', MERCHANT: '商家' }
const roleLabel = computed(
  () => roleLabels[user.value?.role] || user.value?.role || '普通用户'
)
const joinedAt = computed(() => {
  const value = user.value?.createdAt
  if (!value) return '--'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '--' : date.toLocaleDateString('zh-CN')
})

onMounted(async () => {
  if (!userStore.token) return
  if (!userStore.user) {
    try {
      await userStore.fetchCurrentUser()
    } catch {
      userStore.clear()
      router.replace({ name: 'login', query: { redirect: '/me' } })
    }
  }
})
</script>

<template>
  <section class="profile-page">
    <div class="profile-hero">
      <div class="profile-avatar">
        <img v-if="user?.avatar" :src="user.avatar" :alt="displayName" />
        <span v-else>{{ initial }}</span>
      </div>
      <div>
        <p class="profile-eyebrow">MY LOCAL LIFE</p>
        <h1>{{ displayName }}</h1>
        <p class="profile-meta">
          <el-tag size="small" round effect="light">{{ roleLabel }}</el-tag>
          <span>加入于 {{ joinedAt }}</span>
        </p>
      </div>
      <router-link to="/" class="profile-home-link">返回首页</router-link>
    </div>

    <el-card shadow="never" class="profile-card">
      <template #header>
        <div class="card-heading">
          <span>账号信息</span>
          <small>登录后由本地生活账号管理</small>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ user?.username || '--' }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ user?.nickname || '--' }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ joinedAt }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ user?.phone || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ user?.email || '未填写' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <div class="profile-links">
      <router-link to="/me/favorites" class="profile-link-card">
        <span class="profile-link-icon">♡</span>
        <span class="profile-link-text">
          <strong>我的收藏</strong>
          <small>查看收藏的商家</small>
        </span>
        <span class="profile-link-arrow">→</span>
      </router-link>
      <router-link to="/me/reviews" class="profile-link-card">
        <span class="profile-link-icon">✎</span>
        <span class="profile-link-text">
          <strong>我的评价</strong>
          <small>查看评价审核状态</small>
        </span>
        <span class="profile-link-arrow">→</span>
      </router-link>
    </div>
  </section>
</template>

<style scoped>
.profile-page {
  width: min(1000px, 100%);
  margin: 0 auto;
  padding: 38px 24px 64px;
}

.profile-hero {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 24px;
  padding: 36px 40px;
  border-radius: 28px;
  color: #fff;
  background:
    radial-gradient(circle at 86% 12%, rgba(255, 255, 255, 0.25), transparent 28%),
    linear-gradient(120deg, #3b1e12, #994722 58%, #e5925a);
  box-shadow: 0 16px 40px rgba(74, 43, 22, 0.16);
}

.profile-avatar {
  display: grid;
  width: 88px;
  height: 88px;
  flex: none;
  place-items: center;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
  font-size: 38px;
  font-weight: 800;
}

.profile-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.profile-eyebrow {
  margin: 0;
  color: rgba(255, 255, 255, 0.65);
  font-size: 11px;
  letter-spacing: 0.2em;
}

.profile-hero h1 {
  margin: 7px 0 0;
  font-size: clamp(28px, 3vw, 38px);
  line-height: 1.2;
  letter-spacing: 0.04em;
}

.profile-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin: 13px 0 0;
  color: rgba(255, 255, 255, 0.82);
  font-size: 13px;
}

.profile-home-link {
  margin-left: auto;
  padding: 10px 17px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: 999px;
  color: #fff;
  background: rgba(255, 255, 255, 0.14);
  font-size: 13px;
  transition: background 0.2s ease;
}

.profile-home-link:hover {
  background: rgba(255, 255, 255, 0.24);
}

.profile-card {
  margin-top: 22px;
  border: 1px solid var(--color-line);
  border-radius: 22px;
  box-shadow: 0 10px 28px rgba(75, 52, 28, 0.055);
}

.profile-card :deep(.el-card__header) {
  padding: 18px 24px;
  border-bottom: 1px solid #f0e9e1;
}

.profile-card :deep(.el-descriptions__label) {
  color: #76695c;
  font-weight: 600;
}

.card-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.card-heading span {
  color: var(--color-ink);
  font-size: 18px;
  font-weight: 700;
}

.card-heading small {
  color: var(--color-muted);
  font-size: 12px;
}

.profile-links {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 20px;
}

.profile-link-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 22px;
  border: 1px solid var(--color-line);
  border-radius: 20px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(75, 52, 28, 0.045);
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.profile-link-card:hover {
  transform: translateY(-2px);
  border-color: #eab296;
  box-shadow: 0 12px 28px rgba(75, 52, 28, 0.08);
}

.profile-link-icon {
  display: grid;
  width: 44px;
  height: 44px;
  flex: none;
  place-items: center;
  border-radius: 14px;
  color: var(--color-primary-dark);
  background: #fff1e8;
  font-size: 22px;
  font-weight: 700;
}

.profile-link-text {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.profile-link-text strong {
  color: var(--color-ink);
  font-size: 15px;
}

.profile-link-text small {
  color: var(--color-muted);
  font-size: 12px;
}

.profile-link-arrow {
  margin-left: auto;
  color: #b3a79a;
  font-size: 20px;
}

@media (max-width: 640px) {
  .profile-page {
    padding: 20px 16px 44px;
  }

  .profile-hero {
    padding: 28px 24px;
    border-radius: 22px;
  }

  .profile-avatar {
    width: 72px;
    height: 72px;
    font-size: 30px;
  }

  .profile-home-link {
    margin-left: 0;
  }

  .card-heading {
    flex-direction: column;
    align-items: flex-start;
  }

  .profile-links {
    grid-template-columns: 1fr;
  }
}
</style>
