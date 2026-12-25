<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '@/api/http'
import { formatDateTime, formatPrice, formatRating } from '@/utils/format'

const loading = ref(false)
const merchants = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const categories = ref([])

const filters = reactive({
  keyword: '',
  auditStatus: '',
  onlineStatus: ''
})

const categoryNameMap = computed(() => {
  const map = {}
  for (const category of categories.value) {
    map[category.id] = category.name
  }
  return map
})

const auditDialogVisible = ref(false)
const auditTarget = ref(null)
const auditing = ref(false)
const auditForm = reactive({
  status: 1,
  auditRemark: ''
})

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const onlineLoadingIds = reactive(new Set())

const detailGallery = computed(() => {
  if (!detail.value) return []
  return [detail.value.coverImage, ...(detail.value.images || [])].filter(Boolean)
})

function auditStatusLabel(status) {
  return { 0: '待审核', 1: '已通过', 2: '已拒绝' }[status] || '未知'
}

function auditStatusType(status) {
  return { 0: 'warning', 1: 'success', 2: 'danger' }[status] || 'info'
}

async function loadCategories() {
  try {
    const result = await http.get('/admin/categories')
    categories.value = Array.isArray(result.data) ? result.data : []
  } catch {
    categories.value = []
  }
}

async function loadMerchants() {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.auditStatus !== '' && filters.auditStatus !== null) {
      params.auditStatus = filters.auditStatus
    }
    if (filters.onlineStatus !== '' && filters.onlineStatus !== null) {
      params.onlineStatus = filters.onlineStatus
    }
    const result = await http.get('/admin/merchants', { params })
    merchants.value = result.data?.records || []
    total.value = result.data?.total || 0
  } catch {
    merchants.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  page.value = 1
  loadMerchants()
}

function resetFilters() {
  filters.keyword = ''
  filters.auditStatus = ''
  filters.onlineStatus = ''
  page.value = 1
  loadMerchants()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  loadMerchants()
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
    await http.put(`/admin/merchants/${auditTarget.value.id}/audit`, {
      status: auditForm.status,
      auditRemark: auditForm.auditRemark.trim() || undefined
    })
    ElMessage.success(
      auditForm.status === 1 ? '商家已通过审核并自动上架' : '商家审核已拒绝'
    )
    auditDialogVisible.value = false
    loadMerchants()
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    auditing.value = false
  }
}

async function handleOnlineChange(row, enabled) {
  if (onlineLoadingIds.has(row.id)) return
  onlineLoadingIds.add(row.id)
  try {
    await http.put(`/admin/merchants/${row.id}/online`, {
      onlineStatus: enabled ? 1 : 0
    })
    row.onlineStatus = enabled ? 1 : 0
    ElMessage.success(enabled ? '商家已上架' : '商家已下架')
  } catch {
    // 失败时开关会回到原状态
  } finally {
    onlineLoadingIds.delete(row.id)
  }
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    const result = await http.get(`/admin/merchants/${row.id}`)
    detail.value = result.data
  } catch {
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadMerchants()
})
</script>

