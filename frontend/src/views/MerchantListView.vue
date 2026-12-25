<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import http from '@/api/http'
import { getMerchants } from '@/api/merchant'
import MerchantCard from '@/components/MerchantCard.vue'

const route = useRoute()
const router = useRouter()

const categories = ref([])
const merchants = ref([])
const loading = ref(true)
const total = ref(0)
const page = ref(1)
const pageSize = 8

const filters = reactive({
  keyword: '',
  categoryId: null,
  city: '',
  district: '',
  minPrice: null,
  maxPrice: null,
  minRating: null,
  sort: ''
})

const sortOptions = [
  { label: '综合排序', value: '' },
  { label: '评分优先', value: 'rating' },
  { label: '人气优先', value: 'popular' },
  { label: '人均从低到高', value: 'priceAsc' },
  { label: '人均从高到低', value: 'priceDesc' }
]

const ratingOptions = [
  { label: '3.0 分以上', value: 3 },
  { label: '3.5 分以上', value: 3.5 },
  { label: '4.0 分以上', value: 4 },
  { label: '4.5 分以上', value: 4.5 }
]

const categoryNameMap = computed(() => {
  const map = {}
  for (const category of categories.value) {
    map[category.id] = category.name
  }
  return map
})

function numberOrNull(value) {
  if (value === null || value === undefined || value === '') return null
  const number = Number(value)
  return Number.isFinite(number) ? number : null
}

function readQuery() {
  const query = route.query
  filters.keyword = typeof query.keyword === 'string' ? query.keyword : ''
  filters.categoryId = numberOrNull(query.categoryId)
  filters.city = typeof query.city === 'string' ? query.city : ''
  filters.district = typeof query.district === 'string' ? query.district : ''
  filters.minPrice = numberOrNull(query.minPrice)
  filters.maxPrice = numberOrNull(query.maxPrice)
  filters.minRating = numberOrNull(query.minRating)
  filters.sort = typeof query.sort === 'string' ? query.sort : ''
  page.value = Math.max(1, numberOrNull(query.page) || 1)
}

function buildQuery() {
  const query = {}
  const keyword = filters.keyword.trim()
  if (keyword) query.keyword = keyword
  if (filters.categoryId !== null && filters.categoryId !== undefined && filters.categoryId !== '') {
    query.categoryId = filters.categoryId
  }
  if (filters.city.trim()) query.city = filters.city.trim()
  if (filters.district.trim()) query.district = filters.district.trim()
  if (numberOrNull(filters.minPrice) !== null) query.minPrice = numberOrNull(filters.minPrice)
  if (numberOrNull(filters.maxPrice) !== null) query.maxPrice = numberOrNull(filters.maxPrice)
  if (numberOrNull(filters.minRating) !== null) query.minRating = numberOrNull(filters.minRating)
  if (filters.sort) query.sort = filters.sort
  if (page.value > 1) query.page = page.value
  return query
}

