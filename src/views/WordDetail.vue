<template>
  <div class="word-detail-container">
    <el-card v-if="word" shadow="hover">
      <template #header>
        <div class="word-header">
          <div class="word-info">
            <h2 class="word-term">{{ word.term }}</h2>
            <p class="word-phonetic" v-if="word.phonetic">
              <el-icon><Sound /></el-icon> {{ word.phonetic }}
            </p>
            <el-tag type="primary" size="small" v-if="word.partOfSpeech">
              {{ word.partOfSpeech }}
            </el-tag>
          </div>
          <el-space>
            <el-button
              type="success"
              size="small"
              @click="toggleFavorite"
              :icon="isFavorite ? FavoriteFilled : Favorite"
            >
              {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
            <el-button
              type="warning"
              size="small"
              @click="refreshWord"
              :loading="refreshing"
              :icon="Refesh"
            >
              刷新
            </el-button>
          </el-space>
        </div>
      </template>

      <el-divider />

      <!-- 频率分析 -->
      <div class="frequency-section">
        <h3 class="section-title">
          <el-icon><DataAnalysis /></el-icon> 使用频率
        </h3>
        <el-card shadow="never" class="frequency-card">
          <div class="frequency-content">
            <div class="frequency-level">
              <span class="level-label">频率等级:</span>
              <el-rate
                v-model="word.frequencyLevel"
                :max="5"
                disabled
                class="frequency-rate"
              />
              <span class="level-text">{{ getFrequencyLevelText(word.frequencyLevel) }}</span>
            </div>
            <div class="frequency-stats" v-if="word.frequencyStat">
              <el-descriptions :column="2" size="small">
                <el-descriptions-item label="COCA频率">
                  {{ word.frequencyStat.cocaFrequency?.toFixed(1) || 0 }} 次/百万词
                </el-descriptions-item>
                <el-descriptions-item label="BNC频率">
                  {{ word.frequencyStat.bncFrequency?.toFixed(1) || 0 }} 次/百万词
                </el-descriptions-item>
                <el-descriptions-item label="频率排名">
                  {{ word.frequencyStat.frequencyRank || '未知' }}
                </el-descriptions-item>
                <el-descriptions-item label="语料来源">
                  {{ word.frequencyStat.corpusSources || 'COCA, BNC' }}
                </el-descriptions-item>
              </el-descriptions>
              <p class="frequency-explanation" v-if="word.frequencyStat.frequencyExplanation">
                {{ word.frequencyStat.frequencyExplanation }}
              </p>
            </div>
          </div>
        </el-card>
      </div>

      <el-divider />

      <!-- 释义 -->
      <div class="definitions-section">
        <h3 class="section-title">
          <el-icon><Document /></el-icon> 常见释义
        </h3>
        <el-timeline>
          <el-timeline-item
            v-for="(definition, index) in word.definitions"
            :key="index"
            :timestamp="index + 1"
          >
            <div class="definition-item">
              <p class="english-def">{{ definition.englishDefinition }}</p>
              <p class="chinese-def">{{ definition.chineseDefinition }}</p>
              <el-tag v-if="definition.type" size="mini" type="info">
                {{ definition.type }}
              </el-tag>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <el-divider />

      <!-- 例句 -->
      <div class="examples-section">
        <h3 class="section-title">
          <el-icon><ChatDotRound /></el-icon> 例句
        </h3>
        <el-tabs v-model:activeName="activeExampleTab">
          <el-tab-pane label="日常" name="daily">
            <el-card shadow="never" class="example-card">
              <div v-if="dailyExamples.length > 0" class="example-list">
                <div
                  v-for="(example, index) in dailyExamples"
                  :key="index"
                  class="example-item"
                >
                  <p class="english-sentence">{{ example.englishSentence }}</p>
                  <p class="chinese-translation">{{ example.chineseTranslation }}</p>
                  <p class="example-source" v-if="example.source">
                    来源: {{ example.source }}
                  </p>
                </div>
              </div>
              <p v-else class="no-examples">暂无日常例句</p>
            </el-card>
          </el-tab-pane>

          <el-tab-pane label="写作" name="writing">
            <el-card shadow="never" class="example-card">
              <div v-if="writingExamples.length > 0" class="example-list">
                <div
                  v-for="(example, index) in writingExamples"
                  :key="index"
                  class="example-item"
                >
                  <p class="english-sentence">{{ example.englishSentence }}</p>
                  <p class="chinese-translation">{{ example.chineseTranslation }}</p>
                  <p class="example-source" v-if="example.source">
                    来源: {{ example.source }}
                  </p>
                </div>
              </div>
              <p v-else class="no-examples">暂无写作例句</p>
            </el-card>
          </el-tab-pane>

          <el-tab-pane label="学术" name="academic">
            <el-card shadow="never" class="example-card">
              <div v-if="academicExamples.length > 0" class="example-list">
                <div
                  v-for="(example, index) in academicExamples"
                  :key="index"
                  class="example-item"
                >
                  <p class="english-sentence">{{ example.englishSentence }}</p>
                  <p class="chinese-translation">{{ example.chineseTranslation }}</p>
                  <p class="example-source" v-if="example.source">
                    来源: {{ example.source }}
                  </p>
                </div>
              </div>
              <p v-else class="no-examples">暂无学术例句</p>
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </div>

      <el-divider />

      <!-- AI优化按钮 -->
      <div class="ai-section">
        <el-button
          type="primary"
          size="large"
          @click="enhanceWithAI"
          :loading="enhancing"
          block
        >
          <el-icon><MagicStick /></el-icon>
          使用AI优化释义和例句
        </el-button>
      </div>
    </el-card>

    <!-- 加载中 -->
    <el-empty
      v-else-if="!error"
      :image="ElEmpty.PACKAGE"
      description="正在查询单词..."
    >
      <el-button type="primary" @click="refreshWord" :loading="refreshing">
        <el-icon><Refesh /></el-icon>
        重新加载
      </el-button>
    </el-empty>

    <!-- 错误信息 -->
    <el-empty
      v-else
      :image="ElEmpty.ERROR"
      description="查询失败，请稍后重试"
    >
      <el-button type="primary" @click="refreshWord" :loading="refreshing">
        <el-icon><Refesh /></el-icon>
        重新加载
      </el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { 
  Sound, Favorite, FavoriteFilled, Refesh, 
  DataAnalysis, Document, ChatDotRound, MagicStick 
} from '@element-plus/icons-vue'
import { ElMessage, ElEmpty } from 'element-plus'
import { useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const word = ref(null)
const error = ref(false)
const refreshing = ref(false)
const enhancing = ref(false)
const activeExampleTab = ref('daily')

const dailyExamples = computed(() => {
  return word.value?.exampleSentences?.filter(
    ex => ex.domain === 'DAILY'
  ) || []
})

const writingExamples = computed(() => {
  return word.value?.exampleSentences?.filter(
    ex => ex.domain === 'WRITING'
  ) || []
})

const academicExamples = computed(() => {
  return word.value?.exampleSentences?.filter(
    ex => ex.domain === 'ACADEMIC'
  ) || []
})

const isFavorite = computed(() => {
  const favorites = JSON.parse(localStorage.getItem('favorites') || '[]')
  return favorites.includes(word.value?.term)
})

onMounted(() => {
  loadWord()
})

watch(
  () => route.params.term,
  () => {
    loadWord()
  }
)

const loadWord = async () => {
  const term = decodeURIComponent(route.params.term)
  if (!term) return

  refreshing.value = true
  error.value = false
  
  try {
    const response = await router.app.config.globalProperties.$http.get(`/v1/dictionary/word/${encodeURIComponent(term)}`)
    word.value = response
    activeExampleTab.value = dailyExamples.value.length > 0 ? 'daily' : 
                          writingExamples.value.length > 0 ? 'writing' : 'academic'
  } catch (err) {
    console.error('加载单词失败:', err)
    error.value = true
    ElMessage.error('查询失败，请检查网络连接或稍后重试')
  } finally {
    refreshing.value = false
  }
}

const refreshWord = () => {
  loadWord()
}

const toggleFavorite = () => {
  if (!word.value) return
  
  let favorites = JSON.parse(localStorage.getItem('favorites') || '[]')
  const term = word.value.term
  
  if (favorites.includes(term)) {
    favorites = favorites.filter(item => item !== term)
    localStorage.setItem('favorites', JSON.stringify(favorites))
    ElMessage.success('已取消收藏')
  } else {
    favorites.push(term)
    localStorage.setItem('favorites', JSON.stringify(favorites))
    ElMessage.success('已添加到收藏夹')
  }
}

const enhanceWithAI = async () => {
  if (!word.value) return
  
  enhancing.value = true
  try {
    const response = await router.app.config.globalProperties.$http.post(`/v1/dictionary/enhance/${encodeURIComponent(word.value.term)}`)
    word.value = response
    ElMessage.success('AI优化完成')
  } catch (err) {
    console.error('AI优化失败:', err)
    ElMessage.error('AI优化失败，请检查API密钥配置或稍后重试')
  } finally {
    enhancing.value = false
  }
}

const getFrequencyLevelText = (level) => {
  switch (level) {
    case 1: return '最高频'
    case 2: return '非常高频'
    case 3: return '中高频'
    case 4: return '低频'
    case 5: return '非常低频'
    default: return '未知'
  }
}
</script>

<style scoped>
.word-detail-container {
  width: 100%;
}

.word-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 16px;
}

.word-info {
  flex: 1;
  min-width: 200px;
}

.word-term {
  margin: 0 0 8px 0;
  font-size: 32px;
  font-weight: 700;
  color: #303133;
}

.word-phonetic {
  margin: 0 0 12px 0;
  font-size: 18px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title {
  margin: 0 0 16px 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.frequency-section {
  margin-bottom: 24px;
}

.frequency-card {
  margin-top: 12px;
}

.frequency-content {
  padding: 16px;
}

.frequency-level {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.level-label {
  font-weight: 600;
  color: #303133;
}

.frequency-rate {
  color: #E6A23C;
}

.level-text {
  font-weight: 600;
  color: #E6A23C;
}

.frequency-explanation {
  margin-top: 16px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  color: #606266;
  line-height: 1.6;
}

.definitions-section {
  margin-bottom: 24px;
}

.definition-item {
  margin-bottom: 16px;
}

.english-def {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  line-height: 1.6;
}

.chinese-def {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #606266;
  line-height: 1.6;
}

.examples-section {
  margin-bottom: 24px;
}

.example-card {
  margin-top: 12px;
}

.example-list {
  padding: 16px;
}

.example-item {
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px dashed #EBEEF5;
}

.example-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.english-sentence {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #303133;
  line-height: 1.6;
}

.chinese-translation {
  margin: 0 0 8px 0;
  font-size: 15px;
  color: #606266;
  line-height: 1.6;
}

.example-source {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.no-examples {
  text-align: center;
  color: #909399;
  padding: 24px;
}

.ai-section {
  margin-top: 24px;
}
</style>