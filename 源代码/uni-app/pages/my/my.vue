<template>
	<view class="page">
		<view class="header-panel" @click="toProfile">
			<view class="header-main">
				<u-avatar :src="avatarSrc" :text="avatarSrc ? '' : avatarText" size="68" bg-color="#36cfc9" color="#fff" />
				<view class="info">
					<view class="name-row">
						<view class="name">{{ displayName }}</view>
						<u-tag :text="displayRole" size="mini" plain bgColor="rgba(255,255,255,0.22)" borderColor="rgba(255,255,255,0.42)" color="#fff" />
					</view>
					<view class="sub">{{ user ? '欢迎回来，点击查看个人资料' : '登录后可查看完整信息' }}</view>
				</view>
				<u-icon name="arrow-right" color="#fff" size="18" />
			</view>
			<u-button v-if="!user" type="primary" shape="circle" size="mini" text="去登录" @click.stop="toLogin" />
		</view>

		<view class="section-title">
			<text class="title-dot"></text>
			<text>服务</text>
		</view>
		<view class="card">
			<u-cell-group>
				<u-cell title="我的收藏" icon="star" iconColor="#faad14" isLink @click="todo('我的收藏')" />
				<u-cell title="意见反馈" icon="chat" iconColor="#13c2c2" isLink @click="todo('意见反馈')" />
			</u-cell-group>
		</view>

		<view class="section-title">
			<text class="title-dot"></text>
			<text>设置</text>
		</view>
		<view class="card">
			<u-cell-group>
				<u-cell title="个人资料" icon="account" iconColor="#3c9cff" isLink @click="toProfile" />
				<u-cell title="修改密码" icon="lock" iconColor="#52c41a" isLink @click="toPassword" />
			</u-cell-group>
		</view>

		<view class="logout-wrap" v-if="user">
			<u-button type="error" shape="circle" text="退出登录" @click="logout" />
		</view>
	</view>
</template>

<script>
import { clearUser, getUser } from '@/utils/storage'
import { closeChatSocket } from '@/utils/socket'

export default {
	data() {
		return {
			user: null
		}
	},
	onShow() {
		this.user = getUser()
	},
	computed: {
		displayName() {
			if (!this.user) return '游客'
			return this.user.nickname || this.user.username || '用户'
		},
		avatarSrc() {
			return (this.user && this.user.avatarUrl) || ''
		},
		avatarText() {
			const name = this.displayName || ''
			return name.slice(0, 1)
		},
		displayRole() {
			if (!this.user) return '未登录'
			const role = String(this.user.role || '').trim().toUpperCase()
			if (role === 'ROLE_ADMIN') return '管理员'
			if (role === 'ROLE_USER') return '普通用户'
			return this.user.role || '用户'
		}
	},
	methods: {
		toLogin() {
			uni.reLaunch({ url: '/pages/login/login' })
		},
		toProfile() {
			if (!this.user) {
				uni.reLaunch({ url: '/pages/login/login' })
				return
			}
			uni.navigateTo({ url: '/pages/my/profile' })
		},
		toPassword() {
			if (!this.user) {
				uni.reLaunch({ url: '/pages/login/login' })
				return
			}
			uni.navigateTo({ url: '/pages/my/password' })
		},
		logout() {
			closeChatSocket()
			clearUser()
			uni.showToast({ title: '已退出登录', icon: 'success' })
			setTimeout(() => {
				uni.reLaunch({ url: '/pages/login/login' })
			}, 350)
		},
		todo(title) {
			uni.showToast({ title: `${title}（待开发）`, icon: 'none' })
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: linear-gradient(180deg, #f0f7f4 0%, #eef3ff 46%, #f6f8fb 100%);
	padding: 36rpx 32rpx 44rpx;
}

.header-panel {
	background: linear-gradient(135deg, #14c9c9 0%, #33d6b8 48%, #4fd7a7 100%);
	border-radius: 28rpx;
	padding: 32rpx;
	box-shadow: 0 12rpx 30rpx rgba(42, 200, 178, 0.24);
	margin-bottom: 34rpx;
}

.header-main {
	display: flex;
	align-items: center;
	gap: 24rpx;
}

.info {
	flex: 1;
	min-width: 0;
}

.name-row {
	display: flex;
	align-items: center;
	justify-content: flex-start;
	gap: 16rpx;
}

.name {
	font-size: 34rpx;
	font-weight: 600;
	color: #fff;
}

.sub {
	margin-top: 10rpx;
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.9);
}

.section-title {
	display: flex;
	align-items: center;
	gap: 10rpx;
	font-size: 24rpx;
	color: #5f6b7a;
	font-weight: 500;
	padding: 8rpx 10rpx 18rpx;
}

.title-dot {
	width: 10rpx;
	height: 10rpx;
	border-radius: 50%;
	background: #18c2b5;
}

.section-title + .card {
	margin-top: 0;
}

.card + .section-title {
	margin-top: 10rpx;
}

.header-panel :deep(.u-button) {
	font-size: 24rpx;
	background: #ffffff !important;
	color: #18b7aa !important;
	border: none !important;
}

.card {
	background: #fff;
	border-radius: 20rpx;
	overflow: hidden;
	margin-bottom: 30rpx;
	box-shadow: 0 10rpx 26rpx rgba(58, 83, 107, 0.07);
}

.card :deep(.u-cell) {
	background-color: #fff;
}

.card :deep(.u-cell__body) {
	padding-top: 28rpx !important;
	padding-bottom: 28rpx !important;
}

.card :deep(.u-icon__icon) {
	font-weight: 600;
}

.card :deep(.u-cell__right-icon-wrap) :deep(.u-icon__icon) {
	color: #94a3b8 !important;
}

.logout-wrap {
	margin-top: 6rpx;
	margin-bottom: 8rpx;
}

.logout-wrap :deep(.u-button) {
	box-shadow: 0 10rpx 20rpx rgba(238, 95, 95, 0.2);
}
</style>

