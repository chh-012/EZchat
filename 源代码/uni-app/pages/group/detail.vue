<template>
	<view class="page">
		<view v-if="loading" class="loading-wrap">
			<u-loading-icon mode="circle" size="28" color="#b2b2b2" />
			<u--text text="加载中" size="13" color="#b2b2b2" margin="12rpx 0 0 0" />
		</view>
		<template v-else-if="group">
			<view class="block block--first">
				<u-cell-group :border="false">
					<u-cell
						size="large"
						title="群名"
						:value="group.name"
						isLink
						clickable
						:border="true"
						@click="promptName"
					>
						<view slot="icon" class="entry-icon entry-icon--green">
							<u-icon name="account-fill" color="#ffffff" size="22" />
						</view>
					</u-cell>
					<u-cell
						size="large"
						title="群公告"
						:label="announcePreview"
						isLink
						clickable
						:border="false"
						@click="promptAnn"
					>
						<view slot="icon" class="entry-icon entry-icon--orange">
							<u-icon name="bell-fill" color="#ffffff" size="20" />
						</view>
					</u-cell>
				</u-cell-group>
			</view>

			<view class="section-head">
				<u-icon name="man-add" color="#888888" size="16" class="section-ico" />
				<text class="section-label">群成员</text>
				<text class="section-count">{{ members.length }}</text>
			</view>
			<text v-if="canKick" class="section-hint">长按成员可移出群聊</text>

			<view class="block">
				<u-cell-group :border="false">
					<view
						v-for="(m, idx) in members"
						:key="m.id"
						class="member-row"
						@longpress="onLongMember(m)"
					>
					<u-cell
						size="large"
						:border="idx < members.length - 1"
					>
						<view slot="icon" class="avatar-wrap">
							<u-avatar
								:src="(m.user && m.user.avatarUrl) || ''"
								size="48"
								:text="(m.user && m.user.avatarUrl) ? '' : memberAvatarText(m)"
								:fontSize="18"
								:randomBgColor="!(m.user && m.user.avatarUrl)"
							/>
						</view>
						<text slot="title" class="cell-title">{{ memberName(m) }}</text>
						<text slot="value" class="role-text">{{ roleText(m.role) }}</text>
					</u-cell>
					</view>
				</u-cell-group>
			</view>

			<view class="actions">
				<view class="btn-invite-wrap">
					<u-button
						type="success"
						color="#07c160"
						shape="circle"
						text="邀请好友"
						:custom-style="{ width: '100%' }"
						@click="invite"
					/>
				</view>
				<u-gap height="16" />
				<view class="btn-leave-wrap">
					<u-button
						type="error"
						shape="circle"
						text="退出群聊"
						:custom-style="{ width: '100%' }"
						@click="leave"
					/>
				</view>
			</view>
			<u-gap height="32" />
		</template>
		<view v-else class="empty-wrap">
			<u-empty mode="list" text="群不存在或无权查看" :marginTop="80" />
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
			group: null,
			members: [],
			myRole: 0
		}
	},
	computed: {
		announcePreview() {
			const a = this.group && this.group.announcement
			if (!a || !String(a).trim()) return '未设置'
			const s = String(a).trim()
			return s.length > 36 ? s.slice(0, 36) + '…' : s
		},
		canKick() {
			return this.myRole >= 1
		}
	},
	onLoad(q) {
		this.id = parseInt(q.id, 10)
	},
	onShow() {
		this.load()
	},
	methods: {
		memberName(m) {
			const u = m.user
			return (u && (u.nickname || u.username)) || '用户'
		},
		memberAvatarText(m) {
			const n = this.memberName(m) || ''
			return n.slice(0, 1).toUpperCase() || '?'
		},
		roleText(r) {
			if (r === 2) return '群主'
			if (r === 1) return '管理员'
			return '成员'
		},
		async load() {
			this.loading = true
			try {
				const res = await this.$http.get(`/group/${this.id}`)
				this.group = res.data
			} catch (e) {
				this.group = null
			}
			try {
				const res = await this.$http.get(`/group/${this.id}/members`)
				this.members = res.data || []
				const me = getUser()
				const uid = me && me.id
				const row = this.members.find((x) => x.userId === uid)
				this.myRole = row ? row.role : 0
			} catch (e) {
				this.members = []
				this.myRole = 0
			}
			this.loading = false
		},
		promptName() {
			if (this.myRole < 1) {
				uni.showToast({ title: '仅管理员可改', icon: 'none' })
				return
			}
			uni.showModal({
				title: '修改群名',
				editable: true,
				placeholderText: this.group.name,
				success: async (r) => {
					if (!r.confirm || !r.content) return
					try {
						await this.$http.put(`/group/${this.id}/name`, { name: r.content })
						this.load()
					} catch (e) {}
				}
			})
		},
		promptAnn() {
			if (this.myRole < 1) {
				uni.showToast({ title: '仅管理员可改', icon: 'none' })
				return
			}
			uni.showModal({
				title: '群公告',
				editable: true,
				placeholderText: this.group.announcement || '',
				success: async (r) => {
					if (!r.confirm) return
					try {
						await this.$http.put(`/group/${this.id}/announcement`, { announcement: r.content || '' })
						this.load()
					} catch (e) {}
				}
			})
		},
		invite() {
			uni.navigateTo({ url: `/pages/group/invite?id=${this.id}` })
		},
		/** 是否可对该成员执行移出（与后端 kick 规则一致） */
		canKickTarget(m) {
			if (this.myRole < 1) return false
			if (!m || m.role === 2) return false
			if (this.myRole === 1 && m.role === 1) return false
			return true
		},
		onLongMember(m) {
			const me = getUser()
			const uid = me && me.id
			if (!uid || !m) return
			if (m.userId === uid) return
			if (!this.canKickTarget(m)) {
				uni.showToast({ title: '无权移出该成员', icon: 'none' })
				return
			}
			const name = this.memberName(m)
			uni.showModal({
				title: '移出群聊',
				content: `将「${name}」移出本群？`,
				confirmText: '移出',
				confirmColor: '#ee0a24',
				success: async (r) => {
					if (!r.confirm) return
					try {
						await this.$http.post(`/group/${this.id}/kick`, { userId: m.userId })
						uni.showToast({ title: '已移出', icon: 'success' })
						this.load()
					} catch (e) {}
				}
			})
		},
		async leave() {
			uni.showModal({
				title: '退出群聊',
				content: '确定退出？',
				success: async (r) => {
					if (!r.confirm) return
					try {
						await this.$http.post(`/group/${this.id}/leave`)
						uni.navigateBack()
					} catch (e) {}
				}
			})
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
.loading-wrap,
.empty-wrap {
	min-height: 50vh;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
}
.block {
	margin: 0 16rpx 20rpx;
	border-radius: 16rpx;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}
.block--first {
	margin-top: 16rpx;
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
	flex-shrink: 0;
}
.entry-icon--green {
	background: #07c160;
}
.entry-icon--orange {
	background: #fa9d3b;
}
.section-head {
	display: flex;
	align-items: center;
	padding: 8rpx 28rpx 12rpx;
	gap: 8rpx;
}
.section-ico {
	flex-shrink: 0;
}
.section-label {
	font-size: 26rpx;
	color: #888888;
	font-weight: 500;
	flex: 1;
}
.section-count {
	font-size: 24rpx;
	color: #b2b2b2;
}
.section-hint {
	display: block;
	font-size: 22rpx;
	color: #b2b2b2;
	padding: 0 28rpx 12rpx;
}
.member-row {
	display: block;
}
.avatar-wrap {
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	margin-right: 8rpx;
}
.cell-title {
	font-size: 32rpx;
	color: #000000;
	font-weight: 400;
}
.role-text {
	font-size: 26rpx;
	color: #888888;
}
.actions {
	margin: 0 16rpx 20rpx;
	display: flex;
	flex-direction: column;
}
.actions :deep(.u-button) {
	box-shadow: 0 10rpx 20rpx rgba(0, 0, 0, 0.08);
}
.btn-invite-wrap :deep(.u-button) {
	box-shadow: 0 6rpx 14rpx rgba(7, 193, 96, 0.22);
}
.btn-leave-wrap :deep(.u-button) {
	box-shadow: 0 10rpx 20rpx rgba(238, 95, 95, 0.2);
}
</style>
