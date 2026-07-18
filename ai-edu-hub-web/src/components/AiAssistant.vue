<template>
  <div
    ref="assistantRef"
    class="ai-assistant"
    :class="{ open: isOpen, dragging: isDragging }"
    :style="{ left: position.x + 'px', top: position.y + 'px', bottom: 'auto', right: 'auto' }"
  >
    <!-- 悬浮按钮 - 小猫形象 -->
    <div class="assistant-btn" @mousedown="handleMouseDown" @click="handleClick">
      <div class="btn-glow"></div>
      <div class="cat-face" v-if="!isOpen">
        <div class="ear ear-left"></div>
        <div class="ear ear-right"></div>
        <div class="face">
          <div class="eye eye-left"></div>
          <div class="eye eye-right"></div>
          <div class="nose"></div>
          <div class="mouth"></div>
          <div class="whisker whisker-left-1"></div>
          <div class="whisker whisker-left-2"></div>
          <div class="whisker whisker-right-1"></div>
          <div class="whisker whisker-right-2"></div>
        </div>
      </div>
      <svg v-else class="btn-icon close" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M18 6L6 18M6 6l12 12"/>
      </svg>
      <div class="btn-badge">1</div>
    </div>

    <!-- 气泡提示 -->
    <Transition name="bubble">
      <div v-if="!isOpen && showBubble" class="speech-bubble">
        <span>喵~ 有什么可以帮你的？</span>
        <div class="bubble-tail"></div>
      </div>
    </Transition>

    <!-- 对话面板 -->
    <Transition name="panel">
      <div v-if="isOpen" class="chat-panel">
        <div class="panel-header">
          <div class="header-decor">
            <div class="decor-circle"></div>
            <div class="decor-circle"></div>
            <div class="decor-circle"></div>
          </div>
          <div class="header-content">
            <div class="assistant-avatar">
              <div class="mini-cat">
                <div class="mini-ear-left"></div>
                <div class="mini-ear-right"></div>
                <div class="mini-face">
                  <div class="mini-eye"></div>
                  <div class="mini-nose"></div>
                </div>
              </div>
            </div>
            <div class="header-info">
              <h3 class="panel-title">小猫助手</h3>
              <span class="panel-status">
                <span class="status-dot"></span>
                正在思考中...
              </span>
            </div>
          </div>
          <button class="panel-close" @click="togglePanel">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 6L6 18M6 6l12 12"/>
            </svg>
          </button>
        </div>

        <div class="panel-body" ref="messagesContainer">
          <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
            <div class="msg-avatar" v-if="msg.role === 'assistant'">
              <div class="tiny-cat">
                <div class="tiny-ear"></div>
                <div class="tiny-face">
                  <div class="tiny-eye"></div>
                </div>
              </div>
            </div>
            <div class="msg-content">
              <div class="msg-bubble">{{ msg.content }}</div>
              <span class="msg-time" v-if="msg.role === 'assistant'">刚刚</span>
            </div>
          </div>
          <div v-if="loading" class="message assistant">
            <div class="msg-avatar">
              <div class="tiny-cat">
                <div class="tiny-ear"></div>
                <div class="tiny-face">
                  <div class="tiny-eye"></div>
                </div>
              </div>
            </div>
            <div class="msg-content">
              <div class="msg-bubble typing">
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
              </div>
            </div>
          </div>
        </div>

        <div class="panel-footer">
          <div class="quick-actions">
            <button class="quick-btn" @click="sendQuick('推荐课程')">
              <span class="quick-icon">📚</span>
              推荐课程
            </button>
            <button class="quick-btn" @click="sendQuick('学习路线')">
              <span class="quick-icon">🗺️</span>
              学习路线
            </button>
            <button class="quick-btn" @click="sendQuick('技术问题')">
              <span class="quick-icon">💡</span>
              技术问题
            </button>
          </div>
          <div class="input-area">
            <input
              v-model="inputText"
              type="text"
              placeholder="输入你的问题..."
              @keyup.enter="sendMessage"
            />
            <button class="send-btn" @click="sendMessage" :disabled="!inputText.trim()">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 2L11 13M22 2l-7 20-4-9-9-4 20-7z"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, nextTick, watch, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getToken } from '@/utils/token'
