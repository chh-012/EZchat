<template>
  <div class="wrapper">
    <div class="login-container">
      <el-card class="login-card" shadow="always">
        <div slot="header" class="login-header">
          <div class="logo-wrapper">
            <i class="el-icon-star-on logo-icon"></i>
          </div>
          <h2 class="login-title">登录</h2>
          <p class="login-subtitle">欢迎回来</p>
        </div>
        <el-form :model="user" :rules="rules" ref="userForm" label-width="0">
          <el-form-item prop="username">
            <el-input
                placeholder="请输入账号"
                size="medium"
                prefix-icon="el-icon-user-solid"
                v-model="user.username"
                class="login-input">
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
                placeholder="请输入密码"
                size="medium"
                prefix-icon="el-icon-lock"
                show-password
                v-model="user.password"
                class="login-input"
                @keyup.enter.native="login">
            </el-input>
          </el-form-item>
          <el-form-item style="margin: 30px 0; text-align: center">
            <el-button
                type="primary"
                style="width: 45%"
                size="medium"
                icon="el-icon-right"
                autocomplete="off"
                @click="login">
              登录
            </el-button>
            <el-button
                type="success"
                style="width: 45%"
                size="medium"
                icon="el-icon-user"
                autocomplete="off"
                @click="$router.push('/register')">
              注册
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script>
import {setRoutes,resetRouter} from "@/router";
import imgUrl from "../assets/imgs/login.png";


export default {
  name: "Login",

  data() {
    return {
      user: {},
      //表单校验
      rules: {
        username: [
          {required: true, message: '请输入用户名', trigger: 'blur'},
          {min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur'}
        ],
        password: [
          {required: true, message: '请输入密码', trigger: 'blur'},
          {min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur'}
        ],
      },
      imgUrl:imgUrl
    }
  },
  methods: {
    login() {
      this.$refs['userForm'].validate((valid) => {
        if (valid) {  // 表单校验合法
          this.request.post("/user/login", this.user).then(res => {
            if (res.code === 200) {
              if (res.data.role === 'ROLE_USER') {
                this.$message.warning("当前账号为普通用户，请前往小程序端登录")
                localStorage.removeItem("user")
                localStorage.removeItem("menus")
                return
              } else {
                localStorage.setItem("user", JSON.stringify(res.data))  // 存储用户信息到浏览器
                localStorage.setItem("menus", JSON.stringify(res.data.menus))  // 存储用户信息到浏览器
                // 动态设置当前用户的路由
                resetRouter()
                setRoutes()
                this.$message.success("登录成功")
                this.$router.push("/back")
              }
            } else {
              this.$message.error(res.msg)
            }
          })
        }
      });
    }
  }
}
</script>

<style scoped>
.wrapper {
  position: fixed;
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.login-container {
  width: 100%;
  max-width: 420px;
  padding: 20px;
}

.login-card {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.login-card >>> .el-card__body {
  padding: 30px 40px;
}

.login-header {
  text-align: center;
  padding: 5px 0 10px;
}

.logo-wrapper {
  margin-bottom: 8px;
}

.logo-icon {
  font-size: 48px;
  color: #64b5f6;
  display: inline-block;
}

.login-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px 0;
  letter-spacing: 1px;
}

.login-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
  letter-spacing: 0.5px;
}

.login-input {
  width: 100%;
}

.login-input >>> .el-input__inner {
  height: 44px;
  line-height: 44px;
  border-radius: 6px;
  padding-left: 50px;
}

.login-input >>> .el-input__inner:focus {
  border-color: #64b5f6;
}

.login-input >>> .el-input__prefix {
  left: 12px;
}

.login-input >>> .el-input__prefix .el-input__icon {
  font-size: 18px;
  color: #909399;
}

.login-card >>> .el-form-item {
  margin-bottom: 22px;
}

.login-card >>> .el-button {
  font-weight: 500;
  letter-spacing: 1px;
  border-radius: 6px;
}

.login-card >>> .el-button--primary {
  background: linear-gradient(135deg, #64b5f6 0%, #42a5f5 100%);
  border: none;
}

.login-card >>> .el-button--primary:hover {
  background: linear-gradient(135deg, #42a5f5 0%, #2196f3 100%);
}

.login-card >>> .el-button--success {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
}

.login-card >>> .el-button--success:hover {
  background: linear-gradient(135deg, #5daf34 0%, #73c855 100%);
}

.login-card >>> .el-card__header {
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-bottom: 1px solid #ebeef5;
  padding: 20px 40px 15px;
}

/* 响应式设计 */
@media screen and (max-width: 480px) {
  .login-container {
    padding: 10px;
  }

  .login-card >>> .el-card__body {
    padding: 25px 30px;
  }

  .login-card >>> .el-card__header {
    padding: 15px 30px 10px;
  }

  .logo-icon {
    font-size: 40px;
  }

  .login-title {
    font-size: 18px;
  }

  .login-subtitle {
    font-size: 13px;
  }
}
</style>
