<script setup>
import { computed, onMounted, ref } from 'vue'
import http from '@/api/http'
import { getMyFavorites } from '@/api/user'
import MerchantCard from '@/components/MerchantCard.vue'

const favorites = ref([])
const categories = ref([])
const loading = ref(true)

const categoryNameMap = computed(() => {
  const map = {}
  for (const category of categories.value) {
    map[category.id] = category.name
  }
  return map
})

async function load() {
  loading.value = true
  try {
    const [favoriteResult, categoryResult] = await Promise.all([
      getMyFavorites(),
      http.get('/categories')
    ])
    favorites.value = Array.isArray(favoriteResult.data) ? favoriteResult.data : []
    categories.value = Array.isArray(categoryResult.data) ? categoryResult.data : []
  } catch {
    favorites.value = []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="user-subpage">
    <header class="user-subpage-head">
      <div>
        <p class="user-subpage-eyebrow">MY FAVORITES</p>
        <h1>我的收藏</h1>
        <p class="user-subpage-subtitle">把喜欢的店收在这里，下次直接找到它。</p>
      </div>
      <router-link to="/me" class="user-subpage-back">返回个人中心</router-link>
    </header>

    <div v-if="loading" class="user-subpage-grid">
      <div v-for="n in 4" :key="n" class="user-subpage-skeleton"></div>
    </div>

    <div v-else-if="favorites.length" class="user-subpage-grid">
      <MerchantCard
        v-for="merchant in favorites"
        :key="merchant.id"
        :merchant="merchant"
        :category-name="categoryNameMap[merchant.categoryId]"
      />
    </div>

    <el-empty v-else description="还没有收藏商家">
      <el-button type="primary" @click="$router.push('/merchants')">去逛逛好店</el-button>
    </el-empty>
  </div>
</template>
