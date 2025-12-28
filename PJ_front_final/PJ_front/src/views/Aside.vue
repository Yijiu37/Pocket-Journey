<script lang="ts" setup>
import { User, ChatRound, House} from '@element-plus/icons-vue'
import { Document, Setting,} from '@element-plus/icons-vue'

import { useRouter } from 'vue-router';
import {ElMessage, ElMessageBox} from "element-plus";
import {useUserStore} from "@/stores/user";

const router = useRouter();
const userStore = useUserStore();

const navigateTo = (path: string) => {
  router.push(path); // 跳转到指定路由
};

// 退出登录前弹出确认框
const exitThisAccount = () => {
  ElMessageBox.confirm(
      '您确定要退出登录吗？', // 提示内容
      '提示', // 标题
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning', // 警告类型
      }
  ).then(() => {
    // 用户点击确认后执行退出操作
    userStore.logout();
  }).catch(() => {
    console.log('用户取消了退出');
  });
};

const handleOpen = (key: string, keyPath: string[]) => {
  console.log(key, keyPath)
}

const handleClose = (key: string, keyPath: string[]) => {
  console.log(key, keyPath)
}

// 处理菜单项点击事件
const handleMenuItemClick = (index: string) => {
  switch (index) {
    case '1':
      navigateTo('/'); //发现页面
      break;
    case '2':
      navigateTo('/chat'); //聊天
      break;
    case '3':
      navigateTo('/create'); //创作
      break;
    case '4':
      router.push({ path: `/account/${userStore.userId}`});
      break;
    case '5':
      console.log('打开设置');
      break;
    case '5-1':
      exitThisAccount();
      break;
    case '5-2':
      console.log('注销账户');
      break;
    case '5-3':
      navigateTo('/information'); //修改信息
      break;
    default:
      console.log('未知操作');
  }
};
</script>

<template>
  <div class="asideContainer">
    <el-menu
        default-active="1"
        class="el-menu-vertical-demo"
        @open="handleOpen"
        @close="handleClose"
    >
      <el-menu-item index="1" @click="handleMenuItemClick('1')">
        <template #title>
          <el-icon ><House /></el-icon>
          <span>发现</span>
        </template>
      </el-menu-item>

      <el-menu-item index="2" @click="handleMenuItemClick('2')">
        <el-icon><ChatRound /></el-icon>
        <template #title>聊天</template>
      </el-menu-item>

      <el-menu-item index="3" @click="handleMenuItemClick('3')">
        <el-icon><document /></el-icon>
        <template #title>创作</template>
      </el-menu-item>

      <el-menu-item index="4" @click="handleMenuItemClick('4')">
        <el-icon><User /></el-icon>
        <template #title>我的</template>
      </el-menu-item>

      <el-sub-menu index="5" @click="handleMenuItemClick('5')">
        <template #title>
          <el-icon><setting /></el-icon>
          <span>设置</span>
        </template>
        <el-menu-item index="5-3" @click="handleMenuItemClick('5-3')">
          账户信息
        </el-menu-item>
        <el-menu-item index="5-1" @click="handleMenuItemClick('5-1')">
          退出登录
        </el-menu-item>
        <el-menu-item index="5-2" @click="handleMenuItemClick('5-2')">
          注销账户
        </el-menu-item>
      </el-sub-menu>

    </el-menu>
  </div>
</template>

<style scoped>

.el-menu-vertical-demo:not(.el-menu--collapse) {
  width: 280px;
  height: 100%;
}
</style>
