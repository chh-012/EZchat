<template>
	<view class="page">
		<view v-if="loading" class="loading-wrap">
			<u-loading-icon mode="circle" size="28" color="#b2b2b2" />
			<u--text text="加载中" size="13" color="#b2b2b2" margin="12rpx 0 0 0" />
		</view>
		<view v-else class="feed">
			<view v-for="m in feedItems" :key="m.id" class="card">
				<view class="row">
					<u-avatar :src="(m.user && m.user.avatarUrl) || ''" size="44" @click="openUser(m.user)" />
					<view class="main">
						<u--text
							:text="(m.user && m.user.nickname) || '用户'"
							color="#576b95"
							size="15"
							bold
							@click="openUser(m.user)"
						/>
						<u--text
							v-if="m.content"
							:text="m.content"
							color="#181818"
							size="15"
							margin="8rpx 0 0 0"
							lineHeight="22"
						/>
						<view v-if="m.imgCount" class="album-wrap">
							<!-- 1张：模拟微信朋友圈单图区域 -->
							<view v-if="m.imgCount === 1" class="wx-album wx-album--1">
								<view class="wx-album__cell wx-album__cell--single" @tap.stop="previewAlbum(m, 0)">
									<image class="wx-album__img" :src="m.albumImgs[0]" mode="aspectFill" />
								</view>
							</view>
							<!-- 2张：左右两列 -->
							<view v-else-if="m.imgCount === 2" class="wx-album wx-album--2">
								<view
									v-for="(img, idx) in m.albumImgs"
									:key="img + '-' + idx"
									class="wx-album__cell"
									@tap.stop="previewAlbum(m, idx)"
								>
									<image class="wx-album__img" :src="img" mode="aspectFill" />
								</view>
							</view>
							<!-- 3张：左大右两张 -->
							<view v-else-if="m.imgCount === 3" class="wx-album wx-album--3">
								<view class="wx-album__left wx-album__cell" @tap.stop="previewAlbum(m, 0)">
									<image class="wx-album__img" :src="m.albumImgs[0]" mode="aspectFill" />
								</view>
								<view class="wx-album__right">
									<view class="wx-album__cell" @tap.stop="previewAlbum(m, 1)">
										<image class="wx-album__img" :src="m.albumImgs[1]" mode="aspectFill" />
									</view>
									<view class="wx-album__cell" @tap.stop="previewAlbum(m, 2)">
										<image class="wx-album__img" :src="m.albumImgs[2]" mode="aspectFill" />
									</view>
								</view>
							</view>
							<!-- 4-9张（以及>9张时的前9张+遮罩） -->
							<view v-else class="wx-album wx-album--grid">
								<view
									v-for="(img, idx) in m.albumImgs"
									:key="img + '-' + idx"
									class="wx-album__cell"
									@tap.stop="previewAlbum(m, idx)"
								>
									<image class="wx-album__img" :src="img" mode="aspectFill" />
									<view
										v-if="idx === 8 && m.imgCount > 9"
										class="wx-album__more"
									>
										+{{ m.imgCount - 9 }}
									</view>
								</view>
							</view>
						</view>
						<view class="meta">
							<u--text :text="m.createTime" size="12" color="#b2b2b2" />
							<view class="action-btns">
								<view class="action-dot" hover-class="action-dot--hover" :hover-stay-time="100" @click.stop="toggleLike(m)">
									<u-icon
										:name="m.liked ? 'heart-fill' : 'heart'"
										:color="m.liked ? '#fa5151' : '#8e8e8e'"
										size="19"
									/>
								</view>
								<view class="action-dot" hover-class="action-dot--hover" :hover-stay-time="100" @click.stop="openComment(m)">
									<u-icon name="chat-fill" color="#8e8e8e" size="19" />
								</view>
							</view>
						</view>
						<view
							v-if="(m.likeUsers || []).length || (m.comments || []).length"
							class="comments"
						>
							<view v-if="(m.likeUsers || []).length" class="like-row">
								<u-icon name="heart-fill" size="15" color="#576b95" class="like-heart" />
								<view class="like-list">
									<view
										v-for="lu in m.likeUsers"
										:key="lu.id"
										class="like-pair"
										@click.stop="openUser(lu)"
									>
										<u-avatar :src="lu.avatarUrl || ''" size="22" />
										<text class="like-nick">{{ lu.nickname || '用户' }}</text>
									</view>
								</view>
							</view>
							<u-line
								v-if="(m.likeUsers || []).length && (m.comments || []).length"
								margin="12rpx 0"
								color="#e5e5e5"
							/>
							<view v-for="c in (m.comments || [])" :key="c.id" class="c-row" @longpress="onLongComment(c, m)">
								<text class="c-t">
									<text class="cn">{{ (c.user && c.user.nickname) || '' }}</text>
									<text v-if="c.replyToUser"> 回复 {{ (c.replyToUser && c.replyToUser.nickname) || '' }}：</text>
									<text v-else>：</text>
									{{ c.content }}
								</text>
							</view>
						</view>
					</view>
				</view>
			</view>
			<view v-if="list.length === 0" class="empty-feed">
				<u-icon name="moments" size="58" color="#d0d0d0" />
				<u--text text="暂无动态" size="14" color="#b2b2b2" margin="20rpx 0 0 0" />
			</view>
		</view>
		<view class="fab" hover-class="fab--hover" :hover-stay-time="100" @click="goPublish">
			<u-icon name="camera-fill" color="#fff" size="26" />
		</view>
		<u-popup :show="commentShow" mode="bottom" @close="commentShow = false" round="16" :safeAreaInsetBottom="true">
			<view class="pop">
				<u--textarea v-model="commentText" placeholder="评论" border="surround" height="88" count />
				<u-gap height="16" />
				<u-button text="发送" type="success" color="#07c160" @click="sendComment" />
			</view>
		</u-popup>
	</view>
