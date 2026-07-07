<template>
  <div>
    <!--    头部导航栏-->
    <div class="header-navbar">
      <!-- Logo区域 -->
      <div class="logo-section" @click="$router.push('/front/home')">
        <i class="el-icon-star-on logo-icon"></i>
        <span class="logo-text">MyProject</span>
      </div>

      <!-- 导航菜单区域 -->
      <div class="menu-section">
        <el-menu
            :default-active="$route.path"
            class="nav-menu"
            mode="horizontal"
            router
            text-color="#666"
            active-text-color="#409EFF">
          <el-menu-item index="/front/home">
            <i class="el-icon-s-home"></i>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/front/pet">
            <i class="el-icon-document"></i>
            <span>待开发</span>
          </el-menu-item>
        </el-menu>
      </div>

      <!-- 用户操作区域 -->
      <div class="user-section">
        <div v-if="!user.username" class="auth-buttons">
          <el-button type="text" icon="el-icon-user" @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" icon="el-icon-user-solid" @click="$router.push('/register')">注册</el-button>
        </div>
        <div v-else class="user-info">
          <el-dropdown trigger="hover" @command="handleCommand">
            <div class="user-dropdown-trigger">
              <el-avatar :src="user.avatarUrl || ''" :size="36" class="user-avatar">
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
              <el-dropdown-item command="logout">
                <i class="el-icon-switch-button"></i>
                <span>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-container">
      <div class="content-wrapper">
        <router-view @refreshUser="loadData" />
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Front",
  data() {
    return {
      user: localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : {}
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.request.get(`/user/${this.user.id}`).then(res => {
        this.user = res.data
      })
    },
    logout() {
      this.$store.commit("logout")
      this.$message.success("退出成功")
    },
    handleCommand(command) {
      if (command === 'logout') {
        this.logout()
      } else if (command === 'password') {
        this.$router.push('/front/password')
      } else if (command === 'person') {
        this.$router.push('/front/person')
      }
    }
  }
}
</script>

<style scoped>
/* 导航栏容器 */
.header-navbar {
  display: flex;
  align-items: center;
  height: 64px;
  background: #ffffff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 1000;
}

/* Logo区域 */
.logo-section {
  display: flex;
  align-items: center;
  width: 240px;
  padding-left: 10px;
  cursor: pointer;
  transition: all 0.3s;
  white-space: nowrap;
}

.logo-section:hover {
  opacity: 0.8;
}

.logo-icon {
  font-size: 32px;
  color: #409EFF;
  margin-right: 8px;
  display: flex;
  align-items: center;
  line-height: 1;
}

.logo-text {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  letter-spacing: 1px;
  white-space: nowrap;
  display: flex;
  align-items: center;
  line-height: 1;
}

/* 菜单区域 */
.menu-section {
  flex: 1;
  display: flex;
  justify-content: center;
}

.nav-menu {
  border-bottom: none;
  background: transparent !important;
}

.nav-menu .el-menu-item {
  height: 64px;
  line-height: 64px;
  padding: 0 22px;
  font-size: 15px;
  color: #606266;
  transition: all 0.25s ease;
  border-bottom: none;
  position: relative;
  background-color: transparent !important;
}

.nav-menu .el-menu-item i {
  margin-right: 6px;
  font-size: 16px;
}

.nav-menu .el-menu-item::after {
  content: '';
  position: absolute;
  left: 16px;
  right: 16px;
  bottom: 10px;
  height: 2px;
  background: transparent;
  border-radius: 999px;
  transition: background-color 0.25s ease, transform 0.25s ease;
  transform: scaleX(0.3);
  transform-origin: center;
}

.nav-menu .el-menu-item:hover {
  color: #409EFF;
  background-color: transparent;
}

.nav-menu .el-menu-item:hover::after {
  background-color: rgba(64, 158, 255, 0.25);
  transform: scaleX(1);
}

.nav-menu .el-menu-item.is-active {
  color: #303133;
  background-color: transparent !important;
}

.nav-menu .el-menu-item.is-active::after {
  background-color: #409EFF;
  transform: scaleX(1);
}

.nav-menu .el-menu-item:focus {
  background-color: transparent !important;
}

.nav-menu .el-menu-item:active {
  background-color: transparent !important;
}

/* 用户操作区域 */
.user-section {
  width: 240px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.auth-buttons {
  display: flex;
  align-items: center;
  gap: 12px;
}

.auth-buttons .el-button {
  padding: 8px 16px;
  font-size: 14px;
}

.auth-buttons .el-button--text {
  color: #606266;
}

.auth-buttons .el-button--text:hover {
  color: #409EFF;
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
  padding: 8px 12px;
  border-radius: 20px;
  transition: all 0.3s;
}

.user-dropdown-trigger:hover {
  background-color: rgba(64, 158, 255, 0.08);
}

.user-avatar {
  margin-right: 8px;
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
  font-size: 14px;
  color: #303133;
  margin-right: 6px;
  max-width: 80px;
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
  padding: 12px 20px;
  font-size: 14px;
  transition: all 0.3s;
}

.user-dropdown-menu .el-dropdown-menu__item i {
  margin-right: 8px;
  font-size: 16px;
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

/* 主内容区域样式 */
.main-container {
  min-height: calc(100vh - 64px);
  background: #f5f7fa;
  padding: 20px 0;
}

.content-wrapper {
  width: 1200px;
  margin: 0 auto;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 30px;
  min-height: 500px;
  transition: all 0.3s ease;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .content-wrapper {
    width: 95%;
    padding: 20px;
  }

  .logo-section {
    width: 160px;
  }

  .logo-text {
    font-size: 20px;
  }

  .nav-menu .el-menu-item {
    padding: 0 16px;
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .header-navbar {
    padding: 0 10px;
  }

  .logo-section {
    width: 120px;
  }

  .logo-icon {
    font-size: 24px;
  }

  .logo-text {
    font-size: 18px;
  }

  .nav-menu .el-menu-item span {
    display: none;
  }

  .nav-menu .el-menu-item {
    padding: 0 12px;
  }

  .user-name {
    display: none;
  }
}
</style>
