<template>
  <div class="container">
    <div class="userslist">
      <el-list v-for="user in userslistUser" :key="user.id" style="margin-top: 20px;" >
        <el-list-item class="list-item">
          <div class="avatar">
            <img :src="user.userAvatar" alt="avatar"/>
          </div>
          <span class="part">
            {{ user.userNickname }}
          </span>
          <span class="part">
            粉丝数：{{ user.fansNumber }}
          </span>
          <span class="selfIntro">
            {{ user.selfIntro }}
          </span>
          <el-button @click="toggleUserStatus(user)">
            {{ user.isUsing ? '正常使用' : '禁用状态' }}
          </el-button>
        </el-list-item>
      </el-list>
    </div>
  </div>
</template>

<script lang="ts" setup>

import { useRouter } from 'vue-router';
import { useUserStore } from "@/stores/user";
import {reactive} from "vue";

const router = useRouter();
const userStore = useUserStore();

// 切换关注状态的事件处理函数
const toggleUserStatus = (user: any) => {
  console.log(user.isUsing);
  user.isUsing = !user.isUsing;  // 切换关注状态
  console.log(user.isUsing);
};

// 模拟关注列表
// 后续操作应该根据给的数据操作！
const userslistUser = reactive([
  {
    id: '1',
    "userNickname": "用户1",
    "userAvatar": "https://pj-image-1333281781.cos.ap-guangzhou.myqcloud.com/1734341687388",
    "selfIntro": "这是我的自我介绍！11111",
    "fansNumber": "123",
    "beLiked": "32341",
    "followers": "21",
    "gender": "女",
    "phone": "1234567890",
    "isUsing": true,
  },
  {
    id: '2',
    "userNickname": "用户2",
    "userAvatar": "https://pj-image-1333281781.cos.ap-guangzhou.myqcloud.com/1734341687388",
    "selfIntro": "这是我的自我介绍！22222",
    "fansNumber": "123",
    "beLiked": "32341",
    "followers": "21",
    "gender": "女",
    "phone": "1234567890",
    "isUsing": true,
  },
])
</script>

<style scoped>
.container {
  width: 100%;
  height: 100%;
}
.userslist {
  width: 100%;
  height: 100%;
}
.avatar {
  width: 50px; /* 调整为合适的宽度，可以根据需要调整 */
  height: 50px; /* 调整为合适的高度，与宽度保持一致以保持圆形 */
  border-radius: 50%; /* 圆形 */
  margin-right: 10px; /* 与昵称之间留点空隙 */
  overflow: hidden; /* 确保图片不会溢出圆形框 */
  background-color: #f0f0f0; /* 可选：设置背景色以防图片未加载时显示 */
  display: flex; /* 使用flex布局以便使用align-items和justify-content */
  align-items: center; /* 垂直居中 */
  justify-content: center; /* 水平居中 */
}
.part {
  width: 160px;
}
.selfIntro {
  flex: 1;
}
</style>
