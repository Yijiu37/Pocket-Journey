<!-- MyAccount.vue -->
<script lang="ts">
import {onMounted, reactive, ref} from 'vue'
import { textProps } from "element-plus";
import {getBlogById, postBlog, updateBlog} from "@/api/blog";
import { useMessage } from '@/hooks/useMessage';
import COS from 'cos-js-sdk-v5'
import {hColgroup} from "element-plus/es/components/table/src/h-helper";
import props = hColgroup.props;
import {useRoute} from "vue-router";

export default {
  methods: {postBlog},
  computed: {
    textProps() {
      return textProps
    }
  },

  setup() {
    const route = useRoute();
    const blog = JSON.parse(route.query.blog || '{}');  // 反序列化 传递过来的blog 对象

    console.log("我接收到了blog：", blog)
    const blogId = ref(blog?.contentId || ''); //传递过来博客id

    const title = ref(blog?.title || '');  // 填充已有的标题
    const content = ref(''); // 填充已有的正文
    const tag = ref([]);     // 填充已有的标签
    const mediaUrls = ref([]);
    const selectedImages = ref([]);

    onMounted(async () => {
      if (blogId.value) {
        try {
          const response = await getBlogById(blogId.value);
          mediaUrls.value = response.content?.mediaUrls || []; // 确保是数组
          content.value = response.content?.body || '';
          tag.value = response.content?.tags || [];

          // 更新 selectedImages，确保每个项都有 url 和 file 属性
          selectedImages.value = mediaUrls.value.map(item => {
            return typeof item === 'object' && item?.url ?
                { ...item, file: item.file || null } :
                { url: item, file: null }; // 如果是 URL 字符串，则只保留 url 字段
          });
        } catch (error) {
          console.error("获取博客数据失败：", error);
        }
      }
    });


    // //初始化的图片和新图片要有完全一样的格式
    // const selectedImages = ref(
    //     (blog?.mediaUrls || []).map(item => {
    //       // 确保每个项都有 url 和 file 属性
    //       return typeof item === 'object' && item?.url ?
    //           { ...item, file: item.file || null } :
    //           { url: item, file: null }; // 如果是 URL 字符串，则只保留 url 字段
    //     })
    // );
    // 处理图片列表时，将 imageUrls 设置为 selectedImages，并确保格式一致
    const imageUrls = ref(selectedImages.value.map(imageData => imageData.url)); // 初始化为传递过来的图片链接


    const maxImages = 18;

    const imageAccept = 'image/*';
    const fileInput = ref(null);
    const isDeleteDialogVisible = ref(false);
    const deleteImageIndex = ref(null);
    const enlargedImage = ref(null);
    const isEnlargedImageVisible = ref(false);

    const { showMessage } = useMessage();

    const triggerFileInput = () => {
      fileInput.value.click();
    };

    // const handleFileChange = (event) => {
    //   const files = event.target.files;
    //   for (let i = 0; i < files.length; i++) {
    //     if (selectedImages.value.length < maxImages) {
    //       const reader = new FileReader();
    //       reader.onload = (e) => {
    //         selectedImages.value.push({
    //           url: e.target.result,
    //         });
    //       };
    //       reader.readAsDataURL(files[i]);
    //     } else {
    //       alert('已达到图片选择上限！');
    //       break;
    //     }
    //   }
    // };

    // 选择照片函数
    const handleFileChange = (event) => {
      const files = Array.from(event.target.files);
      const filesToRead = [];

      for (const file of files) {
        if (selectedImages.value.length < maxImages) {
          filesToRead.push(file);
        } else {
          break;
        }
      }

      filesToRead.forEach(file => {
        const reader = new FileReader();
        reader.onload = (e) => {
          console.log( e.target.result )
          console.log( file )
          const imageData = {
            url: e.target.result,
            file: file // 存储原始的 File 对象
          };
          selectedImages.value.push( imageData );
        };
        reader.readAsDataURL(file);
      });

      if (files.length > filesToRead.length) {
        alert('已达到图片选择上限！');
      }
    };

    const clearImages = () => {
      selectedImages.value = [];
      isDeleteDialogVisible.value = false;
      isEnlargedImageVisible.value = false;
    };

    const showDeleteImgDialog = (index) => {
      isDeleteDialogVisible.value = true;
      deleteImageIndex.value = index;
    };

    const confirmDelete = () => {
      if (deleteImageIndex.value !== null) {
        selectedImages.value.splice(deleteImageIndex.value, 1);
        isDeleteDialogVisible.value = false;
        deleteImageIndex.value = null;
      }
    };

    const cancelDelete = () => {
      isDeleteDialogVisible.value = false;
      deleteImageIndex.value = null;
    };

    const enlargeImage = (image) => {
      enlargedImage.value = image;
      isEnlargedImageVisible.value = true;
    };

    const closeEnlargedImage = () => {
      isEnlargedImageVisible.value = false;
      enlargedImage.value = null;
    };

    // 上传图片函数
    const uploadImage = async () => {
      return new Promise((resolve, reject) => {
        const uploadPromises = selectedImages.value.map(imageData => {
          if (imageData.file) {

            console.log(imageData.file);
            const file = imageData.file;
            const cos = new COS({
                          });

            return new Promise((resolve, reject) => {
              cos.uploadFile({
                Bucket: '#', /* 填写自己的 bucket，必须字段 */
                Region: '#',     /* 存储桶所在地域，必须字段 */
                // 唯一值用日期时间记录
                Key: Date.now().toString(),              /* 存储在桶里的对象键（例如:1.jpg，a/b/test.txt，图片.jpg）支持中文，必须字段 */
                Body: file, // 上传文件对象
                SliceSize: 1024 * 1024 * 5,     /* 触发分块上传的阈值，超过5MB使用分块上传，小于5MB使用简单上传。可自行设置，非必须 */
                onProgress: function(progressData) {
                  console.log(JSON.stringify(progressData));
                }
              }, (err, data) => {
                if (err) {
                  console.log('上传失败', err);
                  reject(err);
                } else {
                  console.log('上传成功',data);
                  // data内包含了正式的图片存储url，将这个url压入imageUrls
                  const imgUrl = "http://" + data.Location;
                  console.log(imgUrl);

                  // 更新 imageData 的 url 属性，确保格式一致
                  imageData.url = imgUrl;
                  imageUrls.value.push( imgUrl )

                  resolve(imgUrl);
                }
              });
            });
          } else {
            // console.warn('警告: selectedImages 中的某个元素缺少 file 属性');
            // 对于已存在的图片，直接返回其 URL
            return Promise.resolve(imageData.url);
            //return Promise.resolve(); // 返回一个已解决的 Promise，以避免影响其他上传任务
          }

        });

        Promise.all(uploadPromises)
            .then(() => resolve()) // 所有上传完成后解决 Promise
            .catch(err => reject(err)); // 如果有任何一个上传失败，则拒绝 Promise

      })

    }

    // 正式上传博客函数
    const handlePostBlog = async () => {

      try {

        await uploadImage()
        console.log("最终发布图像：", imageUrls.value);

        const blogData = {
          title: title.value,
          body: content.value,
          tags: tag.value.slice(),
          mediaUrls: imageUrls.value.slice(),
          status: "公开", // 格局需求上传为正式文件
          visibility: "quis"
        };

        console.log(blogData);

        let response;
        if (blog?.content_id) {
          // 编辑模式，调用 updateBlog API
          response = await updateBlog(blog.content_id, blogData.title, blogData.body, blogData.tags, blogData.mediaUrls, blogData.status, blogData.visibility);
        } else {
          // 新建模式，调用 postBlog API
          response = await postBlog(blogData.title, blogData.body, blogData.tags, blogData.mediaUrls, blogData.status, blogData.visibility);
        }

        if (response.code === 1) {
          console.log("发布成功");
          showMessage( "发布成功！", "success" );
        }
      } catch (error) {
        showMessage( "发布失败！", "error" );
      }

    }

    // 上传草稿函数
    const handlePostDraft = async () => {

      try {

        await uploadImage()
        console.log("最终发布图像：", imageUrls.value);

        const tagsArray = tag.value.slice();

        const blogData = {
          title: title.value,
          body: content.value,
          tags: tag.value.slice(),
          mediaUrls: imageUrls.value.slice(),
          status: "草稿", // 格局需求上传为草稿文件
          visibility: "quis"
        };
        console.log(blogData.title, blogData.body, blogData.tags, blogData.mediaUrls, blogData.status, blogData.visibility);

        let response;
        if (blog?.content_id) {
          // 编辑模式，调用 updateBlog API
          response = await updateBlog(blog.content_id, blogData.title, blogData.body, blogData.tags, blogData.mediaUrls, blogData.status, blogData.visibility);
        } else {
          // 新建模式，调用 postBlog API
          response = await postBlog(blogData.title, blogData.body, blogData.tags, blogData.mediaUrls, blogData.status, blogData.visibility);
        }

        if (response.code === 1) {
          console.log("发布成功");
          showMessage( "发布成功！", "success" );
        }
      } catch (error) {
        showMessage( "发布失败！", "error" );
      }

    }

    return {
      title, // 在返回的对象中包含 title
      content, // 在返回的对象中包含 content
      tag,

      selectedImages,
      maxImages,
      imageAccept,
      fileInput,
      triggerFileInput,
      handleFileChange,
      clearImages,
      showDeleteImgDialog,
      isDeleteDialogVisible,
      deleteImageIndex,
      confirmDelete,
      cancelDelete,
      enlargeImage,
      closeEnlargedImage,
      enlargedImage,
      isEnlargedImageVisible,

      handlePostBlog,
      handlePostDraft,
    };
  },
};
</script>

