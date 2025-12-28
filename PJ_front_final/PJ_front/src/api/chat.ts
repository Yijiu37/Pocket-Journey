import axios from 'axios';
import {getUserInfoByUserId} from "@/api/user";

const API_URL = 'http://localhost:8082';    //聊天信息储存相关
axios.defaults.validateStatus = (status) => {
    return status >= 200 && status < 300; // 默认行为，只考虑 HTTP 状态码
};

// 设置请求拦截器，自动添加 Token （这个有一个就够了）
axios.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('user_token'); // 获取本地存储的 token
        if (token) {
            // config.headers['Authorization'] = `Bearer ${token}`; // 在请求头中添加 token
            config.headers['token'] = `${token}`; // 在请求头中添加 token
            console.log("Token 已添加至请求头:", token);
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// 获取聊天列表
export const getChatUserList = async (withUserId: string) => {
    const response = await axios.get(`${API_URL}/message/list/${withUserId}`, {
        headers: {
            "Content-Type": "application/json",
        },
        withCredentials: true, // 确保带上 Cookie 或其他凭据
    });
    console.log("获取聊天列表: response.data", response.data);
    return response.data.data;  // 返回包含博客内容、点赞数和评论的详细数据

    // return [
    //     {
    //         'userId': "4123462125",
    //         'userAvatar': "https://pj-image-1333281781.cos.ap-guangzhou.myqcloud.com/1734341687388",
    //         'lastMessage': "最后一条消息"
    //     },
    //     {
    //         'userId': "8751981676",
    //         'userAvatar': "https://pj-image-1333281781.cos.ap-guangzhou.myqcloud.com/1734341687388",
    //         'lastMessage': "最后一条消息"
    //     }
    // ]
}

// 获取聊天列表
// export const getChatUserList = async ( userId ) => {
//     const response = await axios.post(`${API_URL}/`, { userId });
//     console.log("获取聊天列表：",response)
// }

// 传递添加的联系人信息
// export const postChatUser = async (
//     chatUserId: string,
//     chatUserAvatar: string,
//     lastMessage: string
// ) => {
//     return await axios.post(`${API_URL}/add`, {chatUserId, chatUserAvatar, lastMessage});  // 返回用户账号
// }
export const postChatUser = async (
    friendId: string,
    friendAvatar: string,
    lastMessage: string
) => {
    try {
        // 使用 axios.post 发送 POST 请求
        const response = await axios.post(`${API_URL}/message/add`, {
                friendId,
                friendAvatar,
                lastMessage,
        },
        {
            headers: {
                "Content-Type": "application/json",
            },
            withCredentials: true, // 如果后端需要凭据（如 Cookie 或 Authorization Header）
        }
        );
        console.log("后端响应：", response.data); // 可选：调试用
        return response.data;
    } catch (error) {
        console.error("添加聊天用户失败：", error);
        throw new Error("无法添加聊天用户到后端");
    }
};

// 获取历史聊天记录 API
export const getHistoryChat = async (withUserId: string) => {

    const response = await axios.get(`${API_URL}/message/history/${withUserId}`);
    return response.data;

    // return [
    //     {
    //         "messageId": "789",
    //         "fromUserId": "4123462125",
    //         "toUserId": "string",
    //         "content": "你好你好",
    //         "timestamp": "string",
    //         "read": false
    //     },
    // ]
};