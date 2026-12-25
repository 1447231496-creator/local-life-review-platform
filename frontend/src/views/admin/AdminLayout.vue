<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const menus = [
  { label: '数据概览', path: '/admin', icon: '▦' },
  { label: '商家管理', path: '/admin/merchants', icon: '⌂' },
  { label: '评价审核', path: '/admin/reviews', icon: '✎' },
  { label: '用户管理', path: '/admin/users', icon: '◎' },
  { label: '分类管理', path: '/admin/categories', icon: '◇' },
  { label: '轮播图管理', path: '/admin/banners', icon: '▣' }
]

const displayName = computed(
  () => userStore.user?.nickname || userStore.user?.username || '管理员'
)
const avatarText = computed(() => displayName.value.slice(0, 1))

function isActive(path) {
  if (path === '/admin') return route.path === '/admin'
  return route.path.startsWith(path)
}
</script>

<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="admin-sidebar-head">
        <p class="admin-sidebar-kicker">ADMIN CENTER</p>
        <h2>管理工作台</h2>
        <p class="admin-sidebar-copy">审核商家与评价，维护平台内容，查看运营数据。</p>
      </div>

      <nav class="admin-nav" aria-label="管理后台导航">
        <router-link
          v-for="menu in menus"
          :key="menu.path"
          :to="menu.path"
          class="admin-nav-link"
          :class="{ active: isActive(menu.path) }"
        >
          <span class="admin-nav-icon">{{ menu.icon }}</span>
          <span>{{ menu.label }}</span>
        </router-link>
      </nav>

      <div class="admin-sidebar-foot">
        <span class="admin-sidebar-avatar">{{ avatarText }}</span>
        <span class="admin-sidebar-user">
          <strong>{{ displayName }}</strong>
          <small>管理员</small>
        </span>
      </div>

      <router-link to="/" class="admin-sidebar-back">← 返回前台首页</router-link>
    </aside>

    <main class="admin-content">
      <router-view />
    </main>
  </div>
</template>
