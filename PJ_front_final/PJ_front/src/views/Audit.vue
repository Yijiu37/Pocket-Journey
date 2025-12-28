<script setup lang="ts">
import {onMounted, ref} from 'vue';
import {getAllBlogs} from '@/api/blog';
import ScrollerBlogs from "@/components/ScrollerBlogs.vue";
import {ElMessage} from 'element-plus';
import {getUserInfoByUserId} from "@/api/user";

const HomeBlogs = ref([]);  // 保存博客数据

const fetchBlogs = async () => {
  try {
    const blogs2 = await getAllBlogs(); // 获取所有待审核博客
    const blogs= blogs2.data;
    // 确保 blogs 是一个数组，避免 undefined 或 null
    if (!Array.isArray(blogs)) {
      ElMessage.error("返回的数据格式不正确");
      return;
    }

    if (blogs.length === 0) {
      ElMessage.info("没有找到博客内容");  // 如果博客列表为空，显示提示
    }

    // 遍历每个博客，获取对应用户的信息
    // 赋值到 HomeBlogs
    HomeBlogs.value = await Promise.all(blogs.map(async (blog) => {
      const userInfo = await getUserInfoByUserId(blog.user_id);  // 获取用户信息
      return {
        ...blog,  // 保留原始博客数据
        user_name : userInfo.userNickname, //用户名
        user_avatar: userInfo.userAvatar,  // 添加用户头像
      };
    }));

  } catch (error) {
    console.error("加载博客数据失败", error);
    ElMessage.error("加载博客数据失败，请稍后重试");  // 如果请求失败，提示错误
  }
};

onMounted(() => {
  fetchBlogs();  // 页面加载时请求博客数据
});
</script>

<template>
  <el-main>
    <ScrollerBlogs class="blogs-container" :blogs="HomeBlogs" />
  </el-main>
</template>

<style scoped>
.blogs-container {
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  height: 85vh; /* 设置一个固定的高度，超出时滚动 */
}
</style>
