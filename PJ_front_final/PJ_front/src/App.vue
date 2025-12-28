<template>
  <div class="common-layout">
    <el-container direction="vertical">
      <Header />
      <!-- 左右布局 -->
      <el-container v-if="isWideScreen" class="aside-container">
        <!-- Aside 左侧部分 固定宽度 -->
        <Aside @select="(routeName) => router.push(routeName)" /> <!-- 使用路由跳转 -->
        <!-- Main 右侧部分 -->
        <el-container class="main-view">
          <!-- 使用路由视图渲染动态内容 -->
          <router-view />
        </el-container>
      </el-container>

      <!-- 上下布局 -->
      <div v-else class="footer-container">
        <!-- Main 上侧部分 -->
        <div class="footer-main-view">
          <!-- 使用路由视图渲染动态内容 -->
          <router-view />
        </div>
        <!-- Footer 下侧部分 固定宽度 -->
        <Footer class="footer" @select="(routeName) => router.push(routeName)" /> <!-- 使用路由跳转 -->
      </div>

    </el-container>
  </div>
</template>

<script setup lang="ts">
import Header from './views/Header.vue';
import Aside from './views/Aside.vue';
import Footer from './views/Footer.vue';
import { useRouter } from 'vue-router';
import { ref, onMounted, onUnmounted } from 'vue';

const router = useRouter();
// 修改isWideScreen的初始值和判断条件
const isWideScreen = ref(window.innerWidth >= 768);

const updateScreenSize = () => {
  isWideScreen.value = window.innerWidth >= 768;
};

onMounted(() => {
  window.addEventListener('resize', updateScreenSize);
});

onUnmounted(() => {
  window.removeEventListener('resize', updateScreenSize);
});
</script>

<style scoped>
.common-layout {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.aside-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.footer-container {
  position: relative;
  display: flex;
  flex-direction: column; /* 垂直方向排列子元素 */
  height: 100vh;
}

.main-view {
  background-color: #ffffff;
  color: #333;
  flex-grow: 1; /* 使右侧内容区占满剩余空间 */
  overflow: hidden; /* 防止整个Main区域滚动 */
}

.footer-main-view {
  background-color: #E9EEF3;
  color: #333;
  overflow: hidden; /* 防止整个Main区域滚动 */
}

.footer {
  background-color: #ffffff;
  box-shadow: 0 -1px 5px rgba(0, 0, 0, 0.1); /* 可选的阴影效果 */
  position: fixed;
  bottom: 0;
  width: 100%;
  height: 50px;
}

</style>