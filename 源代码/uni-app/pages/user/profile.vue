<template>
	<view class="page">
		<view v-if="loading" class="loading-wrap">
			<u-loading-icon mode="circle" size="28" color="#b2b2b2" />
			<u--text text="加载中" size="13" color="#b2b2b2" margin="12rpx 0 0 0" />
		</view>
		<template v-else-if="user">
			<view class="header-bg" />
			<view class="hero-card">
				<view class="avatar-wrap">
					<u-avatar
						:src="user.avatarUrl || ''"
						size="96"
						:text="(user.avatarUrl ? '' : avatarLetter) || ''"
						:fontSize="22"
						:randomBgColor="!user.avatarUrl"
					/>
				</view>
				<u--text
					:text="user.nickname || user.username"
					color="#181818"
					size="20"
					bold
					margin="20rpx 0 0 0"
				/>
				<u--text
					:text="user.signature || '这个人很懒，什么都没写'"
					color="#888888"
					size="14"
					margin="12rpx 0 0 0"
					lineHeight="22"
				/>
			</view>

			<view class="block">
				<u-cell-group :border="false">
					<u-cell
						size="large"
						title="账号"
						:value="user.username"
						icon="account-fill"
						:border="!!user.phone"
						:iconStyle="{ color: '#576b95' }"
					/>
					<u-cell
						v-if="user.phone"
						size="large"
						title="手机号"
						:value="user.phone"
						icon="phone-fill"
						:border="false"
						:iconStyle="{ color: '#576b95' }"
					/>
				</u-cell-group>
			</view>

			<view class="block">
				<u-cell-group :border="false">
					<u-cell size="large" isLink clickable :border="false" @click="toMoment">
						<view slot="icon" class="entry-icon entry-icon--moments">
							<u-icon name="moments" color="#ffffff" size="22" />
						</view>
						<text slot="title" class="cell-title">朋友圈</text>
					</u-cell>
				</u-cell-group>
			</view>

			<view v-if="!isSelf" class="actions">
				<u-button
					v-if="!isFriend"
					type="success"
					color="#07c160"
					shape="circle"
					text="添加到通讯录"
					:custom-style="{ width: '100%' }"
					@click="addFriend"
				/>
				<template v-else>
					<u-button
						type="success"
						color="#07c160"
						shape="circle"
						text="发消息"
						:custom-style="{ width: '100%' }"
						@click="sendMsg"
					/>
					<u-gap height="16" />
					<u-button
						type="error"
						shape="circle"
						text="删除好友"
						:custom-style="{ width: '100%' }"
						@click="delFriend"
					/>
				</template>
			</view>
			<u-gap height="32" />
		</template>
		<view v-else class="empty-wrap">
			<u-empty mode="list" text="无法加载资料" :marginTop="80" />
		</view>
	</view>
</template>

<script>
import { getUser } from '@/utils/storage'

export default {
	data() {
		return {
			loading: true,
			id: null,
			user: null,
			isFriend: false,
			isSelf: false
		}
	},
	computed: {
		avatarLetter() {
			const n = (this.user && (this.user.nickname || this.user.username)) || ''
			return n.slice(0, 1).toUpperCase() || '?'
		}
	},
	onLoad(q) {
		this.id = parseInt(q.id, 10)
		const me = getUser()
		this.isSelf = me && me.id === this.id
	},
	onShow() {
		this.load()
	},
	methods: {
		async load() {
			this.loading = true
			try {
				const res = await this.$http.get(`/user/public/${this.id}`)
				this.user = res.data
			} catch (e) {
				this.user = null
			}
			if (!this.isSelf) {
				try {
					const c = await this.$http.get(`/friend/check/${this.id}`)
					this.isFriend = c.data && c.data.isFriend
				} catch (e) {
					this.isFriend = false
				}
			}
			this.loading = false
		},
		async addFriend() {
			try {
				await this.$http.post('/friend/request', { toUserId: this.id })
				uni.showToast({ title: '已发送申请', icon: 'success' })
			} catch (e) {}
		},
		sendMsg() {
			const name = encodeURIComponent(this.user.nickname || this.user.username)
			uni.navigateTo({
				url: `/pages/chat/detail?mode=private&otherUserId=${this.id}&name=${name}`
			})
		},
		async delFriend() {
			uni.showModal({
				title: '确认删除',
				content: '删除后将无法收发消息',
				success: async (r) => {
					if (!r.confirm) return
					try {
						await this.$http.del(`/friend/${this.id}`)
						uni.showToast({ title: '已删除', icon: 'success' })
						this.isFriend = false
					} catch (e) {}
				}
			})
		},
		toMoment() {
			uni.navigateTo({ url: `/pages/moment/user?userId=${this.id}` })
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: #ededed;
}
.loading-wrap,
.empty-wrap {
	min-height: 50vh;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
}
.header-bg {
	height: 120rpx;
	background: linear-gradient(180deg, #d4d4d4 0%, #ededed 100%);
}
.hero-card {
	margin: -64rpx 16rpx 20rpx;
	background: #fff;
	border-radius: 16rpx;
	padding: 0 28rpx 32rpx;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}
.avatar-wrap {
	display: flex;
	justify-content: center;
	margin-top: -48rpx;
}
.block {
	margin: 0 16rpx 20rpx;
	border-radius: 16rpx;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}
.block :deep(.u-cell__body) {
	padding-top: 22rpx !important;
	padding-bottom: 22rpx !important;
}
.block :deep(.u-line) {
	margin-left: 112rpx !important;
}
.entry-icon {
	width: 52rpx;
	height: 52rpx;
	border-radius: 10rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}
.entry-icon--moments {
	background: #07c160;
}
.cell-title {
	font-size: 32rpx;
	color: #000000;
}
.actions {
	margin: 0 16rpx 20rpx;
	display: flex;
	flex-direction: column;
}
/* 与「我的」页退出登录一致：实心圆角 + 轻阴影（同 my.vue .logout-wrap） */
.actions :deep(.u-button) {
	box-shadow: 0 10rpx 20rpx rgba(0, 0, 0, 0.08);
}
.actions :deep(.u-button.u-button--error) {
	box-shadow: 0 10rpx 20rpx rgba(238, 95, 95, 0.2);
}
</style>