<template>
  <el-container>
    <el-main class="container-main">
      <div class="back-title-wrapper">
        <h2>图文发布</h2>
      </div>

      <div class="image-picker">

        <div class="image-title">
          <h3>图片编辑</h3>
          <div class="image-count">
            {{ selectedImages.length }}/{{ maxImages }}
          </div>

          <button @click="triggerFileInput" class="select-images-button">选择图片</button>
          <button @click="clearImages" class="clear-button">一键清空</button>

        </div>

        <div class="selected-images-scroll-wrapper">
          <div
              v-for="(image, index) in selectedImages"
              :key="index"
              class="selected-image-wrapper"
              @contextmenu.prevent="showDeleteImgDialog(index)"
              @click="enlargeImage(image)"
          >
            <img :src="image.url" alt="Selected Image" class="thumbnail" />
          </div>
        </div>

        <div v-if="isDeleteDialogVisible" class="delete-dialog-wrapper">
          <div class="delete-dialog">
            <p>确定要删除这张图片吗？</p>
            <button @click="confirmDelete">确认</button>
            <button @click="cancelDelete">取消</button>
          </div>
        </div>

        <div v-if="isEnlargedImageVisible" class="enlarged-image-wrapper">
          <img :src="enlargedImage.url" alt="Enlarged Image" class="enlarged-image" />
          <div class="close-enlarged-image" @click="closeEnlargedImage">×</div>
        </div>

        <input
            type="file"
            @change="handleFileChange"
            :accept="imageAccept"
            multiple
            class="hidden-file-input"
            ref="fileInput"
        />
      </div>

      <div class="title-text-input">
        <h3>正文内容</h3>

        <el-input class="title-input"
                  v-model="title"
                  size="large"
                  placeholder="请填写标题内容"
                  maxlength="10"
                  show-word-limit
                  clearable
        />

        <el-input class="content-input"
                  v-model="content"
                  placeholder="请输入正文内容"
                  maxlength="1000"
                  show-word-limit
                  clearable
                  type="textarea"
                  :autosize="{ minRows: 9, maxRows: 9 }"
        />

        <el-input-tag class="tag-input"
                      v-model="tag"
                      draggable
                      clearable
                      placeholder="请输入标签，按下回车键确认"
        />

      </div>
    </el-main>

    <el-footer class="footer-button">
      <el-button type="primary" @click="handlePostBlog">
        确认发布
      </el-button>
      <el-button type="text" @click="handlePostDraft">
        暂存离开
      </el-button>
    </el-footer>

  </el-container>
