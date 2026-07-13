import request from '@/utils/request'

export const chatApi = {
  // SSE 流式对话（使用 fetch 而非 axios）
  async chatStream(question, sessionId, token) {
    const response = await fetch('/api/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ question, sessionId })
    })
    return response
  },
  stop(sessionId) {
    return request.post('/chat/stop', null, { params: { sessionId } })
  },
  chatText(data) {
    return request.post('/chat/text', data)
  }
}
