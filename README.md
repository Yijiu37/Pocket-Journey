# 系统简介
●	名称：口袋旅行(Pocket Journey)

●	logo

<img width="355" height="343" alt="image" src="https://github.com/user-attachments/assets/feb2be5d-b8ed-41bf-a9c3-73c39bb5497b" />

●	简介：

口袋旅行是一款基于移动互联系统的互动网站平台，旨在为用户
提供便捷的内容创作与互动、实时聊天与通讯服务。通过先进的微服务架构和多
种数据库技术，口袋旅行实现了高性能、高可用性的系统设计，满足现代用户在旅行过程中的多样化需求。用户可以在该平台上发表旅游经历或攻略, 浏览他人的博客, 并与其他用户进行点赞, 关注, 实时聊天等互动。
## 1. 系统需求文档
### 1.2 系统功能
本网站的主要功能包括: 博客创作与浏览. 同时, 也提供便捷的登陆注册, 聊天, 个人账户维护等必要功能. 

●	对于登录注册, 未登录用户只能访问首页的博客内容, 而无法享有其他功能

●	对于实时聊天, 用户之间可以输入对方的ID, 并添加进入联系人列表, 进行实时聊天, 同时记录下聊天的历史信息, 以及提供离线消息发送服务. 

<img width="1971" height="996" alt="image" src="https://github.com/user-attachments/assets/109ea87e-390e-479f-8ca1-22eaf55fca3a" />

用户类型及存取权限分配方案: 

普通用户享有所有功能, 访客只能浏览首页博客.

<img width="1624" height="726" alt="image" src="https://github.com/user-attachments/assets/60d22c44-d563-4647-97a8-e457db9c257b" />

### 1.2.1 客户端实现功能: 
### 1.	登录注册:
新用户需要先注册一个账户, 然后使用系统提供的账号和用户设置的密码登录, 才能进行更多操作.

<img width="1637" height="938" alt="image" src="https://github.com/user-attachments/assets/d75a0968-8761-4108-bb70-1f21c63fc853" />

<img width="1640" height="947" alt="image" src="https://github.com/user-attachments/assets/8a7a6d82-4f06-466d-b2e7-c895f3ae6db0" />

### 2.	首页:
为发现页, 未登录用户可以浏览该平台上所有已发布的博客, 但不能进行创作, 聊天, 点赞等操作. 

<img width="1636" height="945" alt="image" src="https://github.com/user-attachments/assets/fa264147-2c11-4f46-90fa-e7a6a2cd1551" />

用户登录之后, 可以在首页直接对该博客点赞, 也可以点击对应用户的头像进入到对方的个人主页, 如果点击的是自己的头像，进入到个人主页。

左侧边栏, 用户可以很方便地跳转到发现, 聊天, 创作, 个人账户等页面, 也可以点开设置, 进行账户注销或者退出登录的操作. 退出登录后, 下次还可以继续登录, 注销账户后, 用户便不能再使用这个账户登录.

<img width="1569" height="583" alt="image" src="https://github.com/user-attachments/assets/8d93c264-d40b-43ec-9d6a-859da085bfb8" />

顶部工具栏, 用户点击头像可以跳转到个人页面, 在搜索框搜索, 可以实时展现出与搜索内容相匹配的博客或者用户.

<img width="1632" height="902" alt="image" src="https://github.com/user-attachments/assets/9ebfeced-8815-4179-8568-6ca3e9dc7fe8" />

### 3.	博客详情页:
在该页面, 展示该点击博客的详细信息, 轮播图展示该作者上传的图片, 右侧展示博客的标题, 内容, 标签, 以及发布时间, 以及作者的相关信息. 用户可以对此博客进行点赞, 评论(包括一级和多级评论), 并回复他人的评论等操作. 

<img width="1634" height="915" alt="image" src="https://github.com/user-attachments/assets/ecb9431e-0a2f-4f93-b130-3a3670d0e3eb" />

<img width="1455" height="593" alt="image" src="https://github.com/user-attachments/assets/56fe99dc-f588-4983-9b69-76b5fb303ec5" />

