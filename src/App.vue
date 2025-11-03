<template>
  <div id="app">
    <el-container class="dictionary-container">
      <el-header class="dictionary-header">
        <div class="header-content">
          <h1 class="app-title">英汉词典</h1>
          <el-space>
            <el-button type="text" @click="$router.push('/')">首页</el-button>
            <el-button type="text" @click="$router.push('/history')">历史记录</el-button>
            <el-button type="text" @click="$router.push('/favorites')">收藏夹</el-button>
          </el-space>
        </div>
      </el-header>
      <el-main class="dictionary-main">
        <router-view />
      </el-main>
      <el-footer class="dictionary-footer">
        <div class="footer-content">
          <p>© 2024 英汉词典 | 基于 Spring Boot + Vue 3 + Element Plus</p>
          <p>数据来源：牛津词典、柯林斯词典、Merriam-Webster、COCA语料库</p>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
</script>

<style scoped>
.dictionary-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.dictionary-header {
  background-color: #409EFF;
  color: white;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.app-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.dictionary-main {
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  width: 100%;
}

.dictionary-footer {
  background-color: #f5f7fa;
  color: #606266;
  padding: 20px;
  text-align: center;
  font-size: 14px;
}

.footer-content p {
  margin: 5px 0;
}
</style>