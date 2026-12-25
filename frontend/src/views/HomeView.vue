<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Location, Search, StarFilled } from '@element-plus/icons-vue'
import http from '@/api/http'

const router = useRouter()

const banners = ref([])
const categories = ref([])
const merchants = ref([])
const loadingBanners = ref(true)
const loadingCategories = ref(true)
const loadingMerchants = ref(true)
const selectedCategoryId = ref(null)
const keyword = ref('')
const searchText = ref('')
const merchantTotal = ref(0)
const bannerHeight = ref('360px')

const selectedCategory = computed(() =>
  categories.value.find((item) => item.id === selectedCategoryId.value) || null
)

const categoryNameMap = computed(() => {
  const map = {}
  for (const category of categories.value) {
    map[category.id] = category.name
  }
  return map
})

const sectionTitle = computed(() => {
  if (selectedCategory.value) return `${selectedCategory.value.name}商家`
  if (keyword.value) return '搜索结果'
  return '人气商家'
})

const filterNote = computed(() => {
  const notes = []
  if (selectedCategory.value) notes.push(selectedCategory.value.name)
  if (keyword.value) notes.push(`关键词“${keyword.value}”`)
  return notes.join(' · ')
})

const moreQuery = computed(() => {
  const query = {}
  if (selectedCategoryId.value !== null) query.categoryId = selectedCategoryId.value
  if (keyword.value) query.keyword = keyword.value
  return query
})

function formatRating(value) {
  const number = Number(value)
  return Number.isFinite(number) ? number.toFixed(1) : '0.0'
}

function formatPrice(value) {
  const number = Number(value)
  if (!Number.isFinite(number)) return '--'
  return Number.isInteger(number) ? String(number) : number.toFixed(1)
}

function coverInitial(name) {
  return name ? name.slice(0, 2) : '好店'
}

function updateBannerHeight() {
  if (typeof window === 'undefined') return
  if (window.innerWidth < 640) bannerHeight.value = '200px'
  else if (window.innerWidth < 1024) bannerHeight.value = '280px'
  else bannerHeight.value = '360px'
}

async function loadBanners() {
  loadingBanners.value = true
  try {
    const result = await http.get('/banners')
    banners.value = Array.isArray(result.data) ? result.data : []
  } catch {
    banners.value = []
  } finally {
    loadingBanners.value = false
  }
}

async function loadCategories() {
  loadingCategories.value = true
  try {
    const result = await http.get('/categories')
    categories.value = Array.isArray(result.data) ? result.data : []
  } catch {
    categories.value = []
  } finally {
    loadingCategories.value = false
  }
}

async function loadMerchants() {
  loadingMerchants.value = true
  try {
    const params = { page: 1, size: 8 }
    if (selectedCategoryId.value !== null) params.categoryId = selectedCategoryId.value
    if (keyword.value) params.keyword = keyword.value
    const result = await http.get('/merchants', { params })
    merchants.value = result.data?.records || []
    merchantTotal.value = result.data?.total || 0
  } catch {
    merchants.value = []
    merchantTotal.value = 0
  } finally {
    loadingMerchants.value = false
  }
}

function selectCategory(categoryId) {
  selectedCategoryId.value = categoryId
  loadMerchants()
}

function handleSearch() {
  keyword.value = searchText.value.trim()
  loadMerchants()
}

function handleSearchClear() {
  searchText.value = ''
  keyword.value = ''
  loadMerchants()
}

function resetFilters() {
  selectedCategoryId.value = null
  keyword.value = ''
  searchText.value = ''
  loadMerchants()
}

function handleBannerClick(banner) {
  if (!banner?.linkUrl) return
  if (banner.linkUrl.startsWith('/')) {
    router.push(banner.linkUrl)
  } else if (/^https?:\/\//.test(banner.linkUrl)) {
    window.open(banner.linkUrl, '_blank', 'noopener')
  }
}

onMounted(() => {
  updateBannerHeight()
  window.addEventListener('resize', updateBannerHeight)
  loadBanners()
  loadCategories()
  loadMerchants()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', updateBannerHeight)
})
</script>

