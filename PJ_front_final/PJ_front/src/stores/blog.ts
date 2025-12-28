import { defineStore } from 'pinia';
import {ref, computed, onMounted, onBeforeMount} from 'vue';
import router from "@/router";
import {ElMessage} from "element-plus";

export const useBlogStore = defineStore('blog', {
    state: () => ({
        blogList: [],  // 存储博客列表
    }),
    actions: {
        setBlogs(blogs) {
            this.blogList = blogs;  // 更新博客列表
        },
    },
});