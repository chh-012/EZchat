<template>
	<view class="wrapper">
		<view class="login-container">
			<view class="login-card">
				<view class="login-header">
					<view class="logo-wrapper">
						<u-icon name="star-fill" color="#64b5f6" size="56" />
					</view>
					<view class="login-title">登录</view>
					<view class="login-subtitle">欢迎回来</view>
				</view>

				<u--form :model="form" :rules="rules" ref="formRef" labelPosition="top">
					<u-form-item prop="username">
						<u--input v-model="form.username" placeholder="请输入账号" clearable prefixIcon="account-fill" />
					</u-form-item>
					<u-form-item prop="password">
						<u--input v-model="form.password" placeholder="请输入密码" password clearable prefixIcon="lock-fill" />
					</u-form-item>
				</u--form>

				<view class="btn-row">
					<u-button type="primary" :loading="loading" @click="onLogin" text="登录" />
					<u-button type="success" :disabled="loading" @click="toRegister" text="注册" />
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import { setUser } from '@/utils/storage'
import { connectChatSocket } from '@/utils/socket'

export default {
	data() {
		return {
			loading: false,
			form: {
				username: '',
				password: ''
			},
			rules: {
				username: [
					{ required: true, message: '请输入账号', trigger: ['blur', 'change'] },
					{ min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: ['blur', 'change'] }
				],
				password: [
					{ required: true, message: '请输入密码', trigger: ['blur', 'change'] },
					{ min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: ['blur', 'change'] }
				]
			}
		}
	},
	onReady() {
		// uView 表单规则建议在 onReady 注入，确保 ref 已就绪
		if (this.$refs.formRef && this.$refs.formRef.setRules) {
			this.$refs.formRef.setRules(this.rules)
		}
	},
	methods: {
		async onLogin() {
			if (this.loading) return
			try {
				await this.$refs.formRef.validate()
			} catch (e) {
				return
			}
			this.loading = true
			try {
				const res = await this.$http.post('/user/login', this.form)
				setUser(res.data)
				connectChatSocket()
				uni.showToast({ title: '登录成功', icon: 'success' })
				setTimeout(() => {
					uni.reLaunch({ url: '/pages/chat/list' })
				}, 350)
			} catch (e) {
				// 错误提示已在 request.js 统一处理，这里不重复提示
			} finally {
				this.loading = false
			}
		},
		toRegister() {
			uni.navigateTo({ url: '/pages/register/register' })
		}
	}
}
</script>

<style lang="scss" scoped>
.wrapper {
	position: fixed;
	left: 0;
	top: 0;
	right: 0;
	bottom: 0;
	background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	overflow: hidden;
	padding: 32rpx;
}

.login-container {
	width: 100%;
	max-width: 680rpx;
}

.login-card {
	background: #fff;
	border-radius: 24rpx;
	overflow: hidden;
	box-shadow: 0 20rpx 80rpx rgba(0, 0, 0, 0.18);
	padding: 40rpx 40rpx 48rpx;
}

.login-header {
	text-align: center;
	padding: 8rpx 0 20rpx;
}

.logo-wrapper {
	margin-bottom: 12rpx;
	display: flex;
	justify-content: center;
}

.login-title {
	font-size: 40rpx;
	font-weight: 600;
	color: #303133;
	margin-bottom: 6rpx;
	letter-spacing: 2rpx;
}

.login-subtitle {
	font-size: 26rpx;
	color: #909399;
	letter-spacing: 1rpx;
}

.btn-row {
	margin-top: 40rpx;
	display: flex;
	justify-content: space-between;
	gap: 20rpx;
}

.btn-row :deep(.u-button) {
	flex: 1;
	border-radius: 12rpx;
}
</style>

