import { ElMessage } from 'element-plus'; // 使用 Element Plus 消息提示组件

export function useMessage() {
    /**
     * 显示消息
     * @param {string} message 消息内容
     * @param {'success' | 'warning' | 'info' | 'error'} type 消息类型
     * @param {number} duration 显示时长，默认 3000ms
     */
    const showMessage = (message, type = 'info', duration = 3000) => {
        ElMessage({
            message,
            type,
            duration,
            showClose: true, // 显示关闭按钮
            offset: 50, // 距离顶部偏移量
            grouping: true, // 自动合并相同消息内容
        });
    };

    return {
        showMessage,
    };
}
