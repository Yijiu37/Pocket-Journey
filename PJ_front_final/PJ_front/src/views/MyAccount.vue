<script setup lang="ts">
import {useUserStore} from "@/stores/user";
import {Female} from '@element-plus/icons-vue';
import ScrollerBlogs from "@/components/ScrollerBlogs.vue";
import {onMounted, ref} from "vue";
import {
  getAllBlogs,
  getLikedBlogsByUserId,
  getUserAllBlogsByUserId,
  getUserPublishedBlogsByUserId
} from '@/api/blog';
import {useRoute} from "vue-router";
import {getUserInfoByUserId} from "@/api/user";
import {followUser,  unfollowUser} from "@/api/inter";
import router from "@/router";
import {ElMessage} from "element-plus";
import ChatHome from "@/views/ChatHome.vue"; // 假设有一个获取点赞博客的 API
import { DEFAULT_AVATAR_URL } from '@/constants'; // 使用默认头像

const userStore = useUserStore();
const route = useRoute();  // 获取路由对象

// 从路由参数中获取 user_id
const routeUserId = route.params.user_id;
let thisUserId = ref(null);

// 控制是否显示“点赞”部分
const isOwnProfile = ref(userStore.userId === routeUserId); //默认相等（显示我自己的页面）
let isFollowing = ref(false);  // 用户是否已关注，初始状态为 false

// 博客数组
const myBlogs = ref([]);
// 我点赞的博客数组
const myLikedBlogs = ref([]);

// 控制显示的博客内容
const currentBlogs = ref(myBlogs.value); // 默认显示我的博客
const currentBlogsKey = ref(0);
const thisUser = ref([]);
 //被查看的这个人

const currentPage = ref(1);  // 当前页码
const pageSize = ref(5);  // 每页显示的博客数量
const totalBlogs = ref(0);  // 总博客数量
const totalPages = ref(0);  // 总页数
let flag = ref(1);

