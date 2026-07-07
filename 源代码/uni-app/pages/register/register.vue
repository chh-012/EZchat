<template>
	<view class="wrapper">
		<view class="register-container">
			<view class="register-card">
				<view class="register-header">
					<view class="logo-wrapper">
						<u-icon name="account-fill" color="#64b5f6" size="56" />
					</view>
					<view class="register-title">注册</view>
					<view class="register-subtitle">创建新账户</view>
				</view>

				<u--form :model="form" :rules="rules" ref="formRef" labelPosition="top">
					<u-form-item prop="username">
						<u--input v-model="form.username" placeholder="请输入账号" clearable prefixIcon="account-fill" />
					</u-form-item>
					<u-form-item prop="password">
						<u--input v-model="form.password" placeholder="请输入密码" password clearable prefixIcon="lock-fill" />
					</u-form-item>
					<u-form-item prop="confirmPassword">
						<u--input v-model="form.confirmPassword" placeholder="请确认密码" password clearable prefixIcon="lock-fill" />
					</u-form-item>
					<u-form-item prop="email">
						<u--input v-model="form.email" placeholder="请输入邮箱" clearable prefixIcon="email-fill" />
					</u-form-item>
				</u--form>

				<view class="btn-row">
					<u-button type="primary" :loading="loading" @click="onRegister" text="注册" />
					<u-button type="success" :disabled="loading" @click="toLogin" text="返回登录" />
				</view>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			loading: false,
			form: {
				username: '',
				password: '',
				confirmPassword: '',
				email: ''
			},
			rules: {
				username: [
					{ required: true, message: '请输入账号', trigger: ['blur', 'change'] },
					{ min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: ['blur', 'change'] }
				],
				password: [
					{ required: true, message: '请输入密码', trigger: ['blur', 'change'] },
					{ min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: ['blur', 'change'] }
				],
				confirmPassword: [
					{ required: true, message: '请确认密码', trigger: ['blur', 'change'] },
					{
						validator: (rule, value, callback) => {
							if ((value || '') !== (this.form.password || '')) {
								callback(new Error('两次密码不一致'))
							} else {
								callback()
							}
						},
						trigger: ['blur', 'change']
					}
				],
				email: [
					{ required: true, message: '请输入邮箱', trigger: ['blur', 'change'] },
					{ type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
				]
			}
		}
	},
	onReady() {
		if (this.$refs.formRef && this.$refs.formRef.setRules) {
			this.$refs.formRef.setRules(this.rules)
		}
	},
	methods: {
		async onRegister() {
			if (this.loading) return
			try {
				await this.$refs.formRef.validate()
			} catch (e) {
				return
			}
			this.loading = true
			try {
				await this.$http.post('/user/register', this.form)
				uni.showToast({ title: '注册成功', icon: 'success' })
				setTimeout(() => {
					uni.reLaunch({ url: '/pages/login/login' })
				}, 350)
			} catch (e) {
				// 错误提示已在 request.js 统一处理，这里不重复提示
			} finally {
				this.loading = false
			}
		},
		toLogin() {
			uni.reLaunch({ url: '/pages/login/login' })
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

.register-container {
	width: 100%;
	max-width: 680rpx;
}

.register-card {
	background: #fff;
	border-radius: 24rpx;
	overflow: hidden;
	box-shadow: 0 20rpx 80rpx rgba(0, 0, 0, 0.18);
	padding: 40rpx 40rpx 48rpx;
}

.register-header {
	text-align: center;
	padding: 8rpx 0 20rpx;
}

.logo-wrapper {
	margin-bottom: 12rpx;
	display: flex;
	justify-content: center;
}

.register-title {
	font-size: 40rpx;
	font-weight: 600;
	color: #303133;
	margin-bottom: 6rpx;
	letter-spacing: 2rpx;
}

.register-subtitle {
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

