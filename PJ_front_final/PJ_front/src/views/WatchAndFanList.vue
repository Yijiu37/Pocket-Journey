<script lang="ts" setup>
import { ArrowLeftBold } from '@element-plus/icons-vue'

import { useRouter } from 'vue-router';
import { useUserStore } from "@/stores/user";
import {onMounted, reactive, ref, watchEffect} from "vue";
import {followUser, getPersonsUserFollows, getUserFans, unfollowUser} from "@/api/inter";
import {ElMessage} from "element-plus";

const router = useRouter();
const userStore = useUserStore();
// 路由参数（type）来判断是加载关注还是粉丝
const type = router.currentRoute.value.query.type

// 使用 watchEffect 监听路由的变化并加载不同的内容（粉丝/关注）
watchEffect(() => {
  if (type === 'followers') {
    // 加载粉丝列表（这里可以根据实际需要调用接口或从 store 中获取数据）
    console.log('加载粉丝列表')
  } else if (type === 'following') {
    // 加载关注列表
    console.log('加载关注列表')
  }
})

// 用户列表，用来展示粉丝或关注的用户
const userList = ref([])

// 后端返回的用户数据加载函数
const loadUserData = async () => {
  try {
    if (type === 'followers') {
      // 加载粉丝列表
      const response = await getUserFans(userStore.userId)
      if (response.code === 1) {
        userList.value = response.data.followers
      }
    } else if (type === 'following') {
      console.log("加载关注列表")
      // 加载关注列表
      const response = await getPersonsUserFollows(userStore.userId)
      if (response.code === 1) {
        userList.value = response.data.followers
      }
    }
  } catch (error) {
    console.error('加载用户数据失败', error)
  }
}

// 切换关注状态的事件处理函数
const toggleFollowStatus = async (user: any, event: MouseEvent) => {
  event.stopPropagation(); // 阻止事件冒泡，避免触发点击跳转
  try {
    if (user.followed) {
      // 已关注，点击后取消关注
      const response = await unfollowUser(userStore.userId, user.id)
      if (response.code === 1) {
        user.followed = false // 更新关注状态
        ElMessage.success("取消关注成功！")
      } else {
        ElMessage.error("取消关注失败！请稍后再试！")
        console.error('取消关注失败', response.msg)
      }
    } else {
      // 未关注，点击后关注该用户
      const response = await followUser(userStore.userId, user.id)
      if (response.code === 1) {
        user.followed = true // 更新关注状态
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

// 跳转到用户的账户页面
const goToUserAccount = (userId: string) => {
  router.push({ path: `/account/${userId}` }) // 跳转到 MyAccount 页面，传递用户 ID
}

onMounted(() => {
  loadUserData()
})
</script>

<template>
  <div class="container">
    <div class="header">
      <!-- 返回按钮 -->
      <el-button  class="back"
                  @click="router.push({ path: `/account/${userStore.userId}`});"
                  style="background-color: rgba(255,255,255,0)">
        <el-icon><ArrowLeftBold /></el-icon>
      </el-button>
      <span>{{ type === 'followers' ? '我的粉丝' : '我的关注' }}</span>
    </div>

    <div class="watchAndFanList">
      <!-- 联系人列表 -->
      <el-list v-for="user in userList" :key="user.userId" style="margin-top: 20px;" >
        <el-list-item class="list-item" @click="goToUserAccount(user.userId)">
          <div class="avatar">
            <img :src="user.avatar" alt="avatar"/>
          </div>
          <span class="part">
            {{ user.nickname }}
          </span>
          <span class="selfIntro">
            {{ user.selfIntro }}
          </span>
          <el-button
              @click="toggleFollowStatus(user, $event)"
          >
          {{ user.followed ? '已关注' : '关注' }}
          </el-button>
        </el-list-item>
      </el-list>
    </div>
  </div>
</template>



<style scoped>
.container {
  width: 100%;
  height: 100%;
}
.watchAndFanList {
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
