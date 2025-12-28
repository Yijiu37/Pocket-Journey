<script setup lang="ts">
import {ref, onMounted} from 'vue'
import { Check } from '@element-plus/icons-vue'
import { ElDialog, ElMessage } from 'element-plus'
import COS from "cos-js-sdk-v5";
import {getUserInfoByUserId, updateUserInfo} from "@/api/user";
import {DEFAULT_AVATAR_URL} from "@/constants";
import {useUserStore} from "@/stores/user";

const userStore = useUserStore(); // 获取用户状态
const userId = userStore.userId;
const user = ref([]);

const profileAvatarUrl = ref('')
const name = ref('')
const intro = ref('')
const phone = ref('')
const gender = ref('')

const tempProfileAvatarUrl = ref('') // 存储临时头像预览的URL
const tempName = ref('')
const tempIntro = ref('')
const tempPhone = ref('')
const tempGender = ref('')

const dialogVisibleGender = ref(false)
const dialogVisibleAvatar = ref(false) // 控制对话框显示
const profileAvatarFile = ref<File | null>(null) // 存储头像文件（仅在需要上传时使用）

const options = [
  {
    value: '男',
    label: '男',
  },
  {
    value: '女',
    label: '女',
  },
]

onMounted(async () => {
  try {
    const userInfo = await getUserInfoByUserId(userId); //获取原来的值
    user.value = userInfo; // 设置用户信息
    // 显示当前的用户信息：
    profileAvatarUrl.value = userInfo.avatar || DEFAULT_AVATAR_URL;
    name.value = userInfo.nickname;
    intro.value = userInfo.selfIntro;
    phone.value = userInfo.phone;
    gender.value = userInfo.gender;
  } catch (error) {
    console.error('获取用户信息失败', error);
    // 处理错误，例如显示错误消息
  }
});



const modifiedAvatar = () => {
  // 触发文件选择
  profileAvatarFile.value = null // 清空之前的头像
  document.getElementById('avatarInput')?.click()
}

const handleFileChange = (event: Event) => {
  const input = event.target as HTMLInputElement
  if (input.files && input.files.length > 0) {
    const file = input.files[0]
    // 创建临时预览URL
    tempProfileAvatarUrl.value = URL.createObjectURL(file)
    // 存储文件以便后续上传
    profileAvatarFile.value = file
    dialogVisibleAvatar.value = true // 显示对话框
  }
}

const confirmAvatarChange = async () => {
  if (profileAvatarFile.value) {
    // 上传头像至服务器内
    console.log(profileAvatarFile.value)
    const file = profileAvatarFile.value;
    const cos = new COS({
      
    });
    cos.uploadFile({
      Bucket: 'pj-image-1333281781', /* 填写自己的 bucket，必须字段 */
      Region: 'ap-guangzhou',     /* 存储桶所在地域，必须字段 */
      // 唯一值用日期时间记录
      Key: Date.now().toString(),              /* 存储在桶里的对象键（例如:1.jpg，a/b/test.txt，图片.jpg）支持中文，必须字段 */
      Body: file, // 上传文件对象
      SliceSize: 1024 * 1024 * 5,     /* 触发分块上传的阈值，超过5MB使用分块上传，小于5MB使用简单上传。可自行设置，非必须 */
      onProgress: function(progressData) {
        console.log(JSON.stringify(progressData));
      }
    }, async(err, data) => {
      if (err) {
        console.log('上传失败', err);
      } else {
        console.log('上传成功', data);
        // data内包含了正式的图片存储url，将这个url压入imageUrls
        profileAvatarUrl.value = "http://" + data.Location;

        const response = await updateUserInfo({
          userId: userId,
          nickname: name.value,
          avatar: profileAvatarUrl.value,
          selfIntro: intro.value,
          gender: gender.value,
          phone: phone.value,
        });

        // 同时修改store
        userStore.setUser({
          userId: userId,
          userNickname: name.value, // 更新昵称
          userAvatar: profileAvatarUrl.value,
        });

        if(response){
          ElMessage.success("修改成功！")
        }else{
          ElMessage.error("修改失败，请稍后再试！")
        }
      }
    })

    dialogVisibleAvatar.value = false

    // 释放临时URL（可选）
    URL.revokeObjectURL(tempProfileAvatarUrl.value)
    tempProfileAvatarUrl.value = '' // 清空临时URL
    profileAvatarFile.value = null // 清空文件对象（如果需要）
  } else {
    ElMessage.warning('请选择头像！')
  }
}

