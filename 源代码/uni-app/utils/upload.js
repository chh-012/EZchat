import { BASE_URL } from './config'
import { getToken } from './storage'

/**
 * 使用 uni.uploadFile 上传（对应 u-upload 的 http-request 自定义上传）
 * 后端 Result.data 即为完整可访问 URL
 */
export function httpRequestUpload(options) {
	const { filePath, name = 'file' } = options
	return new Promise((resolve, reject) => {
		uni.uploadFile({
			url: `${BASE_URL}/file/upload`,
			filePath,
			name,
			header: {
				token: getToken() || ''
			},
			success: (res) => {
				try {
					const data = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
					if (data && data.code === 200) {
						// data.data 为完整路径
						resolve(data.data)
					} else {
						reject(data || new Error('上传失败'))
					}
				} catch (e) {
					reject(e)
				}
			},
			fail: reject
		})
	})
}
