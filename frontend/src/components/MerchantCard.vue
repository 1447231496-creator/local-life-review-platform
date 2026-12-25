<script setup>
import { computed } from 'vue'
import { Location, StarFilled } from '@element-plus/icons-vue'
import { formatPrice, formatRating } from '@/utils/format'

const props = defineProps({
  merchant: { type: Object, required: true },
  categoryName: { type: String, default: '' }
})

const coverInitial = computed(() => (props.merchant.name ? props.merchant.name.slice(0, 2) : '好店'))
const categoryText = computed(() => props.categoryName || '精选商家')
</script>

<template>
  <router-link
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
      <div v-else class="cover-fallback">{{ coverInitial }}</div>
      <span class="merchant-category">{{ categoryText }}</span>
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
</template>

<style scoped>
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
</style>