const cancelAvatarChange = () => {
  dialogVisibleAvatar.value = false // 关闭对话框
  // 释放临时URL（如果对话框关闭时还没有确认，则释放）
  if (tempProfileAvatarUrl.value) {
    URL.revokeObjectURL(tempProfileAvatarUrl.value)
    tempProfileAvatarUrl.value = '' // 清空临时URL
    profileAvatarFile.value = null // 清空文件对象（如果需要）
  }
}


// 个人昵称修改逻辑
const confirmNickname = async () => {
  if (tempName.value !== '') {
    try {
      name.value = tempName.value;
      const response = await updateUserInfo({
        userId: userId,
        nickname: name.value,
        avatar: profileAvatarUrl.value,
        selfIntro: intro.value,
        gender: gender.value,
        phone: phone.value,
      });
      userStore.setUser({
        userId: userId,
        userNickname: name.value, // 更新昵称
        userAvatar: profileAvatarUrl.value,
        userToken: userStore.userToken.value,
      });
      tempName.value = '';
      if(response){
        ElMessage.success("修改成功！")
      }else{
        ElMessage.error("修改失败，请稍后再试！")
      }
    } catch (error) {
      ElMessage.error('昵称修改失败，请稍后重试！');
    }
  }
}

// 个人简介修改逻辑
const confirmIntroduction = async () => {
  if (tempIntro.value !== '') {
    try {
      intro.value = tempIntro.value;
      const response = await updateUserInfo({
        userId: userId,
        nickname: name.value,
        avatar: profileAvatarUrl.value,
        selfIntro: intro.value,
        gender: gender.value,
        phone: phone.value,
      });
      tempIntro.value = '';
      if(response){
        ElMessage.success("修改成功！")
      }else{
        ElMessage.error("修改失败，请稍后再试！")
      }
    } catch (error) {
      ElMessage.error('个人简介修改失败，请稍后重试！');
    }
  }
}

// 个人电话修改逻辑
const confirmPhone = async () => {
  if (tempPhone.value !== '') {
    try {
      phone.value = tempPhone.value;
      const response = await updateUserInfo({
        userId: userId,
        nickname: name.value,
        avatar: profileAvatarUrl.value,
        selfIntro: intro.value,
        gender: gender.value,
        phone: phone.value,
      });
      tempPhone.value = '';
      if(response){
        ElMessage.success("修改成功！")
      }else{
        ElMessage.error("修改失败，请稍后再试！")
      }
    } catch (error) {
      ElMessage.error('电话号码修改失败，请稍后重试！');
    }
  }
}


// 性别信息修改逻辑
const confirmGender = () => {
  console.log(tempGender.value)
  // 触发性别更改选择
  dialogVisibleGender.value = true  //显示对话框
}
const cancelGenderChange = () => {
  tempGender.value = ''
  dialogVisibleGender.value = false
}


const confirmGenderChange = async () => {
  if (tempGender.value !== '') {
    try {
      gender.value = tempGender.value;
      const response = await updateUserInfo({
        userId: userId,
        nickname: name.value,
        avatar: profileAvatarUrl.value,
        selfIntro: intro.value,
        gender: gender.value,
        phone: phone.value,
      });
      tempGender.value = '';
      dialogVisibleGender.value = false;
      if(response){
        ElMessage.success("修改成功！")
      }else{
        ElMessage.error("修改失败，请稍后再试！")
      }
    } catch (error) {
      ElMessage.error('性别修改失败，请稍后重试！');
    }
  }
}


// 修改所有未保存属性
const confirmAllChange = () => {
  if (tempName.value !== '') {
    confirmNickname()
  }
  if (tempPhone.value !== '') {
    confirmPhone()
  }
  if (tempIntro.value !== '') {
    confirmIntroduction()
  }
}

</script>

