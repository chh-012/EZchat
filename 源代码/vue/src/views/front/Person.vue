<template>
  <el-card style="width: 50%;margin:20px auto">
    <el-form label-width="80px" size="small" ref="form" :model="form" :rules="rules">
      <el-upload
          action=""
          class="avatar-uploader"
          :http-request="handleUpload"
          :show-file-list="false"
          :before-upload="beforeAvatarUpload"
      >
        <img v-if="form.avatarUrl" :src="form.avatarUrl" class="avatar">
        <i v-else class="el-icon-plus avatar-uploader-icon"></i>
      </el-upload>

      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username"></el-input>
      </el-form-item>
      <el-form-item label="昵称">
        <el-input v-model="form.nickname"></el-input>
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email"></el-input>
      </el-form-item>
      <el-form-item label="电话">
        <el-input v-model="form.phone"></el-input>
      </el-form-item>
      <el-form-item label="地址">
        <el-input type="textarea" v-model="form.address" ></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script>

export default {
  name: "Person",
  data() {
    return {
      // 表单数据
      form: {},
      // 当前用户信息
      user: localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : {},
      // 表单校验
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
        ],
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData(){
      this.request.get(`/user/${this.user.id}`).then(res => {
        this.form = res.data
      })
    },
    // 表单提交
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) return
        this.request.put("/user", this.form).then(res => {
          if (res.code === 200) {
            this.$message.success("保存成功")

            // 触发父级更新User的方法
            this.$emit("refreshUser")

            // 更新浏览器存储的用户信息
            this.request.get(`/user/${this.user.id}`).then(res => {
              res.data.token = JSON.parse(localStorage.getItem("user")).token
              res.data.menus = JSON.parse(localStorage.getItem("user")).menus
              localStorage.setItem("user", JSON.stringify(res.data))
            })
          } else {
            this.$message.error(res.msg)
          }
        })
      })
    },
    // 文件上传前的验证
    beforeAvatarUpload(file) {
      const isJPG = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif'
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isJPG) {
        this.$message.error('上传头像图片只能是 JPG/PNG/GIF 格式!')
        return false
      }
      if (!isLt2M) {
        this.$message.error('上传头像图片大小不能超过 2MB!')
        return false
      }
      return true
    },

    // 文件上传
    handleUpload(options) {
      const formData = new FormData()
      formData.append('file', options.file)

      this.request.post('/file/upload', formData).then(res => {
        if (res.code === 200) {
          this.form.avatarUrl = res.data
          this.$message.success('头像上传成功!')
        } else {
          this.$message.error('上传失败')
        }
      }).catch(error => {
        console.error('上传失败:', error)
        this.$message.error('上传失败，请重试')
      })
    }
  }
}
</script>

<style>
.avatar-uploader {
  text-align: center;
  padding-bottom: 10px;
}
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}
.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 138px;
  height: 138px;
  line-height: 138px;
  text-align: center;
}
.avatar {
  width: 138px;
  height: 138px;
  display: block;
}
</style>