</template>

<script>
export default {
	data() {
		return {
			list: [],
			loading: true,
			commentShow: false,
			commentText: '',
			commentMoment: null,
			replyTo: null
		}
	},
	computed: {
		feedItems() {
			return this.list.map((m) => {
				const imgs = this.parseImgs(m.imagesJson)
				return {
					...m,
					imgs,
					imgCount: imgs.length,
					albumImgs: imgs.slice(0, 9)
				}
			})
		}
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
		previewAlbum(m, idx) {
			const urls = (m && m.imgs) || []
			if (!urls.length) return
			const current = urls[idx]
			if (!current) return
			uni.previewImage({
				current,
				urls
			})
		},
		async load() {
			this.loading = true
			try {
				const res = await this.$http.get('/moment/feed', { currentPage: 1, pageSize: 20 })
				this.list = res.data.records || []
			} catch (e) {
				this.list = []
			} finally {
				this.loading = false
			}
		},
		goPublish() {
			uni.navigateTo({ url: '/pages/moment/publish' })
		},
		openUser(u) {
			if (!u) return
			uni.navigateTo({ url: `/pages/user/profile?id=${u.id}` })
		},
		async toggleLike(m) {
			try {
				const res = await this.$http.post(`/moment/${m.id}/like`)
				const updated = res.data
				if (!updated || updated.id == null) return
				const idx = this.list.findIndex((x) => x.id === m.id)
				if (idx !== -1) {
					this.$set(this.list, idx, { ...this.list[idx], ...updated })
				}
			} catch (e) {}
		},
		openComment(m) {
			this.commentMoment = m
			this.commentText = ''
			this.replyTo = null
			this.commentShow = true
		},
		async sendComment() {
			if (!this.commentText.trim() || !this.commentMoment) return
			try {
				const res = await this.$http.post(`/moment/${this.commentMoment.id}/comment`, {
					content: this.commentText.trim(),
					replyToUserId: this.replyTo || null
				})
				const updated = res.data
				if (updated && updated.id != null) {
					const idx = this.list.findIndex((x) => x.id === this.commentMoment.id)
					if (idx !== -1) {
						this.$set(this.list, idx, { ...this.list[idx], ...updated })
					}
				}
				this.commentShow = false
				this.replyTo = null
			} catch (e) {}
		},
		onLongComment(c, m) {
			uni.showActionSheet({
				itemList: ['回复'],
				success: () => {
					this.commentMoment = m
					this.commentText = ''
					this.commentShow = true
					this.replyTo = c.user ? c.user.id : null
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
	position: relative;
}
.loading-wrap {
	min-height: 60vh;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
}
.feed {
	padding: 16rpx;
	padding-bottom: 220rpx;
	box-sizing: border-box;
}
.album-wrap {
	margin-top: 12rpx;
}
.wx-album {
	width: 100%;
}
.wx-album__cell {
	position: relative;
	overflow: hidden;
	border-radius: 10rpx;
	background: #f2f2f2;
}
.wx-album__cell::before {
	content: '';
	display: block;
	padding-top: 100%;
}
.wx-album__img {
	position: absolute;
	top: 0;
	left: 0;
	width: 100%;
	height: 100%;
}
.wx-album__cell--single::before {
	padding-top: 62.5%;
}
.wx-album__more {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.35);
	display: flex;
	align-items: center;
	justify-content: center;
	color: #fff;
	font-size: 34rpx;
	font-weight: 600;
}
.wx-album--2 {
	display: flex;
	align-items: flex-start;
}
.wx-album--2 .wx-album__cell {
	flex: 1;
}
.wx-album--2 .wx-album__cell + .wx-album__cell {
	margin-left: 6rpx;
}
.wx-album--3 {
	display: flex;
	align-items: flex-start;
}
.wx-album--3 .wx-album__left {
	flex: 2;
}
.wx-album--3 .wx-album__right {
	flex: 1;
	margin-left: 6rpx;
	display: flex;
	flex-direction: column;
}
.wx-album--3 .wx-album__right .wx-album__cell + .wx-album__cell {
	margin-top: 6rpx;
}
.wx-album--grid {
	display: flex;
	flex-wrap: wrap;
}
.wx-album--grid .wx-album__cell {
	width: calc((100% - 12rpx) / 3);
	margin-right: 6rpx;
	margin-bottom: 6rpx;
}
.wx-album--grid .wx-album__cell:nth-child(3n) {
	margin-right: 0;
}
.fab {
	position: fixed;
	right: 32rpx;
	bottom: 120rpx;
	width: 96rpx;
	height: 96rpx;
	border-radius: 12rpx;
	background: #1a1a1a;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 6rpx 18rpx rgba(0, 0, 0, 0.22);
}
.fab--hover {
	opacity: 0.88;
}
.empty-feed {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 80rpx 32rpx 120rpx;
}
.card {
	background: #fff;
	border-radius: 12rpx;
	padding: 20rpx;
	margin-bottom: 16rpx;
}
.row {
	display: flex;
	align-items: flex-start;
	gap: 16rpx;
}
.main {
	flex: 1;
	min-width: 0;
}
.meta {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-top: 14rpx;
}
.action-btns {
	display: flex;
	align-items: center;
	gap: 8rpx;
}
.action-dot {
	width: 56rpx;
	height: 44rpx;
	border-radius: 6rpx;
	background: #f0f0f0;
	display: flex;
	align-items: center;
	justify-content: center;
}
.action-dot--hover {
	background: #e4e4e4;
}
.like-row {
	display: flex;
	flex-direction: row;
	align-items: flex-start;
}
.like-heart {
	flex-shrink: 0;
	margin-top: 4rpx;
	margin-right: 8rpx;
}
.like-list {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 12rpx 20rpx;
}
.like-pair {
	display: flex;
	flex-direction: row;
	align-items: center;
	gap: 6rpx;
}
.like-nick {
	font-size: 24rpx;
	color: #576b95;
	max-width: 280rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}
.comments {
	margin-top: 12rpx;
	background: #f7f7f7;
	border-radius: 8rpx;
	padding: 12rpx;
}
.c-row {
	font-size: 26rpx;
	margin-bottom: 8rpx;
}
.cn {
	color: #576b95;
}
.pop {
	padding: 24rpx;
}
</style>
