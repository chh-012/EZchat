<template>
	<view class="page">
		<view class="card">
			<u-alert
				type="warning"
				effect="light"
				:showIcon="true"
				:closable="false"
				title="修改后需重新登录，请牢记新密码"
			/>
			<u--form :model="form" :rules="rules" ref="formRef" labelPosition="top" :labelStyle="labelStyle">
				<u-form-item label="原密码" prop="oldPassword">
					<u--input v-model="form.oldPassword" placeholder="请输入原密码" password clearable prefixIcon="lock" />
				</u-form-item>
				<u-form-item label="新密码" prop="newPassword">
					<u--input v-model="form.newPassword" placeholder="请输入新密码" password clearable prefixIcon="edit-pen" />
				</u-form-item>
				<u-form-item label="确认新密码" prop="confirmPassword">
					<u--input v-model="form.confirmPassword" placeholder="请再次输入新密码" password clearable prefixIcon="checkmark-circle" />
				</u-form-item>
			</u--form>
		</view>

		<view class="btn-wrap">
			<u-button type="primary" :loading="loading" shape="circle" text="确认修改" @click="onSubmit" />
		</view>
	</view>
</template>

<script>
import { clearUser, getUser } from '@/utils/storage'

export default {
	data() {
		return {
			loading: false,
			user: null,
			labelStyle: {
				whiteSpace: 'nowrap'
			},
			form: {
				oldPassword: '',
				newPassword: '',
				confirmPassword: ''
			},
			rules: {
				oldPassword: [
					{ required: true, message: '请输入原密码', trigger: ['blur', 'change'] },
					{ min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: ['blur', 'change'] }
				],
				newPassword: [
					{ required: true, message: '请输入新密码', trigger: ['blur', 'change'] },
					{ min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: ['blur', 'change'] }
				],
				confirmPassword: [
					{ required: true, message: '请再次输入新密码', trigger: ['blur', 'change'] },
					{
						validator: (rule, value, callback) => {
							if ((value || '') !== (this.form.newPassword || '')) {
								callback(new Error('两次输入的新密码不一致'))
							} else {
								callback()
							}
						},
						trigger: ['blur', 'change']
					}
				]
			}
		}
	},
	onLoad() {
		this.user = getUser()
		if (!this.user || !this.user.id) {
			uni.reLaunch({ url: '/pages/login/login' })
		}
	},
	onReady() {
		if (this.$refs.formRef && this.$refs.formRef.setRules) {
			this.$refs.formRef.setRules(this.rules)
		}
	},
	methods: {
		async onSubmit() {
			if (this.loading) return
			try {
				await this.$refs.formRef.validate()
			} catch (e) {
				return
			}
			this.loading = true
			try {
				await this.$http.put(`/user/${this.user.id}/password`, {
					oldPassword: this.form.oldPassword,
					newPassword: this.form.newPassword
				})
				uni.showToast({ title: '修改成功，请重新登录', icon: 'success' })
				setTimeout(() => {
					clearUser()
					uni.reLaunch({ url: '/pages/login/login' })
				}, 800)
			} catch (e) {
				// 错误提示已在 request.js 统一处理
			} finally {
				this.loading = false
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: linear-gradient(180deg, #f0f7f4 0%, #eef3ff 46%, #f6f8fb 100%);
	padding: 32rpx 32rpx 44rpx;
}

.card {
	background: #fff;
	border-radius: 20rpx;
	padding: 32rpx;
	box-shadow: 0 10rpx 26rpx rgba(58, 83, 107, 0.07);
}

.card :deep(.u-alert) {
	margin-bottom: 18rpx;
	border-radius: 14rpx;
}

.btn-wrap {
	margin-top: 28rpx;
}

.btn-wrap :deep(.u-button) {
	box-shadow: 0 10rpx 24rpx rgba(60, 156, 255, 0.24);
}
</style>
