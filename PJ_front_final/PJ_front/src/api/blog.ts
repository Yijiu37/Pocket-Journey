import axios from 'axios';

// const API_URL = '/api';
const API_URL = 'http://localhost:9000';
axios.defaults.validateStatus = (status) => {
    return status >= 200 && status < 300; // 默认行为，只考虑 HTTP 状态码
};

// 新创建的博客发送到后端 （接口同步，发送数据同步）（后端要求：新建时候contentId为空，编辑时为contentId）
export const postBlog = async (title: string,
                               body: string,
                               tags: string[],
                               mediaUrls: string[],
                               status: string,
                               visibility: string) => {
    console.log("创建的博客详细信息：",{ title, body, tags, mediaUrls, status, visibility })
    const response = await axios.post(`${API_URL}/content/create`, { title, body, tags, mediaUrls, status, visibility })
    console.log("调试postBlog, response.data:",response.data)
    return response.data;
};


// 更新博客，也用上面的api
export const updateBlog = async (
    content_id: string,
    title: string,
    body: string,
    tags: string[],
    mediaUrls: string[],
    status: string,
    visibility: string) => {
    console.log("更新的博客详细信息：",{ title, body, tags, mediaUrls, status, visibility })
    const response = await axios.post(`${API_URL}/content/create`, { content_id, title, body, tags, mediaUrls, status, visibility })
    console.log("调试updateBlog, response.data:",response.data)
    return response.data;
};

// 查看这个博客的详细内容 （包含评论）
export const getBlogById = async (contentId: string) => {
    console.log("这篇博客的ID是：", contentId);
    const response = await axios.get(`${API_URL}/content/${contentId}`);  // 请求博客详情接口
    console.log("调试getBlogById: response.data", response.data);
    return response.data.data;  // 返回包含博客内容、点赞数和评论的详细数据
};


// 获得对应博客ID的所有博客评论
export const getAllCommentsByBlogId = async (blogId: string) => {
    try {
        const response = await axios.get(`${API_URL}/comments/${blogId}`);
        return response.data;  // 返回评论内容
    } catch (error) {
        console.error("获取评论", error);
        throw error;
    }
};



// 转换后的评论格式
// comments. value = [
//     {
//         commentId: "1",
//         userAvatar: '  https://picsum.photos/50?random=1',
//         userNickname: '用户1',
//         content: '博主发的图片真有意思! ',
//         time: '2024-12-05 12:30',
//         subComments: [
//             {
//                 commentId: "12",
//                 userAvatar: '  https://picsum.photos/50?random=2',
//                 userNickname: '用户2',
//                 content: '哈哈我也觉得很有意思! ',
//                 time: '2024-12-05 12:40',
//                 subComments: [
//                     {
//                         commentId: "121",
//                         userAvatar: '  https://picsum.photos/50?random=9',
//                         userNickname: '我嵌套评论',
//                         content: '我不觉得有意思',
//                         time: '2024-12-05 18:30',
//                         subComments: [
//                             {
//                                 commentId: "122",
//                                 userAvatar: '  https://picsum.photos/50?random=1',
//                                 userNickname: '用户1',
//                                 content: '博主发的图片真有意思! ',
//                                 time: '2024-12-05 12:30',
//                                 subComments: []
//                             }
//                         ]
//                     }
//                 ],
//             }.