const calTotalBlogNumber = async (flag) => {
  let response;
  if (flag === 1){
    response = await getUserAllBlogsByUserId(1, 10000000);
  }else if (flag === 2){
    response = await getUserPublishedBlogsByUserId(1, 10000000);
  }else if (flag === 3){
    response = await getLikedBlogsByUserId(1, 10000000);
  }
  const blogs = response.data.contentList;
  totalBlogs.value = response.data.total;  // 获取总博客数量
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



const goBack = () => {
  router.back(); // 跳转到上级页面
};

// 切换关注状态的事件处理函数
const toggleFollowStatus = async () => {
  try {
    if (isFollowing.value) {
      // 已关注，点击后取消关注
      const response = await unfollowUser(userStore.userId, thisUserId)
      if (response.code === 1) {
        isFollowing.value = false // 更新关注状态
        ElMessage.success("取消关注成功！")
      } else {
        ElMessage.error("取消关注失败！请稍后再试！")
        console.error('取消关注失败', response.msg)
      }
    } else {
      // 未关注，点击后关注该用户
      const response = await followUser(userStore.userId, thisUserId)
      if (response.code === 1) {
        isFollowing.value = true // 更新关注状态
        ElMessage.success("关注成功！")
      } else {
        ElMessage.error("关注失败！请稍后再试！")
        console.error('关注失败', response.msg)
      }
    }
  } catch (error) {
    console.error('网络请求失败', error)
  }
}

const loadUserInfo = async () => {
  try {
     // 获得该用户的信息
    thisUser.value = await getUserInfoByUserId(routeUserId); // 将获取到的用户信息赋值给 thisUser
    thisUserId = routeUserId;
    console.log("查看这个用户的Id", routeUserId);
  } catch (error) {
    console.error("加载用户信息失败", error);
  }
};


// 获取用户博客信息并赋值
const loadMyBlogs = async (pageNumber: number = 1) => {
  try {
    console.log('route.params.user_id:', route.params.user_id, typeof route.params.user_id);
    console.log('userStore.userId:', userStore.userId, typeof userStore.userId);

    console.log('是否是自己主页：', isOwnProfile.value);

    let response;
    // 根据 isOwnProfile 判断加载不同的博客
    if (isOwnProfile.value) {
      flag = 1;
      // 是我的账户界面，加载我所有的博客（包括草稿、已发布、审核中等）
      await calTotalBlogNumber(1);
      response = await getUserAllBlogsByUserId(pageNumber, pageSize.value); //后端要求这里不传userId

    } else {
      flag = 2;
      // 是别人的主界面，只加载发布且审核完了的博客
      await calTotalBlogNumber(2);
      response = await getUserPublishedBlogsByUserId(routeUserId, pageNumber, pageSize.value);
    }

    const blogs = response.data.contentList; // 将返回的博客（数组）赋值给 myBlogs


    // 赋值到 myBlogs
    myBlogs.value = await Promise.all(blogs.map(async (blog) => {
      return {
        ...blog,  // 保留原始博客数据
        content_id: blog.contentId,
        user_id: blog.userInfo.userId,
        mediaUrls: blog.mediaUrls,
        title: blog.title,
        status: blog.status,
        likes: blog.like,
        user_name : blog.userInfo.nickname, //用户名
        user_avatar: blog.userInfo.avatar || DEFAULT_AVATAR_URL,  // 添加用户头像
        showBlogStatus: isOwnProfile.value, // 如果是我的界面，才加载博客的状态
      };
    }));

    currentBlogs.value = myBlogs;
  } catch (error) {
    console.error("加载用户博客失败", error);
  }
};

// 获取我点赞的博客信息并赋值
const loadMyLikedBlogs = async (pageNumber: number = 1) => {
  try {
    flag = 3;
    await calTotalBlogNumber(3);
    console.log("加载点赞博客数量参数：", pageNumber, pageSize.value)
    const response = await getLikedBlogsByUserId(pageNumber, pageSize.value); //后端要求这里不传userId
    const blogs = response.data.contentList; // 将返回的博客（数组）赋值给 myBlogs

    // 赋值到 myLikedBlogs
    myLikedBlogs.value = await Promise.all(blogs.map(async (blog) => {
      return {
        ...blog,  // 保留原始博客数据
        content_id: blog.contentId,
        user_id: blog.userInfo.userId,
        mediaUrls: blog.mediaUrls,
        title: blog.title,
        status: blog.status,
        likes: blog.like,
        user_name : blog.userInfo.nickname, //用户名
        user_avatar: blog.userInfo.avatar || DEFAULT_AVATAR_URL,  // 添加用户头像
        showBlogStatus: false, // 加载点过赞的博客不显示状态
      };
    }));

  } catch (error) {
    console.error("加载点赞的博客失败", error);
  }
};

// 切换到指定页
const goToPage = (flag: number, page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    if (flag === 3){
      loadMyLikedBlogs(page);
    }else{
      loadMyBlogs(page);  // 加载指定页的博客
    }
  }
};

// 切换为我的博客
const showMyBlogs = () => {
  loadMyBlogs();  // 加载我的博客
  currentBlogs.value = myBlogs; // 初始化必须要有这一句，不然组件还没有加载
  currentBlogsKey.value++;
};

// 切换为我点赞的博客
const showMyLikeBlogs = () => {
  loadMyLikedBlogs();  // 加载我点赞的博客
  currentBlogs.value = myLikedBlogs;
  currentBlogsKey.value++;
};

// 查看关注或者粉丝列表
const checkWatchAndFanList = (type) => {
  router.push({ path: '/watchAndFanList', query: { type } });
}

// 定位到和这个人的聊天列表
const chatWithThisUser = () => {
  router.push({ path: `/chat/${routeUserId}`});
}

onMounted(() => {
  loadUserInfo();
  loadMyBlogs();  // 默认加载我的博客
});

</script>