import { useUserStore } from '@/stores/user'

// 清洗 AI 输出，移除 SSE 事件结构残留和零宽字符
const sanitizeText = (text) => {
  if (typeof text !== 'string') return String(text ?? '')
  return text
    // 移除 SSE 事件 JSON 残留：匹配包含 eventData 或 eventType 的 JSON 对象
    .replace(/\{[^{}]*"eventData"[^{}]*\}/g, '')
    .replace(/\{[^{}]*"eventType"[^{}]*\}/g, '')
    // 移除零宽字符和控制字符（保留换行、制表符）
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F-\u009F\u200B-\u200F\uFEFF]/g, '')
    .trim()
}

const isOpen = ref(false)
const inputText = ref('')
const loading = ref(false)
const messagesContainer = ref(null)
const showBubble = ref(false)
const userStore = useUserStore()

// 拖拽相关
const isDragging = ref(false)
const position = ref({ x: 0, y: 0 })
const dragOffset = ref({ x: 0, y: 0 })
const dragStartPos = ref({ x: 0, y: 0 })
const hasDragged = ref(false)
const assistantRef = ref(null)

const handleMouseDown = (e) => {
  if (e.button !== 0) return
  isDragging.value = true
  hasDragged.value = false
  dragStartPos.value = { x: e.clientX, y: e.clientY }
  const rect = e.currentTarget.getBoundingClientRect()
  dragOffset.value = {
    x: e.clientX - rect.left,
    y: e.clientY - rect.top
  }
  e.preventDefault()
}

const handleMouseMove = (e) => {
  if (!isDragging.value) return
  const dx = Math.abs(e.clientX - dragStartPos.value.x)
  const dy = Math.abs(e.clientY - dragStartPos.value.y)
  if (dx > 5 || dy > 5) {
    hasDragged.value = true
  }
  const newX = e.clientX - dragOffset.value.x
  const newY = e.clientY - dragOffset.value.y
  const maxX = window.innerWidth - 60
  const maxY = window.innerHeight - 60
  position.value = {
    x: Math.max(0, Math.min(newX, maxX)),
    y: Math.max(0, Math.min(newY, maxY))
  }
}

const handleMouseUp = () => {
  isDragging.value = false
}

const togglePanel = () => {
  // 如果要打开面板，检查是否会超出视窗
  if (!isOpen.value) {
    const btnSize = 60
    const panelWidth = 380
    const panelHeight = 540
    const gap = 16

    // 面板显示在小猫左上方，所以检查左侧和上方空间
    const spaceLeft = position.value.x
    const spaceTop = position.value.y

    // 如果空间不够，弹回右下角
    if (spaceLeft < panelWidth + gap || spaceTop < panelHeight + gap) {
      position.value = {
        x: window.innerWidth - btnSize - 24,
        y: window.innerHeight - btnSize - 24
      }
    }
  }

  isOpen.value = !isOpen.value
  showBubble.value = false
}

onMounted(() => {
  // 初始位置：右下角
  position.value = {
    x: window.innerWidth - 84,
    y: window.innerHeight - 84
  }
  window.addEventListener('mousemove', handleMouseMove)
  window.addEventListener('mouseup', handleMouseUp)
})

onUnmounted(() => {
  window.removeEventListener('mousemove', handleMouseMove)
  window.removeEventListener('mouseup', handleMouseUp)
})

const messages = ref([
  { role: 'assistant', content: '喵~ 我是小猫助手，可以帮你推荐课程、解答技术问题。有什么我能帮你的吗？' }
])

