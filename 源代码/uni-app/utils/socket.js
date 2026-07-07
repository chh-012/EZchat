import { WS_BASE } from './config'
import { getToken } from './storage'

let socketTask = null
let messageHandlers = []

/**
 * 连接聊天 WebSocket（URL 带 token 查询参数）
 */
export function connectChatSocket() {
	const token = getToken()
	if (!token) {
		return null
	}
	if (socketTask) {
		try {
			socketTask.close({})
		} catch (e) {}
		socketTask = null
	}
	const url = `${WS_BASE}/ws/chat?token=${encodeURIComponent(token)}`
	socketTask = uni.connectSocket({
		url,
		success: () => {}
	})
	socketTask.onOpen(() => {
		console.log('[ws] open')
	})
	socketTask.onMessage((res) => {
		let payload = res.data
		try {
			payload = typeof payload === 'string' ? JSON.parse(payload) : payload
		} catch (e) {
			return
		}
		messageHandlers.forEach((fn) => {
			try {
				fn(payload)
			} catch (e) {}
		})
	})
	socketTask.onError((e) => {
		console.warn('[ws] error', e)
	})
	socketTask.onClose(() => {
		socketTask = null
	})
	return socketTask
}

export function onChatMessage(handler) {
	messageHandlers.push(handler)
	return () => {
		messageHandlers = messageHandlers.filter((h) => h !== handler)
	}
}

export function sendWs(obj) {
	if (!socketTask) {
		return false
	}
	try {
		socketTask.send({
			data: JSON.stringify(obj)
		})
		return true
	} catch (e) {
		return false
	}
}

export function closeChatSocket() {
	if (socketTask) {
		try {
			socketTask.close({})
		} catch (e) {}
		socketTask = null
	}
	messageHandlers = []
}
