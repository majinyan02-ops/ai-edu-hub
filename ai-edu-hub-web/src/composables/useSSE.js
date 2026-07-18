import { ref } from 'vue'
import { getToken } from '@/utils/token'

/**
 * 清洗 AI 输出的文本片段，移除 SSE 事件结构残留和不可见垃圾字符
 * @param {string} text
 * @returns {string}
 */
const sanitizeText = (text) => {
  if (typeof text !== 'string') return String(text ?? '')
  return text
    // 移除 SSE 事件 JSON 残留：匹配 {"eventData":"..."} 或 {"eventType":...,"eventData":"..."}
    // 兼容 eventData 在前或在后、以及转义引号等情况
    .replace(/\{[^{}]*"eventData"[^{}]*\}/g, '')
    .replace(/\{[^{}]*"eventType"[^{}]*\}/g, '')
    // 移除零宽字符和控制字符（保留换行、制表符）
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F-\u009F\u200B-\u200F\uFEFF]/g, '')
    .trim()
}

/**
 * SSE 流式对话组合式函数
 * 封装 AI 聊天的流式输出逻辑
 */
export function useSSE() {
  const messages = ref([])
  const isGenerating = ref(false)
  const currentMessage = ref('')

  /**
   * 发送消息并接收 SSE 流
   * @param {string} question - 用户问题
   * @param {string} sessionId - 会话ID
   */
  const sendMessage = async (question, sessionId) => {
    isGenerating.value = true
    currentMessage.value = ''

    // 添加用户消息
    messages.value.push({ role: 'user', content: question })

    // 添加 AI 消息占位
    messages.value.push({ role: 'assistant', content: '', eventType: 'DATA' })
    const aiMessageIndex = messages.value.length - 1

    try {
      const token = getToken()
      const response = await fetch('/api/chat', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ question, sessionId })
      })

      const reader = response.body.getReader()
      const decoder = new TextDecoder()

      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        const text = decoder.decode(value)
        // 解析 SSE 事件
        const lines = text.split('\n')
        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.substring(5).trim()
            if (data) {
              try {
                const event = JSON.parse(data)
                if (event.eventType === 1001) {
                  // DATA 事件：追加文本
                  currentMessage.value += sanitizeText(event.eventData)
                  messages.value[aiMessageIndex].content = currentMessage.value
                } else if (event.eventType === 1003) {
                  // PARAM 事件：工具调用结果
                  messages.value[aiMessageIndex].toolResult = event.eventData
                } else if (event.eventType === 1002) {
                  // STOP 事件：结束
                  break
                }
              } catch (e) {
                // 非 JSON 数据，可能是纯文本
                currentMessage.value += sanitizeText(data)
                messages.value[aiMessageIndex].content = currentMessage.value
              }
            }
          }
        }
      }
    } catch (error) {
      console.error('SSE 连接错误:', error)
      messages.value[aiMessageIndex].content = '抱歉，AI 服务暂时不可用，请稍后再试。'
    } finally {
      isGenerating.value = false
    }
  }

  /**
   * 停止生成
   */
  const stopGenerating = async (sessionId) => {
    try {
      const { chatApi } = await import('@/api/chat')
      await chatApi.stop(sessionId)
    } catch (e) {
      console.error('停止生成失败:', e)
    }
    isGenerating.value = false
  }

  const clearMessages = () => {
    messages.value = []
    currentMessage.value = ''
  }

  return { messages, isGenerating, currentMessage, sendMessage, stopGenerating, clearMessages }
}
