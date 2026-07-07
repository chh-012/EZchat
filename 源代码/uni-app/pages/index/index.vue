<template>
	<view />
</template>

<script>
/**
 * 兼容旧入口：统一进入「微信」会话列表
 */
export default {
	onLoad() {
		uni.reLaunch({ url: '/pages/chat/list' })
	}
}
</script>
