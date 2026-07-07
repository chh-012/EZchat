<template>
	<view class="page">
		<template v-if="list.length > 0">
			<view class="section-head">
				<text class="section-label">朋友通知</text>
				<text class="section-count">{{ list.length }}</text>
			</view>
			<view class="block">
				<u-cell-group :border="false">
					<u-cell
						v-for="(r, idx) in list"
						:key="r.id"
						size="large"
						:border="idx < list.length - 1"
					>
						<view slot="icon" class="avatar-wrap">
							<!-- u-avatar：有 text 时不会走图片，无头像时再显示首字 -->
							<u-avatar
								:src="fromAvatar(r)"
								size="48"
								:text="fromAvatar(r) ? '' : avatarText(r)"
								:fontSize="18"
								:randomBgColor="!fromAvatar(r)"
							/>
						</view>
						<view slot="title" class="cell-title-col">
							<text class="cell-title">{{ fromName(r) }}</text>
							<text class="cell-sub">请求添加你为朋友</text>
							<text class="cell-time">{{ formatTime(r.createTime) }}</text>
						</view>
						<view slot="value" class="req-actions" @click.stop>
							<view class="req-btn-reject">
								<u-button
									size="small"
									type="error"
									shape="circle"
									text="拒绝"
									:custom-style="rejectBtnStyle"
									@click="reject(r)"
								/>
							</view>
							<view class="req-btn-accept">
								<u-button
									size="small"
									type="success"
									color="#07c160"
									shape="circle"
									text="接受"
									:custom-style="acceptBtnStyle"
									@click="accept(r)"
								/>
							</view>
						</view>
					</u-cell>
				</u-cell-group>
			</view>
		</template>

		<!-- 空状态：与通讯录搜索无结果同系的圆角卡片 + 引导 -->
		<view v-else class="nf-empty">
			<view class="nf-empty-card">
				<view class="nf-empty-hero">
					<view class="nf-empty-icon-bg">
						<view class="nf-empty-icon-inner">
							<u-icon name="man-add-fill" color="#8a9399" size="48" />
						</view>
					</view>
					<text class="nf-empty-title">暂无朋友通知</text>
					<text class="nf-empty-desc">有人添加你为好友时，通知会显示在这里</text>
				</view>
				<view class="nf-empty-cta">
					<u-cell-group :border="false">
						<u-cell
							size="large"
							isLink
							clickable
							:border="false"
							icon="search"
							title="添加朋友"
							label="通过账号查找用户"
							:iconStyle="{ color: '#07c160' }"
							@click="goSearch"
						/>
					</u-cell-group>
				</view>
			</view>
		</view>

		<view class="bottom-space" />
	</view>
</template>

<script>
import { getUser } from '@/utils/storage'
import { BASE_URL } from '@/utils/config'

