<script>
import {Plus, Search} from '@element-plus/icons-vue';
import {getUserInfoByUserId} from "@/api/user";
import {getChatUserList, getHistoryChat, postChatUser} from "@/api/chat";
import {useUserStore} from "@/stores/user.ts";
import {useMessage} from "@/hooks/useMessage.js";
const { showMessage } = useMessage();
export default {
  components: {
    Search, // 注册 Search 图标组件，以便在模板中使用
    Plus,   // 注册 Plus 图标组件，以便在模板中使用
  },
  data() {
    return {
      ws: null, // WebSocket 连接实例
      user: {}, // 当前用户信息
      chatUser: null, // 当前选中的聊天用户
      chatUserId: "", // 当前选中的聊天用户ID
      chatUSerList: [], // 用于接收传递的聊天列表
      userContact: [], // 联系人列表
      dialogVisible: false, // 添加联系人对话框可见性
      dialogForm: {
        userId: "", // 添加联系人表单中的用户ID
      },
      searchContact: "", // 搜索联系人的关键字
      messages: [], // 存储接收到的消息
      inputMessage: "", // 用户输入的消息
      userId: "6108832756", // 当前用户ID（从路由中获取）
      token:
          "eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOiI2MTA4ODMyNzU2IiwiZXhwIjo3MjAwMDAxNzM2MzE5NTU1fQ.EFWpf8hAEYFgPx0QeuN9qefBm6FsP70jXKGLeFxrEpk",
      content: "", // 聊天界面的内容
      reconnectAttempts: 0, // 连接尝试次数
      maxReconnectAttempts: 5, // 最大重试次数
      unreadCounts: {}, // 用来缓存每个用户的未读消息数量
      unreadList: [] //用来缓存每个用户的未读信息
    };
  },
  mounted() {
    // this.userId = String(this.$route.params.user_id);
    const userStore = useUserStore();
    this.userId = userStore.userId;
    this.getUserInfo();
    this.connectWebSocket();
    this.fetchUserContacts();
  },
  computed: {
    // 搜索联系人
    filteredContacts() {
      if (!this.searchContact) {
        return this.userContact;
      }
      return this.userContact.filter((contact) =>
          contact.userNickname.toLowerCase().includes(this.searchContact.toLowerCase())
      );
    },
  },
  methods: {
    // 表示用户上线函数
    userOnline() {
      const message = {
        fromUserId: this.userId,
      };
      this.ws.send(JSON.stringify(message));
      console.log("发送用户上线id:", message);
    },
    // 获取用户列表函数
    async fetchUserContacts() {
      try {
        this.chatUSerList = await getChatUserList(this.userId);
        // 使用 Promise.all 来并行获取所有用户的信息
        // 将获取到的用户信息更新到 userContact 中
        console.log("***********"+this.chatUSerList);
        this.userContact = await Promise.all(
            this.chatUSerList.map(async (chatUser) => {
              // 假设 chatUser 对象至少包含 userId 属性
              const userId = chatUser.userId
              const userInfo = await getUserInfoByUserId(userId); // 获取用户信息
              return {
                ...userInfo,        // 合并获取到的用户详细信息
                userId
              };
            })
        );
        console.log('更新后的用户信息:', this.userContact);
      } catch (error) {
        console.error('获取用户信息失败:', error);
      }
    },
    // 获取当前用户信息
    async getUserInfo() {
      try {
        this.user = await getUserInfoByUserId(this.userId);
        console.log("当前用户信息:",this.user)
        const userId = this.userId;
        this.user = {...this.user, userId: userId};
        console.log("当前用户信息:",this.user)
      } catch (error) {
        console.error('获取用户信息失败', error);
      }
    },
    // 建立 WebSocket 连接
    connectWebSocket() {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        console.log("WebSocket 已经连接");
        return; // 如果 WebSocket 已经连接，则不重新建立连接
      }


      this.ws = new WebSocket(`ws://localhost:8083/chat`)

      this.ws.onopen = () => {
        console.log("WebSocket 连接已建立");
        this.userOnline()
        this.reconnectAttempts = 0; // 重置连接尝试次数
      };

      this.ws.onmessage = (event) => {
        const data = JSON.parse(event.data);
        console.log("接收到消息:", data);
        this.messages.push(data);
        // 获取到消息，判断来自哪个对象
        // 如果当前正好处于该聊天框
        if (data.toUserId === this.userId && data.fromUserId === this.chatUser.userId) {
          this.createContent(this.chatUser, data.content);
        } else if (data.toUserId === this.userId && data.fromUserId !== this.chatUser.userId) {
          this.unreadCounts[data.fromUserId]++;
        }
      };

      this.ws.onclose = () => {
        console.log("WebSocket 连接已关闭");
        if (this.reconnectAttempts < this.maxReconnectAttempts) {
          // 如果连接失败，尝试重新连接
          this.reconnectAttempts++;
          console.log(`尝试重新连接 WebSocket，第 ${this.reconnectAttempts} 次`);
          setTimeout(() => {
            this.connectWebSocket();
          }, 3000);
        } else {
          console.log("超过最大重试次数，停止重连");
        }
      };

      this.ws.onerror = (error) => {
        console.error("WebSocket 错误:", error);
      };
    },
    // 发送消息
    sendMessage() {
      if (!this.inputMessage.trim()) {
        alert("消息不能为空！");
        return;
      }
      const message = {
        fromUserId: this.userId,
        toUserId: this.chatUser.userId,
        content: this.inputMessage,
      };
      this.ws.send(JSON.stringify(message));
      console.log("已发送消息:", message);
      this.createContent(this.user, this.inputMessage);
      this.inputMessage = "";
    },
    // 创建并更新聊天内容
    createContent(contact, message) {
      console.log("当前消息来自：", contact.userId);
      const isCurrentUser = this.user.userId === contact.userId;
      const formattedMessage = message.replace(/\n/g, '<br>');
      let userAvatarUrl = contact.avatar;
      let html = "";
      if (isCurrentUser) {
        html = `
          <div class="el-row" style="padding: 5px 0">
            <div class="el-col el-col-22" style="text-align: right; padding-right: 10px">
              <div class="tip right" style="background-color: #cadcc0; border-color: #dce8fd; padding: 5px 10px; border-radius: 5px;">
                ${formattedMessage}
              </div>
            </div>
            <div class="el-col el-col-2">
              <span class="el-avatar el-avatar--circle" style="height: 40px; width: 40px; line-height: 40px;">
                <img src="${userAvatarUrl}" style="object-fit: cover; border-radius: 50%;" alt="avatar">
              </span>
            </div>
          </div>
        `;
      } else {
        // 这里可以添加对方发送消息时的HTML模板
        html = `
          <div class="el-row" style="padding: 5px 0">
            <div class="el-col el-col-2" style="text-align: left">
              <span class="el-avatar el-avatar--circle" style="height: 40px; width: 40px; line-height: 40px;">
                <img src="${userAvatarUrl}" style="object-fit: cover; border-radius: 50%;" alt="avatar">
              </span>
            </div>
            <div class="el-col el-col-22" style="text-align: left; padding-left: 10px">
              <div class="tip left" style="background-color: #ffffff; border-color: #c1cbd6; padding: 5px 10px; border-radius: 5px;">
                ${formattedMessage}
              </div>
            </div>
          </div>
        `;
      }

      // 更新 chat 界面的内容，使用 Vue 的响应式 ref
      this.content += html;
    },

    // 添加联系人
    addContactDialog() {
      console.log("addContactDialog")
      const {userId} = this.dialogForm;
      if (!userId) {
        this.$alert('请输入有效的用户ID', '警告', {
          confirmButtonText: '确定'
        });
        return;
      }
      getUserInfoByUserId(userId)
          .then(async (newContact) => {
            try {
              // 调用 postChatUser，将联系人信息保存到后端
              await postChatUser(userId, newContact.userAvatar, "我是最后一条消息");
              showMessage('登录成功', 'success');
              // 添加到本地用户联系对象列表
              this.userContact.push({ ...newContact, userId });
              console.log("更新后的用户联系人列表：", this.userContact);

              // 更新表单状态
              this.dialogVisible = false;
              this.dialogForm.userId = "";

              // 调用 getUnreadCount 并等待结果
              await this.getUnreadCount(userId);

              console.log(
                  "当前联系人 ID:",
                  userId,
                  "未读消息数量：",
                  this.unreadCounts[userId]
              );
            } catch (error) {
              console.error("添加联系人失败：", error);
              // 弹窗提示错误信息
              showMessage('添加联系人失败', 'error');
            }
          })
          .catch((error) => {
            console.error("获取用户信息失败：", error);
          });

      // getUserInfoByUserId(userId).then(async (newContact) => {
      //   // 添加至联系对象列表
      //   // await postChatUser(userId, newContact.userAvatar, "我是最后一条消息");
      //   this.userContact.push({...newContact, userId: userId});
      //   console.log(this.userContact);
      //   console.log(this.filteredContacts)
      //   this.dialogVisible = false;
      //   this.dialogForm.userId = "";
      //   await this.getUnreadCount(userId);  // 确保调用此方法并等待它执行完成
      //   console.log("当前联系人id", userId, "未读消息数量：", this.unreadCounts[userId]);  // 输出未读消息数量
      // }).catch((error) => {
      //   console.error('获取用户信息失败', error);
      //   this.$alert('添加联系人失败，请重试', '错误', {
      //     confirmButtonText: '确定'
      //   });
      // });
    },
    // 显示添加联系人对话框
    addContact() {
      this.dialogVisible = true;
    },
    // 关闭添加联系人对话框
    handleClose() {
      this.dialogForm.userId = "";
    },
    // 选择聊天用户
    async selectChatUser(contact) {
      this.chatUser = contact;
      this.chatUserId = contact.userId;
      // 确保在获取聊天记录之前已经更新了未读消息数
      // 重新加载聊天内容
      this.content = ""
      console.log(contact.userId);
      // this.updateUnread(contact.userId);
      // 读取和该对象的聊天记录
      const messages = await getHistoryChat(contact.userId)
      for (const message of messages) {
        let fromUser = await getUserInfoByUserId(message.fromUserId)
        const fromUserId = message.fromUserId;
        fromUser = {...fromUser, userId: fromUserId}
        this.createContent(fromUser, message.content);
      }
      // 把所有已读消息传递为未读
      // this.updateUnread(contact.userId);
    },
    // 获取未读消息
    async getUnreadCount(withUserId) {
      let isRead = false;
      let unreadCount = 0;
      let page = 0;

      while (!isRead) {  // 使用 while 循环直到遇到已读消息
        page++;
        console.log("现在查阅第" + page + "页");
        const messages = await getHistoryChat(withUserId, page, 20);

        messages.forEach(message => {
          // 统计未读消息
          if (!message.read) {
            unreadCount++;

            // 查找该发送者的消息列表是否已经存在
            let userUnread = this.unreadList.find(item => item.fromUserId === message.fromUserId);

            if (userUnread) {
              // 如果已存在该用户的记录，添加到对应的集合
              userUnread.messageIds.add(message.messageId);  // 使用 Set 来避免重复
            } else {
              // 如果没有该用户的记录，创建新记录并添加
              this.unreadList.push({
                fromUserId: message.fromUserId,
                messageIds: new Set([message.messageId])  // 使用 Set 来存储
              });
            }
          }

          // 当遇到 read: true 的消息时，修改 isRead 为 true
          if (message.read) {
            isRead = true;  // 将 isRead 设置为 true，停止循环
          }
        });

        // 如果没有更多的未读消息，退出循环
        if (messages.length < 20) {
          break;
        }
      }

      console.log(this.unreadList);

      // 将 Set 转为 Array
      // this.unreadList = this.unreadList.map(item => ({
      //   fromUserId: item.fromUserId,
      //   messageIds: Array.from(item.messageIds)  // 将 Set 转换为 Array
      // }));

      // 缓存该用户的未读消息数
      this.unreadCounts[withUserId] = unreadCount;
      console.log("===================================");
      console.log("共计未读消息数：", unreadCount);
      console.log("当前联系人", withUserId, "未读消息数量：", this.unreadCounts[withUserId]);
    },
    // 刷新所有未读消息数量
    async refreshUnreadCounts() {
      // 遍历所有联系人，获取他们的未读消息数
      for (let contact of this.filteredContacts) {
        await this.getUnreadCount(contact.userId);  // 获取每个联系人的未读消息数
      }
    },
    // 传递已读消息
    // updateUnread(fromUserId) {
    //   const updatedUnreadMessage = {
    //     "fromUserId": fromUserId,
    //     "read": "true"
    //   }
    //   this.unreadList = this.unreadList.map(item => {
    //     if (item.fromUserId === fromUserId) {
    //       console.log(item.messageIds)
    //       updatedUnreadMessage.messageIds = Array.from(item.messageIds)
    //     }
    //   })
    //   this.ws.send(JSON.stringify(updatedUnreadMessage));
    //   console.log("已更新未读消息:", updatedUnreadMessage);
    // }
  },
  watch: {
    // 当 filteredContacts 或 searchContact 更新时，重新加载未读消息
    filteredContacts: {
      handler() {
        this.refreshUnreadCounts();
      },
      immediate: true
    }
  },
};
</script>