const handleClick = () => {
  if (hasDragged.value) return
  togglePanel()
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const sendMessage = async () => {
  const text = inputText.value.trim()
  if (!text) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true
  scrollToBottom()

  let aiIndex = -1
  let content = ''

  try {
    const token = getToken()
    const sessionId = `user_${userStore.userInfo?.id || 'default'}`
    const response = await fetch('/api/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ question: text, sessionId })
    })

    if (!response.ok) {
      if (response.status === 401) {
        messages.value.push({ role: 'assistant', content: '喵呜~ 登录已过期，请重新登录后再试。' })
        userStore.logout()
        router.push('/login')
      } else {
        messages.value.push({ role: 'assistant', content: `喵呜~ 请求失败 (${response.status})，请稍后再试。` })
      }
      loading.value = false
      return
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let sseBuffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      sseBuffer += decoder.decode(value, { stream: true })

      // 按双换行分割完整 SSE 事件
      const events = sseBuffer.split('\n\n')
      sseBuffer = events.pop() // 最后一段可能是不完整的，留到下次拼接

      for (const event of events) {
        const lines = event.split('\n')
        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.substring(5).trim()
            if (data) {
              try {
                const parsed = JSON.parse(data)
                if (parsed.eventType === 1001) {
                  if (aiIndex === -1) {
                    messages.value.push({ role: 'assistant', content: '' })
                    aiIndex = messages.value.length - 1
                    loading.value = false
                  }
                  content += sanitizeText(parsed.eventData)
                  messages.value[aiIndex].content = content
                  scrollToBottom()
                } else if (parsed.eventType === 1002) {
                  break
                }
              } catch (e) {
                // JSON 解析失败，忽略（可能是不完整的事件片段）
              }
            }
          }
        }
      }
    }

    if (aiIndex === -1) {
      messages.value.push({ role: 'assistant', content: '喵呜~ 没有收到回复，请重试。' })
    }
  } catch (error) {
    console.error('AI 服务调用失败:', error)
    if (aiIndex === -1) {
      messages.value.push({ role: 'assistant', content: '喵呜~ AI 服务暂时不可用，请稍后再试。' })
    } else {
      messages.value[aiIndex].content = '喵呜~ AI 服务暂时不可用，请稍后再试。'
    }
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const sendQuick = (text) => {
  inputText.value = text
  sendMessage()
}

watch(messages, () => {
  scrollToBottom()
}, { deep: true })

onMounted(() => {
  setTimeout(() => {
    showBubble.value = true
  }, 2000)
})
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  z-index: 1000;
}

.ai-assistant.dragging {
  user-select: none;
}

.ai-assistant.dragging .assistant-btn {
  transform: scale(1.1);
  box-shadow: 0 8px 35px rgba(255, 154, 158, 0.6);
}

/* 悬浮按钮 - 小猫 */
.assistant-btn {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(145deg, #ff9a9e 0%, #fecfef 50%, #fecfef 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  position: relative;
  box-shadow: 0 4px 20px rgba(255, 154, 158, 0.4);
  transition: box-shadow 0.3s ease;
}

.assistant-btn:hover {
  box-shadow: 0 6px 30px rgba(255, 154, 158, 0.5);
}

.ai-assistant.dragging .assistant-btn {
  cursor: grabbing;
}

.ai-assistant.open .assistant-btn {
  background: linear-gradient(145deg, #a8a8a8 0%, #c4c4c4 100%);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.btn-glow {
  position: absolute;
  inset: -6px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 154, 158, 0.3) 0%, transparent 70%);
  animation: glow 2s ease-in-out infinite;
}

.ai-assistant.open .btn-glow {
  animation: none;
  opacity: 0;
}

@keyframes glow {
  0%, 100% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.1); opacity: 1; }
}

/* 小猫脸部 */
.cat-face {
  position: relative;
  width: 44px;
  height: 40px;
}

.ear {
  position: absolute;
  width: 14px;
  height: 14px;
  background: #ff7eb3;
  top: -2px;
  border-radius: 50% 50% 0 0;
}

.ear-left {
  left: 2px;
  transform: rotate(-20deg);
}

