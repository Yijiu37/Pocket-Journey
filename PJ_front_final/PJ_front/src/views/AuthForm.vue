<script setup lang="ts">
import {reactive, defineExpose, ref, onMounted} from 'vue';
import { useUserStore } from '@/stores/user';
import { register, login } from '@/api/user';
import { useMessage } from '@/hooks/useMessage'; // 假设一个通用消息提示 Hook

const dialogLoginVisible = ref(false)
const dialogRegisterVisible = ref(false)
const dialogUserIDVisible = ref(false); // 控制UserID提示框显示
const registeredUserID = ref(""); // 存储注册成功的用户ID

// 获取 Pinia store，登录后得到用户id，全局共享id所属用户状态
const userStore = useUserStore();
const { showMessage } = useMessage();

// 登录和注册的用户数据（响应式reactive）
const loginUser = reactive({
  userId: '',
  password: '',
});

const registerUser = reactive({
  userNickname: '',
  password: '',
  phone:'',
  gender:''
});

// 显示提示登录弹窗
const loginForm = () => {
  dialogLoginVisible.value = true;
};

// 显示注册弹窗
const registerForm = () => {
  dialogLoginVisible.value = false;
  dialogRegisterVisible.value = true;
}
// 显示用户ID弹窗
const showUserIDDialog = (userID: string) => {
  registeredUserID.value = userID;
  dialogUserIDVisible.value = true;
};

// 复制功能
const copyToClipboard = async (text: string) => {
  try {
    await navigator.clipboard.writeText(text);
    showMessage("已复制到剪贴板！", "success");
  } catch (error) {
    console.error("复制失败：", error);
    showMessage("复制失败，请手动复制！", "error");
  }
};

const handleLogin = async () => {
  try {
    const result = await login(loginUser.userId, loginUser.password); // 返回登录的用户信息，存到pinia

    // 检查接口返回结果
    if (result.code === 1) {
      const user = result.data; // 用户Json数据
      console.log("当前登录的用户信息：")
      console.log(user)

      // 保存用户信息到 Pinia Store
      userStore.setUser({ //注意这里的参数与后端保持一致
        userId: user.userid,
        userNickname: user.nickname,
        userAvatar: user.avatar,
        userToken: user.token,
      });

      console.log("登陆后，将信息存储到pinia：")
      console.log("用户token：",userStore.userToken);
      console.log("用户ID：",userStore.userId);
      console.log("用户名：", userStore.userNickname);
      console.log("用户头像：", userStore.userAvatar);


      // 关闭登录弹窗
      dialogLoginVisible.value = false;

      // 提示登录成功
      showMessage('登录成功', 'success');
    } else {
      // 提示登录失败的信息
      showMessage(result.msg || '登录失败，请稍后再试', 'error');
    }
  } catch (error) {
    console.error('登录异常', error);

    // 提示异常信息
    showMessage('登录时出现异常，请检查网络或稍后再试', 'error');
  }
};

// 注册操作
const handleRegister = async () => {
  console.log("准备注册");
  try {
    // 调用api，向后端传递数据，接收到的是包含用户数据的完整响应
    const response = await register(registerUser.userNickname, registerUser.password,registerUser.phone,registerUser.gender);
    const result  = response.data;
    console.log(result)

    if (result.code === 1) {
      // 注册成功，提取新注册用户的信息
      console.log("注册成功");
      console.log("返回注册用户的新的ID：", result.data.userid); //然后用户拿这个id登录

      showMessage("注册成功！", "success");
      // 弹出消息框，包含ID和复制按钮
      showUserIDDialog(result.data.userid);

      // 注册成功后，关闭注册弹窗，显示登录弹窗
      dialogRegisterVisible.value = false;
      dialogLoginVisible.value = true;
    } else if (result.code === 0) {
      // 用户已存在，弹出提示
      showMessage("用户名已存在，请选择其他用户名","error");
    } else {
      // 其他情况，弹出一个通用错误
      showMessage("注册失败，未知错误","error");
    }
  } catch (error) {
    console.error("注册失败", error);
    if (error.response) {
      // 获取服务器返回的错误信息
      showMessage("服务器错误：" + error.response.data.msg,"error");
    } else {
      showMessage("网络或服务器异常，请稍后再试","error");
    }
  }
}

// 暴露 loginForm 方法给父组件调用
defineExpose({
  loginForm
});


