<template>
	<view class="page">
		<view class="block">
			<view class="section-head">
				<u-icon name="man-add-fill" color="#07c160" size="18" class="section-ico" />
				<text class="section-label">邀请好友入群</text>
				<text class="section-count">已选 {{ checked.length }} 人</text>
			</view>

			<text class="tip">从好友列表中选择要发送邀请的成员</text>

			<view v-if="friends.length" class="friend-list">
				<u-checkbox-group
					v-model="checked"
					shape="circle"
					activeColor="#07c160"
					:size="20"
					placement="column"
					iconPlacement="right"
				>
					<u-cell-group :border="false">
						<u-cell
							v-for="(f, idx) in friends"
							:key="f.id"
							size="large"
							@click="toggleRow(f.friendUser && f.friendUser.id)"
							:border="idx < friends.length - 1"
						>
							<view slot="icon" class="avatar-wrap">
								<u-avatar
									:src="(f.friendUser && f.friendUser.avatarUrl) || ''"
									size="48"
									:text="(f.friendUser && f.friendUser.avatarUrl) ? '' : avatarTextOf(f)"
									:fontSize="18"
									:randomBgColor="!(f.friendUser && f.friendUser.avatarUrl)"
								/>
							</view>
							<text slot="title" class="cell-title">{{ labelOf(f) }}</text>
							<view slot="value" class="check-wrap" @click.stop>
								<u-checkbox
									v-if="f.friendUser && f.friendUser.id != null"
									:name="f.friendUser.id"
									:label="checkboxEmptyLabel"
								/>
							</view>
						</u-cell>
					</u-cell-group>
				</u-checkbox-group>
			</view>

			<view v-else class="empty-tip">
				<u-empty mode="list" text="暂无好友，先去添加朋友吧" :marginTop="28" />
			</view>

			<view class="submit-bar">
				<view class="btn-submit-wrap">
					<u-button
						type="success"
						color="#07c160"
						shape="circle"
						text="发送邀请"
						:custom-style="{ width: '100%' }"
						@click="submit"
					/>
				</view>
			</view>
		</view>

		<view class="bottom-space" />
	</view>
</template>

<script>
import { getUser } from '@/utils/storage'

export default {
	data() {
		return {
			groupId: null,
			friends: [],
			checked: [],
			checkboxEmptyLabel: ''
		}
	},
	onLoad(q) {
		this.groupId = parseInt(q.id, 10)
	},
	onShow() {
		if (!getUser()) {
			uni.reLaunch({ url: '/pages/login/login' })
			return
		}
		this.loadFriends()
	},
	methods: {
		labelOf(f) {
			const u = f.friendUser
			return f.remark || (u && (u.nickname || u.username)) || ''
		},
		avatarTextOf(f) {
			const n = this.labelOf(f) || ''
			return n.slice(0, 1)
		},
		isChecked(id) {
			const n = Number(id)
			return this.checked.some((x) => Number(x) === n)
		},
		toggleRow(id) {
			if (!id && id !== 0) return
			const n = Number(id)
			const next = this.isChecked(n)
				? this.checked.filter((x) => Number(x) !== n)
				: [...this.checked, n]
			this.checked = next
		},
		async loadFriends() {
			try {
				const res = await this.$http.get('/friend/list')
				this.friends = res.data || []
			} catch (e) {
				this.friends = []
			}
		},
		async submit() {
			const userIds = (this.checked || [])
				.map((x) => Number(x))
				.filter((id) => !Number.isNaN(id))
			if (!userIds.length) {
				uni.showToast({ title: '请选择好友', icon: 'none' })
				return
			}
			try {
				await this.$http.post(`/group/${this.groupId}/invite`, { userIds })
				uni.showToast({ title: '已邀请', icon: 'success' })
				setTimeout(() => uni.navigateBack(), 400)
			} catch (e) {}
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

.block {
	margin: 16rpx 16rpx 20rpx;
	border-radius: 16rpx;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
	padding-bottom: 24rpx;
}

.section-head {
	display: flex;
	align-items: center;
	padding: 18rpx 24rpx 12rpx;
	gap: 10rpx;
}
.section-ico {
	flex-shrink: 0;
}
.section-label {
	font-size: 28rpx;
	color: #181818;
	font-weight: 500;
	flex: 1;
}
.section-count {
	font-size: 24rpx;
	color: #07c160;
}

.tip {
	display: block;
	padding: 0 24rpx 8rpx;
	color: #8e8e93;
	font-size: 24rpx;
	line-height: 1.4;
}

.friend-list {
	margin-top: 8rpx;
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
	color: #000;
	font-weight: 400;
}

.check-wrap {
	display: flex;
	align-items: center;
	justify-content: flex-end;
	width: 120rpx;
}

:deep(.u-checkbox__label) {
	display: none;
}

.block :deep(.u-cell__body) {
	padding-top: 22rpx !important;
	padding-bottom: 22rpx !important;
}
.block :deep(.u-line) {
	margin-left: 112rpx !important;
}

.empty-tip {
	padding: 0 24rpx 8rpx;
}

.submit-bar {
	padding: 22rpx 24rpx 0;
}

.btn-submit-wrap :deep(.u-button) {
	box-shadow: 0 6rpx 14rpx rgba(7, 193, 96, 0.22);
}

.bottom-space {
	height: 24rpx;
}
</style>