async function loadCategories() {
  try {
    const result = await http.get('/categories')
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
    if (numberOrNull(filters.categoryId) !== null) params.categoryId = numberOrNull(filters.categoryId)
    if (filters.city.trim()) params.city = filters.city.trim()
    if (filters.district.trim()) params.district = filters.district.trim()
    if (numberOrNull(filters.minPrice) !== null) params.minPrice = numberOrNull(filters.minPrice)
    if (numberOrNull(filters.maxPrice) !== null) params.maxPrice = numberOrNull(filters.maxPrice)
    if (numberOrNull(filters.minRating) !== null) params.minRating = numberOrNull(filters.minRating)
    if (filters.sort) params.sort = filters.sort

    const result = await getMerchants(params)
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
  const minPrice = numberOrNull(filters.minPrice)
  const maxPrice = numberOrNull(filters.maxPrice)
  if (minPrice !== null && maxPrice !== null && minPrice > maxPrice) {
    ElMessage.warning('最低人均不能大于最高人均')
    return
  }

  page.value = 1
  router.push({ name: 'merchants', query: buildQuery() })
}

function resetFilters() {
  filters.keyword = ''
  filters.categoryId = null
  filters.city = ''
  filters.district = ''
  filters.minPrice = null
  filters.maxPrice = null
  filters.minRating = null
  filters.sort = ''
  page.value = 1
  router.push({ name: 'merchants', query: {} })
}

function handlePageChange(nextPage) {
  page.value = nextPage
  router.push({ name: 'merchants', query: buildQuery() })
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch(
  () => route.query,
  () => {
    if (route.name !== 'merchants') return
    readQuery()
    loadMerchants()
  },
  { immediate: true }
)

onMounted(loadCategories)
</script>

<template>
  <div class="merchant-list-page">
    <header class="page-heading">
      <div>
        <p class="page-eyebrow">ALL MERCHANTS</p>
        <h1>发现好店</h1>
        <p class="page-subtitle">按分类、地区、人均和评分，筛选适合今天的去处。</p>
      </div>
      <router-link to="/" class="back-link">返回首页</router-link>
    </header>

    <section class="filter-panel" aria-label="商家筛选">
      <form class="filter-grid" @submit.prevent="applyFilters">
        <label class="filter-field keyword-field">
          <span>关键词</span>
          <el-input v-model="filters.keyword" placeholder="搜索商家名称，例如：火锅" clearable>
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </label>

        <label class="filter-field">
          <span>分类</span>
          <el-select v-model="filters.categoryId" placeholder="全部分类" clearable>
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </label>

        <label class="filter-field">
          <span>城市</span>
          <el-input v-model="filters.city" placeholder="例如：杭州" clearable />
        </label>

        <label class="filter-field">
          <span>区县</span>
          <el-input v-model="filters.district" placeholder="例如：西湖区" clearable />
        </label>

        <label class="filter-field">
          <span>最低评分</span>
          <el-select v-model="filters.minRating" placeholder="不限" clearable>
            <el-option
              v-for="option in ratingOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </label>

        <label class="filter-field price-field">
          <span>人均价格</span>
          <div class="price-range">
            <el-input-number
              v-model="filters.minPrice"
              :min="0"
              :step="10"
              :controls="false"
              placeholder="最低"
            />
            <span class="price-separator">—</span>
            <el-input-number
              v-model="filters.maxPrice"
              :min="0"
              :step="10"
              :controls="false"
              placeholder="最高"
            />
          </div>
        </label>

        <div class="filter-actions">
          <el-button type="primary" native-type="submit">筛选</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </form>
    </section>

    <section class="result-section" aria-label="商家列表">
      <div class="result-head">
        <div>
          <p class="page-eyebrow">MERCHANTS</p>
          <h2>找到 <strong>{{ total }}</strong> 家好店</h2>
        </div>
        <div class="sort-box">
          <span>排序</span>
          <el-select v-model="filters.sort" placeholder="综合排序" @change="applyFilters">
            <el-option
              v-for="option in sortOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </div>
      </div>

      <div v-if="loading" class="merchant-grid">
        <div v-for="n in 8" :key="n" class="card-skeleton"></div>
      </div>

      <div v-else-if="merchants.length" class="merchant-grid">
        <MerchantCard
          v-for="merchant in merchants"
          :key="merchant.id"
          :merchant="merchant"
          :category-name="categoryNameMap[merchant.categoryId]"
        />
      </div>

      <el-empty v-else description="没有找到符合条件的商家">
        <el-button type="primary" @click="resetFilters">清空筛选条件</el-button>
      </el-empty>

      <div v-if="total > pageSize" class="pagination-wrap">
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
.merchant-list-page {
  width: min(var(--content-width), 100%);
  margin: 0 auto;
  padding: 34px 24px 64px;
}

.page-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 24px;
}

.page-eyebrow {
  margin: 0;
  color: var(--color-primary);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.18em;
}

.page-heading h1 {
  margin: 7px 0 0;
  color: var(--color-ink);
  font-size: clamp(30px, 3.2vw, 40px);
  line-height: 1.15;
  letter-spacing: 0.04em;
}

.page-subtitle {
  margin: 11px 0 0;
  color: var(--color-muted);
  font-size: 14px;
  line-height: 1.7;
}

.back-link {
  flex: none;
  padding: 9px 16px;
  border: 1px solid var(--color-line);
  border-radius: 999px;
  color: #64574b;
  background: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  transition: border-color 0.2s ease, color 0.2s ease, background 0.2s ease;
}

.back-link:hover {
  border-color: #eab296;
  color: var(--color-primary-dark);
  background: #fff7f2;
}

.filter-panel {
  margin-bottom: 28px;
  padding: 22px 24px;
  border: 1px solid var(--color-line);
  border-radius: 22px;
  background: #fff;
  box-shadow: 0 10px 28px rgba(75, 52, 28, 0.055);
}

.filter-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 17px 16px;
  align-items: end;
}

.filter-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.filter-field > span {
  color: #66594d;
  font-size: 13px;
  font-weight: 600;
}

.keyword-field,
.price-field {
  grid-column: span 2;
}

.price-range {
  display: flex;
  align-items: center;
  gap: 9px;
}

.price-range :deep(.el-input-number) {
  flex: 1;
  width: 100%;
}

.price-range :deep(.el-input__wrapper) {
  border-radius: 10px;
}

.price-separator {
  color: #9c9084;
  flex: none;
}

.filter-actions {
  display: flex;
  grid-column: 1 / -1;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 2px;
}

.result-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 18px;
}

.result-head h2 {
  margin: 7px 0 0;
  color: var(--color-ink);
  font-size: 25px;
  line-height: 1.2;
}

.result-head h2 strong {
  color: var(--color-primary);
  font-size: 28px;
}

.sort-box {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--color-muted);
  font-size: 13px;
}

.sort-box :deep(.el-select) {
  width: 170px;
}

.merchant-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.card-skeleton {
  min-height: 360px;
  border-radius: 20px;
  background: linear-gradient(100deg, #e6dfd6 20%, #f3eee7 40%, #e6dfd6 60%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite linear;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@keyframes shimmer {
  to {
    background-position: -200% 0;
  }
}

@media (max-width: 900px) {
  .filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .keyword-field,
  .price-field {
    grid-column: span 2;
  }
}

@media (max-width: 640px) {
  .merchant-list-page {
    padding: 22px 16px 46px;
  }

  .page-heading,
  .result-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .filter-panel {
    padding: 18px 16px;
  }

  .filter-grid {
    grid-template-columns: 1fr;
  }

  .keyword-field,
  .price-field {
    grid-column: span 1;
  }

  .filter-actions {
    grid-column: span 1;
  }

  .sort-box {
    width: 100%;
  }

  .sort-box :deep(.el-select) {
    flex: 1;
    width: auto;
  }

  .merchant-grid {
    grid-template-columns: 1fr;
  }
}
</style>
