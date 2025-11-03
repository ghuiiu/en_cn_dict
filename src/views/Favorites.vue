<template>
  <div class="favorites-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <h2 class="title">
            <el-icon><Star /></el-icon> 我的收藏
          </h2>
          <el-button
            type="danger"
            size="small"
            @click="clearAllFavorites"
            :disabled="favorites.length === 0"
          >
            清空所有
          </el-button>
        </div>
      </template>

      <div v-if="favorites.length > 0" class="favorites-list">
        <el-list
          :data="favorites"
          :grid="{ gutter: 16, column: 3 }"
        >
          <template #render-item="{ item }">
            <el-list-item>
              <el-card shadow="hover" class="favorite-card">
                <div class="favorite-content">
                  <el-button
                    type="text"
                    class="favorite-term"
                    @click="goToWordDetail(item.term)"
                  >
                    {{ item.term }}
                  </el-button>
                  <el-button
                    type="text"
                    size="small"
                    class="unfavorite-btn"
                    @click.stop="unfavoriteWord(item.term)"
                  >
                    <el-icon><StarFilled /></el-icon> 已收藏
                  </el-button>
                </div>
                <div class="favorite-info">
                  <el-tag v-if="item.frequencyLevel" :type="getFrequencyTagType(item.frequencyLevel)">
                    {{ item.frequencyLevel }}级高频
                  </el-tag>
                  <span class="favorite-count">{{ item.count || 1 }}次查询</span>
                </div>
              </el-card>
            </el-list-item>
          </template>
        </el-list>
      </div>

      <el-empty
        v-else
        :image="ElEmpty.EMPTY"
        description="暂无收藏单词"
      >
        <el-button type="primary" @click="$router.push('/')">
          <el-icon><Search /></el-icon>
          去查询单词
        </el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Star, StarFilled, Search } from '@element-plus/icons-vue'
import { ElMessage, ElEmpty, ElTag } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const favorites = ref([])

onMounted(() => {
  loadFavorites()
})

const loadFavorites = () => {
  const favoritesData = localStorage.getItem('favorites')
  if (favoritesData) {
    favorites.value = JSON.parse(favoritesData)
  }
}

const goToWordDetail = (term) => {
  router.push(`/word/${encodeURIComponent(term)}`)
}

const unfavoriteWord = (term) => {
  const index = favorites.value.findIndex(item => item.term === term)
  if (index !== -1) {
    favorites.value.splice(index, 1)
    localStorage.setItem('favorites', JSON.stringify(favorites.value))
    ElMessage.success('已取消收藏')
  }
}

const clearAllFavorites = () => {
  favorites.value = []
  localStorage.removeItem('favorites')
  ElMessage.success('所有收藏已清空')
}

const getFrequencyTagType = (level) => {
  const tagTypes = ['success', 'warning', 'info', 'danger', 'danger']
  return tagTypes[level - 1] || 'info'
}
</script>

<style scoped>
.favorites-container {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.favorites-list {
  margin-top: 16px;
}

.favorite-card {
  height: 100%;
  transition: transform 0.2s;
}

.favorite-card:hover {
  transform: translateY(-4px);
}

.favorite-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.favorite-term {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  padding: 0;
  height: auto;
}

.unfavorite-btn {
  color: #E6A23C;
  padding: 0;
  height: auto;
}

.favorite-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
}

.favorite-count {
  margin-left: 8px;
}
</style>