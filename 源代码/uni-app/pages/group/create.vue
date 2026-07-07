<template>
	<view class="page">
		<view class="block">
			<view class="section-head">
				<text class="section-label">发起群聊</text>
				<text class="section-count">{{ checked.length }} 人</text>
			</view>

			<view class="name-wrap">
				<u--input v-model="name" placeholder="群名称" border="surround" :height="46" />
				<text class="tip">选择好友拉入群聊</text>
			</view>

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

			<view class="create-bar">
				<u-button
					type="success"
					color="#07c160"
					text="创建"
					@click="create"
				/>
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
			name: '',
			friends: [],
			checked: [],
			// 小程序下 label="" 易被转成 boolean，用显式空字符串
			checkboxEmptyLabel: ''
		}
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
			return this.checked.includes(n)
		},
		toggleRow(id) {
			if (!id && id !== 0) return
			const n = Number(id)
			const next = this.isChecked(n)
				? this.checked.filter((x) => x !== n)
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
		async create() {
			if (!this.name.trim()) {
				uni.showToast({ title: '请输入群名', icon: 'none' })
				return
			}
			if (this.checked.length === 0) {
				uni.showToast({ title: '请选择至少一位好友', icon: 'none' })
				return
			}
			try {
				await this.$http.post('/group', {
					name: this.name.trim(),
					memberIds: this.checked || []
				})
				uni.showToast({ title: '创建成功', icon: 'success' })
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
	margin: 0 16rpx 20rpx;
	border-radius: 16rpx;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
	padding-bottom: 24rpx;
}

.section-head {
	display: flex;
	align-items: baseline;
	padding: 18rpx 32rpx 12rpx;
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

.name-wrap {
	padding: 0 24rpx 0;
}
.tip {
	display: block;
	margin-top: 16rpx;
	color: #8e8e93;
	font-size: 24rpx;
}

.friend-list {
	margin-top: 10rpx;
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

/* 让 checkbox 只展示勾选图标（不显示文字label） */
:deep(.u-checkbox__label) {
	display: none;
}

/* 加深单元格间距、接近微信通讯录 */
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

.create-bar {
	padding: 22rpx 24rpx 0;
}

.bottom-space {
	height: 24rpx;
}
</style>
