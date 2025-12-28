import axios from 'axios';

// const API_URL = '/api';
const API_URL = 'http://localhost:9000';
axios.defaults.validateStatus = (status) => {
    return status >= 200 && status < 300; // 默认行为，只考虑 HTTP 状态码
};

// // 设置请求拦截器，自动添加 Token
// axios.interceptors.request.use(
//     (config) => {
//         const token = localStorage.getItem('user_token'); // 获取本地存储的 token
//         if (token) {
//             config.headers['Authorization'] = `Bearer ${token}`; // 在请求头中添加 token
//             console.log("Token 已添加至请求头(blog.ts):", token);
//         }
//         return config;
//     },
//     (error) => {
//         return Promise.reject(error);
//     }
// );

export const getPersonsUserFollows = async (userId: string) => {
    const response = await axios.get(`${API_URL}/follow/${userId}`);
    console.log("调试getPersonsUserFollows：response.data", response.data);
    return response.data;
};

// 获得粉丝列表
export const getUserFans = async (userId: string) => {
    const response = await axios.get(`${API_URL}/follow/${userId}/fans`);
    console.log("调试getUserFans：response.data", response.data);
    return response.data;
};

// 请求关注某个用户
export const followUser = async (userId: string, followUserId: string) => {
    try {
        // 向后端发送关注请求
        const response = await axios.post(`${API_URL}/follow/${followUserId}`, null, {
            params: { userId } // 传递当前用户的 userId
        });
        // 直接返回后端响应数据
        return response.data;
    } catch (error) {
        console.error("关注请求失败:", error);
        throw new Error("关注请求失败，请稍后再试");  // 抛出错误或根据需求返回自定义错误信息
    }
};

// 请求取消关注某个用户
export const unfollowUser = async (userId: string, unfollowUserId: string) => {
    try {
        // 向后端发送取消关注请求
        const response = await axios.post(`${API_URL}/follow/${unfollowUserId}/unfollow`, null, {
            params: { userId } // 传递当前用户的 userId
        });
        // 直接返回后端响应数据
        return response.data;
    } catch (error) {
        console.error("取消关注请求失败:", error);
        throw new Error("取消关注请求失败，请稍后再试");  // 抛出错误或根据需求返回自定义错误信息
    }
};


// 点赞博客
export const likeThisBlog = async (contentId: string) => {
    try {
        // 发送请求点赞文章
        const response = await axios.post(`${API_URL}/inter/${contentId}/like`);
        // 获取点赞数
        const likeCount = response.data.data;
        // 返回成功并携带点赞数（其实不用携带）
        return {
            success: true,
            likeCount
        };
    } catch (error) {
        console.error("点赞失败:", error);
        return {
            success: false,
            message: "点赞失败，请稍后再试"
        };
    }
};

// 取消点赞博客
export const unlikeThisBlog = async (contentId: string) => {
    try {
        // 发送请求取消点赞文章
        const response = await axios.post(`${API_URL}/inter/${contentId}/dislike`);
        // 获取点赞数
        const likeCount = response.data.data;
        // 返回成功并携带点赞数
        return {
            success: true,
            likeCount
        };
    } catch (error) {
        console.error("取消点赞失败:", error);
        return {
            success: false,
            message: "取消点赞失败，请稍后再试"
        };
    }
};

// 发布一级评论
export const postNewComment = async (contentId: string, content: string) => {
    try {
        const response = await axios.post(`${API_URL}/comments/${contentId}`, {
            content: content
        });
        // 获取发布的评论数据
        const comment = response.data.data;
        console.log("发表评论返回数据：", comment)
        // 返回成功并携带评论数据 （其实不用，前端直接reload了）
        return comment;
    } catch (error) {
        console.error("发布一级评论失败:", error);
        return {
            success: false,
            message: "发布评论失败，请稍后再试"
        };
    }
};

// 回复二级评论
export const postReplyComment = async (
    contentId: string, //这里是博客的id吧
    firstCommentId: string,
    secondCommentId: string = null,
    content: string,
    repliedToUserId: string) => {
    try {
        // 发送请求回复二级评论
        const response = await axios.post(`${API_URL}/comments/${contentId}/reply`, {
            firstCommentId: firstCommentId,
            secondCommentId: secondCommentId,
            content: content,
            repliedToUserId: repliedToUserId
        });

        // 获取回复的评论数据
        const comment = response.data.data;
        console.log("发表二级评论返回：", comment)
        // 返回成功并携带评论数据
        return comment;
    } catch (error) {
        console.error("回复二级评论失败:", error);
        return {
            success: false,
            message: "回复评论失败，请稍后再试"
        };
    }
};
