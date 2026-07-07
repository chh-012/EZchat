<template>
  <div style="line-height: 60px; display: flex; align-items: center">
    <div style="flex: 1;">
      <span :class="collapseBtnClass" style="cursor: pointer; font-size: 18px" @click="collapse"></span>

      <el-breadcrumb separator="/" style="display: inline-block; margin-left: 10px">
        <el-breadcrumb-item :to="'/'">首页</el-breadcrumb-item>
        <el-breadcrumb-item>{{ currentPathName }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <el-dropdown trigger="hover" @command="handleCommand" class="user-dropdown">
      <div class="user-dropdown-trigger">
        <el-avatar :src="user.avatarUrl || ''" :size="32" class="user-avatar">
          <i class="el-icon-user-solid"></i>
        </el-avatar>
        <span class="user-name">{{ user.nickname }}</span>
        <i class="el-icon-arrow-down"></i>
      </div>
      <el-dropdown-menu slot="dropdown" class="user-dropdown-menu">
        <el-dropdown-item command="password">
          <i class="el-icon-edit-outline"></i>
          <span>修改密码</span>
        </el-dropdown-item>
        <el-dropdown-item command="person">
          <i class="el-icon-user"></i>
          <span>个人信息</span>
        </el-dropdown-item>
        <el-dropdown-item command="front">
          <i class="el-icon-s-home"></i>
          <span>前台页面</span>
        </el-dropdown-item>
        <el-dropdown-item command="logout">
          <i class="el-icon-switch-button"></i>
          <span>退出登录</span>
        </el-dropdown-item>
      </el-dropdown-menu>
    </el-dropdown>
  </div>
</template>

<script>
export default {
  name: "Header",
  props: {
    collapseBtnClass: String,
    user: Object
  },
  computed: {
    currentPathName () {
      return this.$store.state.currentPathName;　　//需要监听的数据
    }
  },
  data() {
    return {

    }
  },
  methods: {
    collapse() {
      // this.$parent.$parent.$parent.$parent.collapse()  // 通过4个 $parent 找到父组件，从而调用其折叠方法
      this.$emit("asideCollapse")
    },
    logout() {
      this.$store.commit("logout")
      this.$message.success("退出成功")
    },
    handleCommand(command) {
      if (command === 'logout') {
        this.logout()
      } else if (command === 'password') {
        this.$router.push('/back/password')
      } else if (command === 'person') {
        this.$router.push('/back/person')
      } else if (command === 'front') {
        this.$router.push('/front/home')
      }
    }
  }
}
</script>

<style scoped>
/* 用户下拉框容器 */
.user-dropdown {
  margin-right: 20px;
}

/* 用户信息下拉 */
.user-info {
  display: flex;
  align-items: center;
}

.user-dropdown-trigger {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 16px;
  transition: all 0.3s;
  height: 44px;
}

.user-dropdown-trigger:hover {
  background-color: rgba(64, 158, 255, 0.08);
}

.user-avatar {
  margin-right: 6px;
  border: 2px solid #E4E7ED;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar i {
  line-height: 1;
}

.user-dropdown-trigger:hover .user-avatar {
  border-color: #409EFF;
}

.user-name {
  font-size: 13px;
  color: #303133;
  margin-right: 5px;
  max-width: 90px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-dropdown-trigger .el-icon-arrow-down {
  font-size: 12px;
  color: #909399;
  transition: transform 0.3s;
}

.user-dropdown-trigger:hover .el-icon-arrow-down {
  color: #409EFF;
}

/* 下拉菜单样式 */
.user-dropdown-menu {
  margin-top: 8px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.user-dropdown-menu .el-dropdown-menu__item {
  padding: 10px 18px;
  font-size: 13px;
  transition: all 0.3s;
  line-height: 1.5;
}

.user-dropdown-menu .el-dropdown-menu__item i {
  margin-right: 7px;
  font-size: 15px;
  color: #909399;
}

.user-dropdown-menu .el-dropdown-menu__item:hover {
  background-color: rgba(64, 158, 255, 0.08);
  color: #409EFF;
}

.user-dropdown-menu .el-dropdown-menu__item:hover i {
  color: #409EFF;
}

.user-dropdown-menu .el-dropdown-menu__item--divided {
  border-top: 1px solid #EBEEF5;
  margin-top: 4px;
}
</style>
