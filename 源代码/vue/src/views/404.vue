<template>
  <div >

    <el-card style="width: 600px; margin:150px auto ">
      <b style="margin:10px auto">不好意思,页面走丢了哦~</b>

      <br>
      <br>
      <br>
      <br>
      <br>
      <br>
      <br>
      <el-button style="color: #9D2A2A;font-size: large;margin:10px auto 5px" @click="goBack">点击返回</el-button>

    </el-card>

  </div>
</template>

<script>
export default {
  name: "NotFound",
  methods: {
    goBack() {
      // 检查用户是否登录
      const user = localStorage.getItem("user");
      if (user) {
        try {
          const userData = JSON.parse(user);
          // 根据用户角色返回到对应页面
          if (userData.role === 'ROLE_USER') {
            this.$router.push("/front/home");
          } else {
            this.$router.push("/back");
          }
        } catch (e) {
          // 解析失败，返回登录页
          this.$router.push("/login");
        }
      } else {
        // 未登录，返回登录页
        this.$router.push("/login");
      }
    }
  }
}
</script>

<style scoped>


</style>