<template>
  <div class="home-page">
    <section class="banner-section" aria-label="精选推荐">
      <el-carousel
        v-if="!loadingBanners && banners.length"
        :height="bannerHeight"
        :interval="5000"
        arrow="hover"
      >
        <el-carousel-item v-for="banner in banners" :key="banner.id">
          <button type="button" class="banner-slide" @click="handleBannerClick(banner)">
            <img :src="banner.imageUrl" :alt="banner.title" />
          </button>
        </el-carousel-item>
      </el-carousel>
      <div
        v-else-if="loadingBanners"
        class="banner-skeleton"
        :style="{ height: bannerHeight }"
      ></div>
      <div
        v-else
        class="hero-fallback"
        :style="{ minHeight: bannerHeight }"
      >
        <p class="hero-eyebrow">LOCAL LIFE</p>
        <h1>发现身边的好店</h1>
        <p>从一顿饭、一杯咖啡，到一次周末小旅行。</p>
      </div>
    </section>

    <section class="categories-section" aria-label="商家分类">
      <div class="section-heading">
        <div>
          <p class="section-kicker">逛一逛</p>
          <h2>商家分类</h2>
        </div>
        <p class="section-note">按分类找店，发现附近的宝藏</p>
      </div>

      <div v-if="loadingCategories" class="category-grid">
        <div v-for="n in 6" :key="n" class="category-item category-skeleton"></div>
      </div>
      <div v-else class="category-grid">
        <button
          type="button"
          class="category-item"
          :class="{ active: selectedCategoryId === null }"
          @click="selectCategory(null)"
        >
          <span class="category-icon all">✦</span>
          <span class="category-name">全部</span>
        </button>
        <button
          v-for="category in categories"
          :key="category.id"
          type="button"
          class="category-item"
          :class="{ active: selectedCategoryId === category.id }"
          @click="selectCategory(category.id)"
        >
          <span class="category-icon">{{ category.icon || '🏷️' }}</span>
          <span class="category-name">{{ category.name }}</span>
        </button>
      </div>
    </section>

    <section class="merchant-section" aria-label="商家列表">
      <div class="section-heading merchant-heading">
        <div>
          <p class="section-kicker">城市好店</p>
          <h2>{{ sectionTitle }}</h2>
          <p class="section-note">
            <template v-if="filterNote">{{ filterNote }} · </template>
            共 {{ merchantTotal }} 家
          </p>
        </div>

        <form class="search-form" @submit.prevent="handleSearch">
          <el-input
            v-model="searchText"
            placeholder="搜索商家名称，例如：火锅"
            clearable
            @clear="handleSearchClear"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" native-type="submit" round>搜索</el-button>
        </form>
      </div>

      <div v-if="loadingMerchants" class="merchant-grid">
        <div v-for="n in 4" :key="n" class="merchant-card merchant-skeleton"></div>
      </div>
      <div v-else-if="merchants.length" class="merchant-grid">
        <router-link
          v-for="merchant in merchants"
          :key="merchant.id"
          :to="{ name: 'merchant-detail', params: { id: merchant.id } }"
          class="merchant-card"
        >
          <div class="merchant-cover">
            <img
              v-if="merchant.coverImage"
              :src="merchant.coverImage"
              :alt="merchant.name"
              loading="lazy"
            />
            <div v-else class="cover-fallback">{{ coverInitial(merchant.name) }}</div>
            <span class="merchant-category">
              {{ categoryNameMap[merchant.categoryId] || '精选商家' }}
            </span>
          </div>

          <div class="merchant-body">
            <div class="merchant-title-row">
              <h3>{{ merchant.name }}</h3>
              <span class="merchant-rating">
                <el-icon><StarFilled /></el-icon>
                {{ formatRating(merchant.rating) }}
              </span>
            </div>

            <p class="merchant-description">
              {{ merchant.description || '这家店还没有填写简介。' }}
            </p>

            <div class="merchant-meta">
              <span class="meta-location">
                <el-icon><Location /></el-icon>
                {{ merchant.city }} · {{ merchant.district }}
              </span>
              <span>人均 ¥{{ formatPrice(merchant.avgPrice) }}</span>
            </div>

            <div class="merchant-footer">
              <span>{{ merchant.reviewCount || 0 }} 条评价</span>
              <span>{{ merchant.viewCount || 0 }} 人浏览</span>
            </div>
          </div>
        </router-link>
      </div>
      <el-empty v-else description="没有找到符合条件的商家">
        <el-button @click="resetFilters">重置筛选</el-button>
      </el-empty>

      <div v-if="!loadingMerchants && merchants.length" class="more-merchants">
        <router-link :to="{ name: 'merchants', query: moreQuery }" class="more-merchants-link">
          查看全部好店 →
        </router-link>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home-page {
  width: min(var(--content-width), 100%);
  margin: 0 auto;
  padding: 26px 24px 62px;
}

