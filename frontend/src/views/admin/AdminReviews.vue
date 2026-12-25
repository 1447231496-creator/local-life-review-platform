<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '@/api/http'
import {
  formatDate,
  formatDateTime,
  reviewStatusLabel,
  reviewStatusType
} from '@/utils/format'

const loading = ref(false)
const reviews = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const filters = reactive({ status: '' })

const auditDialogVisible = ref(false)
const auditTarget = ref(null)
const auditing = ref(false)
const auditForm = reactive({
  status: 1,
  auditRemark: ''
})

async function loadReviews() {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize }
    if (filters.status !== '' && filters.status !== null) {
      params.status = filters.status
    }
    const result = await http.get('/admin/reviews', { params })
    reviews.value = result.data?.records || []
    total.value = result.data?.total || 0
  } catch {
    reviews.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  page.value = 1
  loadReviews()
}

function resetFilters() {
  filters.status = ''
  page.value = 1
  loadReviews()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  loadReviews()
}

function openAudit(row) {
  auditTarget.value = row
  auditForm.status = 1
  auditForm.auditRemark = row.auditRemark || ''
  auditDialogVisible.value = true
}

async function submitAudit() {
  if (!auditTarget.value || auditing.value) return
  auditing.value = true
  try {
    await http.put(`/admin/reviews/${auditTarget.value.id}/audit`, {
      status: auditForm.status,
      auditRemark: auditForm.auditRemark.trim() || undefined
    })
    ElMessage.success(
      auditForm.status === 1 ? '评价已通过审核' : '评价已拒绝'
    )
    auditDialogVisible.value = false
    loadReviews()
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    auditing.value = false
  }
}

onMounted(loadReviews)
</script>

<template>
  <div class="admin-reviews">
    <header class="admin-page-heading">
      <div>
        <p class="admin-eyebrow">REVIEWS</p>
        <h1>评价审核</h1>
        <p class="admin-page-subtitle">审核用户提交的评价，审核通过后会展示在商家详情页。</p>
      </div>
    </header>

    <section class="admin-panel">
      <form class="admin-filter-form" @submit.prevent="applyFilters">
        <label class="admin-filter-item">
          <span>审核状态</span>
          <el-select v-model="filters.status" placeholder="全部状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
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
        <h2>评价列表</h2>
        <small>共 {{ total }} 条</small>
      </div>

      <el-table v-loading="loading" :data="reviews" row-key="id" stripe>
        <el-table-column prop="id" label="ID" width="60" />

        <el-table-column label="用户" min-width="110">
          <template #default="{ row }">
            <span class="admin-cell-strong">{{ row.nickname || `用户 ${row.userId}` }}</span>
            <span class="admin-cell-sub">ID：{{ row.userId }}</span>
          </template>
        </el-table-column>

        <el-table-column label="商家" min-width="140">
          <template #default="{ row }">
            <span class="admin-cell-strong">{{ row.merchantName || `商家 ${row.merchantId}` }}</span>
            <span class="admin-cell-sub">ID：{{ row.merchantId }}</span>
          </template>
        </el-table-column>

        <el-table-column label="评分" width="80">
          <template #default="{ row }">
            <span class="rating-text">{{ row.rating }} 星</span>
          </template>
        </el-table-column>

        <el-table-column label="评价内容" min-width="190">
          <template #default="{ row }">
            <span class="admin-cell-content">{{ row.content }}</span>
          </template>
        </el-table-column>

        <el-table-column label="图片" width="95">
          <template #default="{ row }">
            <div v-if="row.images && row.images.length" class="review-table-images">
              <el-image
                v-for="(url, index) in row.images.slice(0, 2)"
                :key="url + index"
                :src="url"
                fit="cover"
                class="admin-mini-thumb"
                :preview-src-list="row.images"
                :initial-index="index"
                preview-teleported
              />
              <span v-if="row.images.length > 2" class="more-image-count">
                +{{ row.images.length - 2 }}
              </span>
            </div>
            <span v-else>--</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="95">
          <template #default="{ row }">
            <el-tag :type="reviewStatusType(row.status)" effect="light" round>
              {{ reviewStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="提交时间" width="120">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" plain @click="openAudit(row)">
              {{ row.status === 0 ? '审核' : '重新审核' }}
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

    <el-dialog
      v-model="auditDialogVisible"
      title="评价审核"
      width="min(620px, 92vw)"
      :close-on-click-modal="false"
    >
      <div v-if="auditTarget" class="review-audit-detail">
        <div class="review-audit-meta">
          <div>
            <strong>{{ auditTarget.nickname || `用户 ${auditTarget.userId}` }}</strong>
            <span>{{ auditTarget.merchantName || `商家 ${auditTarget.merchantId}` }}</span>
          </div>
          <el-tag :type="reviewStatusType(auditTarget.status)" effect="light" round>
            {{ reviewStatusLabel(auditTarget.status) }}
          </el-tag>
        </div>

        <div class="review-audit-rating">
          <el-rate :model-value="auditTarget.rating" disabled size="small" />
          <span>{{ formatDateTime(auditTarget.createdAt) }}</span>
        </div>

        <p class="review-audit-content">{{ auditTarget.content }}</p>

        <div v-if="auditTarget.images && auditTarget.images.length" class="review-audit-images">
          <el-image
            v-for="(url, index) in auditTarget.images"
            :key="url + index"
            :src="url"
            fit="cover"
            class="review-audit-image"
            :preview-src-list="auditTarget.images"
            :initial-index="index"
            preview-teleported
          />
        </div>

        <p v-if="auditTarget.auditedAt" class="review-audit-note">
          上次审核时间：{{ formatDateTime(auditTarget.auditedAt) }}
        </p>
      </div>

      <el-form label-position="top" class="review-audit-form">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.status">
            <el-radio-button :value="1">通过</el-radio-button>
            <el-radio-button :value="2">拒绝</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input
            v-model="auditForm.auditRemark"
            type="textarea"
            :rows="3"
            maxlength="255"
            show-word-limit
            placeholder="拒绝时建议填写原因"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditing" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.rating-text {
  color: #d88517;
  font-weight: 700;
}

.review-table-images {
  display: flex;
  align-items: center;
  gap: 5px;
}

.admin-mini-thumb {
  width: 36px;
  height: 36px;
  border-radius: 7px;
  background: #f2ebe3;
  cursor: zoom-in;
}

.more-image-count {
  color: #9b8f83;
  font-size: 12px;
}

.review-audit-detail {
  padding: 15px 16px;
  border: 1px solid var(--color-line);
  border-radius: 14px;
  background: #fbf8f4;
}

.review-audit-meta {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.review-audit-meta strong {
  display: block;
  color: var(--color-ink);
  font-size: 14px;
}

.review-audit-meta span {
  display: block;
  margin-top: 4px;
  color: var(--color-muted);
  font-size: 12px;
}

.review-audit-rating {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 12px;
  color: #9a8d80;
  font-size: 12px;
}

.review-audit-content {
  margin: 13px 0 0;
  color: #4a4037;
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.review-audit-images {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  margin-top: 13px;
}

.review-audit-image {
  width: 88px;
  height: 88px;
  border-radius: 10px;
  cursor: zoom-in;
}

.review-audit-note {
  margin: 12px 0 0;
  color: #a19588;
  font-size: 12px;
}

.review-audit-form {
  margin-top: 18px;
}
</style>
