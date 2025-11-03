<template>
  <div class="history-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <h2 class="title">
            <el-icon><Clock /></el-icon> 搜索历史
          </h2>
          <el-button
            type="danger"
            size="small"
            @click="clearAllHistory"
            :disabled="history.length === 0"
          >
            清空所有
          </el-button>
        </div>
      </template>

      <div v-if="history.length > 0" class="history-list">
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in history"
            :key="index"
            :timestamp="formatTime(item.timestamp)"
          >
            <div class="history-item">
              <el-button
                type="text"
                class="history-term"
                @click="goToWordDetail(item.term)"
              >
                {{ item.term }}
              </el-button>
              <el-button
                type="text"
                size="small"
                class="delete-btn"
                @click.stop="deleteHistoryItem(index)"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <el-empty
        v-else
        :image="ElEmpty.EMPTY"
        description="暂无搜索历史"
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
import { Clock, Delete, Search } from '@element-plus/icons-vue'
import { ElMessage, ElEmpty } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const history = ref([])

onMounted(() => {
  loadHistory()
})

const loadHistory = () => {
  const historyData = localStorage.getItem('searchHistory')
  if (historyData) {
    history.value = JSON.parse(historyData)
  }
}

const goToWordDetail = (term) => {
  router.push(`/word/${encodeURIComponent(term)}`)
}

const deleteHistoryItem = (index) => {
  history.value.splice(index, 1)
  localStorage.setItem('searchHistory', JSON.stringify(history.value))
  ElMessage.success('已删除该历史记录')
}

const clearAllHistory = () => {
  history.value = []
  localStorage.removeItem('searchHistory')
  ElMessage.success('所有历史记录已清空')
}

const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  const now = new Date()
  const diffTime = Math.abs(now - date)
  const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
  
  if (diffDays === 0) {
    return '今天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays === 1) {
    return '昨天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays < 7) {
    return diffDays + '天前'
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}
</script>

<style scoped>
.history-container {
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

.history-list {
  margin-top: 16px;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.history-term {
  font-size: 16px;
  color: #303133;
  padding: 0;
  height: auto;
}

.delete-btn {
  color: #F56C6C;
  padding: 0;
  height: auto;
}
</style>