.banner-section {
  margin-bottom: 42px;
}

.banner-slide {
  display: block;
  width: 100%;
  height: 100%;
  padding: 0;
  overflow: hidden;
  border: 0;
  border-radius: var(--radius-lg);
  background: #1e1a16;
  cursor: pointer;
  text-align: left;
}

.banner-slide img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.banner-slide:hover img {
  transform: scale(1.025);
}

.banner-skeleton,
.hero-fallback {
  width: 100%;
  overflow: hidden;
  border-radius: var(--radius-lg);
}

.banner-skeleton {
  background: linear-gradient(100deg, #e6dfd6 20%, #f3eee7 40%, #e6dfd6 60%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite linear;
}

.hero-fallback {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 62px 58px;
  color: #fff;
  background:
    radial-gradient(circle at 86% 18%, rgba(255, 255, 255, 0.25), transparent 30%),
    linear-gradient(120deg, #2a1810, #93431f 57%, #eda16d);
}

.hero-eyebrow {
  margin: 0 0 12px;
  color: rgba(255, 255, 255, 0.68);
  font-size: 12px;
  letter-spacing: 0.26em;
}

.hero-fallback h1 {
  margin: 0;
  font-size: clamp(32px, 5vw, 54px);
  line-height: 1.1;
  letter-spacing: 0.04em;
}

.hero-fallback p:last-child {
  margin: 18px 0 0;
  color: rgba(255, 255, 255, 0.82);
  font-size: 16px;
}

.section-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 20px;
}

.section-heading h2 {
  margin: 6px 0 0;
  color: var(--color-ink);
  font-size: clamp(25px, 2.4vw, 32px);
  line-height: 1.2;
  letter-spacing: 0.02em;
}

.section-kicker {
  margin: 0;
  color: var(--color-primary);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.18em;
}

.section-note {
  margin: 9px 0 0;
  color: var(--color-muted);
  font-size: 13px;
  line-height: 1.6;
}

.categories-section {
  margin-bottom: 52px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(86px, 1fr));
  gap: 12px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 9px;
  min-height: 102px;
  padding: 16px 8px;
  border: 1px solid var(--color-line);
  border-radius: 18px;
  color: var(--color-ink);
  background: rgba(255, 255, 255, 0.9);
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease,
    background 0.2s ease;
}

.category-item:hover {
  transform: translateY(-3px);
  border-color: #eab296;
  box-shadow: 0 10px 22px rgba(99, 62, 30, 0.09);
}

.category-item.active {
  border-color: var(--color-primary);
  background: #fff4ed;
  box-shadow: 0 10px 24px rgba(232, 102, 61, 0.13);
}

.category-icon {
  font-size: 27px;
  line-height: 1;
}

.category-icon.all {
  color: var(--color-primary);
  font-size: 32px;
}

.category-name {
  font-size: 13px;
  line-height: 1.2;
}

