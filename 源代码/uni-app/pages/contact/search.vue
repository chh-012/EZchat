<template>
	<view class="page">
		<view class="search-bar">
			<u-search
				v-model="keyword"
				placeholder="账号 / 昵称"
				shape="round"
				bg-color="#ffffff"
				:height="36"
				:inputStyle="{ fontSize: '15px' }"
				:show-action="keywordTrimmed.length > 0"
				action-text="取消"
				@custom="onCancel"
				@search="onSearch"
			/>
		</view>

		<view class="block" v-if="users.length > 0">
			<u-cell-group :border="false">
				<u-cell
					v-for="(u, idx) in users"
					:key="u.id"
					size="large"
					:border="idx < users.length - 1"
				>
					<view slot="icon" class="avatar-wrap">
						<u-avatar
							:src="u.avatarUrl || ''"
							size="48"
							:text="u.avatarUrl ? '' : avatarText(u)"
							:fontSize="18"
							:randomBgColor="!u.avatarUrl"
						/>
					</view>
					<text slot="title" class="cell-title">{{ u.nickname || u.username }}</text>
					<text slot="label" class="cell-label">账号 {{ u.username }}</text>
					<view slot="value" class="cell-btn" @click.stop>
						<u-button
							size="small"
							type="success"
							color="#07c160"
							shape="circle"
							text="添加"
							:custom-style="{ paddingLeft: '28rpx', paddingRight: '28rpx' }"
							@click="add(u)"
						/>
					</view>
				</u-cell>
			</u-cell-group>
		</view>

		<view v-if="searched && users.length === 0" class="empty-wrap">
			<u-empty mode="search" text="未找到用户" iconColor="#cdcdcd" textColor="#b2b2b2" :marginTop="48" />
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			keyword: '',
			users: [],
			searched: false
		}
	},
	computed: {
		keywordTrimmed() {
			return (this.keyword || '').trim()
		}
	},
	methods: {
		avatarText(u) {
			const n = (u && (u.nickname || u.username)) || ''
			return n.slice(0, 1).toUpperCase() || '?'
		},
		onCancel() {
			this.keyword = ''
			this.users = []
			this.searched = false
		},
		async onSearch() {
			if (!this.keywordTrimmed) return
			this.searched = true
			try {
				const res = await this.$http.get('/friend/search', { keyword: this.keywordTrimmed })
				this.users = res.data || []
			} catch (e) {
				this.users = []
			}
		},
		async add(u) {
			try {
				await this.$http.post('/friend/request', { toUserId: u.id })
				uni.showToast({ title: '已发送申请', icon: 'success' })
			} catch (e) {}
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: #ededed;
	padding-bottom: 32rpx;
}
.search-bar {
	padding: 16rpx 16rpx 12rpx;
	background: #ededed;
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
	align-items: center;
}
.block :deep(.u-line) {
	margin-left: 112rpx !important;
}
.avatar-wrap {
	display: flex;
	align-items: center;
	justify-content: center;
}
.cell-title {
	font-size: 32rpx;
	color: #000000;
	font-weight: 500;
}
.cell-label {
	font-size: 26rpx;
	color: #888888;
	margin-top: 6rpx;
}
.cell-btn {
	display: flex;
	align-items: center;
	justify-content: flex-end;
	flex-shrink: 0;
}
.cell-btn :deep(.u-button) {
	box-shadow: 0 6rpx 14rpx rgba(7, 193, 96, 0.22);
}
.empty-wrap {
	padding: 40rpx 24rpx;
}
</style>