</script>
<template>
  <!-- 登录弹窗 -->
  <el-dialog v-model="dialogLoginVisible" title="登录到您的账户" width="450" custom-class="custom-dialog">
    <el-form :model="loginUser" label-position="top" class="custom-form">
      <el-form-item label="账户ID：">
        <el-input v-model="loginUser.userId" placeholder="请输入您的账号" autocomplete="off" />
      </el-form-item>

      <el-form-item label="密码">
        <el-input v-model="loginUser.password" placeholder="请输入密码" autocomplete="off" type="password" />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button type="text" @click="registerForm" class="register-link">
          没有账号？注册一个！
        </el-button>
        <el-button type="primary" @click="handleLogin">
          确认登录
        </el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 注册弹窗 -->
  <el-dialog v-model="dialogRegisterVisible" title="创建新账户" width="500" custom-class="custom-dialog">
    <el-form :model="registerUser" label-position="top" class="custom-form">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="昵称">
            <el-input v-model="registerUser.userNickname" placeholder="起一个昵称吧！" autocomplete="off" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="性别">
        <el-radio-group v-model="registerUser.gender">
          <el-radio label="男">男</el-radio>
          <el-radio label="女">女</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="手机号">
        <el-input v-model="registerUser.phone" placeholder="请输入手机号" autocomplete="off" />
      </el-form-item>

      <el-form-item label="密码">
        <el-input v-model="registerUser.password" placeholder="请输入密码" autocomplete="off" type="password" />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogRegisterVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRegister">
          确认注册
        </el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 用户ID提示框 -->
  <el-dialog v-model="dialogUserIDVisible" title="注册成功！" width="400">
    <p>请使用下面的ID登录：</p>
    <el-input v-model="registeredUserID" readonly />
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="copyToClipboard(registeredUserID)">复制ID</el-button>
        <el-button type="primary" @click="dialogUserIDVisible = false">确认</el-button>
      </div>
    </template>
  </el-dialog>

</template>

<style scoped>
/* 全局对话框样式 */
.custom-dialog {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

/* 表单样式 */
.custom-form {
  padding: 20px 0;
}

.el-form-item {
  margin-bottom: 20px;
}

.el-form-item label {
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

.el-input {
  border-radius: 8px;
}

/* 性别单选样式 */
.el-radio-group {
  display: flex;
  justify-content: space-around;
}

.el-radio {
  font-size: 14px;
}

/* 按钮与底部样式 */
.dialog-footer {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
}

.register-link {
  color: #409eff;
  cursor: pointer;
}

.register-link:hover {
  text-decoration: underline;
}
</style>

<!--<template>-->
<!--  &lt;!&ndash; 登录弹窗 &ndash;&gt;-->
<!--  <el-dialog v-model="dialogLoginVisible" title="请先登录！" width="500">-->
<!--    <el-form :model="loginUser">-->

<!--      <el-form-item label="用户名" :label-width="formLabelWidth">-->
<!--        <el-input v-model="loginUser.username" autocomplete="off" />-->
<!--      </el-form-item>-->

<!--      <el-form-item label="密码" :label-width="formLabelWidth">-->
<!--        <el-input v-model="loginUser.password" autocomplete="off" type="password" />-->
<!--      </el-form-item>-->

<!--    </el-form>-->

<!--    <template #footer>-->
<!--      <div class="dialog-footer">-->
<!--        <el-button type="primary" @click="registerForm">-->
<!--          还没有账号？注册一个！-->
<!--        </el-button>-->

<!--        <el-button type="primary" @click="handleLogin">-->
<!--          确认登录-->
<!--        </el-button>-->
<!--      </div>-->
<!--    </template>-->
<!--  </el-dialog>-->

<!--  &lt;!&ndash; 注册弹窗 &ndash;&gt;-->
<!--  <el-dialog v-model="dialogRegisterVisible" title="账号注册" width="500">-->
<!--    <el-form :model="registerUser">-->
<!--      <el-form-item label="请创建您的用户名" :label-width="formLabelWidth">-->
<!--        <el-input v-model="registerUser.username" autocomplete="off" />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="请输入您的新密码" :label-width="formLabelWidth" >-->
<!--        <el-input v-model="registerUser.password" autocomplete="off" type="password"/>-->
<!--      </el-form-item>-->
<!--    </el-form>-->

<!--    <template #footer>-->
<!--      <div class="dialog-footer">-->
<!--        <el-button type="primary" @click="handleRegister">-->
<!--          确认注册-->
<!--        </el-button>-->
<!--      </div>-->
<!--    </template>-->
<!--  </el-dialog>-->
<!--</template>-->

<!--<style scoped>-->
<!--.dialog-footer {-->
<!--  display: flex;-->
<!--  justify-content: space-between;-->
<!--}-->
<!--</style>-->
