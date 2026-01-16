import { ElMessage } from 'element-plus'

/**
 * 消息提示工具类
 * 封装 Element Plus 的 Message 组件，防止重复消息提示
 */
class MessageManager {
  constructor() {
    // 存储当前显示的消息内容，防止重复
    this.messageSet = new Set()
    // z-index 配置，确保在模态框之上显示
    this.zIndex = 9999
    // 默认偏移量（从顶部偏移的距离，避免挡住导航栏，导航栏高度60px + 额外间距20px）
    this.offset = 80
  }

  /**
   * 显示消息
   * @param {string} type - 消息类型：success, warning, info, error
   * @param {string} message - 消息内容
   * @param {object} options - 其他配置项
   */
  show(type, message, options = {}) {
    // 生成消息唯一标识
    const messageKey = `${type}_${message}`

    // 如果消息已经存在，不再重复显示
    if (this.messageSet.has(messageKey)) {
      return
    }

    // 添加到已显示集合
    this.messageSet.add(messageKey)

    // 显示消息
    ElMessage({
      type,
      message,
      zIndex: this.zIndex,
      offset: options.offset !== undefined ? options.offset : this.offset,
      duration: options.duration || 3000,
      showClose: options.showClose !== undefined ? options.showClose : true,
      grouping: true, // 合并相同内容的消息
      ...options,
      onClose: () => {
        // 消息关闭后，从集合中移除
        this.messageSet.delete(messageKey)
        // 如果有自定义的 onClose 回调，也执行它
        if (options.onClose) {
          options.onClose()
        }
      }
    })
  }

  /**
   * 成功消息
   */
  success(message, options = {}) {
    this.show('success', message, options)
  }

  /**
   * 警告消息
   */
  warning(message, options = {}) {
    this.show('warning', message, options)
  }

  /**
   * 信息消息
   */
  info(message, options = {}) {
    this.show('info', message, options)
  }

  /**
   * 错误消息
   */
  error(message, options = {}) {
    this.show('error', message, options)
  }

  /**
   * 清空所有消息
   */
  closeAll() {
    ElMessage.closeAll()
    this.messageSet.clear()
  }
}

// 导出单例
const message = new MessageManager()

export default message