<template>
  <div class="myAccount-container">
    <div><el-button @click="goBack">返回</el-button></div>
    <div class="myInfo-container">
      <div class="my-avatar">
        <img :src="thisUser.avatar || DEFAULT_AVATAR_URL"   alt="my avatar"/>
      </div>
      <div class="textInfo-container">
        <div class="nameAndBtn">
          <div class="name">
            {{ thisUser.nickname || '未设置用户名' }}
          </div>
          <el-button v-if="!isOwnProfile" @click="toggleFollowStatus">{{ isFollowing ? '已关注' : '关注' }}</el-button>
          <el-button v-if="!isOwnProfile" @click="chatWithThisUser">聊一聊</el-button>
        </div>
        <div class="id">
          Pocket Journey 号：{{ routeUserId || '未设置ID' }}
        </div>
        <div class="selfIntroduction-container">
          {{thisUser.selfIntro}}
        </div>
        <el-icon color="#a1006a"><Female /></el-icon>
        <div class="FollowingAndLikesStatistics-container">
          <div ><span class="number">{{ thisUser.fansNumber }}</span>&nbsp;
            <el-button type="text" @click="checkWatchAndFanList('followers')">
              <span class="followingUserNum">粉丝</span>
            </el-button>
          </div>
          <div >
            <span class="number">{{ thisUser.followers }}</span>
            <el-button type="text" @click="checkWatchAndFanList('following')">
              <span class="likesUserNum"> 关注</span>
            </el-button>
          </div>
          <div class="getLikeNum"><span class="number">{{ thisUser.beLiked }}</span>&nbsp;点赞</div>
        </div>
      </div>
    </div>

    <!-- 动态显示按钮，只有在查看自己主页时显示“点赞”部分 -->
    <div class="BlogsAndLikes">
      <el-button @click="showMyBlogs">笔记</el-button>
      <el-button v-if="isOwnProfile" @click="showMyLikeBlogs">点赞</el-button> <!-- 仅当是自己主页时显示这个按钮 -->
    </div>

    <!-- 动态 key，确保每次切换时重新渲染组件 -->
    <ScrollerBlogs :key="currentBlogsKey" class="blogs-container" :blogs="currentBlogs.value" />

    <!-- 分页控制条 -->
    <div class="pagination-container">
      <i class="ri-arrow-left-line"
         v-if="currentPage !== 1"
         @click="goToPage(flag, currentPage - 1)"
      >
      </i>

      <span >{{ currentPage }} / {{ totalPages }}</span>

      <i class="ri-arrow-right-line"
         v-if="currentPage !== totalPages"
         @click="goToPage(flag, currentPage + 1)"
      >
      </i>
    </div>

  </div>
</template>

<style scoped>
.myAccount-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.blogs-container {
  height: 580px;
  overflow-y: auto;
}

.myInfo-container {
  flex-grow: 1;
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
}

.selfIntroduction-container {
  margin-top: 10px;
  margin-bottom: 10px;
  height: 50px;
  overflow-y: auto;
}

.my-avatar img {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 50px;
}

.textInfo-container {
  width: 400px;
  display: flex;
  flex-direction: column;
}

.nameAndBtn {
  display: flex;
  justify-content: space-between;  /* 将内容两端对齐 */
  align-items: center;  /* 垂直居中对齐 */
  width: 100%;  /* 确保容器占满可用宽度 */
}

.name {
  font-size: 20px;
  font-weight: bold;
  flex-grow: 1;  /* 使.name占满剩余空间，按钮自动推到右边 */
}


.id {
  font-size: 12px;
  font-weight: normal;
  color: #888;
}

.FollowingAndLikesStatistics-container {
  display: flex;
  flex-direction: row;
  gap: 20px;
}

.followingUserNum,
.likesUserNum,
.getLikeNum {
  font-size: 14px;
}

.followingUserNum span,
.likesUserNum span,
.getLikeNum span {
  color: #000;
}

.followingUserNum {
  color: #999;
}

.likesUserNum {
  color: #999;
}

.getLikeNum {
  color: #999;
}

.FollowingAndLikesStatistics-container div {
  display: flex;
  align-items: center;
}

.BlogsAndLikes {
  display: flex;
  flex-direction: row;
  width: 100%;
  justify-content: center;
}

.BlogsAndLikes .el-button {
  background-color: transparent;
  border: none;
  transition: all 0.3s ease;
}

.BlogsAndLikes .el-button:hover {
  background-color: #ccdbf8;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  color: #000;
}

.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 25px;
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