.ear-right {
  right: 2px;
  transform: rotate(20deg);
}

.face {
  position: absolute;
  width: 40px;
  height: 36px;
  background: #fff5f7;
  border-radius: 50%;
  top: 6px;
  left: 2px;
}

.eye {
  position: absolute;
  width: 6px;
  height: 8px;
  background: #333;
  border-radius: 50%;
  top: 10px;
  animation: blink 3s ease-in-out infinite;
}

.eye-left { left: 10px; }
.eye-right { right: 10px; }

@keyframes blink {
  0%, 90%, 100% { transform: scaleY(1); }
  95% { transform: scaleY(0.1); }
}

.nose {
  position: absolute;
  width: 6px;
  height: 4px;
  background: #ff7eb3;
  border-radius: 50%;
  top: 18px;
  left: 50%;
  transform: translateX(-50%);
}

.mouth {
  position: absolute;
  width: 12px;
  height: 6px;
  border-bottom: 2px solid #ff7eb3;
  border-radius: 0 0 50% 50%;
  top: 21px;
  left: 50%;
  transform: translateX(-50%);
}

.whisker {
  position: absolute;
  width: 12px;
  height: 1px;
  background: #ccc;
  top: 20px;
}

.whisker-left-1 { left: -4px; transform: rotate(-5deg); }
.whisker-left-2 { left: -4px; top: 23px; transform: rotate(5deg); }
.whisker-right-1 { right: -4px; transform: rotate(5deg); }
.whisker-right-2 { right: -4px; top: 23px; transform: rotate(-5deg); }

.btn-icon.close {
  color: #666;
  animation: rotateIn 0.3s ease;
}

@keyframes rotateIn {
  from { transform: rotate(-90deg); opacity: 0; }
  to { transform: rotate(0); opacity: 1; }
}

/* 消息角标 */
.btn-badge {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 18px;
  height: 18px;
  background: #ff4757;
  color: white;
  font-size: 11px;
  font-weight: 600;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid white;
}

/* 气泡提示 */
.speech-bubble {
  position: absolute;
  bottom: 72px;
  right: 0;
  background: white;
  padding: 10px 16px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  white-space: nowrap;
  font-size: 14px;
  color: #333;
}

.bubble-tail {
  position: absolute;
  bottom: -8px;
  right: 20px;
  width: 0;
  height: 0;
  border-left: 8px solid transparent;
  border-right: 8px solid transparent;
  border-top: 8px solid white;
}

.bubble-enter-active { transition: all 0.3s ease; }
.bubble-leave-active { transition: all 0.2s ease; }
.bubble-enter-from { opacity: 0; transform: translateY(10px); }
.bubble-leave-to { opacity: 0; }

/* 对话面板 */
.chat-panel {
  position: absolute;
  bottom: 76px;
  right: 0;
  width: 380px;
  height: 540px;
  background: #fefefe;
  border-radius: 20px;
  box-shadow: 0 10px 50px rgba(0, 0, 0, 0.12);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #f0f0f0;
}

.panel-enter-active { transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1); }
.panel-leave-active { transition: all 0.25s ease; }
.panel-enter-from { opacity: 0; transform: translateY(20px) scale(0.9); }
.panel-leave-to { opacity: 0; transform: translateY(10px) scale(0.95); }

.panel-header {
  padding: 18px 20px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
}

.header-decor {
  position: absolute;
  top: -20px;
  right: -20px;
  display: flex;
  gap: 10px;
}

.decor-circle {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 14px;
  z-index: 1;
}

.assistant-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.mini-cat {
  position: relative;
  width: 32px;
  height: 28px;
}

.mini-ear-left, .mini-ear-right {
  position: absolute;
  width: 10px;
  height: 10px;
  background: #ff7eb3;
  top: 0;
  border-radius: 50% 50% 0 0;
}

.mini-ear-left { left: 2px; transform: rotate(-15deg); }
.mini-ear-right { right: 2px; transform: rotate(15deg); }

