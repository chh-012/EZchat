<template>
	<view class="page">
		<u--textarea v-model="content" placeholder="这一刻的想法..." height="200" />
		<view class="label">图片（自定义 http-request 上传，返回完整 URL）</view>
		<u-upload
			:fileList="fileList"
			@afterRead="afterRead"
			@delete="deletePic"
			name="img"
			multiple
			:maxCount="9"
			:previewFullImage="true"
		/>
		<u-button type="success" color="#07c160" text="发表" @click="submit" />
	</view>
</template>

<script>
import { httpRequestUpload } from '@/utils/upload'

export default {
	data() {
		return {
			content: '',
			fileList: [],
			urls: []
		}
	},
	methods: {
		async afterRead(event) {
			const lists = [].concat(event.file)
			let fileListLen = this.fileList.length
			lists.map((item) => {
				this.fileList.push({
					...item,
					status: 'uploading',
					message: '上传中'
				})
			})
			for (let i = 0; i < lists.length; i++) {
				const idx = fileListLen + i
				try {
					const result = await httpRequestUpload({ filePath: lists[i].url })
					this.fileList.splice(idx, 1, {
						...this.fileList[idx],
						status: 'success',
						message: '',
						url: result
					})
					this.urls.push(result)
				} catch (e) {
					this.fileList.splice(idx, 1, {
						...this.fileList[idx],
						status: 'failed',
						message: '失败'
					})
				}
			}
		},
		deletePic(event) {
			this.fileList.splice(event.index, 1)
			this.urls.splice(event.index, 1)
		},
		async submit() {
			if (!this.content.trim() && this.urls.length === 0) {
				uni.showToast({ title: '请输入内容或选择图片', icon: 'none' })
				return
			}
			try {
				await this.$http.post('/moment', {
					content: this.content.trim(),
					imagesJson: this.urls.length ? JSON.stringify(this.urls) : null
				})
				uni.showToast({ title: '已发布', icon: 'success' })
				setTimeout(() => uni.navigateBack(), 400)
			} catch (e) {}
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	padding: 24rpx;
	background: #fff;
	min-height: 100vh;
}
.label {
	margin: 24rpx 0 12rpx;
	font-size: 26rpx;
	color: #666;
}
</style>
