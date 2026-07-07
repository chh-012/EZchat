<template>
	<view class="page">
		<view class="card">
			<u--form :model="form" :rules="rules" ref="formRef" labelPosition="top">
				<u-form-item label="头像">
					<view class="avatar-wrap" @click="chooseAvatar">
						<view class="avatar-left">
							<u-avatar :src="form.avatarUrl" :text="avatarText" size="72" bg-color="#64b5f6" color="#fff" />
							<text class="avatar-tip">{{ avatarUploading ? '头像上传中...' : '点击更换头像' }}</text>
						</view>
						<u-icon name="arrow-right" size="16" color="#a0acba" />
					</view>
				</u-form-item>
				<u-form-item label="账号" prop="username">
					<u--input v-model="form.username" prefixIcon="account-fill" disabled />
				</u-form-item>
				<u-form-item label="昵称" prop="nickname">
					<u--input v-model="form.nickname" placeholder="请输入昵称" clearable prefixIcon="account" />
				</u-form-item>
				<u-form-item label="邮箱" prop="email">
					<u--input v-model="form.email" placeholder="请输入邮箱" clearable prefixIcon="email" />
				</u-form-item>
				<u-form-item label="电话" prop="phone">
					<u--input v-model="form.phone" placeholder="请输入电话" clearable prefixIcon="phone" />
				</u-form-item>
				<u-form-item label="地址" prop="address">
					<u--textarea v-model="form.address" placeholder="请输入地址" height="90" />
				</u-form-item>
			</u--form>
		</view>

		<view class="save-wrap">
			<u-button type="primary" shape="circle" :loading="loading" text="保存资料" @click="onSave" />
		</view>
	</view>
</template>

<script>
import { BASE_URL } from '@/utils/config'
import { getUser, setUser } from '@/utils/storage'

export default {
	data() {
		return {
			loading: false,
			avatarUploading: false,
			user: null,
			form: {
				id: null,
				avatarUrl: '',
				username: '',
				nickname: '',
				email: '',
				phone: '',
				address: ''
			},
			rules: {
				nickname: [{ required: true, message: '请输入昵称', trigger: ['blur', 'change'] }],
				email: [
					{ required: true, message: '请输入邮箱', trigger: ['blur', 'change'] },
					{ type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
				]
			}
		}
	},
	onLoad() {
		this.user = getUser()
		if (!this.user) {
			uni.reLaunch({ url: '/pages/login/login' })
			return
		}
		this.form = {
			id: this.user.id,
			avatarUrl: this.user.avatarUrl || '',
			username: this.user.username || '',
			nickname: this.user.nickname || '',
			email: this.user.email || '',
			phone: this.user.phone || '',
			address: this.user.address || ''
		}
	},
	onReady() {
		if (this.$refs.formRef && this.$refs.formRef.setRules) {
			this.$refs.formRef.setRules(this.rules)
		}
	},
	computed: {
		avatarText() {
			const name = this.form.nickname || this.form.username || '用'
			return this.form.avatarUrl ? '' : name.slice(0, 1)
		}
	},
	methods: {
		chooseAvatar() {
			if (this.avatarUploading) return
			uni.chooseImage({
				count: 1,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: (res) => {
					const filePath = res.tempFilePaths && res.tempFilePaths[0]
					if (!filePath) return
					this.uploadAvatar(filePath)
				}
			})
		},
		uploadAvatar(filePath) {
			this.avatarUploading = true
			uni.uploadFile({
				url: `${BASE_URL}/file/upload`,
				filePath,
				name: 'file',
				success: (res) => {
					try {
						const data = JSON.parse(res.data || '{}')
						if (data.code === 200 && data.data) {
							this.form.avatarUrl = data.data
							uni.showToast({ title: '头像上传成功', icon: 'success' })
							return
						}
						uni.showToast({ title: data.msg || '上传失败', icon: 'none' })
					} catch (e) {
						uni.showToast({ title: '上传失败，请重试', icon: 'none' })
					}
				},
				fail: () => {
					uni.showToast({ title: '上传失败，请检查网络', icon: 'none' })
				},
				complete: () => {
					this.avatarUploading = false
				}
			})
		},
		async onSave() {
			if (this.loading || this.avatarUploading) return
			try {
				await this.$refs.formRef.validate()
			} catch (e) {
				return
			}
			this.loading = true
			try {
				await this.$http.put('/user', this.form)
				setUser({ ...this.user, ...this.form })
				uni.showToast({ title: '保存成功', icon: 'success' })
				setTimeout(() => {
					uni.navigateBack()
				}, 350)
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
	margin-bottom: 28rpx;
	box-shadow: 0 10rpx 26rpx rgba(58, 83, 107, 0.07);
}
.title {
	font-size: 34rpx;
	font-weight: 600;
	margin-bottom: 16rpx;
}
.avatar-wrap {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 8rpx 4rpx;
}

.avatar-left {
	display: flex;
	align-items: center;
	gap: 18rpx;
}

.avatar-tip {
	font-size: 24rpx;
	color: #8f9aa8;
}
.save-wrap {
	margin-top: 6rpx;
}
.save-wrap :deep(.u-button) {
	box-shadow: 0 10rpx 24rpx rgba(60, 156, 255, 0.24);
}
</style>