<template>
  <el-row style="width: 100%; height: 100vh">

    <el-col :span="6">
      <!-- 当前聊天对象显示 -->
      <div style="text-align: center; line-height: 50px; background-color: #cadcc0">
        聊天列表
      </div>
      <div class="mt-4">
        <el-input
            v-model="searchContact"
            style="max-width: 600px"
            placeholder="搜索联系人"
            class="input-with-select"
        >
          <template #prefix>
            <el-icon class="el-input__icon">
              <Search/>
            </el-icon>
          </template>
          <template #append>
            <el-button @click="addContact">
              <el-icon>
                <Plus/>
              </el-icon>
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- 联系人列表 -->
      <el-list v-for="contact in filteredContacts" :key="contact.id" style="margin-top: 20px;">
        <el-list-item class="list-item" @click="selectChatUser(contact)">
          <div class="avatar">
            <img :src="contact.avatar" alt="avatar"/>
          </div>
          <span class="nickname">{{ contact.nickname }}</span>

          <!-- 红色圆点，显示数字 -->
          <div v-if="unreadCounts[contact.userId] > 0" class="notification-dot">
            {{ unreadCounts[contact.userId] }}
          </div>
        </el-list-item>
      </el-list>
    </el-col>


    <el-col :span="18">
      <div class="chat-home">
        <!-- 当前聊天对象显示 -->
        <div style="text-align: center; line-height: 50px;">
          和 {{ chatUser?.nickname || '无用户' }} 的聊天
        </div>

        <!-- 聊天记录显示 -->
        <div class="message" v-html="content">
        </div>

        <!-- 输入框和发送按钮区域 -->
        <div class="input-area">
          <el-input
              class="inputText"
              v-model="inputMessage"
              type="textarea"
              :autosize="{ minRows: 6, maxRows: 6 }"
              placeholder="在这里输入消息..."
          />
          <div class="send-button-container">
            <!-- 发送按钮 -->
            <el-button type="primary" size="small" @click="sendMessage">
              发送
            </el-button>
          </div>
        </div>

      </div>
    </el-col>

    <!-- 添加联系人对话框 -->
    <el-dialog
        title="添加联系人"
        v-model="dialogVisible"
        width="30%"
        @close="handleClose"
    >
      <el-form :model="dialogForm">
        <el-form-item label="用户ID">
          <el-input v-model="dialogForm.userId" placeholder="请输入用户ID"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="addContactDialog">确 定</el-button>
      </span>
    </el-dialog>

  </el-row>
