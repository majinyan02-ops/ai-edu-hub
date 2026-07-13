<template>
  <div class="min-h-screen bg-gray-50 flex flex-col">
    <AppHeader />

    <div class="flex-1 max-w-4xl mx-auto w-full px-4 py-6 flex flex-col">
      <!-- 消息列表 -->
      <div ref="chatContainer" class="flex-1 overflow-y-auto chat-scroll space-y-4 mb-4">
        <!-- 欢迎消息 -->
        <div v-if="messages.length === 0" class="text-center text-gray-400 py-20">
          <div class="text-4xl mb-4">AI</div>
          <p class="text-lg">你好！我是 AI 教育助手</p>
          <p class="text-sm mt-2">你可以问我：推荐课程、课程咨询、购买引导</p>
        </div>

        <!-- 消息列表 -->
        <div v-for="(msg, index) in messages" :key="index" class="flex gap-3"
             :class="msg.role === 'user' ? 'justify-end' : 'justify-start'">
          <!-- AI 头像 -->
          <div v-if="msg.role === 'assistant'" class="w-8 h-8 rounded-full bg-blue-500 flex items-center justify-center flex-shrink-0">
            <span class="text-white text-xs font-bold">AI</span>
          </div>

          <!-- 消息气泡 -->
          <div class="max-w-[70%] rounded-lg px-4 py-2"
               :class="msg.role === 'user'
                 ? 'bg-blue-500 text-white'
                 : 'bg-white shadow border'">
            <div class="whitespace-pre-wrap" :class="{ 'typing-cursor': isGenerating && index === messages.length - 1 }">
              {{ msg.content }}
            </div>
            <!-- 工具调用结果 -->
            <div v-if="msg.toolResult" class="mt-2 p-2 bg-gray-50 rounded text-sm border">
              <div class="font-bold text-blue-600">{{ msg.toolResult.courseName || msg.toolResult.name }}</div>
              <div class="text-orange-500">¥{{ msg.toolResult.price || msg.toolResult.amount }}</div>
            </div>
          </div>

          <!-- 用户头像 -->
          <div v-if="msg.role === 'user'" class="w-8 h-8 rounded-full bg-gray-300 flex items-center justify-center flex-shrink-0">
            <span class="text-gray-600 text-xs font-bold">U</span>
          </div>
        </div>
      </div>

      <!-- 输入框 -->
      <div class="bg-white rounded-lg shadow p-4">
        <div class="flex gap-3">
          <el-input v-model="inputText" placeholder="输入你的问题..." size="large"
                    :disabled="isGenerating" @keyup.enter="handleSend" />
          <el-button v-if="isGenerating" type="danger" size="large" @click="handleStop">
            停止生成
          </el-button>
          <el-button v-else type="primary" size="large" :disabled="!inputText.trim()" @click="handleSend">
            发 送
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { useSSE } from '@/composables/useSSE'
import AppHeader from '@/components/AppHeader.vue'

const userStore = useUserStore()
const { messages, isGenerating, sendMessage, stopGenerating, clearMessages } = useSSE()

const inputText = ref('')
const chatContainer = ref(null)
const sessionId = ref(`user_${userStore.userInfo?.userId || 'default'}`)

const handleSend = async () => {
  if (!inputText.value.trim() || isGenerating.value) return
  const question = inputText.value.trim()
  inputText.value = ''
  await sendMessage(question, sessionId.value)
  scrollToBottom()
}

const handleStop = () => {
  stopGenerating(sessionId.value)
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  })
}

watch(messages, scrollToBottom, { deep: true })
</script>
