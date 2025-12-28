<!-- src/components/ScrollerBlogs.vue -->
<script setup lang="ts">
import { defineProps } from 'vue';
import router from '@/router';
import {Star} from "@element-plus/icons-vue";
import {likeThisBlog, unlikeThisBlog} from "@/api/inter";
import {DEFAULT_AVATAR_URL} from "@/constants";
import {ElMessage} from "element-plus";

const props = defineProps({
  blogs: {
    type: Array,
    required: true,
    default: () => []
  }
});

// 点赞博客
const toggleLike = async (item: any) => {
  const contentId = item.contentId; // 当前博客的ID

  // 默认后端传来一个item.liked记录当前用户对于博客的点赞状态（根据用户id动态更新不同的点赞状态）
  try {
    if (item.liked) {
      // 如果已经点赞，取消点赞
      const response = await unlikeThisBlog(contentId);
      if (response.success == true){
        item.like -= 1; // 更新点赞数
        // 切换点赞状态
        item.liked = !item.liked;
      }else{
        ElMessage.info("请先登录！")
      }
    } else {
      // 如果没有点赞，执行点赞操作
      const response = await likeThisBlog(contentId);
      if (response.success == true){
        item.like += 1; // 更新点赞数
        // 切换点赞状态
        item.liked = !item.liked;
      }else{
        ElMessage.info("请先登录！")
      }
    }

  } catch (error) {
    console.error('Error toggling like:', error);
  }
};


const ClickToSeeThisBlog = (blog: any) => {
  console.log("(ScrollerBlogs)查看这个博客的id是：", blog.contentId);
  console.log("该博客的状态：", blog.status);

  // 根据状态跳转到不同页面
  if (blog.status === '草稿' || blog.status === '待审核') {
    console.log("看这里",blog)
    // 如果是草稿或审核中，跳转到创建页面
    // 序列化 blog 对象并传递到目标页面
    router.push({
      name: 'CreateANewBlog',
      query: { blog: JSON.stringify(blog) }
    });

    console.log("我把blog作为对象参数传递到创建页面里面去了", blog)

  } else if (blog.status === '公开') {
    // 如果是已发布，跳转到博客详情页面
    router.push({ name: 'SelectedBlogDetail', params: { content_id: blog.contentId } });
  }
};

// 查看某个用户的主页
const ClickToSeeThisUser = (user_id: string) => {
  console.log("查看这个用户的ID是：", user_id);
  router.push({ name: 'MyAccount', params: { user_id } });
};

// 根据状态返回对应的中文文字
const getStatusText = (status: string) => {
  switch (status) {
    case "草稿":
      return "草稿";
    case "公开":
      return "公开";
    case "待审核":
      return "待审核";
    default:
      return "";
  }
};
// 根据状态返回对应的背景颜色
const getStatusTagStyle = (status: string) => {
  switch (status) {
    case "草稿":
      return { backgroundColor: "#ccc" }; // 草稿：灰色
    case "公开":
      return { backgroundColor: "#4caf50" }; // 已发布：绿色
    case "待审核":
      return { backgroundColor: "#ff9800" }; // 审核中：橙色
    default:
      return {};
  }
};
</script>

<template>
  <el-scrollbar class="myBlogs-scrollbar">
    <div class="grid-container">
      <!-- 使用 v-for 遍历博客数据并渲染 -->
      <div v-for="item in blogs" :key="item.contentId" class="scroll-item">
        <img
            :src="item.firstPhoto || DEFAULT_AVATAR_URL"
            alt="Image"
            class="item-image"
            @click="ClickToSeeThisBlog(item)"
        />
        <!-- 状态标签 -->
        <div
            class="status-tag"
            v-if="item.showBlogStatus && item.status"
            :style="getStatusTagStyle(item.status)"
        >
          {{ getStatusText(item.status) }}
        </div>
        <!-- 博客项标题，作者等信息-->
        <div class="item-text">
          <div class="title">
            {{ item.title }}
          </div>
          <div class="author">
            <div class="user-avatar">
              <img
                  :src="item.user_avatar || DEFAULT_AVATAR_URL"
                  alt="user avatar"
                  @click="ClickToSeeThisUser(item.userId)"
              />
            </div>
            <span class="user-name">{{ item.user_name }}</span>
            <div class="liked-num-container">
              <!-- 点赞图标 -->
              <i
                  class="ri-heart-line"
                  @click="toggleLike(item)"
                  :style="item.liked ? { color: '#ff4757' } : {}"
              ></i>
              <div class="liked-num">{{item.like}}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </el-scrollbar>
</template>



<style scoped>
.myBlogs-scrollbar {
  overflow-y: auto;
}


.grid-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 30px;
  padding: 16px;
}

.scroll-item {
  display: flex;
  flex-direction: column;
  position: relative; /* 使得状态标签可以绝对定位 */
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  height: 400px;
}

.status-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  color: white;
  padding: 5px 10px;
  border-radius: 5px;
  font-size: 12px;
  font-weight: bold;
  z-index: 10;
}

.item-image {
  width: 100%;
  height: 80%;
  object-fit: cover;
  transition: filter 0.3s ease;
}

.item-image:hover {
  filter: brightness(0.7);
  cursor: pointer;
}

.item-text {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 20%;
  padding: 1px 0;
}

.title,
.author {
  display: flex;
  flex-direction: row;
  color: #333;
  font-size: 14px;
  flex-grow: 1;
  margin: 0;
  line-height: 1.5;
  padding: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-avatar img {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  object-fit: cover;
}

.user-avatar:hover {
  filter: brightness(0.7);
  cursor: pointer;
}

.user-name {
  margin-left: 5px;
}

.liked-num-container {
  display: flex;
  justify-content: flex-end; /* 将其内容靠右对齐 */
  align-items: center;       /* 垂直方向上居中对齐 */
  flex-grow: 1;
}

.liked-num {
  margin-left: 3px;
  font-size: 15px;
  color: #474747;
}

.ri-heart-line {
  font-size: 20px; /* 图标大小 */
  cursor: pointer; /* 鼠标悬停时显示手势 */
  color: #666; /* 默认图标颜色 */
  transition: color 0.3s; /* 添加颜色变化的过渡效果 */
}
/* 鼠标悬停时改变颜色 */
.ri-heart-line:hover {
  color: #ff4757; /* 红色 */
}

</style>

