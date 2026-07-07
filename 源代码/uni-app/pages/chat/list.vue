<template>
	<view class="page">
		<view v-if="loading" class="loading-wrap">
			<u-loading-icon mode="circle" size="28" color="#b2b2b2" />
			<u--text text="加载中" size="13" color="#b2b2b2" margin="12rpx 0 0 0" />
		</view>
		<view v-else class="list">
			<view v-if="mergedItems.length" class="conv-card">
				<u-cell-group :border="false">
					<u-cell
						v-for="(item, idx) in mergedItems"
						:key="idx"
						size="large"
						clickable
						:border="idx < mergedItems.length - 1"
						@click="openChat(item)"
					>
						<view slot="icon" class="avatar-wrap">
							<u-avatar
								:src="avatarOf(item)"
								size="50"
								:text="avatarOf(item) ? '' : avatarTextOf(item)"
								:fontSize="18"
								:randomBgColor="!avatarOf(item)"
							/>
						</view>
						<view slot="title" class="cell-title-col">
							<view class="title-row">
								<view class="name-with-tag">
									<text v-if="item.kind === 'g'" class="tag-group">群聊</text>
									<text class="cell-name">{{ titleOf(item) }}</text>
								</view>
								<text class="cell-time">{{ timeOf(item) }}</text>
							</view>
							<text class="cell-preview">{{ previewOf(item) }}</text>
						</view>
					</u-cell>
				</u-cell-group>
			</view>
			<view v-else class="empty-wrap">
				<u-empty
					mode="message"
					text="暂无会话，去通讯录加好友吧"
					iconColor="#cdcdcd"
					textColor="#b2b2b2"
					:marginTop="48"
				/>
			</view>
		</view>
	</view>
</template>

<script>
import { getUser } from '@/utils/storage'
import { onChatMessage } from '@/utils/socket'

export default {
	data() {
		return {
			loading: true,
			privates: [],
			groups: [],
			offMsg: null
		}
	},
	computed: {
		mergedItems() {
			const arr = []
			this.privates.forEach((p) => {
				arr.push({ kind: 'p', data: p, ts: this.tsOfMsg(p.lastMessage) })
			})
			this.groups.forEach((g) => {
				arr.push({ kind: 'g', data: g, ts: this.tsOfMsg(g.lastMessage) })
			})
			arr.sort((a, b) => b.ts - a.ts)
			return arr
		}
	},
	onShow() {
		const u = getUser()
		if (!u || !u.token) {
			uni.reLaunch({ url: '/pages/login/login' })
			return
		}
		this.loadData()
	},
	onLoad() {
		this.offMsg = onChatMessage((payload) => {
			if (payload.event === 'MESSAGE' || payload.event === 'RECALLED') {
				this.loadData()
			}
		})
	},
	onUnload() {
		if (this.offMsg) this.offMsg()
	},
	methods: {
		tsOfMsg(m) {
			if (!m || !m.createTime) return 0
			return new Date(m.createTime.replace(/-/g, '/')).getTime()
		},
		async loadData() {
			this.loading = true
			try {
				const res = await this.$http.get('/chat/conversations')
				this.privates = res.data.privates || []
				this.groups = res.data.groups || []
			} catch (e) {
				this.privates = []
				this.groups = []
			} finally {
				this.loading = false
			}
		},
		avatarOf(item) {
			if (item.kind === 'p') {
				const u = item.data.friendUser
				return (u && u.avatarUrl) || ''
			}
			return (item.data.group && item.data.group.avatar) || ''
		},
		avatarTextOf(item) {
			const t = this.titleOf(item) || ''
			return t.slice(0, 1).toUpperCase() || '?'
		},
		titleOf(item) {
			if (item.kind === 'p') {
				const u = item.data.friendUser
				return item.data.remark || (u && (u.nickname || u.username)) || '好友'
			}
			return (item.data.group && item.data.group.name) || '群聊'
		},
		timeOf(item) {
			const m = item.data.lastMessage
			if (!m || !m.createTime) return ''
			const d = new Date(m.createTime.replace(/-/g, '/'))
			const now = new Date()
			if (d.toDateString() === now.toDateString()) {
				return `${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`
			}
			return `${d.getMonth() + 1}/${d.getDate()}`
		},
		previewOf(item) {
			const m = item.data.lastMessage
			if (!m) return ''
			if (m.recalled === 1) return '[撤回了一条消息]'
			if (m.msgType === 'IMAGE') return '[图片]'
			if (m.msgType === 'VIDEO') return '[视频]'
			if (m.msgType === 'FILE') return '[文件]'
			return m.content || ''
		},
		openChat(item) {
			if (item.kind === 'p') {
				const u = item.data.friendUser
				const q = `mode=private&otherUserId=${u.id}&name=${encodeURIComponent(
					item.data.remark || u.nickname || u.username
				)}`
				uni.navigateTo({ url: `/pages/chat/detail?${q}` })
			} else {
				const g = item.data.group
				uni.navigateTo({
					url: `/pages/chat/detail?mode=group&groupId=${g.id}&name=${encodeURIComponent(g.name)}`
				})
			}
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
.loading-wrap {
	min-height: 40vh;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 80rpx 32rpx;
}
.list {
	padding: 16rpx 16rpx 24rpx;
	box-sizing: border-box;
}
.conv-card {
	border-radius: 16rpx;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}
.conv-card :deep(.u-cell__body) {
	padding-top: 22rpx !important;
	padding-bottom: 22rpx !important;
	align-items: flex-start;
}
.conv-card :deep(.u-line) {
	margin-left: 112rpx !important;
}
.avatar-wrap {
	display: flex;
	align-items: flex-start;
	justify-content: center;
	flex-shrink: 0;
	margin-right: 8rpx;
	padding-top: 4rpx;
}
.cell-title-col {
	display: flex;
	flex-direction: column;
	align-items: flex-start;
	min-width: 0;
	width: 100%;
	padding-right: 8rpx;
}
.title-row {
	display: flex;
	flex-direction: row;
	align-items: center;
	justify-content: space-between;
	width: 100%;
	gap: 16rpx;
}
.name-with-tag {
	display: flex;
	flex-direction: row;
	align-items: center;
	flex: 1;
	min-width: 0;
}
.tag-group {
	flex-shrink: 0;
	font-size: 20rpx;
	color: #576b95;
	background: rgba(87, 107, 149, 0.12);
	padding: 4rpx 12rpx;
	border-radius: 8rpx;
	margin-right: 12rpx;
	font-weight: 500;
	line-height: 1.2;
}
.cell-name {
	font-size: 32rpx;
	color: #181818;
	font-weight: 500;
	flex: 1;
	min-width: 0;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}
.cell-time {
	font-size: 22rpx;
	color: #b2b2b2;
	flex-shrink: 0;
}
.cell-preview {
	margin-top: 8rpx;
	font-size: 26rpx;
	color: #888888;
	width: 100%;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	line-height: 1.35;
}
.empty-wrap {
	padding: 40rpx 16rpx;
}
</style>
