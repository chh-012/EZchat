<template>
	<view class="page">
		<view v-for="m in list" :key="m.id" class="card">
			<view class="content">{{ m.content }}</view>
			<view class="imgs" v-if="parseImgs(m.imagesJson).length">
				<image
					v-for="(img, i) in parseImgs(m.imagesJson)"
					:key="i"
					:src="img"
					class="img"
					mode="aspectFill"
					@click="preview(parseImgs(m.imagesJson), i)"
				/>
			</view>
			<view class="time">{{ m.createTime }}</view>
		</view>
		<u-empty v-if="list.length === 0" text="暂无动态" />
	</view>
</template>

<script>
export default {
	data() {
		return {
			userId: null,
			list: []
		}
	},
	onLoad(q) {
		this.userId = parseInt(q.userId, 10)
	},
	onShow() {
		this.load()
	},
	methods: {
		parseImgs(json) {
			if (!json) return []
			try {
				const a = JSON.parse(json)
				return Array.isArray(a) ? a : []
			} catch (e) {
				return []
			}
		},
		async load() {
			try {
				const res = await this.$http.get(`/moment/user/${this.userId}`, {
					currentPage: 1,
					pageSize: 30
				})
				this.list = res.data.records || []
			} catch (e) {
				this.list = []
			}
		},
		preview(urls, i) {
			uni.previewImage({ urls, current: urls[i] })
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: #ededed;
	padding: 20rpx;
}
.card {
	background: #fff;
	border-radius: 12rpx;
	padding: 20rpx;
	margin-bottom: 16rpx;
}
.content {
	font-size: 30rpx;
}
.imgs {
	display: flex;
	flex-wrap: wrap;
	gap: 8rpx;
	margin-top: 12rpx;
}
.img {
	width: 200rpx;
	height: 200rpx;
}
.time {
	margin-top: 12rpx;
	font-size: 22rpx;
	color: #999;
}
</style>
