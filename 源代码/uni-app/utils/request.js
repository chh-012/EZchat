import { BASE_URL } from './config'
import { clearUser, getToken } from './storage'

function toast(title) {
	uni.showToast({
		title: title || '操作失败',
		icon: 'none'
	})
}

export function request(options = {}) {
	const token = getToken()
	return new Promise((resolve, reject) => {
		uni.request({
			url: BASE_URL + (options.url || ''),
			method: options.method || 'GET',
			data: options.data || {},
			header: {
				'Content-Type': 'application/json;charset=utf-8',
				...(token ? { token } : {}),
				...(options.header || {})
			},
			success: (res) => {
				const data = res && res.data ? res.data : null
				if (data && typeof data.code !== 'undefined') {
					if (data.code === 200) return resolve(data)
					if (data.code === 401) {
						clearUser()
						toast(data.msg || '请重新登录')
						uni.reLaunch({ url: '/pages/login/login' })
						return reject(data)
					}
					toast(data.msg || '操作失败')
					return reject(data)
				}
				return resolve(data)
			},
			fail: (err) => {
				toast('网络异常，请稍后重试')
				reject(err)
			}
		})
	})
}

export const http = {
	get(url, data, options = {}) {
		return request({ ...options, url, data, method: 'GET' })
	},
	post(url, data, options = {}) {
		return request({ ...options, url, data, method: 'POST' })
	},
	put(url, data, options = {}) {
		return request({ ...options, url, data, method: 'PUT' })
	},
	del(url, data, options = {}) {
		return request({ ...options, url, data, method: 'DELETE' })
	}
}