</template>

<style scoped>
.container-main {
  padding: 20px;
}

.back-title-wrapper {
  display: flex;
  align-items: center; /* 垂直居中 */
  margin-bottom: 20px; /* 可选，为了与下面的内容保持一些间距 */
}
.back-title-wrapper .back {
  margin-right: 10px; /* 按钮与标题之间的间距 */
}

.title-text-input {
  display: flex;
  flex-direction: column; /* 设置为垂直方向 */
  align-items: flex-start; /* 如果需要，可以调整子元素的对齐方式 */
  gap: 10px;
}

.footer-button {
  background-color: #ffffff;
  padding: 10px;
  position: fixed;
  bottom: 50px;
  width: 100%;
}
.el-button--text {
  background: transparent;
  border-color: transparent;
  /* color: var(--el-color-primary); */
  padding-left: 0;
  padding-right: 0;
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

.image-picker {
  width: 100%;
}

.thumbnail {
  width: 100%;
  height: 100px; /* Fixed height */
  object-fit: cover;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.image-count {
  margin-left: 15px;
  font-size: 14px;
  color: #666;
}

.clear-button {
  margin-left: 15px;
  background-color: #f44336;
  color: #fff;
  border: none;
  padding: 10px 20px;
  font-size: 14px;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.clear-button:hover {
  background-color: #e53935;
}

.hidden-file-input {
  display: none;
}

.select-images-button {
  margin-left: 15px;
  background-color: #4caf50;
  color: #fff;
  border: none;
  padding: 10px 20px;
  font-size: 14px;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.select-images-button:hover {
  background-color: #45a049;
}

.image-title {
  display: flex;
  align-items: center;
}

.image-picker {
  width: 100%;
}

.image-title {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.image-count {
  margin-left: 15px;
  font-size: 14px;
  color: #666;
}

.selected-images-scroll-wrapper {
  display: flex;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  padding: 10px;
  box-sizing: border-box;
  gap: 10px;
}

.selected-image-wrapper {
  flex-shrink: 0;
  cursor: pointer;
  position: relative;
}

.thumbnail {
  width: 150px; /* Adjust as needed */
  height: 100px;
  object-fit: cover;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.delete-dialog-wrapper {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  z-index: 1000;
}

.delete-dialog {
  padding: 20px;
  text-align: center;
}

.delete-dialog button {
  margin: 10px;
  padding: 10px 20px;
  font-size: 14px;
  cursor: pointer;
  border: none;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.delete-dialog button:hover {
  background-color: #ddd;
}

.enlarged-image-wrapper {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.enlarged-image {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
  border-radius: 8px;
}

.close-enlarged-image {
  position: absolute;
  top: 20px;
  right: 20px;
  font-size: 24px;
  color: white;
  cursor: pointer;
  z-index: 1000;
}

</style>