### 4.	聊天页面:
在这个页面, 用户可以搜索其他已注册用户的id, 并向对方发送消息. 对方如果在线, 可以立即实时收到消息, 若不在线, 消息先保存, 并在用户上线的时候提醒新消息.

<img width="1646" height="943" alt="image" src="https://github.com/user-attachments/assets/9b29c5f2-afde-4e1d-89c2-6bf5ed9c8b2c" />

### 5.	创作页面:
在该页面, 用户可以进行博客的创作. 可以上传图片, 撰写博客的标题, 内容, 以及标签.

创作完成后, 用户可以选择保存草稿, 或者直接发布. 若保存草稿, 该草稿将在用户的个人页面以"草稿"标签的形式展示, 若选择直接发布, 内容将在用户的个人页面以"审核中"的标签展示, 并同步到管理员端口, 

管理员对该博客进行审核完成后, 若审核通过, 该标签会变为"已发布", 并展示在发现页, 所有用户都可以看到.

<img width="1643" height="892" alt="image" src="https://github.com/user-attachments/assets/3616923f-a402-4e90-baef-2ce0757483ca" />

### 6.	个人账户页面:
在该页面, 用户可以对个人信息以及所有的博客进行查看.

如果是当前用户的个人账户: 

1.	展示头像, 昵称, 账号, 性别, 自我介绍
3.	所有状态的博客,(草稿, 审核中, 审核不通过, 已发布): 对于草稿状态的博客, 点击会跳转到创作页面, 并且可以直接在原本博客信息的基础上进行修改, 重新发布或者保存新的草稿. 对于审核中状态的博客, 暂时不允许修改, 直到管理员端审核完毕, 状态变为草稿或者发布后才允许修改. 对于已经发布的博客, 点击进去会跳转到博客的详情页.
4.	所有点过赞的博客
5.	可以查看关注和粉丝列表, 显示用户所有被点赞的数量.

<img width="1630" height="896" alt="image" src="https://github.com/user-attachments/assets/6e76475e-611a-484e-af74-29a51d1c55a1" />
<img width="1645" height="840" alt="image" src="https://github.com/user-attachments/assets/906da01c-746b-4262-be38-8ea0ccc06fa7" />

如果是其他用户的个人账户: 

展示头像, 昵称, 账号, 性别, 自我介绍, 以及所有发布成功且审核通过的博客. 同时显示关注和聊天按钮, 其他用户点击关注可以关注该用户, 点击聊天可以直接跳转定位到二人的聊天页面, 并加载相关的历史聊天记录

<img width="1625" height="859" alt="image" src="https://github.com/user-attachments/assets/1916ad19-c0a6-4b93-96c3-5d87d7c1603e" />

### 7.	修改信息页面:
在该页面, 用户可以修改头像, 昵称, 性别, 自我介绍, 电话号码等信息

<img width="1643" height="770" alt="image" src="https://github.com/user-attachments/assets/e9351932-8e85-49e7-b848-5d0fc5f5762a" />

## 2.系统总体架构概貌:
<img width="1033" height="1035" alt="image" src="https://github.com/user-attachments/assets/6736be3a-f24c-4223-b704-06daad0b7ab9" />

### 2.1.1 前端
Vue组件间关系如图：

<img width="1572" height="905" alt="image" src="https://github.com/user-attachments/assets/22e6a222-85da-4d8f-9b88-301e469e6942" />

路由跳转：

默认初始页面为首页，用户点击侧边栏不同的按钮（设置、发现、聊天、创作、我的）后，使用路由跳转到其他页面，重新渲染Main组件，其他组件（侧边栏、顶部工具栏不变）。Main中的子组件具体包括：
<img width="522" height="474" alt="image" src="https://github.com/user-attachments/assets/a88a4e9b-5819-4559-9e91-517deef07be7" />

### 2.1.2 后端
后端整体架构与包图:
<img width="1165" height="701" alt="image" src="https://github.com/user-attachments/assets/63b07cb2-7c58-4355-9ac1-82a94d680af6" />

Interaction的所有逻辑全部基于http,下图是Interaction主要的类的相互调用关系

<img width="1405" height="1096" alt="image" src="https://github.com/user-attachments/assets/acb44243-2630-47f0-9281-c56c4d2b02ac" />




