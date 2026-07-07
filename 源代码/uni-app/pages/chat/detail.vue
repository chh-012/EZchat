<template>
	<view class="chat-page">
		<!-- scroll-view 在小程序内需显式高度，用 windowHeight - 底部栏 动态计算 -->
		<scroll-view
			scroll-y
			class="msg-scroll"
			:style="{ height: scrollH + 'px' }"
			:scroll-into-view="scrollToId"
			scroll-with-animation
			:enable-back-to-top="true"
		>
			<view
				v-for="m in messages"
				:key="m.id"
				:id="'msg-' + m.id"
				class="msg-row"
				:class="{ self: isSelf(m), highlight: 'msg-' + m.id === highlightId }"
			>
				<u-avatar :src="avatarOf(m)" size="40" @click="openProfile(m)" />
				<view class="bubble-wrap">
					<view
						class="bubble"
						:class="{ self: isSelf(m) }"
						@longpress="onLongMsg(m)"
					>
						<text v-if="m.recalled === 1" class="recalled">已撤回</text>
						<view v-else-if="m.msgType === 'TEXT'" class="text-bubble">
							<text
								v-for="(seg, si) in atSegments(m.content)"
								:key="si"
								:class="{ 'text-at': seg.at, 'text-at-self': seg.at && isSelf(m) }"
							>{{ seg.t }}</text>
						</view>
						<image
							v-else-if="m.msgType === 'IMAGE'"
							class="img"
							:src="m.mediaUrl"
							mode="widthFix"
							@click.stop="preview(m.mediaUrl)"
						/>
						<!-- #ifdef MP -->
						<view
							v-else-if="m.msgType === 'VIDEO'"
							class="vid-card"
							@click.stop="openVideoPreview(m.mediaUrl)"
						>
							<!-- MP 端用 video 展示首帧封面，避免 poster 为空/加载失败导致空白 -->
							<video
								class="vid-inline"
								:src="m.mediaUrl"
								:poster="videoPoster(m) || undefined"
								:controls="false"
								:muted="true"
								:autoplay="false"
								:loop="false"
								preload="metadata"
								object-fit="cover"
								:enable-progress-gesture="false"
								:show-play-btn="false"
								:show-center-play-btn="false"
								:show-fullscreen-btn="false"
								:show-progress="false"
							/>
							<view class="vid-mask">
								<u-icon name="play-right" color="#ffffff" size="44" />
								<text class="vid-mask-txt">播放</text>
							</view>
						</view>
						<!-- #endif -->
						<!-- #ifndef MP -->
						<view
							v-else-if="m.msgType === 'VIDEO'"
							class="vid-card"
							@click.stop="openVideoPreview(m.mediaUrl)"
						>
							<video
								class="vid-inline"
								:src="m.mediaUrl"
								:poster="videoPoster(m) || undefined"
								:controls="false"
								:muted="true"
								:autoplay="false"
								:loop="false"
								preload="metadata"
								object-fit="cover"
								playsinline
								webkit-playsinline
								:enable-progress-gesture="false"
								:show-center-play-btn="false"
								:show-play-btn="false"
								:show-progress="false"
								:show-fullscreen-btn="false"
							/>
							<view class="vid-mask vid-mask--lite">
								<u-icon name="play-right" color="#ffffff" size="44" />
								<text class="vid-mask-txt">全屏播放</text>
							</view>
						</view>
						<!-- #endif -->
						<view v-else-if="m.msgType === 'FILE'" class="file" @click.stop="openFile(m.mediaUrl)">
							<u-icon name="folder" size="22" />
							<text class="fn">{{ m.fileName || '文件' }}</text>
						</view>
					</view>
					<view v-if="m.quoteMessage" class="quote" @click.stop="jumpToQuote(m)">
						<text class="quote-t">{{ quoteBrief(m.quoteMessage) }}</text>
					</view>
					<view v-if="atMeHint(m)" class="at-hint">有人@我</view>
					<text class="msg-time">{{ formatMsgTime(m) }}</text>
				</view>
			</view>
		</scroll-view>

		<!-- 仿微信：输入区固定在屏幕底部（含安全区） -->
		<view class="footer-safe" id="footer-safe">
			<view v-if="quoteTarget" class="quote-bar">
				<text class="quote-txt">引用：{{ quoteBrief(quoteTarget) }}</text>
				<u-icon name="close" size="18" @click="quoteTarget = null" />
			</view>

			<view class="input-bar">
				<view class="btn-plus" @click="showMore = !showMore">
					<u-icon name="plus-circle" size="32" color="#666" />
				</view>
				<!-- 使用 textarea 单行模式，小程序上比 input 更易控制高度与可见性 -->
				<textarea
					class="ipt"
					v-model="text"
					:cursor-spacing="24"
					:auto-height="true"
					:show-confirm-bar="false"
					maxlength="2000"
					confirm-type="send"
					placeholder="发送消息"
					placeholder-class="ipt-ph"
					@input="onTextInput"
					@confirm="sendText"
				/>
				<view class="send-btn" @click="sendText">发送</view>
			</view>

			<view v-if="showMore" class="more-panel">
				<view class="more-item" @click="pickImage"><u-icon name="photo" size="28" /><text>图片</text></view>
				<view class="more-item" @click="pickVideo"><u-icon name="play-right" size="28" /><text>视频</text></view>
				<view class="more-item" @click="pickFile"><u-icon name="folder" size="28" /><text>文件</text></view>
				<view v-if="mode === 'group'" class="more-item" @click="openAt"><u-icon name="account" size="28" /><text>@某人</text></view>
				<view v-if="mode === 'group'" class="more-item" @click="goGroup"><u-icon name="setting" size="28" /><text>群管理</text></view>
			</view>
		</view>

		<u-popup
			:show="atShow"
			mode="bottom"
			:round="16"
			:closeable="true"
			closeIconPos="top-right"
			:safeAreaInsetBottom="true"
			:overlayOpacity="0.45"
			@close="closeAtPanel"
		>
			<view class="at-panel">
				<view class="at-panel-head">
					<u--text text="选择提醒的人" size="17" bold color="#181818" align="center" />
				</view>
				<u-search
					v-if="mode === 'group'"
					v-model="atSearch"
					placeholder="搜索群成员"
					shape="round"
					bgColor="#ededed"
					:showAction="false"
					:clearabled="true"
					:margin="'0 24rpx 20rpx'"
					height="36"
				/>
				<scroll-view scroll-y class="at-scroll" :show-scrollbar="false">
					<view v-if="canAtAll || filteredAtMembers.length" class="at-list-card">
						<u-cell-group :border="false">
							<u-cell
								v-if="canAtAll"
								size="large"
								center
								clickable
								:border="filteredAtMembers.length > 0"
								@click="pickAtAll"
							>
								<view slot="icon" class="at-cell-icon">
									<view class="at-all-badge">@</view>
								</view>
								<view slot="title" class="at-cell-title-wrap">
									<u--text text="所有人" size="16" color="#181818" />
								</view>
							</u-cell>
							<u-cell
								v-for="(mem, idx) in filteredAtMembers"
								:key="mem.userId"
								size="large"
								center
								clickable
								:border="idx < filteredAtMembers.length - 1"
								@click="pickAt(mem)"
							>
								<view slot="icon" class="at-cell-icon">
									<u-avatar
										:src="memberAvatarSrc(mem)"
										size="44"
										:text="avatarHasUrl(mem) ? '' : atAvatarText(mem)"
										:fontSize="18"
										:randomBgColor="!avatarHasUrl(mem)"
										mode="aspectFill"
									/>
								</view>
								<view slot="title" class="at-cell-title-wrap">
									<u--text :text="memberDisplayName(mem)" size="16" color="#181818" />
								</view>
							</u-cell>
						</u-cell-group>
					</view>
					<view v-else class="at-empty-wrap">
						<u-empty mode="list" text="未找到成员" iconColor="#dcdcdc" textColor="#b2b2b2" />
					</view>
				</scroll-view>
			</view>
		</u-popup>

		<!-- 小程序：不要用 u-popup 包 video —— u-popup 内容区有 @tap.stop，会吃掉原生进度条/滑动手势 -->
		<!-- #ifdef MP -->
		<view v-if="videoPreviewUrl" class="mp-video-fs">
			<view class="mp-video-fs__header">
				<text class="mp-video-fs__close" @tap="closeVideoPreview">关闭</text>
			</view>
			<video
				:key="videoPreviewUrl"
				class="mp-video-fs__vid"
				:src="videoPreviewUrl"
				controls
				object-fit="contain"
				:enable-progress-gesture="true"
				:vslide-gesture="true"
				:show-progress="true"
				:show-play-btn="true"
				:show-center-play-btn="true"
				:show-fullscreen-btn="true"
			/>
		</view>
		<!-- #endif -->
		<!-- #ifndef MP -->
		<u-popup
			:show="!!videoPreviewUrl"
			mode="center"
			:closeOnClickOverlay="true"
			:closeable="true"
			closeIconPos="top-right"
			:round="16"
			:zoom="false"
			bgColor="transparent"
			:overlayOpacity="0.88"
			:zIndex="10080"
			@close="closeVideoPreview"
		>
			<view class="video-popup-inner">
				<video
					v-if="videoPreviewUrl"
					:key="videoPreviewUrl"
					class="video-full"
					:src="videoPreviewUrl"
					controls
					object-fit="contain"
					:enable-progress-gesture="true"
				/>
			</view>
		</u-popup>
		<!-- #endif -->
	</view>
