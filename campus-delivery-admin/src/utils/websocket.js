/**
 * WebSocket 客户端 (配送实时推送)
 * 接收资源位置更新和订单状态变更
 */
class DeliveryWebSocket {
  constructor() {
    this.ws = null
    this.listeners = new Map()
    this.reconnectTimer = null
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 10
  }

  connect() {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) return

    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.host
    const url = `${protocol}//${host}/ws/delivery`

    this.ws = new WebSocket(url)

    this.ws.onopen = () => {
      console.log('[WS] 连接建立')
      this.reconnectAttempts = 0
    }

    this.ws.onmessage = (event) => {
      try {
        const msg = JSON.parse(event.data)
        const type = msg.type
        // 通知所有监听器
        const handlers = this.listeners.get(type)
        if (handlers) {
          handlers.forEach(fn => fn(msg.data, msg))
        }
        // 通知通配符监听器
        const wildcardHandlers = this.listeners.get('*')
        if (wildcardHandlers) {
          wildcardHandlers.forEach(fn => fn(msg.data, msg))
        }
      } catch (e) {
        console.error('[WS] 解析消息失败', e)
      }
    }

    this.ws.onclose = () => {
      console.log('[WS] 连接关闭')
      this.scheduleReconnect()
    }

    this.ws.onerror = (err) => {
      console.error('[WS] 连接错误', err)
    }
  }

  on(type, handler) {
    if (!this.listeners.has(type)) {
      this.listeners.set(type, new Set())
    }
    this.listeners.get(type).add(handler)
  }

  off(type, handler) {
    const handlers = this.listeners.get(type)
    if (handlers) {
      handlers.delete(handler)
    }
  }

  subscribe(topic) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify({ action: 'subscribe', topic }))
    }
  }

  unsubscribe(topic) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify({ action: 'unsubscribe', topic }))
    }
  }

  scheduleReconnect() {
    if (this.reconnectAttempts >= this.maxReconnectAttempts) return
    this.reconnectAttempts++
    const delay = Math.min(1000 * Math.pow(2, this.reconnectAttempts), 30000)
    console.log(`[WS] ${delay}ms 后重连 (第${this.reconnectAttempts}次)`)
    this.reconnectTimer = setTimeout(() => this.connect(), delay)
  }

  disconnect() {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
    }
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
  }
}

// 单例
export const wsClient = new DeliveryWebSocket()

// 消息类型常量
export const WS_TYPES = {
  RESOURCE_LOCATION: 'RESOURCE_LOCATION',
  ORDER_STATUS: 'ORDER_STATUS',
  DISPATCH_RESULT: 'DISPATCH_RESULT',
}
