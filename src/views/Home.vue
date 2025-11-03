<template>
  <div class="home-container">
    <el-card class="search-card" shadow="hover">
      <div class="search-section">
        <h2 class="search-title">查询单词或短语</h2>
        <el-space direction="vertical" :size="20" style="width: 100%">
          <el-input
            v-model="searchTerm"
            placeholder="请输入英文单词或短语..."
            size="large"
            @keyup.enter="handleSearch"
            clearable
          >
            <template #append>
              <el-button
                type="primary"
                size="large"
                @click="handleSearch"
                :loading="searching"
              >
                <el-icon><Search /></el-icon>
                查询
              </el-button>
            </template>
          </el-input>
          
          <div class="suggestions">
            <el-tag
              v-for="word in popularWords"
              :key="word"
              type="info"
              size="small"
              @click="handleQuickSearch(word)"
            >
              {{ word }}
            </el-tag>
          </div>
        </el-space>
      </div>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24" :sm="12">
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>历史记录</span>
              <el-button
                type="text"
                size="small"
                @click="clearHistory"
                :disabled="history.length === 0"
              >
                清空
              </el-button>
            </div>
          </template>
          <div class="history-list">
            <el-tag
              v-for="(item, index) in history"
              :key="index"
              type="success"
              size="small"
              @click="handleQuickSearch(item)"
              closable
              @close="removeFromHistory(item)"
            >
              {{ item }}
            </el-tag>
            <p v-if="history.length === 0" class="empty-text">暂无历史记录</p>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12">
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>功能介绍</span>
            </div>
          </template>
          <div class="feature-list">
            <el-descriptions :column="1" size="small">
              <el-descriptions-item label="📚 权威词典">
                整合牛津、柯林斯、Merriam-Webster等权威词典
              </el-descriptions-item>
              <el-descriptions-item label="📊 频率分析">
                基于COCA语料库分析单词使用频率
              </el-descriptions-item>
              <el-descriptions-item label="🎓 场景例句">
                提供日常、写作、学术三种场景的例句
              </el-descriptions-item>
              <el-descriptions-item label="🤖 AI优化">
                利用AI技术优化释义和例句
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const searchTerm = ref('')
const searching = ref(false)
const history = ref([])
const popularWords = ref([
  'hello', 'world', 'significant', 'in an orderly fashion', 
  'break the ice', 'on the other hand', 'mitigate', 'literally'
])

onMounted(() => {
  loadHistory()
})

const handleSearch = async () => {
  if (!searchTerm.value.trim()) {
    ElMessage.warning('请输入要查询的单词或短语')
    return
  }

  searching.value = true
  try {
    const term = searchTerm.value.trim()
    addToHistory(term)
    router.push(`/word/${encodeURIComponent(term)}`)
  } catch (error) {
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    searching.value = false
  }
}

const handleQuickSearch = (word) => {
  searchTerm.value = word
  handleSearch()
}

const loadHistory = () => {
  const historyData = localStorage.getItem('searchHistory')
  if (historyData) {
    history.value = JSON.parse(historyData)
  }
}

const addToHistory = (term) => {
  // 查找是否已有相同的term
  const index = history.value.findIndex(item => item.term === term)
  if (index !== -1) {
    history.value.splice(index, 1)
  }
  // 添加新的历史记录，包含时间戳
  history.value.unshift({
    term: term,
    timestamp: Date.now()
  })
  if (history.value.length > 20) {
    history.value.pop()
  }
  localStorage.setItem('searchHistory', JSON.stringify(history.value))
}

const removeFromHistory = (term) => {
  const index = history.value.findIndex(item => item.term === term)
  if (index !== -1) {
    history.value.splice(index, 1)
    localStorage.setItem('searchHistory', JSON.stringify(history.value))
  }
}

const clearHistory = () => {
  history.value = []
  localStorage.removeItem('searchHistory')
  ElMessage.success('历史记录已清空')
}
</script>

<style scoped>
.home-container {
  width: 100%;
}

.search-card {
  margin-bottom: 20px;
}

.search-section {
  text-align: center;
  padding: 40px 20px;
}

.search-title {
  margin-bottom: 30px;
  font-size: 28px;
  color: #303133;
}

.suggestions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.info-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 80px;
  align-items: flex-start;
}

.empty-text {
  color: #909399;
  margin: 20px 0;
  text-align: center;
  width: 100%;
}

.feature-list {
  max-height: 200px;
  overflow-y: auto;
}
</style>