.category-skeleton {
  min-height: 102px;
  border-color: transparent;
  background: linear-gradient(100deg, #e6dfd6 20%, #f3eee7 40%, #e6dfd6 60%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite linear;
  pointer-events: none;
}

.merchant-heading {
  align-items: center;
}

.search-form {
  display: flex;
  align-items: center;
  gap: 10px;
  width: min(430px, 100%);
}

.search-form :deep(.el-input) {
  flex: 1;
}

.search-form :deep(.el-input__wrapper) {
  border-radius: 999px;
  box-shadow: 0 0 0 1px #e7ded3 inset;
  background: rgba(255, 255, 255, 0.92);
}

.search-form :deep(.el-button) {
  min-width: 78px;
  box-shadow: 0 8px 18px rgba(232, 102, 61, 0.22);
}

.merchant-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.merchant-card {
  display: block;
  overflow: hidden;
  border: 1px solid rgba(232, 225, 216, 0.95);
  border-radius: 20px;
  color: inherit;
  background: var(--color-card);
  box-shadow: 0 10px 28px rgba(75, 52, 28, 0.055);
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.merchant-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 34px rgba(75, 52, 28, 0.11);
}

.more-merchants {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}

.more-merchants-link {
  padding: 11px 22px;
  border: 1px solid #eab296;
  border-radius: 999px;
  color: var(--color-primary-dark);
  background: #fff7f2;
  font-size: 14px;
  font-weight: 600;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.more-merchants-link:hover {
  border-color: var(--color-primary);
  background: #fff0e7;
}

.merchant-skeleton {
  min-height: 362px;
  border-color: transparent;
  background: linear-gradient(100deg, #e6dfd6 20%, #f3eee7 40%, #e6dfd6 60%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite linear;
}

.merchant-cover {
  position: relative;
  overflow: hidden;
  aspect-ratio: 16 / 10;
  background: #d7cfc5;
}

.merchant-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s ease;
}

.merchant-card:hover .merchant-cover img {
  transform: scale(1.045);
}

.cover-fallback {
  display: grid;
  width: 100%;
  height: 100%;
  place-items: center;
  color: #fff;
  background: linear-gradient(135deg, #d59a70, #9b5534);
  font-size: 30px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.merchant-category {
  position: absolute;
  top: 14px;
  left: 14px;
  padding: 5px 11px;
  border-radius: 999px;
  color: #fff;
  background: rgba(25, 19, 14, 0.6);
  font-size: 12px;
  backdrop-filter: blur(6px);
}

.merchant-body {
  padding: 17px 18px 15px;
}

.merchant-title-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.merchant-title-row h3 {
  margin: 0;
  color: var(--color-ink);
  font-size: 18px;
  line-height: 1.4;
}

.merchant-rating {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  flex: none;
  color: #d88517;
  font-size: 14px;
  font-weight: 700;
}

.merchant-description {
  display: -webkit-box;
  min-height: 44px;
  margin: 10px 0 14px;
  overflow: hidden;
  color: var(--color-muted);
  font-size: 13px;
  line-height: 1.65;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.merchant-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 14px;
  color: #6e645a;
  font-size: 12px;
}

.meta-location {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.merchant-footer {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-top: 15px;
  padding-top: 12px;
  border-top: 1px solid #f0e9e1;
  color: #9a9086;
  font-size: 12px;
}

@keyframes shimmer {
  to {
    background-position: -200% 0;
  }
}

@media (max-width: 768px) {
  .home-page {
    padding: 18px 16px 46px;
  }

  .banner-section {
    margin-bottom: 32px;
  }

  .section-heading {
    flex-direction: column;
    align-items: stretch;
    gap: 14px;
  }

  .merchant-heading {
    align-items: stretch;
  }

  .search-form {
    width: 100%;
  }

  .hero-fallback {
    padding: 38px 26px;
  }

  .category-grid {
    grid-template-columns: repeat(auto-fill, minmax(88px, 1fr));
    gap: 10px;
  }

  .category-item {
    min-height: 92px;
    padding: 12px 6px;
    border-radius: 16px;
  }

  .category-name {
    font-size: 12px;
  }

  .merchant-grid {
    grid-template-columns: 1fr;
  }
}
</style>
