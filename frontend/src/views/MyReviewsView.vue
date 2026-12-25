<script setup>
import { onMounted, ref } from 'vue'
import { getMyReviews } from '@/api/user'
import {
  formatDateTime,
  reviewStatusLabel,
  reviewStatusType
} from '@/utils/format'

const reviews = ref([])
const loading = ref(true)
const page = ref(1)
const pageSize = 8
const total = ref(0)

async function load() {
  loading.value = true
  try {
    const result = await getMyReviews({ page: page.value, size: pageSize })
    reviews.value = result.data?.records || []
    total.value = result.data?.total || 0
  } catch {
    reviews.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handlePageChange(nextPage) {
  page.value = nextPage
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(load)
</script>

<template>
  <div class="user-subpage">
    <header class="user-subpage-head">
      <div>
        <p class="user-subpage-eyebrow">MY REVIEWS</p>
        <h1>我的评价</h1>
        <p class="user-subpage-subtitle">记录你的每一段真实体验，审核通过后会展示在商家详情页。</p>
      </div>
      <router-link to="/me" class="user-subpage-back">返回个人中心</router-link>
    </header>

    <div v-if="loading" class="my-review-list">
      <div v-for="n in 2" :key="n" class="my-review-skeleton">
        <div class="skeleton-line short"></div>
        <div class="skeleton-line"></div>
        <div class="skeleton-line"></div>
      </div>
    </div>

    <template v-else>
      <div v-if="reviews.length" class="my-review-list">
        <article v-for="review in reviews" :key="review.id" class="my-review-card">
          <div class="my-review-head">
            <router-link
              :to="{ name: 'merchant-detail', params: { id: review.merchantId } }"
              class="merchant-mini"
            >
              <span class="merchant-mini-cover">
                <img
                  v-if="review.merchantCoverImage"
                  :src="review.merchantCoverImage"
                  :alt="review.merchantName"
                />
                <span v-else>店</span>
              </span>
              <span class="merchant-mini-text">
                <strong>{{ review.merchantName || '商家' }}</strong>
                <small>{{ formatDateTime(review.createdAt) }}</small>
              </span>
            </router-link>
            <el-tag :type="reviewStatusType(review.status)" effect="light" round>
              {{ reviewStatusLabel(review.status) }}
            </el-tag>
          </div>

          <div class="my-review-rating">
            <el-rate :model-value="review.rating" disabled size="small" />
            <span>{{ review.rating }} 星</span>
          </div>

          <p class="my-review-content">{{ review.content }}</p>

          <div v-if="review.images && review.images.length" class="my-review-images">
            <el-image
              v-for="(url, index) in review.images"
              :key="url + index"
              :src="url"
              :preview-src-list="review.images"
              :initial-index="index"
              fit="cover"
              class="my-review-image"
              preview-teleported
            />
          </div>

          <p v-if="review.status === 0" class="my-review-note">评价正在等待管理员审核。</p>
          <p v-if="review.status === 2 && review.auditRemark" class="my-review-note rejected">
            审核备注：{{ review.auditRemark }}
          </p>

          <div class="my-review-foot">
            <router-link
              :to="{ name: 'merchant-detail', params: { id: review.merchantId } }"
              class="view-merchant-link"
            >
              查看商家
            </router-link>
          </div>
        </article>
      </div>

      <el-empty v-else description="还没有写过评价">
        <el-button type="primary" @click="$router.push('/merchants')">去写第一条评价</el-button>
      </el-empty>

      <div v-if="total > pageSize" class="my-review-pagination">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="page"
          @current-change="handlePageChange"
        />
      </div>
    </template>
  </div>
</template>

<style scoped>
.my-review-list {
  display: grid;
  gap: 16px;
}

.my-review-card {
  padding: 22px 24px 16px;
  border: 1px solid var(--color-line);
  border-radius: 20px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(75, 52, 28, 0.045);
}

.my-review-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.merchant-mini {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.merchant-mini-cover {
  display: grid;
  width: 48px;
  height: 48px;
  flex: none;
  place-items: center;
  overflow: hidden;
  border-radius: 12px;
  color: #fff;
  background: linear-gradient(135deg, #d59a70, #9b5534);
  font-size: 14px;
  font-weight: 700;
}

.merchant-mini-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.merchant-mini-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.merchant-mini-text strong {
  overflow: hidden;
  color: var(--color-ink);
  font-size: 15px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.merchant-mini-text small {
  color: #9e9388;
  font-size: 12px;
}

.my-review-rating {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 16px;
  color: #d88517;
  font-size: 13px;
  font-weight: 600;
}

.my-review-content {
  margin: 12px 0 0;
  color: #4b4138;
  font-size: 14px;
  line-height: 1.85;
  white-space: pre-wrap;
  word-break: break-word;
}

.my-review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 14px;
}

.my-review-image {
  width: 92px;
  height: 92px;
  border-radius: 12px;
  cursor: zoom-in;
}

.my-review-note {
  margin: 13px 0 0;
  color: #a29485;
  font-size: 12px;
}

.my-review-note.rejected {
  color: #c05a3f;
}

.my-review-foot {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
  padding-top: 12px;
  border-top: 1px solid #f2ebe3;
}

.view-merchant-link {
  color: var(--color-primary);
  font-size: 13px;
  font-weight: 600;
}

.view-merchant-link:hover {
  text-decoration: underline;
}

.my-review-pagination {
  display: flex;
  justify-content: center;
  margin-top: 26px;
}

.my-review-skeleton {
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
  width: 30%;
}

@keyframes shimmer {
  to {
    background-position: -200% 0;
  }
}

@media (max-width: 640px) {
  .my-review-card {
    padding: 18px 16px 14px;
  }

  .my-review-head {
    align-items: flex-start;
  }
}
</style>
