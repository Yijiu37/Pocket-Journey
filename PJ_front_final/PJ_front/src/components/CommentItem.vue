<script setup lang="ts">
import { ref, defineProps } from 'vue';
import { getUserInfoByUserId } from "@/api/user";  // 导入获取用户信息的接口
import { DEFAULT_AVATAR_URL } from "@/constants";

// 接收父组件传递的 props
const props = defineProps({
  userId: String,
  avatar: String,
  username: String,
  content: String,
  commentId: String,
  time: String,
  replies: Array,  // 二级评论数组
});

const showReplies = ref(false);
const repliesWithUserInfo = ref<any[]>([]);  // 存储带有用户信息的回复数组

// 控制二级评论的显示与隐藏
const toggleReplies = async () => {
  showReplies.value = !showReplies.value;

  // 如果是第一次打开二级评论，加载用户信息
  if (showReplies.value && repliesWithUserInfo.value.length === 0) {
    await fetchRepliesUserInfo();
  }
};

// 获取并更新每个回复的用户信息
const fetchRepliesUserInfo = async () => {
  const updatedReplies = [];
  for (let reply of props.replies) {  // 使用 props.replies 而不是 replies
    try {
      const userInfo = await getUserInfoByUserId(reply.userId);  // 根据 userId 获取用户信息
      updatedReplies.push({
        ...reply,
        userNickname: userInfo.nickname,
        userAvatar: userInfo.avatar || DEFAULT_AVATAR_URL,  // 如果没有头像则使用默认头像
      });
    } catch (err) {
      console.error(`获取回复用户信息失败: ${err}`);
      updatedReplies.push({
        ...reply,
        userNickname: '未知用户',  // 如果获取失败，则使用默认值
        userAvatar: DEFAULT_AVATAR_URL,  // 使用默认头像
      });
    }
  }
  repliesWithUserInfo.value = updatedReplies;  // 更新带有用户信息的回复
};

// 发送点击按钮后给父组件（评论或者点赞评论）
const emit = defineEmits<{
  (e: 'comment-clicked',
   commentId: string,
   firstCommentId: string,
   secondCommentId: string,
   content: string,
   repliedToUserId: string,
   userNickname: string,
  ): void;
}>();

// 点击按钮后向父组件传递评论信息
const onCommentClick = (
    commentId: string,
    firstCommentId: string,
    secondCommentId: string,
    content: string,
    repliedToUserId: string,
    userNickname: string,
) => {
  console.log("我要评论的评论ID：", commentId);
  emit('comment-clicked',
      commentId,
      firstCommentId,
      secondCommentId,
      content,
      repliedToUserId,
      userNickname,
  );
};
</script>

<template>
  <div class="comment-item">
    <div class="comment-header">
      <img :src="avatar" alt="avatar" class="avatar"/>
      <span class="username">{{ username }}</span>
      <span class="comment-time">{{ time }}</span>
    </div>
    <div class="comment-content">
      <p>{{ content }}</p>

      <div class="btn-container">
        <div class="left-btns">
          <i class="ri-heart-line"></i>
          <i class="ri-chat-4-line"
             @click="onCommentClick(
                 commentId,
                 commentId,
                 null,
                 content,
                 userId,
                 username,
             )"></i>
        </div>
      </div>

      <button v-if="props.replies && props.replies.length" @click="toggleReplies">
        {{ showReplies ? '收起回复' : '查看回复' }}
      </button>
    </div>

    <!-- 二级评论展示 -->
    <div v-if="showReplies" class="replies-container">
      <div v-for="reply in repliesWithUserInfo" :key="reply.replyCommentId" class="reply">
        <div class="comment-header">
          <img :src="reply.userAvatar" alt="avatar" class="avatar"/>
          <span class="username">{{ reply.userNickname }}</span>
          <span class="comment-time">{{ reply.timestamp }}</span>
        </div>
        <span class="replyInfo">{{ reply.userNickname }} 回复 {{ reply.repliedToUserId }}</span>
        <div class="comment-content">
          <p>{{ reply.content }}</p>
        </div>

        <div class="btn-container">
          <div class="left-btns">
            <i class="ri-heart-line"></i>
            <i class="ri-chat-4-line"
               @click="onCommentClick(
                   reply.replyCommentId,
                   commentId,
                   reply.replyCommentId,
                   reply.content,
                   reply.userId,
                   reply.userNickname,
               )"></i>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>



<style scoped>
.comment-item {
  margin-bottom: 20px;
}

.comment-header {
  display: flex;
  align-items: center;
}

.avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  margin-right: 10px;
}

.username {
  font-weight: bold;
}

.comment-time {
  margin-left: 10px;
  color: #888;
}

.comment-content {
  margin-top: 10px;
}

.replies-container {
  margin-top: 10px;
  padding-left: 20px;
}

.reply {
  margin-top: 10px;
}
.btn-container {
  display: flex;
  justify-content: space-between; /* 将按钮分布到左右两侧 */
  align-items: center; /* 垂直居中对齐 */
}

.left-btns {
  display: flex;
  gap: 10px; /* 左侧按钮之间的间距 */
}

.down-icon {
  font-size: 24px; /* 箭头图标大小 */
  cursor: pointer;
  color: #666;
  transition: color 0.3s;
}

.down-icon:hover {
  color: #888;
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

.ri-chat-4-line{
  font-size: 20px; /* 图标大小 */
  cursor: pointer; /* 鼠标悬停时显示手势 */
  color: #666; /* 默认图标颜色 */
  transition: color 0.3s; /* 添加颜色变化的过渡效果 */
}

/* 鼠标悬停时改变颜色 */
.ri-chat-4-line:hover {
  color: #0e5bb5; /* 红色 */
}

</style>