.mini-face {
  position: absolute;
  width: 28px;
  height: 24px;
  background: #fff5f7;
  border-radius: 50%;
  top: 5px;
}

.mini-eye {
  position: absolute;
  width: 4px;
  height: 5px;
  background: #333;
  border-radius: 50%;
  top: 7px;
  left: 50%;
  transform: translateX(-50%);
  gap: 8px;
}

.mini-eye::after {
  content: '';
  position: absolute;
  width: 4px;
  height: 5px;
  background: #333;
  border-radius: 50%;
  left: 8px;
}

.mini-nose {
  position: absolute;
  width: 5px;
  height: 3px;
  background: #ff7eb3;
  border-radius: 50%;
  top: 13px;
  left: 50%;
  transform: translateX(-50%);
}

.header-info {
  z-index: 1;
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #5d4037;
  margin: 0;
}

.panel-status {
  font-size: 12px;
  color: #8d6e63;
  display: flex;
  align-items: center;
  gap: 6px;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4ade80;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(0.8); }
}

.panel-close {
  width: 32px;
  height: 32px;
  border: none;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 8px;
  color: #5d4037;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  z-index: 1;
}

.panel-close:hover {
  background: rgba(255, 255, 255, 0.8);
  transform: rotate(90deg);
}

/* 消息区域 */
.panel-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: linear-gradient(180deg, #fff9f5 0%, #ffffff 100%);
}

.message {
  display: flex;
  gap: 10px;
  animation: fadeInUp 0.3s ease;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.message.user {
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.tiny-cat {
  position: relative;
  width: 20px;
  height: 18px;
}

.tiny-ear {
  position: absolute;
  width: 6px;
  height: 6px;
  background: #ff7eb3;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  border-radius: 50% 50% 0 0;
}

.tiny-face {
  position: absolute;
  width: 16px;
  height: 14px;
  background: #fff5f7;
  border-radius: 50%;
  top: 4px;
  left: 2px;
}

.tiny-eye {
  position: absolute;
  width: 3px;
  height: 3px;
  background: #333;
  border-radius: 50%;
  top: 4px;
  left: 50%;
  transform: translateX(-50%);
}

.msg-content {
  max-width: 75%;
}

.msg-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.message.assistant .msg-bubble {
  background: white;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.message.user .msg-bubble {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #5d4037;
  border-bottom-right-radius: 4px;
}

.msg-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 4px;
  display: block;
}

/* 打字动画 */
.msg-bubble.typing {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 14px 18px;
}

.msg-bubble.typing .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #fcb69f;
  animation: bounce 1.4s ease-in-out infinite;
}

.msg-bubble.typing .dot:nth-child(2) { animation-delay: 0.2s; }
.msg-bubble.typing .dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-6px); }
}

/* 底部输入区 */
.panel-footer {
  padding: 14px 16px;
  background: white;
  border-top: 1px solid #f5f5f5;
}

.quick-actions {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.quick-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border: 1px solid #f0e6dc;
  border-radius: 20px;
  background: #fffbf7;
  color: #8d6e63;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.quick-btn:hover {
  border-color: #fcb69f;
  background: #fff5f0;
  color: #5d4037;
  transform: translateY(-1px);
}

.quick-icon {
  font-size: 14px;
}

.input-area {
  display: flex;
  gap: 10px;
}

.input-area input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #f0e6dc;
  border-radius: 12px;
  font-size: 14px;
  outline: none;
  background: #fffbf7;
  transition: all 0.2s ease;
}

.input-area input:focus {
  border-color: #fcb69f;
  background: white;
}

.input-area input::placeholder {
  color: #ccc;
}

.send-btn {
  width: 44px;
  height: 44px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #5d4037;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 4px 15px rgba(252, 182, 159, 0.4);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 响应式 */
@media (max-width: 480px) {
  .chat-panel {
    width: calc(100vw - 48px);
    right: -12px;
  }
}
</style>
