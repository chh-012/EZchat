<template>
	<view class="page">
		<!-- 顶部搜索：本地筛选好友 / 群聊；有内容时显示「取消」清空 -->
		<view class="search-bar">
			<u-search
				v-model="keyword"
				placeholder="搜索备注、昵称、账号、群名"
				shape="round"
				bg-color="#ffffff"
				:height="36"
				:inputStyle="{ fontSize: '15px' }"
				:show-action="isSearching"
				action-text="取消"
				@custom="clearSearch"
				@search="onSearchConfirm"
			/>
		</view>

		<!-- 功能入口（仅在未搜索时展示） -->
		<view class="block" v-if="!isSearching">
			<u-cell-group :border="false">
				<u-cell size="large" isLink clickable @click="goNewFriend">
					<view slot="icon" class="entry-icon entry-icon--orange">
						<u-icon name="man-add-fill" color="#ffffff" size="24" />
					</view>
					<text slot="title" class="cell-title">新的朋友</text>
				</u-cell>
				<u-cell size="large" isLink clickable @click="goSearch">
					<view slot="icon" class="entry-icon entry-icon--blue">
						<u-icon name="search" color="#ffffff" size="22" />
					</view>
					<text slot="title" class="cell-title">添加朋友</text>
				</u-cell>
				<u-cell size="large" isLink clickable :border="false" @click="goCreateGroup">
					<view slot="icon" class="entry-icon entry-icon--green">
						<u-icon name="account-fill" color="#ffffff" size="22" />
					</view>
					<text slot="title" class="cell-title">发起群聊</text>
				</u-cell>
			</u-cell-group>
		</view>

		<!-- 好友列表（搜索全无结果时整块隐藏，由下方白底空态承接） -->
		<template v-if="!showSearchEmpty">
		<view class="section-head">
			<text class="section-label">{{ isSearching ? '联系人' : '好友' }}</text>
			<text class="section-count">{{ isSearching ? filteredFriends.length : friends.length }}</text>
		</view>
		<view class="block" v-if="filteredFriends.length">
			<u-cell-group :border="false">
				<u-cell
					v-for="(f, idx) in filteredFriends"
					:key="f.id"
					size="large"
					isLink
					clickable
					:border="idx < filteredFriends.length - 1"
					@click="openFriend(f)"
				>
					<view slot="icon" class="avatar-wrap">
						<u-avatar
							:src="avatarOf(f)"
							size="48"
							:text="avatarOf(f) ? '' : avatarText(f)"
							:fontSize="18"
							:randomBgColor="!avatarOf(f)"
						/>
					</view>
					<text slot="title" class="cell-title">{{ displayName(f) }}</text>
				</u-cell>
			</u-cell-group>
		</view>
		<view v-else-if="!isSearching" class="empty-tip">
			<u-empty mode="list" text="暂无好友，去添加朋友吧" :marginTop="28" />
		</view>

		<!-- 群聊 -->
		<view class="section-head">
			<text class="section-label">群聊</text>
			<text class="section-count">{{ isSearching ? filteredGroups.length : groups.length }}</text>
		</view>
		<view class="block" v-if="filteredGroups.length">
			<u-cell-group :border="false">
				<u-cell
					v-for="(g, idx) in filteredGroups"
					:key="g.id"
					size="large"
					isLink
					clickable
					:border="idx < filteredGroups.length - 1"
					@click="openGroup(g)"
				>
					<view slot="icon" class="avatar-wrap">
						<u-avatar
							v-if="g.avatar"
							:src="g.avatar"
							size="48"
							shape="square"
						/>
						<view v-else class="group-fallback">
							<u-icon name="chat-fill" color="#ffffff" size="24" />
						</view>
					</view>
					<text slot="title" class="cell-title">{{ g.name }}</text>
				</u-cell>
			</u-cell-group>
		</view>
		<view v-else-if="!isSearching" class="empty-tip">
			<u-empty mode="message" text="暂无群聊" :marginTop="12" />
		</view>
		</template>

		<!-- 搜索无结果：圆角卡片 + 柔和图示 + u-tag 关键词 + 独立操作卡 -->
		<view v-if="showSearchEmpty" class="search-empty">
			<view class="search-empty-card">
				<view class="search-empty-hero">
					<view class="search-empty-icon-bg" aria-hidden="true">
						<view class="search-empty-icon-inner">
							<u-icon name="search" color="#8a9399" size="52" />
						</view>
					</view>
					<text class="search-empty-title">未找到相关联系人</text>
					<text class="search-empty-desc">已搜索本地好友与群聊，无匹配内容</text>
					<view v-if="keywordTrimmed" class="search-empty-tag-row">
						<u-tag
							plain
							shape="circle"
							size="mini"
							:text="keywordTagText"
							type="success"
							color="#06ae56"
							borderColor="rgba(7, 193, 96, 0.42)"
							bgColor="rgba(7, 193, 96, 0.08)"
						/>
					</view>
				</view>
				<view class="search-empty-cta">
					<u-cell-group :border="false">
						<u-cell
							size="large"
							isLink
							clickable
							:border="false"
							icon="search"
							title="搜索账号添加朋友"
							label="对方未在通讯录中时，可通过账号或手机号查找"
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

