<script setup lang="ts">
import CommentItem from '../components/CommentItem.vue';
import {onMounted, ref} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import {getAllCommentsByBlogId, getBlogById} from '@/api/blog';
import {View} from "@element-plus/icons-vue";
import {getUserInfoByUserId} from "@/api/user";
import {useUserStore} from "@/stores/user";
import {ElMessage} from "element-plus";
import {followUser, likeThisBlog, postNewComment, postReplyComment, unfollowUser, unlikeThisBlog} from "@/api/inter";
import {DEFAULT_AVATAR_URL} from "@/constants";

const router = useRouter();
const route = useRoute(); //通过路由传递参数
const userStore = useUserStore();
const comments = ref([]); // 所有的评论是一个列表
// 博客详情状态
const blog = ref([]);
const isOwnProfile = ref(false); //默认相等（显示我自己的页面）

const goBack = () => {
  router.back(); // 跳转到上级页面
};

// 用来追踪选中的评论
let selectedComment = ref<{ content: string, userNickname: string } | null>(null);

// 处理评论按钮点击
const handleCommentThisCommentClick = (
    commentId: string,
    firstCommentId: string,
    secondCommentId:string,
    content: string,
    repliedToUserId: string,
    userNickname: string,
) => {
  selectedComment.value = {
    commentId: commentId,
    firstCommentId: firstCommentId,
    secondCommentId:secondCommentId,
    content: content,
    repliedToUserId: repliedToUserId,
    userNickname: userNickname,
  };
};

//点击取消评论按钮
const handleCancelCommentThisCommentClick = () => {
  console.log("取消回复这个评论")
  selectedComment.value = null;
};

const loadComments = async () => {
  const blogId = route.params.content_id as string; // 获取博客ID
  try {
    const commentsResponse = await getAllCommentsByBlogId(blogId); // 获取所有评论
    console.log("返回响应评论：", commentsResponse);

    if (commentsResponse.code !== 1) {
      ElMessage.error("获取评论失败！");
    } else {
      // 获取评论数据
      comments.value = commentsResponse.data.comments;

      // 遍历每个评论，获取用户信息并更新评论
      for (let comment of comments.value) {
        const userInfo = await getUserInfoByUserId(comment.userId);
        // 将用户信息添加到评论中
        comment.userNickname = userInfo.nickname;
        comment.userAvatar = userInfo.avatar || DEFAULT_AVATAR_URL; // 如果没有头像，则使用默认头像
      }
    }
  } catch (err) {
    console.error(err);
    ElMessage.error("加载评论失败，请稍后再试！");
  }
};



// 加载博客详情
const loadBlogDetails = async () => {
  const blogId = route.params.content_id as string; // 从路由参数中获取博客ID
  console.log("(selectedBlogDetail)查看这个博客的id是：", blogId)
  try {
    // 从后端获取这篇博客的信息
    const response = await getBlogById(blogId);
    const { content, likeView } = response;

    blog.value = {
      userId: content.userId,
      title: content.title,
      mediaUrls: content.mediaUrls,
      body: content.body,
      tags: content.tags,
      updateAt: content.updatedAt,
      likes: likeView.likeCount,
      views: likeView.viewCount,
      liked: content.liked,
    };

    const userInfo = await getUserInfoByUserId(response.content.userId);
    if(userStore.userId === userInfo.userId){
      isOwnProfile.value = true;
    }

    // 将用户信息合并到博客信息中
    blog.value.user_name = userInfo.nickname;
    blog.value.user_avatar = userInfo.avatar || DEFAULT_AVATAR_URL;
    blog.value.isFollowed = userInfo.followed;

  } catch (err) {
    console.error(err);
  }

};

// 点赞博客
const toggleLike = async (blog: any) => {
  const contentId = route.params.content_id; // 当前博客的ID

  // 默认后端传来一个item.liked记录当前用户对于博客的点赞状态（根据用户id动态更新不同的点赞状态）
  try {
    if (blog.liked) {
      // 如果已经点赞，取消点赞
      await unlikeThisBlog(contentId);
      blog.likes -= 1; // 更新点赞数
    } else {
      // 如果没有点赞，执行点赞操作
      await likeThisBlog(contentId);
      blog.likes += 1; // 更新点赞数
    }

    // 切换点赞状态
    blog.liked = !blog.liked;
  } catch (error) {
    console.error('Error toggling like:', error);
  }
};