export default {
	data() {
		return {
			list: [],
			// 与 contact/search「添加」按钮同系：小号圆角 + 左右内边距
			rejectBtnStyle: {
				paddingLeft: '28rpx',
				paddingRight: '28rpx'
			},
			acceptBtnStyle: {
				paddingLeft: '28rpx',
				paddingRight: '28rpx'
			}
		}
	},
	onShow() {
		if (!getUser()) {
			uni.reLaunch({ url: '/pages/login/login' })
			return
		}
		this.load()
	},
	methods: {
		async load() {
			try {
				const res = await this.$http.get('/friend/incoming')
				this.list = res.data || []
			} catch (e) {
				this.list = []
			}
		},
		fromAvatar(r) {
			const u = r.fromUser || r.from_user
			let url = (u && (u.avatarUrl || u.avatar_url)) || ''
			if (!url) return ''
			if (/^https?:\/\//i.test(url)) return url
			const path = url.startsWith('/') ? url : '/' + url
			return String(BASE_URL).replace(/\/$/, '') + path
		},
		fromName(r) {
			return (r.fromUser && (r.fromUser.nickname || r.fromUser.username)) || '用户'
		},
		avatarText(r) {
			const n = this.fromName(r) || ''
			return n.slice(0, 1)
		},
		formatTime(t) {
			if (!t) return ''
			const d = new Date(String(t).replace(/-/g, '/'))
			if (Number.isNaN(d.getTime())) return t
			const pad = (n) => (n < 10 ? '0' + n : '' + n)
			return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
		},
		async accept(r) {
			try {
				await this.$http.post(`/friend/request/${r.id}/accept`)
				uni.showToast({ title: '已添加', icon: 'success' })
				this.load()
			} catch (e) {}
		},
		async reject(r) {
			try {
				await this.$http.post(`/friend/request/${r.id}/reject`)
				uni.showToast({ title: '已拒绝', icon: 'none' })
				this.load()
			} catch (e) {}
		},
		goSearch() {
			uni.navigateTo({ url: '/pages/contact/search' })
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: #ededed;
	box-sizing: border-box;
}

.section-head {
	display: flex;
	align-items: baseline;
	padding: 8rpx 32rpx 12rpx;
	gap: 8rpx;
}
.section-label {
	font-size: 26rpx;
	color: #888;
	font-weight: 500;
}
.section-count {
	font-size: 24rpx;
	color: #b2b2b2;
}

.block {
	margin: 0 16rpx 20rpx;
	border-radius: 16rpx;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.avatar-wrap {
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	margin-right: 8rpx;
}

.cell-title-col {
	display: flex;
	flex-direction: column;
	align-items: flex-start;
	min-width: 0;
	padding-right: 12rpx;
}
.cell-title {
	font-size: 32rpx;
	color: #000;
	font-weight: 400;
}
.cell-sub {
	font-size: 24rpx;
	color: #888;
	margin-top: 6rpx;
	line-height: 1.3;
}
.cell-time {
	font-size: 22rpx;
	color: #b2b2b2;
	margin-top: 6rpx;
}

.req-actions {
	display: flex;
	flex-direction: row;
	align-items: center;
	justify-content: flex-end;
	flex-wrap: wrap;
	gap: 16rpx;
	flex-shrink: 0;
}
/* 与 contact/search「添加」一致：不再使用 :first-child，避免小程序 WXSS 编译报错 */
.req-btn-reject :deep(.u-button) {
	box-shadow: 0 6rpx 14rpx rgba(238, 95, 95, 0.22);
}
.req-btn-accept :deep(.u-button) {
	box-shadow: 0 6rpx 14rpx rgba(7, 193, 96, 0.22);
}

.block :deep(.u-cell__body) {
	padding-top: 22rpx !important;
	padding-bottom: 22rpx !important;
	align-items: flex-start;
}
.block :deep(.u-cell__body__content) {
	align-items: flex-start;
	min-width: 0;
}
.block :deep(.u-line) {
	margin-left: 112rpx !important;
}
.block :deep(.u-cell__value) {
	overflow: visible;
}

/* 空状态 */
.nf-empty {
	padding: 8rpx 20rpx 28rpx;
	box-sizing: border-box;
}
.nf-empty-card {
	background: #ffffff;
	border-radius: 24rpx;
	padding: 56rpx 0 40rpx;
	box-shadow: 0 6rpx 32rpx rgba(0, 0, 0, 0.06);
	box-sizing: border-box;
	min-height: 46vh;
}
.nf-empty-hero {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 0 40rpx;
}
.nf-empty-icon-bg {
	width: 152rpx;
	height: 152rpx;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 40rpx;
	background: radial-gradient(ellipse 80% 80% at 35% 30%, #f4f7fa 0%, #e3e8ee 100%);
	box-shadow:
		inset 0 2rpx 12rpx rgba(255, 255, 255, 0.85),
		0 10rpx 28rpx rgba(0, 0, 0, 0.06);
}
.nf-empty-icon-inner {
	width: 108rpx;
	height: 108rpx;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.72);
	display: flex;
	align-items: center;
	justify-content: center;
	border: 1rpx solid rgba(255, 255, 255, 0.95);
}
.nf-empty-title {
	font-size: 34rpx;
	font-weight: 600;
	color: #1a1a1a;
	letter-spacing: 0.5rpx;
	margin-bottom: 16rpx;
	text-align: center;
}
.nf-empty-desc {
	font-size: 26rpx;
	color: #8e8e93;
	line-height: 1.55;
	text-align: center;
	max-width: 560rpx;
}
.nf-empty-cta {
	margin: 52rpx 28rpx 0;
	border-radius: 16rpx;
	overflow: hidden;
	background: #f7f8fa;
	border: 1rpx solid #ebebeb;
}
.nf-empty-cta :deep(.u-cell__body) {
	padding: 28rpx 28rpx 28rpx 24rpx !important;
	background: #f7f8fa;
}
.nf-empty-cta :deep(.u-cell__title-text) {
	font-size: 32rpx !important;
	font-weight: 500;
	color: #111111 !important;
}
.nf-empty-cta :deep(.u-cell__label) {
	font-size: 25rpx !important;
	color: #8a8a8e !important;
	margin-top: 10rpx !important;
	line-height: 1.45 !important;
}
.nf-empty-cta :deep(.u-cell__left-icon-wrap) {
	margin-top: 4rpx;
}

.bottom-space {
	height: 24rpx;
}
</style>