export default {
	data() {
		return {
			keyword: '',
			friends: [],
			groups: []
		}
	},
	computed: {
		/** 本地联系人/群聊均无匹配时展示微信式空态 */
		showSearchEmpty() {
			return (
				this.isSearching &&
				this.filteredFriends.length === 0 &&
				this.filteredGroups.length === 0
			)
		},
		keywordTrimmed() {
			return (this.keyword || '').trim()
		},
		keywordTagText() {
			const k = this.keywordTrimmed
			if (!k) return ''
			const t = k.length > 16 ? k.slice(0, 16) + '…' : k
			return `「${t}」`
		},
		/** 是否处于搜索（有非空白关键字） */
		isSearching() {
			return (this.keyword || '').trim().length > 0
		},
		/** 按关键字筛选好友（备注、昵称、账号） */
		filteredFriends() {
			const k = (this.keyword || '').trim().toLowerCase()
			if (!k) return this.friends
			return this.friends.filter((f) => this.friendMatch(f, k))
		},
		filteredGroups() {
			const k = (this.keyword || '').trim().toLowerCase()
			if (!k) return this.groups
			return this.groups.filter((g) => (g.name || '').toLowerCase().includes(k))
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
		/** 关键字是否命中该好友 */
		friendMatch(f, k) {
			const u = f.friendUser
			const name = (this.displayName(f) || '').toLowerCase()
			const remark = (f.remark || '').toLowerCase()
			const username = (u && u.username ? u.username : '').toLowerCase()
			const nickname = (u && u.nickname ? u.nickname : '').toLowerCase()
			return (
				name.includes(k) ||
				remark.includes(k) ||
				username.includes(k) ||
				nickname.includes(k)
			)
		},
		clearSearch() {
			this.keyword = ''
		},
		onSearchConfirm() {
			// 仅收起键盘，筛选已由 v-model 实时生效
		},
		async load() {
			try {
				const fr = await this.$http.get('/friend/list')
				this.friends = fr.data || []
			} catch (e) {
				this.friends = []
			}
			try {
				const gr = await this.$http.get('/group/list')
				this.groups = gr.data || []
			} catch (e) {
				this.groups = []
			}
		},
		displayName(f) {
			const u = f.friendUser
			return f.remark || (u && (u.nickname || u.username)) || '好友'
		},
		avatarOf(f) {
			const u = f.friendUser
			return (u && u.avatarUrl) || ''
		},
		/** 无头像时展示首字 */
		avatarText(f) {
			const n = this.displayName(f) || ''
			return n.slice(0, 1)
		},
		openFriend(f) {
			const u = f.friendUser
			if (!u) return
			uni.navigateTo({
				url: `/pages/user/profile?id=${u.id}`
			})
		},
		openGroup(g) {
			uni.navigateTo({
				url: `/pages/chat/detail?mode=group&groupId=${g.id}&name=${encodeURIComponent(g.name)}`
			})
		},
		goSearch() {
			uni.navigateTo({ url: '/pages/contact/search' })
		},
		goNewFriend() {
			uni.navigateTo({ url: '/pages/contact/new-friend' })
		},
		goCreateGroup() {
			uni.navigateTo({ url: '/pages/group/create' })
		}
	}
}
</script>

<style lang="scss" scoped>
/* 微信通讯录：浅灰底 + 白卡片分组 */
.page {
	min-height: 100vh;
	background: #ededed;
	box-sizing: border-box;
}

.search-bar {
	padding: 16rpx 24rpx 12rpx;
	background: #ededed;
}

.block {
	margin: 0 16rpx 20rpx;
	border-radius: 16rpx;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

/* 仿微信：左侧彩色小方格图标 */
.entry-icon {
	width: 52rpx;
	height: 52rpx;
	border-radius: 10rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	margin-right: 8rpx;
}
.entry-icon--orange {
	background: linear-gradient(145deg, #ffb24d 0%, #fa9d3b 100%);
}
.entry-icon--blue {
	background: linear-gradient(145deg, #6b9dff 0%, #3c9cff 100%);
}
.entry-icon--green {
	background: linear-gradient(145deg, #2fd67a 0%, #07c160 100%);
}

.avatar-wrap {
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	margin-right: 8rpx;
}
.group-fallback {
	width: 96rpx;
	height: 96rpx;
	border-radius: 8rpx;
	background: linear-gradient(145deg, #5ecf8c 0%, #07c160 100%);
	display: flex;
	align-items: center;
	justify-content: center;
}

.cell-title {
	font-size: 32rpx;
	color: #000;
	font-weight: 400;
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

.empty-tip {
	padding: 0 24rpx 8rpx;
}

/* 搜索无结果：浅灰底上的浮层白卡，层次更接近微信搜索 */
.search-empty {
	padding: 8rpx 20rpx 28rpx;
	box-sizing: border-box;
}
.search-empty-card {
	min-height: 50vh;
	background: #ffffff;
	border-radius: 24rpx;
	padding: 56rpx 0 40rpx;
	box-shadow: 0 6rpx 32rpx rgba(0, 0, 0, 0.06);
	box-sizing: border-box;
}
.search-empty-hero {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 0 40rpx;
}
.search-empty-icon-bg {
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
.search-empty-icon-inner {
	width: 108rpx;
	height: 108rpx;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.72);
	display: flex;
	align-items: center;
	justify-content: center;
	border: 1rpx solid rgba(255, 255, 255, 0.95);
}
.search-empty-title {
	font-size: 34rpx;
	font-weight: 600;
	color: #1a1a1a;
	letter-spacing: 0.5rpx;
	margin-bottom: 16rpx;
	text-align: center;
}
.search-empty-desc {
	font-size: 26rpx;
	color: #8e8e93;
	line-height: 1.55;
	text-align: center;
	max-width: 560rpx;
}
.search-empty-tag-row {
	margin-top: 28rpx;
	display: flex;
	justify-content: center;
	flex-wrap: wrap;
	gap: 12rpx;
}
.search-empty-cta {
	margin: 52rpx 28rpx 0;
	border-radius: 16rpx;
	overflow: hidden;
	background: #f7f8fa;
	border: 1rpx solid #ebebeb;
}

.bottom-space {
	height: 24rpx;
}

/* 加深单元格点击反馈、与微信接近的间距 */
.block :deep(.u-cell__body) {
	padding-top: 22rpx !important;
	padding-bottom: 22rpx !important;
}
.block :deep(.u-line) {
	margin-left: 112rpx !important;
}

.search-empty-cta :deep(.u-cell) {
	background: #f7f8fa;
}
.search-empty-cta :deep(.u-cell__body) {
	padding: 28rpx 28rpx 28rpx 24rpx !important;
	background: #f7f8fa;
}
.search-empty-cta :deep(.u-cell__body--large) {
	align-items: flex-start;
}
.search-empty-cta :deep(.u-cell__title-text) {
	font-size: 32rpx !important;
	font-weight: 500;
	color: #111111 !important;
}
.search-empty-cta :deep(.u-cell__label) {
	font-size: 25rpx !important;
	color: #8a8a8e !important;
	margin-top: 10rpx !important;
	line-height: 1.45 !important;
}
.search-empty-cta :deep(.u-cell__left-icon-wrap) {
	margin-top: 4rpx;
}
</style>