// 切换关注状态
const toggleFollowStatus = async (blog: any) => {
  try {
    if (blog.isFollowed) {
      // 已关注，点击后取消关注
      const response = await unfollowUser(userStore.userId, blog.userId)
      if (response.code === 1) {
        blog.isFollowed = false // 更新关注状态
        ElMessage.success("取消关注成功！")
      } else {
        ElMessage.error("取消关注失败！请稍后再试！")
        console.error('取消关注失败', response.msg)
      }
    } else {
      // 未关注，点击后关注该用户
      const response = await followUser(userStore.userId, blog.userId)
      console.log("关注响应：", response);
      if (response.code === 1) {
        blog.isFollowed = true // 更新关注状态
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

// 发表评论（在这里判断是一级还是回复别人的评论）
const toggleComment = async () => {
  try {
    const content = (document.querySelector('[name="commentContent"]') as HTMLInputElement).value; // 输入框内容
    const contentId = route.params.content_id as string;

    // 判断是直接发表评论还是回复评论
    if (selectedComment.value) {
      // 有选中的某个评论，回复评论
      const replyCommentId = selectedComment.value.commentId;
      //发表评论
      const replyData = await postReplyComment(
          contentId,
          selectedComment.value.firstCommentId,
          selectedComment.value.commentId,
          content,
          selectedComment.value.repliedToUserId,
      );

      // 将新回复添加到对应评论的子评论中
      const parentComment = comments.value.find(comment => comment.id === replyCommentId);

      if (parentComment) {
        const userInfo = await getUserInfoByUserId(replyData.userId);
        replyData.userNickname = userInfo.nickname;
        replyData.userAvatar = userStore.userAvatar || DEFAULT_AVATAR_URL; // 如果没有头像，则使用默认头像
        console.log("看这里：", replyData)
        parentComment.subComments.unshift(replyData); // 将新回复添加到父评论的子评论列表
      }
      await loadComments();
      ElMessage.success('回复成功！');
    } else {
      // 直接发表评论
      const newComment = await postNewComment(contentId, content); // 假设返回新评论数据

      const userInfo = await getUserInfoByUserId(newComment.userId);
      newComment.userNickname = userInfo.nickname;
      newComment.userAvatar = userInfo.avatar || DEFAULT_AVATAR_URL; // 如果没有头像，则使用默认头像

      // 将新评论添加到评论列表的最前面
      comments.value.unshift(newComment);
      ElMessage.success('评论成功！');
    }

    // 清空输入框
    (document.querySelector('.input-comment') as HTMLInputElement).value = '';
    selectedComment.value = null; // 清空已选中的评论（取消回复状态）

  } catch (error) {
    console.error('网络请求失败', error);
    ElMessage.error('评论失败，请稍后再试！');
  }
};




onMounted(() => {
  loadBlogDetails();
  loadComments();
});

</script>

<template>
  <div class="selected-blog">
    <div class="top-bar">
      <button class="return-btn" @click="goBack">返回</button>
    </div>
    <div class="content">
      <!-- 左边部分 -->
      <div class="left-pictures">
        <el-carousel class="left-pictures-images" indicator-position="outside" height=100%>
          <el-carousel-item v-for="(item, index) in blog.mediaUrls" :key="index">
            <img :src="item" class="carousel-images" alt="轮播图片"/>
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- 右边部分 -->
      <div class="right-container">
        <div class="top-container">
          <div class="author-container">
            <div class="author-info">
              <img class="user-avatar" :src="blog.user_avatar" alt="用户头像" />
              <span class="nickname-container">{{blog.user_name}}</span>
            </div>
            <el-button
                v-if="!isOwnProfile"
                @click="toggleFollowStatus(blog)"
            >
              {{ blog.isFollowed ? '已关注' : '关注' }}
            </el-button>
          </div>
          <hr />
          <div class="blog-contentContainer">
            <h1 class="title">{{blog.title}}</h1>
            <div class="text-container">
              {{blog.body}}
            </div>
            <div class="tags-container">
              <div class="tag" v-for="(tag, index) in blog.tags" :key="index">
                {{ tag }}
              </div>
            </div>
            <div class="blog-contentBottom">
              <div class="release-time">
                <p>发布时间：{{ blog.updateAt }}</p>
              </div>
              <div class="blog-likesAndViews">
                <div class="blog-likes">
                  <!-- 点赞图标 -->
                  <i
                      class="ri-heart-line"
                      @click="toggleLike(blog)"
                      :style="blog.liked ? { color: '#ff4757' } : {}"
                  ></i>
                  <span>{{blog.likes}}</span>
                </div>
                <div class="blog-views">
                  <i class="ri-eye-line"></i>
                  <span>{{blog.views}}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        <hr />

        <div class="comments-container">
          <ul>
            <li v-for="(comment, index) in comments" :key="comment.commentId">
              <CommentItem
                  :commentId="comment.commentId"
                  :userId="comment.userId"
                  :avatar="comment.userAvatar"
                  :username="comment.userNickname"
                  :content="comment.content"
                  :time="comment.timestamp"
                  :replies="comment.replies"
                  @comment-clicked="handleCommentThisCommentClick"
              />
            </li>
          </ul>
        </div>

        <!-- 如果要回复某个评论，则显示这部分div -->
        <div v-if="selectedComment" class="reply-container">
          <span class="reply-thisComment">回复 {{ selectedComment.userNickname }}: {{ selectedComment.content }}</span>
          <button class="cancelCommentThisComment"
                  @click="handleCancelCommentThisCommentClick"> 取消</button>
        </div>

        <div class="bottom-bar">
          <img class="my-avatar" :src="userStore.userAvatar || 'http://pj-image-1333281781.cos.ap-guangzhou.myqcloud.com/1734343676289'"
               alt="用户头像" />
          <input class="input-comment" name="commentContent" placeholder="说点什么..." />
          <i class="ri-send-plane-line "
             @click="toggleComment">
          </i>
          <i class="ri-share-forward-line"></i>
        </div>
      </div>
    </div>
  </div>
</template>



<style scoped>
hr {
  border: none;        /* 去除默认边框 */
  border-top: 1px solid #ccc; /* 设置上边框，作为分割线 */
  margin: 5px 0;      /* 设置上下间距 */
}
.ri-send-plane-line {
  font-size: 20px; /* 设置图标的默认大小，可以根据需要调整 */
  color: #000; /* 设置默认颜色 */
}

.ri-send-plane-line:hover {
  color: #007bff; /* 悬浮时改变颜色 */
  cursor: pointer;
}

.ri-share-forward-line {
  font-size: 20px; /* 设置图标的默认大小，可以根据需要调整 */
  color: #000; /* 设置默认颜色 */
}

.ri-share-forward-line:hover {
  color: #ff9d07; /* 悬浮时改变颜色 */
  cursor: pointer;
}

.selected-blog {
  height: 100%;
  width: 100%;
  padding: 10px;
}
.top-bar{

}
.return-btn{
  cursor: pointer;
}
.content {
  height: 80vh;
  width: 100%;
  display: flex;
  flex-direction: row;
}

.left-pictures {
  width: 75%;
}
.left-pictures-images{
  width: 100%;
  height: 100%;
  padding: 20px;
  object-fit: cover; /* 保证图片等比填充并裁剪 */
}

.carousel-images{
  height: 100%;
  width: 100%;
}

.right-container {
  width: 400px;
  display: flex;
  flex-direction: column;
}

.top-container {
  background-color: #e2ede2;
  height: 45%;
}

.author-container {
  display: flex;
  flex-direction: row;
  height: 20%;
  padding: 8px;
  justify-content: space-between; /* 水平分布：头像、昵称和按钮 */
  align-items: center; /* 垂直居中对齐 */
}
.author-info{
  display: flex;
  flex-direction: row;
  width: 80%;
}
.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}
.nickname-container {
  width: 50%;
  display: flex;
  align-items: center;     /* 垂直居中 */
}

.follow-btn {
  height: 3vh;
  cursor: pointer;
}

/* 调整头像、昵称和按钮之间的间距 */
.author-info > * {
  margin: 0 10px; /* 设置间距，左右分别10px */
}

.blog-contentContainer {
  height: 80%;
  width: 100%;
  padding: 20px;
  display: flex;
  flex-direction: column;  /* 垂直排列子元素 */
  justify-content: space-between; /* 在父容器中分配空白空间 */
}


.title{
  color: #2b2b2b;
  font-weight: bold;
  margin-bottom: 10px;
}
.text-container {
  height: 75%;
  overflow-y: auto;
  margin-bottom: 10px;  /* 设置下边距，控制与下面元素的间距 */
}
.text-container::-webkit-scrollbar {
  width: 5px;  /* 设置滚动条的宽度 */
}

.text-container::-webkit-scrollbar-thumb {
  background-color: #888;  /* 设置滚动条的颜色 */
  border-radius: 10px;  /* 设置圆角 */
}

.text-container::-webkit-scrollbar-thumb:hover {
  background-color: #555;  /* 滚动条悬浮时的颜色 */
}

.tags-container {
  display: flex;
  flex-wrap: wrap;       /* 使标签超出容器时换行 */
  gap: 10px;             /* 标签之间的间距 */
  height: 50px;     /* 设置容器的最大高度 */
  overflow-y: auto;      /* 超过最大高度时可以下拉滚动 */
}
.tags-container::-webkit-scrollbar {
  width: 5px;  /* 设置滚动条的宽度 */
}

.tags-container::-webkit-scrollbar-thumb {
  background-color: #888;  /* 设置滚动条的颜色 */
  border-radius: 10px;  /* 设置圆角 */
}

.tags-container::-webkit-scrollbar-thumb:hover {
  background-color: #555;  /* 滚动条悬浮时的颜色 */
}

.tag {
  background-color: #ccc;  /* 标签的背景颜色 */
  color: #000000;             /* 标签的文字颜色 */
  padding: 2px 5px;       /* 标签的内边距 */
  height: 30px;
  border-radius: 3px;     /* 圆角效果 */
  font-size: 14px;         /* 字体大小 */
}

.blog-contentBottom {
  display: flex;
  flex-direction: row;
  justify-content: space-between; /* 使子元素分布在两端 */
  align-items: center; /* 垂直居中对齐 */
}

.release-time {
  display: flex;
  align-items: center; /* 垂直居中 */
}


.blog-likesAndViews{
  display: flex;
  flex-direction: row;
  justify-content: flex-end; /* 将内容靠右对齐 */
}

.blog-likes,
.blog-views {
  display: flex;
  align-items: center; /* 子元素垂直居中 */
  gap: 1px; /* 图标和文字之间增加间距 */
  margin-right: 8px;
}


.comments-container {
  flex-grow: 1;
  background-color: #fcfffc;
  overflow-y: auto; /* 如果评论过多，显示滚动条 */
}

ul {
  list-style-type: none;
  padding: 0;
}

li {
  padding: 10px;
  border-bottom: 1px solid #ccc;
}

.cancelCommentThisComment {
  cursor: pointer;
  margin-left: auto; /* 按钮靠右对齐 */
}

.reply-container {
  padding: 10px;
  background-color: #f4f4f4;
  border-radius: 5px;
  font-size: 1em;
  display: flex; /* 添加这一行，使容器变成 flexbox */
  justify-content: space-between; /* 确保内容左右分布 */
  align-items: center; /* 确保内容垂直居中 */
}

.bottom-bar {
  display: flex;
  align-items: center;  /* 垂直居中对齐 */
  padding: 10px 20px;   /* 给整个底部条添加内边距 */
  justify-content: space-between; /* 水平分布元素，并确保间距合理 */
  background-color: #f4f4f4; /* 可以自定义底部栏的背景色 */
}

.my-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 10px; /* 头像与输入框之间的间距 */
}

.input-comment {
  padding: 8px 12px;  /* 给输入框添加内边距 */
  border-radius: 20px;  /* 圆角效果 */
  border: 1px solid #ccc; /* 输入框边框 */
}


.ri-heart-line {
  font-size: 20px; /* 图标大小 */
  cursor: pointer; /* 鼠标悬停时显示手势 */
  color: #666; /* 默认图标颜色 */
  transition: color 0.3s; /* 添加颜色变化的过渡效果 */
  margin-right: 5px;
}

/* 鼠标悬停时改变颜色 */
.ri-heart-line:hover {
  color: #ff4757; /* 红色 */
}
.ri-eye-line {
  font-size: 20px; /* 图标大小 */
  color: #666; /* 默认图标颜色 */
  transition: color 0.3s; /* 添加颜色变化的过渡效果 */
  margin-right: 5px;
}

</style>