<template>
  <div class="container">
    <div class="info-container">
      <div class="myInfo">
      <!-- 头像部件-->
      <img class="avatar"
           :src="profileAvatarUrl"
           @click="modifiedAvatar"
           alt="avatar"/>
      <input type="file"
             id="avatarInput"
             style="display: none;"
             @change="handleFileChange"
             accept="image/*" />

      <!-- 确认修改头像的对话框 -->
      <el-dialog
          title="确认修改头像"
          v-model="dialogVisibleAvatar"
          width="30%">
        <span>您确定要修改头像吗？</span>
        <div slot="footer" class="dialog-footer">
          <div class="button-container">
            <el-button type="primary" @click="confirmAvatarChange">确定</el-button>
            <el-button @click="cancelAvatarChange">取消</el-button>
          </div>
        </div>
      </el-dialog>

      <div class="info">
        <el-row class="textAndInput">
          <el-col :span="12">
            用户昵称
          </el-col>
          <el-col :span="12">
            <el-input
                v-model="tempName"
                :placeholder = name >
              <template #append>
                <el-button :icon="Check" @click="confirmNickname"/>
              </template>
            </el-input>
          </el-col>
        </el-row>

        <el-row class="textAndInput">
          <el-col :span="12">
            用户性别
          </el-col>
          <el-col :span="12">
            <el-select v-model="tempGender"
                       @change="confirmGender"
                       :placeholder= gender>
              <el-option
                  v-for="item in options"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
              />
            </el-select>
          </el-col>
        </el-row>

        <!-- 确认修改性别的对话框 -->
        <el-dialog
            title="确认修改性别"
            v-model="dialogVisibleGender"
            width="30%">
          <span>您确定要修改性别信息吗？</span>
          <div slot="footer" class="dialog-footer">
            <div class="button-container">
              <el-button type="primary" @click="confirmGenderChange">确定</el-button>
              <el-button @click="cancelGenderChange">取消</el-button>
            </div>
          </div>
        </el-dialog>

        <el-row class="textAndInput">
          <el-col :span="12">
            用户简介
          </el-col>
          <el-col :span="12">
            <el-input
                v-model="tempIntro"
                :placeholder = intro>
              <template #append>
                <el-button :icon="Check" @click="confirmIntroduction" />
              </template>
            </el-input>
          </el-col>
        </el-row>

        <el-row class="textAndInput">
          <el-col :span="12">
            电话号码
          </el-col>
          <el-col :span="12">
            <el-input
                v-model="tempPhone"
                :placeholder = phone>
              <template #append>
                <el-button :icon="Check" @click="confirmPhone" />
              </template>
            </el-input>
          </el-col>
        </el-row>

      </div>

      <div class="checkButton">
        <el-button type="primary" @click="confirmAllChange">
          全部修改
        </el-button>
      </div>
    </div>
  </div>
  </div>
</template>

<style scoped>
.container {
  width: 100%;
  height: 100vh; /* 使容器填充整个视口高度 */
  display: flex;
  justify-content: center; /* 垂直居中 */
}

.info-container {
  width: 80%;
  height: 60%;
  align-items: center;
  background-color: #fbfbfb;
  border-radius: 20px; /* 设置圆角 */
}

.el-button--primary {
  --el-button-text-color: var(--el-color-white);
  --el-button-bg-color: #408745;
  --el-button-border-color: #408745;
  /* --el-button-outline-color: var(--el-color-primary-light-5); */
  ive-color: var(--el-color-primary-dark-2);
  /* --el-button-hover-text-color: var(--el-color-white); */
  /* --el-button-hover-link-text-color: var(--el-color-primary-light-5); */
  /* --el-button-hover-bg-color: var(--el-color-primary-light-3); */
  /* --el-button-hover-border-color: var(--el-color-primary-light-3); */
  /* --el-button-active-bg-color: var(--el-color-primary-dark-2); */
  /* --el-button-active-border-color: var(--el-color-primary-dark-2); */
  /* --el-button-disabled-text-color: var(--el-color-white); */
  /* --el-button-disabled-bg-color: var(--el-color-primary-light-5); */
  /* --el-button-disabled-border-color: var(--el-color-primary-light-5); */
}

.myInfo {
  margin-top: 50px;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  align-items: center;

}

.avatar {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 70px;
  cursor: pointer;
}

.checkButton {
  margin-top: 40px;
}

.textAndInput {
  padding: 10px;
  align-items: center;
  width: 500px;
}

.dialog-footer .button-container {
  display: flex;
  justify-content: center; /* 水平居中 */
  width: 100%;
  gap: 2vw;
  margin-top: 30px;
}

</style>