<template>
  <div class="admin-merchants">
    <header class="admin-page-heading">
      <div>
        <p class="admin-eyebrow">MERCHANTS</p>
        <h1>商家管理</h1>
        <p class="admin-page-subtitle">审核商家入驻信息，管理商家的上架与下架状态。</p>
      </div>
    </header>

    <section class="admin-panel">
      <form class="admin-filter-form" @submit.prevent="applyFilters">
        <label class="admin-filter-item grow">
          <span>关键词</span>
          <el-input v-model="filters.keyword" placeholder="搜索商家名称" clearable />
        </label>
        <label class="admin-filter-item">
          <span>审核状态</span>
          <el-select v-model="filters.auditStatus" placeholder="全部状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </label>
        <label class="admin-filter-item">
          <span>上架状态</span>
          <el-select v-model="filters.onlineStatus" placeholder="全部状态" clearable>
            <el-option label="已上架" :value="1" />
            <el-option label="已下架" :value="0" />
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
        <h2>商家列表</h2>
        <small>共 {{ total }} 家</small>
      </div>

      <el-table v-loading="loading" :data="merchants" row-key="id" stripe>
        <el-table-column label="封面" width="96">
          <template #default="{ row }">
            <el-image
              v-if="row.coverImage"
              :src="row.coverImage"
              fit="cover"
              class="admin-thumb"
              :preview-src-list="[row.coverImage]"
              preview-teleported
            />
            <span v-else class="admin-thumb placeholder">无图</span>
          </template>
        </el-table-column>

        <el-table-column label="商家" min-width="190">
          <template #default="{ row }">
            <span class="admin-cell-strong">{{ row.name }}</span>
            <span class="admin-cell-sub">ID：{{ row.id }} · {{ categoryNameMap[row.categoryId] || '未分类' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="地区" min-width="120">
          <template #default="{ row }">
            {{ row.city || '--' }} · {{ row.district || '--' }}
          </template>
        </el-table-column>

        <el-table-column label="人均" width="90">
          <template #default="{ row }">
            ¥{{ formatPrice(row.avgPrice) }}
          </template>
        </el-table-column>

        <el-table-column label="评分" width="85">
          <template #default="{ row }">
            <span class="rating-text">{{ formatRating(row.rating) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="审核状态" width="105">
          <template #default="{ row }">
            <el-tag :type="auditStatusType(row.auditStatus)" effect="light" round>
              {{ auditStatusLabel(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="上架状态" width="150">
          <template #default="{ row }">
            <div class="online-cell">
              <el-switch
                :model-value="row.auditStatus === 1 && row.onlineStatus === 1"
                :disabled="row.auditStatus !== 1"
                :loading="onlineLoadingIds.has(row.id)"
                @change="(value) => handleOnlineChange(row, value)"
              />
              <span class="online-text">
                {{ row.auditStatus === 1 && row.onlineStatus === 1 ? '已上架' : '未上架' }}
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <div class="admin-row-actions">
              <el-button size="small" @click="openDetail(row)">详情</el-button>
              <el-button size="small" type="primary" plain @click="openAudit(row)">
                {{ row.auditStatus === 0 ? '审核' : '重新审核' }}
              </el-button>
            </div>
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
      title="商家审核"
      width="min(520px, 92vw)"
      :close-on-click-modal="false"
    >
      <div v-if="auditTarget" class="audit-target">
        <span class="admin-cell-strong">{{ auditTarget.name }}</span>
        <span class="admin-cell-sub">
          当前状态：{{ auditStatusLabel(auditTarget.auditStatus) }}
        </span>
      </div>
      <el-form label-position="top">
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
            :rows="4"
            maxlength="255"
            show-word-limit
            placeholder="通过可以留空，拒绝时建议填写原因"
          />
        </el-form-item>
      </el-form>
      <p class="audit-tip">通过审核后商家会自动上架；拒绝后商家会下架并保留审核备注。</p>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditing" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>

    <el-drawer
      v-model="detailVisible"
      title="商家详情"
      size="min(680px, 92vw)"
      destroy-on-close
    >
      <div v-loading="detailLoading" class="detail-drawer">
        <template v-if="detail">
          <div class="detail-cover-wrap">
            <el-image
              v-if="detail.coverImage"
              :src="detail.coverImage"
              fit="cover"
              class="detail-cover"
              :preview-src-list="detailGallery"
              preview-teleported
            />
            <div v-else class="detail-cover placeholder">暂无封面</div>
          </div>

          <div v-if="detailGallery.length > 1" class="detail-gallery">
            <el-image
              v-for="(url, index) in detailGallery"
              :key="url + index"
              :src="url"
              fit="cover"
              class="detail-gallery-image"
              :preview-src-list="detailGallery"
              :initial-index="index"
              preview-teleported
            />
          </div>

          <el-descriptions :column="2" border class="detail-descriptions">
            <el-descriptions-item label="商家名称">{{ detail.name }}</el-descriptions-item>
            <el-descriptions-item label="分类">
              {{ categoryNameMap[detail.categoryId] || '未分类' }}
            </el-descriptions-item>
            <el-descriptions-item label="审核状态">
              <el-tag :type="auditStatusType(detail.auditStatus)" effect="light" round>
                {{ auditStatusLabel(detail.auditStatus) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="上架状态">
              {{ detail.auditStatus === 1 && detail.onlineStatus === 1 ? '已上架' : '未上架' }}
            </el-descriptions-item>
            <el-descriptions-item label="评分">{{ formatRating(detail.rating) }}</el-descriptions-item>
            <el-descriptions-item label="评价数">{{ detail.reviewCount || 0 }}</el-descriptions-item>
            <el-descriptions-item label="人均">¥{{ formatPrice(detail.avgPrice) }}</el-descriptions-item>
            <el-descriptions-item label="浏览量">{{ detail.viewCount || 0 }}</el-descriptions-item>
            <el-descriptions-item label="地区">
              {{ detail.city || '--' }} · {{ detail.district || '--' }}
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ detail.contactPhone || '--' }}</el-descriptions-item>
            <el-descriptions-item label="营业时间">{{ detail.businessHours || '--' }}</el-descriptions-item>
            <el-descriptions-item label="审核时间">{{ formatDateTime(detail.auditedAt) }}</el-descriptions-item>
            <el-descriptions-item label="地址" :span="2">{{ detail.address || '--' }}</el-descriptions-item>
            <el-descriptions-item label="审核备注" :span="2">{{ detail.auditRemark || '无' }}</el-descriptions-item>
            <el-descriptions-item label="简介" :span="2">{{ detail.description || '无' }}</el-descriptions-item>
          </el-descriptions>
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<style scoped>
.rating-text {
  color: #d88517;
  font-weight: 700;
}

.online-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.online-text {
  color: #95887b;
  font-size: 12px;
  white-space: nowrap;
}

.admin-thumb.placeholder {
  display: grid;
  place-items: center;
  color: #b4a698;
  font-size: 11px;
}

.audit-target {
  margin-bottom: 16px;
  padding: 12px 14px;
  border-radius: 12px;
  background: #fbf4ec;
}

.audit-tip {
  margin: 4px 0 0;
  color: #9b8e80;
  font-size: 12px;
  line-height: 1.7;
}

.detail-drawer {
  min-height: 200px;
}

.detail-cover-wrap {
  overflow: hidden;
  border-radius: 16px;
  background: #f1e9df;
}

.detail-cover {
  width: 100%;
  height: 230px;
}

.detail-cover.placeholder {
  display: grid;
  place-items: center;
  color: #b4a698;
  font-size: 14px;
}

.detail-gallery {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 12px;
}

.detail-gallery-image {
  width: 86px;
  height: 86px;
  border-radius: 10px;
  cursor: zoom-in;
}

.detail-descriptions {
  margin-top: 18px;
}

.detail-descriptions :deep(.el-descriptions__label) {
  color: #827467;
  font-weight: 600;
}
</style>