// 返回评论
// export const getAllCommentsByBlogId = async (blogId) => {
//
//     return {
//         "code": 1,
//         "msg": null,
//         "data": {
//             "total": 12,
//             "comments": [
//                 {
//                     "commentId": "1",
//                     "content": "评论一级1号",
//                     "userId": 8,
//                     "userNickname": "昵称1",
//                     "userAvatar": "https://picsum.photos/50?random=1",
//                     "timestamp": "2024-12-13 17:29:55",
//                     "contentId": "1",
//                     "replies": null
//                 },
//                 {
//                     "commentId": "2",
//                     "content": "一级评论2号",
//                     "userId": 8,
//                     "userNickname": "昵称2",
//                     "userAvatar": "https://picsum.photos/50?random=2",
//                     "timestamp": "2024-12-13 17:29:55",
//                     "contentId": "6752cb0a86d0146cba381d40",
//                     "replies": [
//                         {
//                             "replyCommentId": "3",
//                             "secondCommentId": null, // 回复的是一级评论
//                             "content": "二级评论3号回复一级评论2号",
//                             "userId": 8,
//                             "userNickname": "昵称1",
//                             "userAvatar": "https://picsum.photos/50?random=3",
//                             "timestamp": "2024-12-13 17:29:55",
//                             "repliedToUserId": 8
//                         },
//                         {
//                             "replyCommentId": "4", // 回复的是第二条评论（replyCommentId = 3）
//                             "secondCommentId": "3",
//                             "content": "三级评论4号，回复二级评论3号",
//                             "userId": 8,
//                             "userNickname": "昵称1",
//                             "userAvatar": "https://picsum.photos/50?random=4",
//                             "timestamp": "2024-12-13 17:31:02",
//                             "repliedToUserId": 8
//                         },
//                         {
//                             "replyCommentId": "5", // 回复的是第二条评论（replyCommentId = 3）
//                             "secondCommentId": "4",
//                             "content": "4级评论5号，回复3级评论4号",
//                             "userId": 8,
//                             "userNickname": "昵称1",
//                             "userAvatar": "https://picsum.photos/50?random=4",
//                             "timestamp": "2024-12-13 17:31:02",
//                             "repliedToUserId": 8
//                         }
//                     ]
//                 }
//             ]
//         }
//     };
// };


// 获取数据库中所有博客的内容 （请求和userprofile相同，返回也相同）
export const getAllBlogs = async (
    userId: string = '3241212',   // 设置 userId 默认值
    page: number,                   // 设置 page 默认值
    pageSize: number               // 设置 pageSize 默认值
) => {
    try {
        console.log("你要申请的参数：", page, pageSize)
        const response = await axios.post(`${API_URL}/content/find`, { userId, page, pageSize});
        console.log("getAllBlogs接口调试response.data：", response.data);
        return response.data;  // 返回博客内容
    } catch (error) {
        console.error("获取所有博客失败", error);
        throw error;
    }
};



// 获取自己的的所有博客 （所有状态）
export const getUserAllBlogsByUserId = async (
    page: number = 1,                   // 设置 page 默认值
    pageSize: number = 10               // 设置 pageSize 默认值
) => {
    try {
        const response = await axios.post(`${API_URL}/content/userprofile`, { page, pageSize });
        console.log("调试getUserAllBlogsByUserId，response.data", response.data);
        return response.data;
    } catch (error) {
        console.error("获取这个用户的博客失败", error);
        throw error;
    }
};



// 获取用户的所有博客 （看别人的博客的时候，只展示已发布且已经审核之后的状态下）
export const getUserPublishedBlogsByUserId = async (
    userId: string,   //（后端要求：传入要查询的用户的userId）
    page: number = 1,                   // 设置 page 默认值
    pageSize: number = 10               // 设置 pageSize 默认值
) => {
    try {
        const response = await axios.post(`${API_URL}/content/pagequerybyuser`, { userId, page, pageSize });
        console.log("调试getUserPublishedBlogsByUserId:response.data：", response.data);
        return response.data;
    } catch (error) {
        console.error("获取这个用户的博客失败", error);
        throw error;
    }
};


//获取用户的点赞过的所有博客 (无需userId，后端自己获取)
export const getLikedBlogsByUserId = async (
    page: number = 1,                   // 设置 page 默认值
    pageSize: number = 10               // 设置 pageSize 默认值
) => {
    try {
        console.log("我请求的参数：", page, pageSize)
        const response = await axios.get(`${API_URL}/inter/getLikedContentList`, { page, pageSize });
        console.log("接口getLikedBlogsByUserId: response.data", response.data);
        return response.data;
    } catch (error) {
        console.error("获取这个用户的博客失败", error);
        throw error;
    }
};

// 搜索返回相关博客
export const searchBlogs = async(query: string) => {
    try {
        const response = await axios.get(`${API_URL}/search/${query}`);
        return response.data.data;
    } catch (error) {
        console.error("获取这个用户的博客失败", error);
        throw error;
    }
};



