<template>
  <div class="wrapper">
    <div class="register-container">
      <el-card class="register-card" shadow="always">
        <div slot="header" class="register-header">
          <div class="logo-wrapper">
            <i class="el-icon-user logo-icon"></i>
          </div>
          <h2 class="register-title">注册</h2>
          <p class="register-subtitle">创建新账户</p>
        </div>
        <el-form :model="user" :rules="rules" ref="userForm" label-width="0">
          <el-form-item prop="username">
            <el-input
                placeholder="请输入账号"
                size="medium"
                prefix-icon="el-icon-user-solid"
                v-model="user.username"
                class="register-input">
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
                placeholder="请输入密码"
                size="medium"
                prefix-icon="el-icon-lock"
                show-password
                v-model="user.password"
                class="register-input">
            </el-input>
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
                placeholder="请确认密码"
                size="medium"
                prefix-icon="el-icon-lock"
                show-password
                v-model="user.confirmPassword"
                class="register-input">
            </el-input>
          </el-form-item>
          <el-form-item prop="email">
            <el-input
                placeholder="请输入邮箱"
                size="medium"
                prefix-icon="el-icon-message"
                v-model="user.email"
                class="register-input">
            </el-input>
          </el-form-item>
          <el-form-item style="margin: 30px 0; text-align: center">
            <el-button
                type="primary"
                style="width: 45%"
                size="medium"
                icon="el-icon-user-solid"
                autocomplete="off"
                @click="register">
              注册
            </el-button>
            <el-button
                type="success"
                style="width: 45%"
                size="medium"
                icon="el-icon-back"
                autocomplete="off"
                @click="$router.push('/login')">
              返回登录
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script>

import imgUrl from "../assets/imgs/login.png";

export default {
  name: "Register",
  data() {
    return {
      user: {},
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
      },
      imgUrl:imgUrl
    }
  },
  methods: {
    register() {
      this.$refs['userForm'].validate((valid) => {
        if (valid) {  // 表单校验合法
          if (this.user.password !== this.user.confirmPassword) {
            this.$message.error("两次输入的密码不一致")
            return false
          }
          this.request.post("/user/register", this.user).then(res => {
            if(res.code === 200) {
              this.$message.success("注册成功")
              this.$router.push("/login")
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

.register-container {
  width: 100%;
  max-width: 420px;
  padding: 20px;
}

.register-card {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.register-card >>> .el-card__body {
  padding: 30px 40px;
}

.register-header {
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

.register-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px 0;
  letter-spacing: 1px;
}

.register-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
  letter-spacing: 0.5px;
}

.register-input {
  width: 100%;
}

.register-input >>> .el-input__inner {
  height: 44px;
  line-height: 44px;
  border-radius: 6px;
  padding-left: 50px;
}

.register-input >>> .el-input__inner:focus {
  border-color: #64b5f6;
}

.register-input >>> .el-input__prefix {
  left: 12px;
}

.register-input >>> .el-input__prefix .el-input__icon {
  font-size: 18px;
  color: #909399;
}

.register-card >>> .el-form-item {
  margin-bottom: 22px;
}

.register-card >>> .el-button {
  font-weight: 500;
  letter-spacing: 1px;
  border-radius: 6px;
}

.register-card >>> .el-button--primary {
  background: linear-gradient(135deg, #64b5f6 0%, #42a5f5 100%);
  border: none;
}

.register-card >>> .el-button--primary:hover {
  background: linear-gradient(135deg, #42a5f5 0%, #2196f3 100%);
}

.register-card >>> .el-button--success {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
}

.register-card >>> .el-button--success:hover {
  background: linear-gradient(135deg, #5daf34 0%, #73c855 100%);
}

.register-card >>> .el-card__header {
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-bottom: 1px solid #ebeef5;
  padding: 20px 40px 15px;
}

/* 响应式设计 */
@media screen and (max-width: 480px) {
  .register-container {
    padding: 10px;
  }

  .register-card >>> .el-card__body {
    padding: 25px 30px;
  }

  .register-card >>> .el-card__header {
    padding: 15px 30px 10px;
  }

  .logo-icon {
    font-size: 40px;
  }

  .register-title {
    font-size: 18px;
  }

  .register-subtitle {
    font-size: 13px;
  }
}
</style>
