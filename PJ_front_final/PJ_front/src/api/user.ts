import axios from 'axios';

// const API_URL = '/api'; // mysql的url
// const API_URL = 'http://localhost:8082'; // mysql的url
const API_URL = 'http://localhost:9000';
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

//注册 API
export const register = async (nickname: string, password: string, phone: string, gender: string) => {
    return await axios.post(`${API_URL}/auth/register`, {nickname, password, phone, gender});  // 返回用户账号
};


// 使用账号登录
export const login = async (userid: string, password: string) => {
    const response = await axios.post(`${API_URL}/auth/login`, { userid, password });
    console.log("登录后端返回的信息：",response)
    if (response.data.token) {
        localStorage.setItem('token', response.data.token); // 将 token 保存到本地存储
    }
    return response.data;  // 返回登录用户的数据
};

//根据用户ID获取用户信息 （接口已同步后端，返回数据未同步）
export const getUserInfoByUserId = async (userId: string='') => {
    const response = await axios.get(`${API_URL}/userinfo/${userId}`);  // 使用 GET 请求并将 userId 放在路径中
    console.log("getUserInfoByUserId接口调试返回信息response.data：", response.data);  // 这里包含 code 等，返回的数据是 response.data
    return response.data.data;
};


//  export const getUserInfoByUserId = async (userId: string) => {
//     return {
//         "userNickname": "被查看的用户的名字",
//         "userAvatar": "https://pj-image-1333281781.cos.ap-guangzhou.myqcloud.com/1734341687388",
//         "selfIntro": "这是我的自我介绍！",
//         "fansNumber": "123",
//         "beLiked": "32341",
//         "followers": "21",
//         "gender": "女",
//         "phone": "123182391",
//     };
// };

// 用户修改信息
export const updateUserInfo = async (data: { userId?: string, nickname?: string, selfIntro?: string, phone?: string, gender?: string, avatar?: string }) => {
    try {
        console.log("修改后的data：",data)
        const response = await axios.post(`${API_URL}/userinfo`, data);
        return response.data;
    } catch (error) {
        throw new Error('更新失败');
    }
}



