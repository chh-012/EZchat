const USER_KEY = 'user'

export function getUser() {
	try {
		return uni.getStorageSync(USER_KEY) || null
	} catch (e) {
		return null
	}
}

export function setUser(user) {
	uni.setStorageSync(USER_KEY, user)
}

export function clearUser() {
	uni.removeStorageSync(USER_KEY)
}

export function getToken() {
	const user = getUser()
	return user && user.token ? user.token : ''
}

