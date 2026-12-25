<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { StarFilled } from '@element-plus/icons-vue'
import http from '@/api/http'
import { getMerchantDetail, getMerchantReviews } from '@/api/merchant'
import {
  addFavorite,
  createReview,
  getFavoriteStatus,
  getReviewLikeStatus,
  likeReview,
  removeFavorite,
  unlikeReview,
  uploadImage
} from '@/api/user'
import { useUserStore } from '@/stores/user'
import { formatDateTime, formatPrice, formatRating } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const notFound = ref(false)
const merchant = ref(null)
const categories = ref([])
const galleryHeight = ref('380px')
const favoriteLoading = ref(false)
const isFavorite = ref(false)

const galleries = computed(() => {
  if (!merchant.value) return []
  const urls = [merchant.value.coverImage, ...(merchant.value.images || [])].filter(Boolean)
  return [...new Set(urls)]
})

const categoryName = computed(() => {
  const category = categories.value.find((item) => item.id === merchant.value?.categoryId)
  return category?.name || '精选商家'
})

const fullAddress = computed(() => {
  if (!merchant.value) return '--'
  return (
    merchant.value.address ||
    [merchant.value.city, merchant.value.district].filter(Boolean).join(' ') ||
    '--'
  )
})

const reviews = ref([])
const reviewPage = ref(1)
const reviewSize = 5
const reviewTotal = ref(0)
const reviewsLoading = ref(false)
const reviewSectionRef = ref()
const likedMap = reactive({})
const likingIds = reactive(new Set())

const reviewDialogVisible = ref(false)
const reviewFormRef = ref()
const reviewSubmitting = ref(false)
const reviewImageUploading = ref(false)
const reviewFileInputRef = ref()
const reviewForm = reactive({
  rating: 5,
  content: '',
  images: []
})
const reviewRules = {
  content: [
    { required: true, message: '请写下你的真实体验', trigger: 'blur' },
    { max: 1000, message: '评价内容不能超过 1000 字', trigger: 'blur' }
  ]
}

function updateGalleryHeight() {
  if (typeof window === 'undefined') return
  if (window.innerWidth < 640) galleryHeight.value = '230px'
  else if (window.innerWidth < 1024) galleryHeight.value = '300px'
  else galleryHeight.value = '390px'
}

async function loadCategories() {
  try {
    const result = await http.get('/categories')
    categories.value = Array.isArray(result.data) ? result.data : []
  } catch {
    categories.value = []
  }
}

async function loadFavoriteStatus() {
  if (!userStore.isLoggedIn || !merchant.value) {
    isFavorite.value = false
    return
  }
  try {
    const result = await getFavoriteStatus(merchant.value.id)
    isFavorite.value = Boolean(result.data)
  } catch {
    isFavorite.value = false
  }
}

async function loadLikedStatuses() {
  for (const key of Object.keys(likedMap)) {
    delete likedMap[key]
  }
  if (!userStore.isLoggedIn) return

  await Promise.all(
    reviews.value.map(async (review) => {
      try {
        const result = await getReviewLikeStatus(review.id)
        likedMap[review.id] = Boolean(result.data)
      } catch {
        likedMap[review.id] = false
      }
    })
  )
}

async function loadReviews() {
  if (!merchant.value) return
  reviewsLoading.value = true
  try {
    const result = await getMerchantReviews(merchant.value.id, {
      page: reviewPage.value,
      size: reviewSize
    })
    reviews.value = result.data?.records || []
    reviewTotal.value = result.data?.total || 0
    await loadLikedStatuses()
  } catch {
    reviews.value = []
    reviewTotal.value = 0
  } finally {
    reviewsLoading.value = false
  }
}

async function loadMerchant() {
  loading.value = true
  notFound.value = false
  reviewPage.value = 1
  reviews.value = []
  reviewTotal.value = 0
  isFavorite.value = false

  try {
    const result = await getMerchantDetail(route.params.id)
    merchant.value = result.data
    await Promise.all([loadFavoriteStatus(), loadReviews()])
  } catch {
    merchant.value = null
    notFound.value = true
  } finally {
    loading.value = false
  }
}

function goToLogin() {
  ElMessage.warning('请先登录')
  router.push({ name: 'login', query: { redirect: route.fullPath } })
}

async function toggleFavorite() {
  if (!userStore.isLoggedIn) {
    goToLogin()
    return
  }
  if (!merchant.value || favoriteLoading.value) return

  favoriteLoading.value = true
  try {
    if (isFavorite.value) {
      await removeFavorite(merchant.value.id)
      isFavorite.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(merchant.value.id)
      isFavorite.value = true
      ElMessage.success('已收藏这家店')
    }
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    favoriteLoading.value = false
  }
}

