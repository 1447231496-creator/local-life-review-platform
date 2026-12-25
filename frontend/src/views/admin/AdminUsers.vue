<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/api/http'
import { useUserStore } from '@/stores/user'
import { formatDateTime, roleLabel } from '@/utils/format'

const userStore = useUserStore()
const currentUserId = computed(() => userStore.user?.id)

const loading = ref(false)
const users = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const filters = reactive({
  keyword: '',
  role: '',
  status: ''
})

const roleOptions = [
  { label: '普通用户', value: 'USER' },
  { label: '管理员', value: 'ADMIN' },
  { label: '商家', value: 'MERCHANT' }
]

async function loadUsers() {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.role) params.role = filters.role
    if (filters.status !== '' && filters.status !== null) params.status = filters.status

    const result = await http.get('/admin/users', { params })
    users.value = result.data?.records || []
    total.value = result.data?.total || 0
  } catch {
    users.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  page.value = 1
  loadUsers()
}

function resetFilters() {
  filters.keyword = ''
  filters.role = ''
  filters.status = ''
  page.value = 1
  loadUsers()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  loadUsers()
}

async function toggleStatus(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  const action = nextStatus === 0 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(
      `确定要${action}用户“${row.nickname || row.username}”吗？`,
      `${action}用户`,
      { type: 'warning', confirmButtonText: action, cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  try {
    await http.put(`/admin/users/${row.id}/status`, { status: nextStatus })
    ElMessage.success(nextStatus === 0 ? '用户已禁用' : '用户已启用')
    loadUsers()
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  }
}

onMounted(loadUsers)
</script>

<template>
  <div class="admin-users">
    <header class="admin-page-heading">
      <div>
        <p class="admin-eyebrow">USERS</p>
        <h1>用户管理</h1>
        <p class="admin-page-subtitle">管理平台注册账号。账号被禁用后，已有登录状态也会立即失效。</p>
      </div>
    </header>

    <section class="admin-panel">
      <form class="admin-filter-form" @submit.prevent="applyFilters">
        <label class="admin-filter-item grow">
          <span>关键词</span>
          <el-input v-model="filters.keyword" placeholder="用户名、昵称、手机号或邮箱" clearable />
        </label>
        <label class="admin-filter-item">
          <span>角色</span>
          <el-select v-model="filters.role" placeholder="全部角色" clearable>
            <el-option
              v-for="option in roleOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </label>
        <label class="admin-filter-item">
          <span>账号状态</span>
          <el-select v-model="filters.status" placeholder="全部状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="已禁用" :value="0" />
          </el-select>
        </label>
        <div class="admin-filter-actions">
          <el-button type="primary" native-type="submit">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </form>
    </section>

    <section class="admin-panel admin-table-panel">
      <div class="admin-panel-header" style="padding: 18px 18px 0">
        <h2>用户列表</h2>
        <small>共 {{ total }} 位用户</small>
      </div>

      <el-table v-loading="loading" :data="users" row-key="id" stripe>
        <el-table-column prop="id" label="ID" width="70" />

        <el-table-column label="用户" min-width="190">
          <template #default="{ row }">
            <div class="user-cell">
              <span class="user-cell-avatar">
                <img v-if="row.avatar" :src="row.avatar" :alt="row.username" />
                <span v-else>{{ (row.nickname || row.username || '用').slice(0, 1) }}</span>
              </span>
              <span class="user-cell-text">
                <strong>{{ row.nickname || row.username }}</strong>
                <small>@{{ row.username }}</small>
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="角色" width="105">
          <template #default="{ row }">
            <el-tag
              :type="row.role === 'ADMIN' ? 'danger' : row.role === 'MERCHANT' ? 'warning' : 'info'"
              effect="light"
              round
            >
              {{ roleLabel(row.role) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="联系方式" min-width="180">
          <template #default="{ row }">
            <span>{{ row.phone || '未填写手机号' }}</span>
            <span class="admin-cell-sub">{{ row.email || '未填写邮箱' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light" round>
              {{ row.status === 1 ? '正常' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              :type="row.status === 1 ? 'danger' : 'success'"
              plain
              :disabled="row.id === currentUserId"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="total > pageSize" class="admin-pagination">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="page"
          @current-change="handlePageChange"
        />
      </div>
    </section>
  </div>
</template>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.user-cell-avatar {
  display: grid;
  width: 36px;
  height: 36px;
  flex: none;
  place-items: center;
  overflow: hidden;
  border-radius: 50%;
  color: #fff;
  background: linear-gradient(135deg, #e7a57d, #bf6a45);
  font-size: 13px;
  font-weight: 700;
}

.user-cell-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-cell-text {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.user-cell-text strong {
  overflow: hidden;
  color: var(--color-ink);
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-cell-text small {
  color: #9c9084;
  font-size: 12px;
}
</style>
