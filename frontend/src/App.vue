<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const displayName = computed(
  () => userStore.user?.nickname || userStore.user?.username || '我的'
)
const avatarText = computed(() => displayName.value.slice(0, 1))

function handleUserCommand(command) {
  if (command === 'profile') {
    router.push('/me')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    userStore.clear()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}

onMounted(() => {
  if (userStore.token && !userStore.user) {
    userStore.fetchCurrentUser().catch(() => userStore.clear())
  }
})
</script>

<template>
  <div class="app-shell">
    <header class="site-header">
      <div class="header-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark" aria-hidden="true">邻</span>
          <span class="brand-text">
            <strong>本地生活</strong>
            <small>发现身边的好店</small>
          </span>
        </router-link>

        <nav class="top-nav" aria-label="主导航">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/merchants" class="nav-link">发现好店</router-link>

          <el-dropdown
            v-if="userStore.isLoggedIn"
            trigger="click"
            @command="handleUserCommand"
          >
            <span class="user-chip">
              <span class="user-avatar">{{ avatarText }}</span>
              <span class="user-name">{{ displayName }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin" command="admin">管理后台</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <template v-if="!userStore.isLoggedIn">
            <router-link to="/login" class="login-link">登录</router-link>
            <router-link to="/register" class="register-link">注册</router-link>
          </template>
        </nav>
      </div>
    </header>

    <main class="page-main">
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="footer-inner">
        本地生活商家点评平台 <span>·</span> 发现城市里的好店
      </div>
    </footer>
  </div>
</template>

<style scoped>
.app-shell {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(255, 255, 255, 0.88);
  border-bottom: 1px solid rgba(232, 225, 216, 0.8);
  backdrop-filter: blur(15px);
}

.header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: min(var(--content-width), 100%);
  min-height: 72px;
  margin: 0 auto;
  padding: 10px 24px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  flex: none;
}

.brand-mark {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  border-radius: 14px;
  color: #fff;
  background: linear-gradient(135deg, #f6a26f, var(--color-primary));
  box-shadow: 0 8px 20px rgba(232, 102, 61, 0.28);
  font-size: 22px;
  font-weight: 800;
}

.brand-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.brand-text strong {
  color: var(--color-ink);
  font-size: 18px;
  letter-spacing: 0.08em;
}

.brand-text small {
  color: var(--color-muted);
  font-size: 11px;
  letter-spacing: 0.06em;
}

.top-nav {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  min-width: 0;
}

.nav-link {
  padding: 9px 16px;
  border-radius: 999px;
  color: var(--color-muted);
  font-size: 14px;
  white-space: nowrap;
  transition: color 0.2s ease, background 0.2s ease;
}

.nav-link:hover,
.nav-link.router-link-exact-active {
  color: var(--color-primary-dark);
  background: #fff1e9;
}

.login-link {
  padding: 8px 13px;
  border-radius: 999px;
  color: var(--color-ink);
  font-size: 14px;
  white-space: nowrap;
  transition: background 0.2s ease, color 0.2s ease;
}

.login-link:hover {
  color: var(--color-primary-dark);
  background: #fff1e9;
}

.register-link {
  padding: 8px 16px;
  border-radius: 999px;
  color: #fff;
  background: var(--color-primary);
  box-shadow: 0 8px 18px rgba(232, 102, 61, 0.22);
  font-size: 14px;
  white-space: nowrap;
  transition: background 0.2s ease, transform 0.2s ease;
}

.register-link:hover {
  background: var(--color-primary-dark);
  transform: translateY(-1px);
}

.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  max-width: 190px;
  padding: 4px 12px 4px 4px;
  border-radius: 999px;
  color: var(--color-ink);
  background: #fff5ee;
  cursor: pointer;
  font-size: 13px;
  outline: none;
  transition: background 0.2s ease;
}

.user-chip:hover,
.user-chip:focus-visible {
  background: #ffeadf;
}

.user-avatar {
  display: grid;
  width: 32px;
  height: 32px;
  flex: none;
  place-items: center;
  border-radius: 50%;
  color: #fff;
  background: linear-gradient(135deg, #f3a16d, var(--color-primary));
  font-size: 14px;
  font-weight: 700;
}

.user-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.page-main {
  flex: 1;
}

.site-footer {
  border-top: 1px solid var(--color-line);
  color: var(--color-muted);
  background: rgba(255, 255, 255, 0.54);
  font-size: 12px;
}

.footer-inner {
  width: min(var(--content-width), 100%);
  margin: 0 auto;
  padding: 22px 24px;
  text-align: center;
  letter-spacing: 0.04em;
}

.footer-inner span {
  margin: 0 6px;
  color: var(--color-primary);
}

@media (max-width: 640px) {
  .header-inner {
    min-height: 62px;
    padding: 8px 16px;
  }

  .brand-mark {
    width: 36px;
    height: 36px;
    border-radius: 12px;
    font-size: 19px;
  }

  .brand-text strong {
    font-size: 16px;
  }

  .brand-text small {
    display: none;
  }

  .top-nav {
    gap: 4px;
  }

  .nav-link,
  .login-link {
    padding: 7px 9px;
    font-size: 13px;
  }

  .register-link {
    padding: 7px 12px;
    font-size: 13px;
  }

  .user-chip {
    max-width: 150px;
    padding-right: 9px;
    font-size: 12px;
  }

  .footer-inner {
    padding: 18px 16px;
  }
}

@media (max-width: 430px) {
  .user-name {
    display: none;
  }

  .user-chip {
    padding-right: 4px;
  }
}
</style>