async function toggleLike(review) {
  if (!userStore.isLoggedIn) {
    goToLogin()
    return
  }
  if (likingIds.has(review.id)) return

  likingIds.add(review.id)
  try {
    if (likedMap[review.id]) {
      await unlikeReview(review.id)
      likedMap[review.id] = false
      review.likeCount = Math.max(0, (review.likeCount || 1) - 1)
    } else {
      await likeReview(review.id)
      likedMap[review.id] = true
      review.likeCount = (review.likeCount || 0) + 1
    }
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    likingIds.delete(review.id)
  }
}

function handleReviewPage(nextPage) {
  reviewPage.value = nextPage
  loadReviews()
  reviewSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function openReviewDialog() {
  if (!userStore.isLoggedIn) {
    goToLogin()
    return
  }
  reviewDialogVisible.value = true
}

function resetReviewForm() {
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewForm.images = []
  reviewFormRef.value?.clearValidate?.()
}

async function handleReviewImages(event) {
  const files = Array.from(event.target.files || [])
  event.target.value = ''
  if (!files.length) return

  const available = 6 - reviewForm.images.length
  if (available <= 0) {
    ElMessage.warning('最多上传 6 张评价图片')
    return
  }
  if (files.length > available) {
    ElMessage.warning(`最多还能上传 ${available} 张图片，超出部分已忽略`)
  }

  reviewImageUploading.value = true
  try {
    for (const file of files.slice(0, available)) {
      if (!file.type.startsWith('image/')) {
        ElMessage.error('只能上传图片文件')
        continue
      }
      if (file.size > 5 * 1024 * 1024) {
        ElMessage.error('单张图片不能超过 5MB')
        continue
      }
      try {
        const result = await uploadImage(file)
        if (result.data) {
          reviewForm.images.push(result.data)
        }
      } catch {
        // 上传失败提示由 axios 拦截器统一处理
      }
    }
  } finally {
    reviewImageUploading.value = false
  }
}

async function submitReview() {
  if (reviewSubmitting.value || !reviewFormRef.value) return
  try {
    await reviewFormRef.value.validate()
  } catch {
    return
  }

  reviewSubmitting.value = true
  try {
    await createReview({
      merchantId: merchant.value.id,
      rating: reviewForm.rating,
      content: reviewForm.content.trim(),
      imageUrls: reviewForm.images
    })
    ElMessage.success('评价已提交，审核通过后会展示在商家详情页')
    reviewDialogVisible.value = false
  } catch {
    // API 错误提示由 axios 拦截器统一处理
  } finally {
    reviewSubmitting.value = false
  }
}

watch(
  () => route.params.id,
  () => {
    loadMerchant()
  },
  { immediate: true }
)

onMounted(() => {
  updateGalleryHeight()
  window.addEventListener('resize', updateGalleryHeight)
  loadCategories()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', updateGalleryHeight)
})
</script>

<template>
  <div class="detail-page">
    <div v-if="loading" class="detail-loading">
      <div class="loading-gallery"></div>
      <div class="loading-info">
        <div class="skeleton-line short"></div>
        <div class="skeleton-line title"></div>
        <div class="skeleton-line"></div>
        <div class="skeleton-line"></div>
        <div class="skeleton-line short"></div>
      </div>
    </div>

    <el-empty v-else-if="notFound || !merchant" description="商家不存在或已下架">
      <el-button type="primary" @click="router.push('/merchants')">返回商家列表</el-button>
    </el-empty>

    <template v-else>
      <router-link to="/merchants" class="back-link">← 返回商家列表</router-link>

      <section class="detail-hero">
        <div class="gallery-panel">
          <el-carousel
            v-if="galleries.length"
            :height="galleryHeight"
            :interval="4500"
            arrow="hover"
          >
            <el-carousel-item v-for="(image, index) in galleries" :key="image + index">
              <img :src="image" :alt="`${merchant.name} 图片 ${index + 1}`" class="gallery-image" />
            </el-carousel-item>
          </el-carousel>
          <div v-else class="gallery-fallback">{{ merchant.name?.slice(0, 2) }}</div>
        </div>

        <div class="info-panel">
          <div class="info-topline">
            <span class="category-tag">{{ categoryName }}</span>
            <span v-if="merchant.viewCount" class="view-count">{{ merchant.viewCount }} 人浏览</span>
          </div>

          <h1>{{ merchant.name }}</h1>

          <div class="rating-line">
            <span class="rating-score">
              <el-icon><StarFilled /></el-icon>
              {{ formatRating(merchant.rating) }}
            </span>
            <span>{{ merchant.reviewCount || 0 }} 条评价</span>
            <span>人均 ¥{{ formatPrice(merchant.avgPrice) }}</span>
          </div>

          <p class="description">
            {{ merchant.description || '这家店还没有填写简介。' }}
          </p>

          <dl class="meta-list">
            <div>
              <dt>地址</dt>
              <dd>{{ fullAddress }}</dd>
            </div>
            <div>
              <dt>营业时间</dt>
              <dd>{{ merchant.businessHours || '暂未填写' }}</dd>
            </div>
            <div>
              <dt>联系电话</dt>
              <dd>{{ merchant.contactPhone || '暂未填写' }}</dd>
            </div>
          </dl>

          <div class="detail-actions">
            <el-button
              type="primary"
              size="large"
              round
              :loading="favoriteLoading"
              @click="toggleFavorite"
            >
              {{ isFavorite ? '已收藏' : '收藏商家' }}
            </el-button>
            <el-button size="large" round @click="openReviewDialog">写评价</el-button>
          </div>
        </div>
      </section>

      <section ref="reviewSectionRef" class="reviews-section">
        <div class="reviews-head">
          <div>
            <p class="section-eyebrow">REVIEWS</p>
            <h2>用户评价</h2>
            <p class="reviews-subtitle">
              {{ merchant.reviewCount || 0 }} 条真实体验，来自本地生活用户
            </p>
          </div>
          <el-button type="primary" round @click="openReviewDialog">写一条评价</el-button>
        </div>

        <div v-if="reviewsLoading" class="review-list">
          <div v-for="n in 2" :key="n" class="review-skeleton">
            <div class="skeleton-line short"></div>
            <div class="skeleton-line"></div>
            <div class="skeleton-line"></div>
          </div>
        </div>

        <template v-else>
          <div v-if="reviews.length" class="review-list">
            <article v-for="review in reviews" :key="review.id" class="review-card">
              <div class="review-head">
                <div class="review-user">
                  <div class="review-avatar">
                    <img v-if="review.avatar" :src="review.avatar" :alt="review.nickname" />
                    <span v-else>{{ (review.nickname || '用户').slice(0, 1) }}</span>
                  </div>
                  <div>
                    <strong>{{ review.nickname || '匿名用户' }}</strong>
                    <span class="review-date">{{ formatDateTime(review.createdAt) }}</span>
                  </div>
                </div>
                <el-rate :model-value="review.rating" disabled size="small" />
              </div>

              <p class="review-content">{{ review.content }}</p>

              <div v-if="review.images && review.images.length" class="review-images">
                <el-image
                  v-for="(url, index) in review.images"
                  :key="url + index"
                  :src="url"
                  :preview-src-list="review.images"
                  :initial-index="index"
                  fit="cover"
                  class="review-image"
                  preview-teleported
                />
              </div>

              <div class="review-foot">
                <button
                  type="button"
                  class="like-button"
                  :class="{ liked: likedMap[review.id] }"
                  :disabled="likingIds.has(review.id)"
                  @click="toggleLike(review)"
                >
                  <span class="like-label">赞</span>
                  {{ review.likeCount || 0 }}
                </button>
              </div>
            </article>
          </div>

          <el-empty v-else description="还没有评价，来写第一条吧">
            <el-button type="primary" @click="openReviewDialog">写评价</el-button>
          </el-empty>

          <div v-if="reviewTotal > reviewSize" class="review-pagination">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="reviewTotal"
              :page-size="reviewSize"
              :current-page="reviewPage"
              @current-change="handleReviewPage"
            />
          </div>
        </template>
      </section>

      <el-dialog
        v-model="reviewDialogVisible"
        title="写评价"
        width="min(640px, 92vw)"
        :close-on-click-modal="false"
        class="review-dialog"
        @closed="resetReviewForm"
      >
        <el-form
          ref="reviewFormRef"
          :model="reviewForm"
          :rules="reviewRules"
          label-position="top"
        >
          <el-form-item label="这次体验怎么样" prop="rating">
            <el-rate
              v-model="reviewForm.rating"
              size="large"
              show-text
              :texts="['很差', '较差', '一般', '推荐', '强烈推荐']"
            />
          </el-form-item>

          <el-form-item label="评价内容" prop="content">
            <el-input
              v-model="reviewForm.content"
              type="textarea"
              :rows="5"
              maxlength="1000"
              show-word-limit
              placeholder="口味、环境、服务、交通……写下你的真实感受"
            />
          </el-form-item>

          <el-form-item label="图片（最多 6 张）">
            <div class="review-uploader">
              <div
                v-for="(image, index) in reviewForm.images"
                :key="image"
                class="uploaded-image"
              >
                <img :src="image" alt="已上传的评价图片" />
                <button
                  type="button"
                  class="remove-uploaded"
                  aria-label="移除图片"
                  @click="reviewForm.images.splice(index, 1)"
                >
                  ×
                </button>
              </div>
              <button
                v-if="reviewForm.images.length < 6"
                type="button"
                class="upload-button"
                :disabled="reviewImageUploading"
                @click="reviewFileInputRef?.click()"
              >
                {{ reviewImageUploading ? '上传中…' : '+ 添加图片' }}
              </button>
              <input
                ref="reviewFileInputRef"
                type="file"
                accept="image/*"
                multiple
                hidden
                @change="handleReviewImages"
              />
            </div>
          </el-form-item>
        </el-form>

        <p class="review-tip">评价提交后需要管理员审核，审核通过后会展示在商家详情页。</p>

        <template #footer>
          <el-button @click="reviewDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="reviewSubmitting" @click="submitReview">
            提交评价
          </el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<style scoped>
.detail-page {
  width: min(var(--content-width), 100%);
  margin: 0 auto;
  padding: 28px 24px 64px;
}

.back-link {
  display: inline-flex;
  margin-bottom: 16px;
  padding: 8px 14px;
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

.detail-loading {
  display: grid;
  grid-template-columns: 1.08fr 0.92fr;
  gap: 30px;
  min-height: 430px;
}

.loading-gallery {
  border-radius: 26px;
  background: linear-gradient(100deg, #e6dfd6 20%, #f3eee7 40%, #e6dfd6 60%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite linear;
}

.loading-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 28px 4px;
}

.detail-hero {
  display: grid;
  grid-template-columns: 1.08fr 0.92fr;
  gap: 30px;
  padding: 24px;
  border: 1px solid var(--color-line);
  border-radius: 28px;
  background: #fff;
  box-shadow: 0 14px 34px rgba(75, 52, 28, 0.07);
}

.gallery-panel {
  min-width: 0;
  overflow: hidden;
  border-radius: 20px;
  background: #2a2018;
}

.gallery-panel :deep(.el-carousel) {
  border-radius: 20px;
}

.gallery-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.gallery-fallback {
  display: grid;
  width: 100%;
  height: 390px;
  place-items: center;
  color: #fff;
  background: linear-gradient(135deg, #d59a70, #9b5534);
  font-size: 60px;
  font-weight: 800;
  letter-spacing: 0.1em;
}

.info-panel {
  display: flex;
  flex-direction: column;
  padding: 14px 10px 14px 0;
  min-width: 0;
}

.info-topline {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.category-tag {
  display: inline-flex;
  padding: 5px 11px;
  border: 1px solid #f3c7b3;
  border-radius: 999px;
  color: var(--color-primary-dark);
  background: #fff6f1;
  font-size: 12px;
  font-weight: 600;
}

.view-count {
  color: var(--color-muted);
  font-size: 12px;
}

.info-panel h1 {
  margin: 16px 0 0;
  color: var(--color-ink);
  font-size: clamp(28px, 3vw, 38px);
  line-height: 1.2;
  letter-spacing: 0.04em;
}

.rating-line {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 16px;
  margin-top: 14px;
  color: var(--color-muted);
  font-size: 13px;
}

.rating-score {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #d88517;
  font-size: 18px;
  font-weight: 800;
}

.description {
  margin: 19px 0 0;
  color: #665c53;
  font-size: 14px;
  line-height: 1.8;
}

.meta-list {
  display: grid;
  gap: 11px;
  margin: 22px 0 0;
  padding-top: 18px;
  border-top: 1px solid #f0e9e1;
}

.meta-list div {
  display: grid;
  grid-template-columns: 70px minmax(0, 1fr);
  gap: 10px;
}

.meta-list dt {
  color: #9a8d7f;
  font-size: 13px;
}

.meta-list dd {
  margin: 0;
  color: #4a4037;
  font-size: 13px;
  line-height: 1.6;
  word-break: break-word;
}

.detail-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}

.detail-actions :deep(.el-button) {
  min-width: 138px;
}

.reviews-section {
  margin-top: 38px;
  scroll-margin-top: 90px;
}

.reviews-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 18px;
}

.section-eyebrow {
  margin: 0;
  color: var(--color-primary);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.18em;
}

.reviews-head h2 {
  margin: 7px 0 0;
  color: var(--color-ink);
  font-size: clamp(25px, 2.6vw, 32px);
  line-height: 1.2;
}

.reviews-subtitle {
  margin: 9px 0 0;
  color: var(--color-muted);
  font-size: 13px;
}

.review-list {
  display: grid;
  gap: 16px;
}

.review-card {
  padding: 22px 24px 18px;
  border: 1px solid var(--color-line);
  border-radius: 20px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(75, 52, 28, 0.045);
}

.review-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.review-user {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.review-avatar {
  display: grid;
  width: 42px;
  height: 42px;
  flex: none;
  place-items: center;
  overflow: hidden;
  border-radius: 50%;
  color: #fff;
  background: linear-gradient(135deg, #e7a57d, #bf6a45);
  font-size: 16px;
  font-weight: 700;
}

.review-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.review-user strong {
  display: block;
  color: var(--color-ink);
  font-size: 14px;
}

.review-date {
  display: block;
  margin-top: 4px;
  color: #9e9388;
  font-size: 12px;
}

.review-content {
  margin: 16px 0 0;
  color: #4b4138;
  font-size: 14px;
  line-height: 1.85;
  white-space: pre-wrap;
  word-break: break-word;
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 14px;
}

.review-image {
  width: 98px;
  height: 98px;
  border-radius: 12px;
  cursor: zoom-in;
}

.review-foot {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}

.like-button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 7px 13px;
  border: 1px solid var(--color-line);
  border-radius: 999px;
  color: #807468;
  background: #fff;
  font-size: 12px;
  transition: color 0.2s ease, border-color 0.2s ease, background 0.2s ease;
}

.like-button:hover:not(:disabled) {
  border-color: #eab296;
  color: var(--color-primary-dark);
  background: #fff7f2;
}

.like-button.liked {
  border-color: var(--color-primary);
  color: var(--color-primary-dark);
  background: #fff1e9;
}

.like-button:disabled {
  cursor: wait;
  opacity: 0.7;
}

.like-label {
  font-weight: 700;
}

.review-pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.review-skeleton {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 24px;
  border: 1px solid var(--color-line);
  border-radius: 20px;
  background: #fff;
}

.skeleton-line {
  width: 100%;
  height: 12px;
  border-radius: 999px;
  background: linear-gradient(100deg, #e6dfd6 20%, #f3eee7 40%, #e6dfd6 60%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite linear;
}

.skeleton-line.short {
  width: 28%;
}

.skeleton-line.title {
  width: 58%;
  height: 26px;
}

.review-uploader {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  width: 100%;
}

.uploaded-image {
  position: relative;
  width: 92px;
  height: 92px;
  overflow: hidden;
  border-radius: 12px;
  background: #eee7dd;
}

.uploaded-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-uploaded {
  position: absolute;
  top: 4px;
  right: 4px;
  display: grid;
  width: 22px;
  height: 22px;
  place-items: center;
  border: 0;
  border-radius: 50%;
  color: #fff;
  background: rgba(24, 17, 12, 0.66);
  font-size: 16px;
  line-height: 1;
}

.upload-button {
  width: 92px;
  height: 92px;
  border: 1px dashed #d8c8bb;
  border-radius: 12px;
  color: #9b8c7e;
  background: #fcf8f3;
  font-size: 12px;
  transition: border-color 0.2s ease, color 0.2s ease;
}

.upload-button:hover:not(:disabled) {
  border-color: var(--color-primary);
  color: var(--color-primary-dark);
}

.review-tip {
  margin: 4px 0 0;
  color: #9b8f83;
  font-size: 12px;
  line-height: 1.7;
}

@keyframes shimmer {
  to {
    background-position: -200% 0;
  }
}

@media (max-width: 900px) {
  .detail-hero,
  .detail-loading {
    grid-template-columns: 1fr;
  }

  .info-panel {
    padding: 4px 4px 8px;
  }
}

@media (max-width: 640px) {
  .detail-page {
    padding: 20px 16px 46px;
  }

  .detail-hero {
    padding: 14px;
    border-radius: 22px;
  }

  .detail-actions :deep(.el-button) {
    flex: 1;
  }

  .reviews-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .review-card {
    padding: 18px 16px 14px;
  }

  .review-head {
    flex-direction: column;
    gap: 10px;
  }

  .review-image {
    width: 80px;
    height: 80px;
  }
}
</style>
