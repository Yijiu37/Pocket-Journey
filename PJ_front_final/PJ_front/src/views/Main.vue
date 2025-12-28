<script setup lang="ts">
import { onMounted, ref, watch } from 'vue';
import { getAllBlogs } from '@/api/blog';
import ScrollerBlogs from "@/components/ScrollerBlogs.vue";
import { ElMessage } from 'element-plus';
import { useBlogStore } from "@/stores/blog";

// 获取 Pinia Store
const blogStore = useBlogStore();

// 获取 Pinia 中存储的博客列表
const blogs = blogStore.blogList;

const HomeBlogs = ref([]);  // 保存博客数据
const currentPage = ref(1);  // 当前页码
const pageSize = ref(5);  // 每页显示的博客数量
const totalBlogs = ref(0);  // 总博客数量
const totalPages = ref(0);  // 总页数

const calTotalBlogNumber = async () => {
  const blogs2 = await getAllBlogs('1231312', 1, 10000000); // 获取分页数据
  const blogs = blogs2.data.contentList;  // 获取具体的博客数组
  console.log("博客列表：", blogs);
  totalBlogs.value = blogs2.data.total;  // 获取总博客数量
  console.log("总博客数量：", totalBlogs.value)
  totalPages.value = Math.ceil(totalBlogs.value / pageSize.value);  // 计算总页数

  // 确保 blogs 是一个数组，避免 undefined 或 null
  if (!Array.isArray(blogs)) {
    ElMessage.error("返回的数据格式不正确");
    return;
  }

  if (blogs.length === 0) {
    ElMessage.info("没有找到博客内容");  // 如果博客列表为空，显示提示
  }
}

// 获取该页博客数据
const fetchBlogs = async (pageNumber: number = 1) => {
  try {
    const blogs2 = await getAllBlogs('1231312', pageNumber, pageSize.value); // 获取分页数据
    const blogs = blogs2.data.contentList;  // 获取具体的博客数组
    console.log("该页博客列表：", blogs);

    // 确保 blogs 是一个数组，避免 undefined 或 null
    if (!Array.isArray(blogs)) {
      ElMessage.error("返回的数据格式不正确");
      return;
    }

    if (blogs.length === 0) {
      ElMessage.info("没有找到博客内容");  // 如果博客列表为空，显示提示
    }

    // 遍历每个博客，获取对应用户的信息
    HomeBlogs.value = await Promise.all(blogs.map(async (blog) => {
      const userInfo = blog.userInfo; // 每个博客的用户信息
      if (!userInfo) {
        ElMessage.error("用户信息不存在");
        return {
          ...blog,  // 保留原始博客数据
          user_name: '未知用户', // 默认用户名
          user_avatar: '',  // 默认头像
          isFollowed: false,
        };
      }

      return {
        ...blog,  // 保留原始博客数据
        user_name: userInfo.nickname, // 用户名
        user_avatar: userInfo.avatar,  // 用户头像
        isFollowed: userInfo.followed, // 用户是否已关注
      };
    }));

  } catch (error) {
    console.error("加载博客数据失败", error);
    ElMessage.error("加载博客数据失败，请稍后重试");  // 如果请求失败，提示错误
  }
};

// 监听 blogStore.blogList 变化，更新 HomeBlogs
watch(
    () => blogStore.blogList,
    async (newBlogs) => {
      if (newBlogs.length > 0) {
        HomeBlogs.value = await Promise.all(newBlogs.map(async (blog) => {
          const userInfo = blog.userInfo; // 每个博客的用户信息
          if (!userInfo) {
            ElMessage.error("用户信息不存在");
            return {
              ...blog,  // 保留原始博客数据
              user_name: '未知用户', // 默认用户名
              user_avatar: '',  // 默认头像
              isFollowed: false,
            };
          }

          return {
            ...blog,  // 保留原始博客数据
            user_name: userInfo.nickname, // 用户名
            user_avatar: userInfo.avatar,  // 用户头像
            isFollowed: userInfo.followed, // 用户是否已关注
          };
        }));
      } else {
        await fetchBlogs(currentPage.value);  // 如果 blogStore 中没有博客数据，则重新请求
      }
    },
    { immediate: true }  // 立即执行一次，确保初始化时同步
);

onMounted(() => {
  if (blogStore.blogList.length === 0) {
    console.log("当前要加载的currentPage：", currentPage.value)
    calTotalBlogNumber();
    fetchBlogs(currentPage.value);  // 页面加载时请求博客数据
  }
});

// 切换到指定页
const goToPage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    fetchBlogs(page);  // 加载指定页的博客
  }
};
</script>

<template>
  <el-main>
    <ScrollerBlogs class="blogs-container" :blogs="blogs.length > 0 ? blogs : HomeBlogs" />

    <!-- 分页控制条 -->
    <div class="pagination-container">
      <i class="ri-arrow-left-line"
         v-if="currentPage !== 1"
         @click="goToPage(currentPage - 1)"
      >
      </i>

      <span >{{ currentPage }} / {{ totalPages }}</span>

      <i class="ri-arrow-right-line"
         v-if="currentPage !== totalPages"
         @click="goToPage(currentPage + 1)"
      >
      </i>
    </div>
  </el-main>
</template>

<style scoped>
.blogs-container {
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  height: 78vh; /* 设置一个固定的高度，超出时滚动 */
}

.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 20px;
}
.pagination-container span {
  margin: 0 20px; /* 为文本标签增加左右间距 */
}

.ri-arrow-right-line{
  cursor: pointer;
  font-size: 20px;
}
.ri-arrow-left-line{
  cursor: pointer;
  font-size: 20px;
}

</style>
