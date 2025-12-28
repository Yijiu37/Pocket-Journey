<!-- Header.vue -->
<script setup lang="ts">
import {onMounted, ref, watch} from 'vue';
import Main from './Main.vue';  // 确保路径正确
import AuthForm from './AuthForm.vue';
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/user'; // 引入 Pinia 用户状态
import {getAllBlogs, searchBlogs} from '@/api/blog';
import {ElMessage} from "element-plus";
import {useBlogStore} from "@/stores/blog";  // 引入搜索博客的 API
// 获取 Pinia Store
const blogStore = useBlogStore();

// 控制AuthForm的引用
const authFormRef = ref(null);
const userStore = useUserStore(); // 获取用户状态
const router = useRouter(); // 路由实例

const searchText = ref("");  // 搜索框绑定的文本

// 控制搜索框输入时触发的搜索请求
const fetchBlogsBySearch = async () => {
  if (searchText.value.trim() === "") {
    // 如果搜索框为空，恢复显示所有博客
    blogStore.setBlogs([]);  // 设置空数组
  } else {
    try {
      const result = await searchBlogs(searchText.value); // 后端搜索接口
      console.log("返回的搜索结果：", result.contentList)
      if (result.contentList.length === 0){
        ElMessage.error("没有搜索到该博客！")
      }
      blogStore.setBlogs(result.contentList);  // 存储搜索到的博客
    } catch (error) {
      console.error('搜索请求失败:', error);
      ElMessage.error('搜索失败');
    }
  }
};

// 监听搜索框输入变化
watch(searchText, fetchBlogsBySearch);

// 处理头像点击逻辑
const showLoginForm = () => {
  console.log('当前 token:', userStore.userToken);

  // 检查 token 是否存在且不为 undefined 或 null
  if (userStore.userToken) {
    console.log("检查")
    // 用户已登录，跳转到 MyAccount 页面
    router.push({ name: 'MyAccount', params: { user_id: userStore.userId } });
  } else {
    // 用户未登录，显示 AuthForm 登录弹窗
    authFormRef.value?.loginForm();
  }
};




</script>

<template>
  <!-- 引入登录/注册组件 -->
  <AuthForm ref="authFormRef" />

  <el-header >
    <div class="header-container">
      <!-- 左侧 Logo -->
      <div class="logo">
        <img :src="`http://pj-image-1333281781.cos.ap-guangzhou.myqcloud.com/1735570730291`" alt="Vibe Journey" />
      </div>

      <!-- 中间搜索框 -->
      <div class="search-container">
        <el-input v-model="searchText" placeholder="搜索Pocket Journey" class="search-box" />
      </div>

      <!-- 右侧文字和用户头像 -->
      <div class="right-section">
        <span class="header-text">{{userStore.userNickname}}</span>
        <div class="my-avatar">
          <img :src="userStore.userAvatar || 'http://pj-image-1333281781.cos.ap-guangzhou.myqcloud.com/1734343676289'"
               alt="my avatar"
               @click="showLoginForm" />
        </div>
      </div>
    </div>
  </el-header>
  <!-- 传递blogList到Main组件 -->
<!--  <Main :blogs="blogList" />-->
</template>

<style scoped>
.el-header {
  background-color: #a5c9a5;
  color: #181818;
  height: 10vh;
}

.header-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}

.logo img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.search-container {
  display: flex;
  justify-content: center;
  align-items: center;
  flex-grow: 1;
  margin-left: 20px;
}

.search-box {
  width: 60%;
}

.right-section {
  display: flex;
  align-items: center;
}

.header-text {
  margin-right: 10px;
  font-size: 16px;
  color: #333;
}

.my-avatar img {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  object-fit: cover;
}

.my-avatar:hover {
  filter: brightness(0.7);
  cursor: pointer;
}
</style>