</template>

<script>
import { getUser } from '@/utils/storage'
import { sendWs, onChatMessage } from '@/utils/socket'
import { httpRequestUpload } from '@/utils/upload'
import { BASE_URL } from '@/utils/config'

export default {
	data() {
		return {
			mode: 'private',
			otherUserId: null,
			groupId: null,
			title: '',
			messages: [],
			text: '',
			page: 1,
			scrollToId: '',
			showMore: false,
			quoteTarget: null,
			atShow: false,
			members: [],
			atIds: [],
			offMsg: null,
			meId: null,
			highlightId: '',
			/** 消息列表滚动区域高度（px） */
			scrollH: 400,
			/** 全屏预览视频（u-popup）；列表内小程序用封面、H5 用无控件 video */
			videoPreviewUrl: '',
			atSearch: '',
			/** 已发出撤回、尚未收到 RECALL_OK/ERROR 的消息 id（可多条） */
			pendingRecallIds: []
		}
	},
	computed: {
		filteredAtMembers() {
			const q = (this.atSearch || '').trim().toLowerCase()
			return this.members.filter((m) => {
				if (m.userId === this.meId) return false
				if (!q) return true
				const nick = ((m.user && m.user.nickname) || '').toLowerCase()
				const uname = ((m.user && m.user.username) || '').toLowerCase()
				return nick.includes(q) || uname.includes(q)
			})
		},
		/** 群主、管理员可 @所有人（与后端 role 一致：1 管理员 2 群主） */
		canAtAll() {
			if (this.mode !== 'group') return false
			const me = this.members.find((x) => x.userId === this.meId)
			if (!me) return false
			const r = Number(me.role)
			return r === 1 || r === 2
		}
	},
	onLoad(q) {
		this.mode = q.mode || 'private'
		this.otherUserId = q.otherUserId ? parseInt(q.otherUserId, 10) : null
		this.groupId = q.groupId ? parseInt(q.groupId, 10) : null
		this.title = decodeURIComponent(q.name || '聊天')
		uni.setNavigationBarTitle({ title: this.title })
		const u = getUser()
		this.meId = u && u.id
	},
	onReady() {
		this.$nextTick(() => this.updateScrollHeight())
	},
	onShow() {
		this.loadHistory(true)
		if (this.mode === 'group' && this.groupId) {
			this.loadMembers()
		}
		this.$nextTick(() => this.updateScrollHeight())
		this.offMsg = onChatMessage((payload) => {
			if (payload.event === 'MESSAGE' && payload.payload) {
				const m = payload.payload
				if (this.matchMsg(m)) {
					const exists = this.messages.some((x) => x.id === m.id)
					if (!exists) {
						this.messages.push(m)
						this.$nextTick(() => this.scrollBottom())
					}
				}
			}
			if (payload.event === 'RECALLED' && payload.payload) {
				const mid = payload.payload.messageId
				const hit = this.messages.find((x) => x.id === mid)
				if (hit) hit.recalled = 1
			}
			if (payload.event === 'RECALL_OK') {
				const rid =
					payload.payload != null ? Number(payload.payload) : NaN
				if (!Number.isNaN(rid)) {
					const i = this.pendingRecallIds.indexOf(rid)
					if (i >= 0) {
						this.pendingRecallIds.splice(i, 1)
						uni.showToast({ title: '已撤回', icon: 'success' })
					}
				}
			}
			if (payload.event === 'ERROR' && this.pendingRecallIds.length > 0) {
				uni.showToast({
					title: (payload.msg && String(payload.msg)) || '撤回失败',
					icon: 'none'
				})
				this.pendingRecallIds = []
			}
		})
	},
	onUnload() {
		if (this.offMsg) this.offMsg()
		this.videoPreviewUrl = ''
	},
	watch: {
		showMore() {
			this.$nextTick(() => this.updateScrollHeight())
		},
		quoteTarget() {
			this.$nextTick(() => this.updateScrollHeight())
		}
	},
	methods: {
		/** 正文里 @昵称 分段，@ 段高亮（仿微信） */
		atSegments(content) {
			if (!content) return [{ t: '', at: false }]
			const parts = []
			const re = /@([^\s@]+)/g
			let last = 0
			let m
			while ((m = re.exec(content)) !== null) {
				if (m.index > last) parts.push({ t: content.slice(last, m.index), at: false })
				parts.push({ t: '@' + m[1], at: true })
				last = re.lastIndex
			}
			if (last < content.length) parts.push({ t: content.slice(last), at: false })
			return parts.length ? parts : [{ t: content, at: false }]
		},
		/** 仅当别人发的消息里 @ 到我时提示（含 @所有人） */
		atMeHint(m) {
			if (!m.atUserIds || this.isSelf(m)) return false
			const ids = String(m.atUserIds)
				.split(',')
				.map((x) => parseInt(x.trim(), 10))
				.filter((n) => !Number.isNaN(n))
			const myId = Number(this.meId)
			return ids.some((id) => Number(id) === myId)
		},
		memberDisplayName(mem) {
			if (!mem) return ''
			if (mem.user) return mem.user.nickname || mem.user.username || String(mem.userId)
			return String(mem.userId)
		},
		/** 与通讯录一致：相对路径头像补全为可访问的完整 URL，否则 u-avatar 不显示图 */
		memberAvatarSrc(mem) {
			const u = mem && mem.user
			if (!u) return ''
			const raw = (u.avatarUrl || u.avatar_url || '').trim()
			if (!raw) return ''
			if (/^https?:\/\//i.test(raw)) return raw
			const path = raw.startsWith('/') ? raw : '/' + raw
			return String(BASE_URL).replace(/\/$/, '') + path
		},
		avatarHasUrl(mem) {
			const u = mem && mem.user
			if (!u) return false
			return !!String(u.avatarUrl || u.avatar_url || '').trim()
		},
		atAvatarText(mem) {
			const t = this.memberDisplayName(mem)
			return (t && t.slice(0, 1).toUpperCase()) || '?'
		},
		onTextInput(e) {
			if (this.mode !== 'group') return
			const v = (e.detail && e.detail.value) != null ? e.detail.value : this.text
			if (v.endsWith('@')) {
				this.atSearch = ''
				this.atShow = true
				this.showMore = false
			}
		},
		closeAtPanel() {
			this.atShow = false
			this.atSearch = ''
		},
		/** 根据底部栏实际高度计算滚动区，避免输入条悬在中间、消息区撑不开 */
		updateScrollHeight() {
			const sys = uni.getSystemInfoSync()
			const wh = sys.windowHeight
			const safeBottom = (sys.safeAreaInsets && sys.safeAreaInsets.bottom) || 0
			const query = uni.createSelectorQuery().in(this)
			query
				.select('#footer-safe')
				.boundingClientRect((rect) => {
					// 固定底栏时，rect.top 即消息区可用高度（从屏顶到输入框顶）
					if (rect && rect.height > 0) {
						this.scrollH = Math.max(220, rect.top)
					} else {
						const rpx = sys.windowWidth / 750
						const guess = (this.showMore ? 420 : 160) * rpx + safeBottom
						this.scrollH = Math.max(220, wh - guess)
					}
				})
				.exec()
			setTimeout(() => {
				const q2 = uni.createSelectorQuery().in(this)
				q2.select('#footer-safe').boundingClientRect((rect) => {
					if (rect && rect.height > 0) {
						this.scrollH = Math.max(220, rect.top)
					}
				}).exec()
			}, 100)
		},
		goGroup() {
			this.showMore = false
			uni.navigateTo({ url: `/pages/group/detail?id=${this.groupId}` })
		},
		matchMsg(m) {
			if (this.mode === 'private') {
				const me = this.meId
				const o = this.otherUserId
				return (
					m.category === 'PRIVATE' &&
					((m.fromUserId === me && m.toUserId === o) || (m.fromUserId === o && m.toUserId === me))
				)
			}
			return m.category === 'GROUP' && m.groupId === this.groupId
		},
		isSelf(m) {
			return m.fromUserId === this.meId
		},
		avatarOf(m) {
			if (m.fromUser && m.fromUser.avatarUrl) return m.fromUser.avatarUrl
			return ''
		},
		openProfile(m) {
			if (!m.fromUserId) return
			uni.navigateTo({ url: `/pages/user/profile?id=${m.fromUserId}` })
		},
		quoteBrief(q) {
			if (!q) return ''
			if (q.recalled === 1) return '[已撤回]'
			if (q.msgType === 'IMAGE') return '[图片]'
			if (q.msgType === 'VIDEO') return '[视频]'
			if (q.msgType === 'FILE') return '[文件]'
			return (q.content || '').slice(0, 40)
		},
		/** 仿微信：每条消息下方展示时间（含日期与上午/下午/凌晨等） */
		formatMsgTime(m) {
			if (!m || !m.createTime) return ''
			const d = new Date(String(m.createTime).replace(/-/g, '/'))
			if (isNaN(d.getTime())) return ''
			const pad = (n) => String(n).padStart(2, '0')
			const H = d.getHours()
			const Mi = d.getMinutes()
			let ap = ''
			let hh = 0
			if (H < 6) {
				ap = '凌晨'
				hh = H === 0 ? 12 : H
			} else if (H < 12) {
				ap = '上午'
				hh = H
			} else if (H === 12) {
				ap = '下午'
				hh = 12
			} else {
				ap = '下午'
				hh = H - 12
			}
			const clock = `${ap} ${pad(hh)}:${pad(Mi)}`
			const now = new Date()
			const y = d.getFullYear()
			const mo = d.getMonth() + 1
			const day = d.getDate()
			const today0 = new Date(now.getFullYear(), now.getMonth(), now.getDate())
			const msg0 = new Date(y, d.getMonth(), day)
			const diffDay = Math.round((today0 - msg0) / 86400000)
			if (diffDay === 0) return clock
			if (diffDay === 1) return `昨天 ${clock}`
			if (diffDay === 2) return `前天 ${clock}`
			if (y === now.getFullYear()) return `${mo}月${day}日 ${clock}`
			return `${y}年${mo}月${day}日 ${clock}`
		},
		async loadHistory(reset) {
			if (reset) {
				this.page = 1
				this.messages = []
			}
			try {
				let res
				if (this.mode === 'private') {
					res = await this.$http.get('/chat/private/history', {
						otherUserId: this.otherUserId,
						currentPage: this.page,
						pageSize: 30
					})
				} else {
					res = await this.$http.get('/chat/group/history', {
						groupId: this.groupId,
						currentPage: this.page,
						pageSize: 30
					})
				}
				const records = (res.data.records || []).slice().reverse()
				this.messages = reset ? records : records.concat(this.messages)
				this.$nextTick(() => this.scrollBottom())
			} catch (e) {}
		},
		scrollBottom() {
			const last = this.messages[this.messages.length - 1]
			if (last) this.scrollToId = 'msg-' + last.id
		},
		sendText() {
			const t = (this.text || '').trim()
			if (!t) return
			const base = {
				action: 'SEND',
				msgType: 'TEXT',
				content: t,
				quoteMessageId: this.quoteTarget ? this.quoteTarget.id : null,
				atUserIds: this.atIds && this.atIds.length ? this.atIds : null
			}
			if (this.mode === 'private') {
				Object.assign(base, { category: 'PRIVATE', toUserId: this.otherUserId })
			} else {
				Object.assign(base, { category: 'GROUP', groupId: this.groupId })
			}
			sendWs(base)
			this.text = ''
			this.quoteTarget = null
			this.atIds = []
			this.showMore = false
		},
		async pickImage() {
			this.showMore = false
			const choose = await new Promise((resolve) => {
				uni.chooseImage({ count: 1, success: (r) => resolve(r.tempFilePaths[0]), fail: () => resolve(null) })
			})
			if (!choose) return
			uni.showLoading({ title: '上传中' })
			try {
				const url = await httpRequestUpload({ filePath: choose })
				this.sendMedia('IMAGE', url)
			} finally {
				uni.hideLoading()
			}
		},
		async pickVideo() {
			this.showMore = false
			const choose = await new Promise((resolve) => {
				uni.chooseVideo({
					sourceType: ['album', 'camera'],
					success: (r) =>
						resolve({
							path: r.tempFilePath,
							name: r.name || 'video.mp4',
							thumbPath: r.thumbTempFilePath || ''
						}),
					fail: () => resolve(null)
				})
			})
			if (!choose) return
			uni.showLoading({ title: '上传中' })
			try {
				let mediaContent = ''
				if (choose.thumbPath) {
					try {
						const posterUrl = await httpRequestUpload({ filePath: choose.thumbPath })
						mediaContent = JSON.stringify({ poster: posterUrl })
					} catch (e1) {
						/* 略缩图上传失败仍发视频 */
					}
				}
				const url = await httpRequestUpload({ filePath: choose.path })
				this.sendMedia('VIDEO', url, choose.name, null, mediaContent)
			} finally {
				uni.hideLoading()
			}
		},
		pickFile() {
			this.showMore = false
			// #ifdef MP-WEIXIN
			wx.chooseMessageFile({
				count: 1,
				type: 'file',
				success: async (r) => {
					const f = r.tempFiles[0]
					uni.showLoading({ title: '上传中' })
					try {
						const url = await httpRequestUpload({ filePath: f.path })
						this.sendMedia('FILE', url, f.name, f.size)
					} finally {
						uni.hideLoading()
					}
				}
			})
			// #endif
			// #ifndef MP-WEIXIN
			uni.chooseFile({
				count: 1,
				success: async (r) => {
					const f = r.tempFiles[0]
					uni.showLoading({ title: '上传中' })
					try {
						const url = await httpRequestUpload({ filePath: f.path })
						this.sendMedia('FILE', url, f.name, f.size)
					} finally {
						uni.hideLoading()
					}
				}
			})
			// #endif
		},
		sendMedia(msgType, mediaUrl, fileName, fileSize, mediaContent) {
			const base = {
				action: 'SEND',
				msgType,
				content: mediaContent != null && mediaContent !== '' ? mediaContent : '',
				mediaUrl,
				fileName: fileName || null,
				fileSize: fileSize || null,
				quoteMessageId: this.quoteTarget ? this.quoteTarget.id : null
			}
			if (this.mode === 'private') {
				Object.assign(base, { category: 'PRIVATE', toUserId: this.otherUserId })
			} else {
				Object.assign(base, { category: 'GROUP', groupId: this.groupId })
			}
			sendWs(base)
			this.quoteTarget = null
		},
		preview(url) {
			uni.previewImage({ urls: [url] })
		},
		/** VIDEO 消息的封面：content 存 {"poster":"url"}（选视频时上传缩略图） */
		videoPoster(m) {
			if (!m || m.msgType !== 'VIDEO' || !m.content) return ''
			const s = String(m.content).trim()
			if (!s.startsWith('{')) return ''
			try {
				const o = JSON.parse(s)
				return (o && o.poster) || ''
			} catch (e) {
				return ''
			}
		},
		openVideoPreview(url) {
			if (!url) return
			this.videoPreviewUrl = url
		},
		closeVideoPreview() {
			this.videoPreviewUrl = ''
		},
		openFile(url) {
			uni.showToast({ title: '请复制链接在浏览器打开', icon: 'none' })
		},
		onLongMsg(m) {
			if (m.recalled === 1) return
			const itemList = ['引用']
			if (this.isSelf(m)) itemList.unshift('撤回')
			uni.showActionSheet({
				itemList,
				success: (res) => {
					const picked = itemList[res.tapIndex]
					if (picked === '撤回') {
						const ok = sendWs({ action: 'RECALL', messageId: m.id })
						if (ok) {
							this.pendingRecallIds.push(m.id)
						} else {
							uni.showToast({ title: '连接异常，无法撤回', icon: 'none' })
						}
					}
					if (picked === '引用') {
						this.quoteTarget = m
					}
				}
			})
		},
		tapQuote(m) {
			if (m.recalled === 1) return
			this.quoteTarget = m
		},
		async loadMembers() {
			try {
				const res = await this.$http.get(`/group/${this.groupId}/members`)
				this.members = res.data || []
			} catch (e) {
				this.members = []
			}
		},
		openAt() {
			this.atSearch = ''
			this.atShow = true
			this.showMore = false
		},
		pickAtAll() {
			let t = this.text || ''
			const tag = '@所有人 '
			if (t.endsWith('@')) {
				t = t.slice(0, -1) + tag
			} else {
				t = t + tag
			}
			this.text = t
			this.atIds = this.members.filter((m) => m.userId !== this.meId).map((m) => m.userId)
			this.closeAtPanel()
		},
		pickAt(mem) {
			const name = this.memberDisplayName(mem)
			let t = this.text || ''
			if (t.endsWith('@')) {
				t = t.slice(0, -1) + '@' + name + ' '
			} else {
				t = t + '@' + name + ' '
			}
			this.text = t
			if (!this.atIds.includes(mem.userId)) this.atIds.push(mem.userId)
			this.closeAtPanel()
		},
		jumpToQuote(m) {
			if (!m || !m.quoteMessage || !m.quoteMessage.id) return
			const id = 'msg-' + m.quoteMessage.id
			// 为了多次点击都能触发滚动，先清空再在 nextTick 中设置目标 ID
			this.scrollToId = ''
			this.$nextTick(() => {
				this.scrollToId = id
				this.highlightId = id
				setTimeout(() => {
					if (this.highlightId === id) {
						this.highlightId = ''
					}
				}, 600)
			})
		}
	}
}
</script>

<style lang="scss">
/* 页面级高度，保证聊天区从导航栏下铺满（小程序内有效） */
page {
	height: 100%;
	background: #ededed;
}
</style>

<style lang="scss" scoped>
.chat-page {
	position: relative;
	min-height: 100%;
	background: #ededed;
}
.msg-scroll {
	padding: 20rpx 20rpx 8rpx;
	box-sizing: border-box;
	width: 100%;
}
.msg-row {
	display: flex;
	align-items: flex-start;
	margin-bottom: 24rpx;
}
.msg-row.self {
	flex-direction: row-reverse;
}
.msg-row.highlight .bubble {
	box-shadow: 0 0 0 4rpx rgba(7, 193, 96, 0.35);
}
.bubble-wrap {
	max-width: 72%;
	margin: 0 16rpx;
	display: flex;
	flex-direction: column;
	align-items: flex-start;
}
.msg-row.self .bubble-wrap {
	align-items: flex-end;
}
.msg-time {
	display: block;
	font-size: 22rpx;
	color: #b2b2b2;
	margin-top: 10rpx;
	line-height: 1.3;
	max-width: 100%;
}
.bubble {
	padding: 14rpx 18rpx;
	border-radius: 16rpx;
	background: #fff;
	font-size: 30rpx;
	color: #000;
	word-break: break-all;
}
.text-bubble {
	display: inline;
}
/* 仿微信：对方气泡内 @ 为链接蓝；自己绿色气泡内 @ 为深绿 */
.text-at {
	color: #576b95;
}
.text-at-self {
	color: #0d5c2a;
}
.bubble.self {
	background: #95ec69;
}
.quote {
	padding: 10rpx 12rpx;
	background: #f2f2f2;
	border-radius: 12rpx;
	margin-top: 8rpx;
	font-size: 24rpx;
	color: #666;
}
.recalled {
	color: #999;
	font-size: 26rpx;
}
.img {
	max-width: 400rpx;
	border-radius: 8rpx;
}
/* 视频气泡：小程序仅封面+遮罩；H5 无控件 video + 遮罩；点按进 u-popup */
.vid-card {
	position: relative;
	width: 400rpx;
	max-width: 100%;
	height: 220rpx;
	border-radius: 12rpx;
	overflow: hidden;
	background: #111;
}
.vid-cover {
	display: block;
	width: 100%;
	height: 100%;
}
.vid-cover--ph {
	background: linear-gradient(145deg, #2a2a2a, #0d0d0d);
}
.vid-inline {
	display: block;
	width: 100%;
	height: 100%;
	pointer-events: none;
	vertical-align: top;
}
.vid-mask {
	position: absolute;
	left: 0;
	right: 0;
	top: 0;
	bottom: 0;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	background: rgba(0, 0, 0, 0.38);
	pointer-events: none;
}
.vid-mask--lite {
	background: rgba(0, 0, 0, 0.28);
}
.vid-mask-txt {
	margin-top: 10rpx;
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.95);
}
.video-popup-inner {
	width: 86vw;
	max-width: 640px;
}
.video-full {
	width: 100%;
	height: 72vh;
	min-height: 400rpx;
	max-height: 85vh;
	background: #000;
	border-radius: 12rpx;
}
/* 小程序全屏预览：仅用 fixed + 顶栏，避免任何 catch/stop 包住 video */
.mp-video-fs {
	position: fixed;
	left: 0;
	right: 0;
	top: 0;
	bottom: 0;
	z-index: 100000;
	background: #000;
	display: flex;
	flex-direction: column;
}
.mp-video-fs__header {
	flex-shrink: 0;
	padding: 16rpx 24rpx;
	padding-top: calc(16rpx + constant(safe-area-inset-top));
	padding-top: calc(16rpx + env(safe-area-inset-top));
	display: flex;
	justify-content: flex-end;
	align-items: center;
}
.mp-video-fs__close {
	color: #fff;
	font-size: 30rpx;
	padding: 12rpx 8rpx;
}
.mp-video-fs__vid {
	flex: 1;
	width: 100%;
	height: 0;
	min-height: 200px;
	background: #000;
}
.file {
	display: flex;
	align-items: center;
	gap: 12rpx;
}
.fn {
	font-size: 26rpx;
}
.at-hint {
	font-size: 22rpx;
	color: #fa5151;
	margin-top: 6rpx;
}
/* @ 选择面板：灰底 + 白卡片列表，贴近微信 */
.at-panel {
	background: #ededed;
	padding-top: 4rpx;
	padding-bottom: calc(12rpx + env(safe-area-inset-bottom));
	min-height: 42vh;
	box-sizing: border-box;
}
.at-panel-head {
	padding: 16rpx 88rpx 8rpx;
	text-align: center;
}
.at-scroll {
	height: 55vh;
	max-height: 60vh;
}
.at-list-card {
	margin: 0 16rpx 16rpx;
	border-radius: 12rpx;
	overflow: hidden;
	background: #fff;
	box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}
.at-list-card :deep(.u-line) {
	margin-left: 128rpx !important;
}
.at-cell-icon {
	display: flex;
	align-items: center;
	justify-content: flex-start;
	padding: 4rpx 0;
}
.at-cell-title-wrap {
	min-width: 0;
}
.at-all-badge {
	width: 88rpx;
	height: 88rpx;
	border-radius: 8rpx;
	background: #ededed;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 34rpx;
	font-weight: 600;
	color: #576b95;
	flex-shrink: 0;
}
.at-empty-wrap {
	padding: 72rpx 32rpx 48rpx;
}
/* 底部输入区：固定贴底，仿微信 */
.footer-safe {
	position: fixed;
	left: 0;
	right: 0;
	bottom: 0;
	z-index: 500;
	background: #ededed;
	padding-bottom: constant(safe-area-inset-bottom);
	padding-bottom: env(safe-area-inset-bottom);
	border-top: 1rpx solid #d6d6d6;
}
.quote-bar {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 12rpx 24rpx;
	background: #ebebeb;
	font-size: 24rpx;
	color: #666;
	border-bottom: 1rpx solid #dcdcdc;
}
.quote-txt {
	flex: 1;
	min-width: 0;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}
.input-bar {
	display: flex;
	align-items: flex-end;
	padding: 16rpx 20rpx 18rpx;
	background: #f7f7f7;
	gap: 16rpx;
}
.btn-plus {
	flex-shrink: 0;
	width: 64rpx;
	height: 64rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	padding-bottom: 4rpx;
}
.ipt {
	flex: 1;
	min-width: 0;
	min-height: 72rpx;
	max-height: 200rpx;
	padding: 16rpx 20rpx;
	line-height: 40rpx;
	font-size: 30rpx;
	color: #111;
	background: #fff;
	border-radius: 8rpx;
	box-sizing: border-box;
}
.ipt-ph {
	color: #b2b2b2;
}
.send-btn {
	flex-shrink: 0;
	padding: 0 22rpx;
	height: 64rpx;
	line-height: 64rpx;
	background: #07c160;
	color: #fff;
	border-radius: 8rpx;
	font-size: 28rpx;
	margin-bottom: 4rpx;
}
.more-panel {
	display: flex;
	flex-wrap: wrap;
	padding: 20rpx;
	background: #f7f7f7;
	border-top: 1rpx solid #e5e5e5;
}
.more-item {
	width: 25%;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 8rpx;
	font-size: 22rpx;
	color: #666;
	padding: 16rpx 0;
}
</style>
