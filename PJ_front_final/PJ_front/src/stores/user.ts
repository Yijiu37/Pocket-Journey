import { defineStore } from 'pinia';
import {ref, computed, onMounted, onBeforeMount} from 'vue';
import router from "@/router";
import {ElMessage} from "element-plus";

export const useUserStore = defineStore('user', () => {
    const userId = ref<string | null>(null);
    const userNickname = ref<string>('');
    const userAvatar = ref<string | null>(null);
    const userToken = ref<string | null>(null);
    const showAuthForm = ref(false); // 只有在未登录状态下才显示 AuthForm

    onMounted(() => {
        const savedToken = localStorage.getItem('user_token');
        console.log("从 localStorage 中获取的 token：", savedToken);
        if (savedToken) {
            userToken.value = savedToken;
        }
    });

    // setUser 接收一个用户对象
    const setUser = (user: { userId: string, userNickname: string, userAvatar: string, userToken: string}) => {
        userId.value = user.userId;
        userNickname.value = user.userNickname;
        userAvatar.value = user.userAvatar; // 这里需要后端增加返回逻辑（登录的时候返回用户的所有信息）
        if(user.userToken){
            userToken.value = user.userToken;
            localStorage.setItem('user_token', userToken.value);  // 将 token 保存在 localStorage

            console.log("pinia setUser 保存token成功，token的值为：");
            console.log(userToken.value) // 传递成功
        }
        else{
            console.log("无需更新token")
        }
    };


    // 退出账户
    const logout = () => {
        userId.value = null;
        userNickname.value = '';
        userToken.value = '';
        localStorage.removeItem('user_token');  // 删除 localStorage 中的 token
        window.location.reload();  // 刷新页面
    };


    return {
        userId,
        userNickname,
        userAvatar,
        userToken,
        setUser,
        logout,
        showAuthForm,
    };
});
