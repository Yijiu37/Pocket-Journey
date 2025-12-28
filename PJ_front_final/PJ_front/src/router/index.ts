import { createRouter, createWebHistory } from 'vue-router';
import Main from '@/views/Main.vue';
import ChatHome from '@/views/ChatHome.vue';
import CreateANewBlog from '@/views/CreateANewBlog.vue';
import MyAccount from '@/views/MyAccount.vue';
import SelectedBlogDetail from '@/views/SelectedBlogDetail.vue';
import PersonalInformation from "@/views/PersonalInformation.vue";
import {useUserStore} from "@/stores/user";
import {ElMessage} from "element-plus";
import WatchAndFanList from "@/views/WatchAndFanList.vue";

const routes = [
    { path: '/', name: 'Main', component: Main }, // 默认首页
    { path: '/chat/:user_id?', name: 'ChatHome', component: ChatHome },
    { path: '/create/:blog?', name: 'CreateANewBlog', component: CreateANewBlog, props: true },
    { path: '/account/:user_id', name: 'MyAccount', component: MyAccount, props: true },
    { path: '/information', name: 'PersonalInformation', component: PersonalInformation, props: true },
    { path: '/blog/:content_id', name: 'SelectedBlogDetail', component: SelectedBlogDetail, props: true },
    { path: '/watchAndFanList', name: 'WatchAndFanList', component: WatchAndFanList, props: true },
];

const router = createRouter({
    history: createWebHistory(),
    routes,
});

router.beforeEach((to, from, next) => {
    const userStore = useUserStore();

    // 如果用户未登录且访问的路径不是首页
    if (!userStore.userToken && to.path !== '/') {
        // 弹出警告提示用户先登录
        ElMessage.warning('请先登录！');
        return next(false); // 阻止导航
    }

    next(); // 放行
});
export default router;