</template>

<style>
.chat-home {
  height: 100vh;
  width: 100%;
  display: flex;
  flex-direction: column;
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

.message {
  flex: 1; /* 让消息区域占据剩余空间 */
  background-color: #f8f8f8;
  overflow: auto;
  padding: 10px;
  border-bottom: 1px solid #ccc;
}

.input-area {
  display: flex;
  flex-direction: column; /* 垂直方向布局 */
  padding: 10px;
  height: 300px;
}

.inputText {
  width: 100%; /* 确保输入框宽度占满容器 */
  padding: 10px; /* 增加内边距，避免文本紧贴边框 */
  border: none; /* 移除边框，因为外面已经有容器边框了 */
  outline: none; /* 移除焦点时的轮廓线 */
  resize: none; /* 禁止用户调整输入框大小 */
}

.send-button-container {
  text-align: right;
  padding: 10px;
}

.list-item {
  position: relative;
  display: flex;
  align-items: center; /* 垂直方向居中对齐 */
  padding: 10px;
  cursor: pointer; /* 鼠标悬停时显示为可点击 */
  transition: background-color 0.3s ease; /* 添加过渡效果，使颜色变化更平滑 */
}

.list-item:hover {
  background-color: #c1d6c5; /* 鼠标悬停时背景颜色变灰 */
}

.avatar {
  width: 50px; /* 调整为合适的宽度，可以根据需要调整 */
  height: 50px; /* 调整为合适的高度，与宽度保持一致以保持圆形 */
  border-radius: 50%; /* 圆形 */
  margin-right: 10px; /* 与昵称之间留点空隙 */
  overflow: hidden; /* 确保图片不会溢出圆形框 */
  background-color: #f0f0f0; /* 可选：设置背景色以防图片未加载时显示 */
  display: flex; /* 使用flex布局以便使用align-items和justify-content */
  align-items: center; /* 垂直居中 */
  justify-content: center; /* 水平居中 */
}

.avatar img {
  width: 100%; /* 图片宽度与容器一致 */
  height: 100%; /* 图片高度与容器一致 */
  object-fit: cover; /* 图片覆盖整个容器，保持纵横比 */
  border-radius: inherit; /* 继承父容器的圆角属性，确保图片也是圆形 */
}

.nickname {
  flex: 1; /* 昵称占据剩余空间 */
}

.notification-dot {
  right: 10px; /* 根据需要调整位置 */
  width: 20px; /* 圆点的宽度 */
  height: 20px; /* 圆点的高度 */
  background-color: #ff4d4d; /* 红色背景 */
  color: white; /* 白色文字 */
  border-radius: 50%; /* 圆形 */
  display: flex;
  align-items: center; /* 垂直居中 */
  justify-content: center; /* 水平居中 */
  font-size: 12px; /* 数字的字体大小 */
}
</style>
