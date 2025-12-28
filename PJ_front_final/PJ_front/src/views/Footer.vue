<script lang="ts" setup>
import {User, ChatRound, House, Setting, Document} from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from "element-plus";
import { useUserStore } from "@/stores/user";

const router = useRouter();
const userStore = useUserStore();

const navigateTo = (path: string) => {
  router.push(path);
};

const exitThisAccount = () => {
  ElMessageBox.confirm('您确定要退出登录吗？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    userStore.logout();
  }).catch(() => {
    console.log('用户取消了退出');
  });
};

const handleMenuItemClick = (index: string) => {
  switch (index) {
    case '1':
      navigateTo('/');
      break;
    case '2':
      navigateTo('/chat');
      break;
    case '3':
      navigateTo('/create');
      break;
    case 'settings':
      // 这是一个占位操作，因为真正的子菜单项点击会在下面的逻辑中处理
      break;
    case 'settings-logout':
      exitThisAccount();
      break;
    case 'settings-info':
      navigateTo('/information');
      break;
    case 'settings-delete':
      console.log('注销账户');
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
        mode="horizontal"
        @select="handleMenuItemClick"
        class="el-menu-horizontal-demo"
    >
      <el-menu-item index="1">
        <el-icon><House /></el-icon>
        <span>发现</span>
      </el-menu-item>
      <el-menu-item index="2">
        <el-icon><ChatRound /></el-icon>
        <span>聊天</span>
      </el-menu-item>
      <el-menu-item index="3">
        <el-icon><document /></el-icon>
        <span>创作</span>
      </el-menu-item>
      <el-sub-menu index="settings">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>设置</span>
        </template>
        <el-menu-item index="settings-logout">
          <span>退出登录</span>
        </el-menu-item>
        <el-menu-item index="settings-info">
          <span>修改信息</span>
        </el-menu-item>
        <el-menu-item index="settings-delete">
          <span>注销账户</span>
        </el-menu-item>
      </el-sub-menu>
    </el-menu>
  </div>
</template>

<style scoped>
.el-menu-horizontal-demo {
  background-color: #ffffff;
  border-bottom: none;
}

.el-menu-horizontal-demo .el-menu-item,
.el-menu-horizontal-demo .el-sub-menu__title {
  margin-right: 20px; /* 调整菜单项之间的间距 */
}

.el-menu-horizontal-demo .el-sub-menu .el-menu {
  /* 子菜单的样式调整，可以根据需要自定义 */
  background-color: #ffffff;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
</style>