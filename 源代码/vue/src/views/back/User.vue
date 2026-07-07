<template>
  <div>
    <div style="margin: 10px 0px">
      <el-input v-model="searchForm.username" style="width: 200px" placeholder="请输入名称" suffix-icon="el-icon-search" ></el-input>
      <el-input v-model="searchForm.email" style="width: 200px" placeholder="请输入邮箱" suffix-icon="el-icon-message" class="ml-10" ></el-input>
      <el-input v-model="searchForm.address" style="width: 200px" placeholder="请输入地址" suffix-icon="el-icon-position" class="ml-10" ></el-input>
      <el-select v-model="searchForm.status" style="width: 120px" placeholder="状态" class="ml-10"  clearable>
        <el-option label="启用" :value="1"></el-option>
        <el-option label="禁用" :value="0"></el-option>
      </el-select><!--清空后接受的值为""，后端使用Integer处理-->
      <el-button class="ml-10" type="primary" @click="handleSearch">搜索</el-button>
      <el-button class="ml-10" type="warning" @click="handleReset">重置</el-button>
    </div>

    <div style="margin: 10px 0">
      <el-button type="primary" @click="handleAdd">新增</el-button>
      <el-button type="danger" @click="handleDeleteBatch">批量删除</el-button>
      <el-upload :action="''" :show-file-list="false" accept="xlsx" :http-request="handleExcelImport" style="display: inline-block">
       <el-button type="primary" class="ml-10">导入</el-button>
      </el-upload>
      <el-button type="primary" @click="handleExcelExport" class="ml-10">导出</el-button>
    </div>

    <el-table :data="tableData" border stripe :header-cell-class-name="'headerBg'"  @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"></el-table-column><!--多选框-->
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="username" label="用户名" ></el-table-column>
      <el-table-column prop="role" label="角色" width="110">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.role === 'ROLE_ADMIN'" type="danger">管理员</el-tag>
          <el-tag v-else-if="scope.row.role === 'ROLE_SUPERVISOR'" type="success">社长</el-tag>
          <el-tag v-else type="info">用户</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="nickname" label="昵称"></el-table-column>
      <el-table-column prop="email" label="邮箱"></el-table-column>
      <el-table-column prop="phone" label="电话"></el-table-column>
      <el-table-column prop="address" label="地址"></el-table-column>
      <el-table-column prop="status" label="状态"align="center">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleStatusChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="操作"  width="200" align="center">
        <template slot-scope="scope">
          <el-button type="success" @click="handleEdit(scope.row)">编辑 </el-button>
          <el-button type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin: 10px 0">
      <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.currentPage"
          :page-sizes="[2, 5, 10, 20]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total">
      </el-pagination>
    </div>

    <!--修改/新增对话框。:model+rules+prop实现校验-->
    <el-dialog title="用户信息" :visible.sync="dialogVisible" width="30%" @close="handleDialogClose">
      <el-form ref="form" :model="form" :rules="rules" label-width="80px" size="small">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username"></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%" clearable>
            <el-option v-for="role in roles" :key="role.id" :label="role.name" :value="role.flag"></el-option>
          </el-select>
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
          <el-input v-model="form.address"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
          ></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "User",
  data() {
    return {
      // 表格数据
      tableData: [],
      multipleSelection: [],

      // 分页
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },

      // 搜索表单
      searchForm: {
        username: "",
        email: "",
        address: "",
        status: null,
      },

      // 对话框
      dialogVisible: false,
      isEdit: false,

      // 表单数据，默认启用状态
      form: {},

      roles: [],

      // 表单验证规则
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ]
      }

    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    //get/delete请求第二个参数为配置项{}。get写法：{param:XX}；delete写法：{data:XX}
    //put/post。第二个参数直接传入json即可
    //前端传递 → 后端接收：[1,2,3] -> List<Integer> ; {} -> Entity ; [{},{}] -> List<Entity> ; 单值 -> 包装类
    loadData() {
      const params = {
        currentPage: this.pagination.currentPage,
        pageSize: this.pagination.pageSize,
        username: this.searchForm.username,
        email: this.searchForm.email,
        address: this.searchForm.address,
        status: this.searchForm.status,
      }
      this.request.get("/user/page", { params }).then(res => { // params:params
        this.tableData = res.data.records
        this.pagination.total = res.data.total
      })
      this.request.get("/role").then(res => {
        this.roles = res.data
      })
    },
    // 分页大小变化
    handleSizeChange(pageSize) {
      this.pagination.pageSize = pageSize
      this.pagination.currentPage = 1
      this.loadData()
    },
    // 当前页变化
    handleCurrentChange(currentPage) {
      this.pagination.currentPage = currentPage
      this.loadData()
    },
    // 新增
    handleAdd() {
      this.isEdit = false;
      this.form = {
        status: 1,
      }
      this.dialogVisible = true
    },
    // 编辑
    handleEdit(row) {
      this.isEdit = true;
      this.form = { ...row } // 深拷贝
      this.dialogVisible = true
    },
    // 提交表单
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) return
        // 根据isEdit标志决定使用POST还是PUT请求
        const request = this.isEdit
          ? this.request.put("/user", this.form)
          : this.request.post("/user", this.form)

        request.then(res => {
          if (res.code === 200) {
            this.$message.success(this.isEdit ? "修改成功" : "新增成功")
            this.dialogVisible = false
            this.loadData()
          } else {
            this.$message.error(res.msg)
          }
        })
      })
    },
    // 删除
    handleDelete(row) {
      this.$confirm("确定要删除吗?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then( () => {
          this.request.delete(`/user/${row.id}`).then(res => {
            if (res.code === 200) {
              this.$message.success("删除成功")
              this.loadData()
            } else {
              this.$message.error("删除失败")
            }
          })
        }).catch(() => {}) //取消时
    },
    // 接收选中row的json数组:[{}, {}, {}]
    handleSelectionChange(val) {
      this.multipleSelection = val
    },
    // 批量删除
    handleDeleteBatch() {
      if (this.multipleSelection.length === 0) {
        this.$message.warning('请选择要删除的数据')
        return
      }
      this.$confirm("确定要批量删除选中的内容吗？", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then( () => {
        //.map:遍历数组的每一个元素，根据回调函数处理后，返回一个新数组（不修改原数组）。
        const ids = this.multipleSelection.map(row => row.id)  // [{}, {}, {}] => [1,2,3]
        this.request.delete("/user/batch", { data :  ids  }).then(res => {
          if (res.code === 200) {
            this.$message.success("批量删除成功")
            this.loadData()
          } else {
            this.$message.error("批量删除失败")
          }
        })
      }).catch(() => {}) //取消时
    },
    // 搜索
    handleSearch() {
      this.pagination.currentPage = 1 // 搜索时必须置currentPage为1
      this.loadData()
    },
    // 重置搜索
    handleReset() {
      this.searchForm.username = ""
      this.searchForm.email = ""
      this.searchForm.address = ""
      this.searchForm.status = null
      this.pagination.currentPage = 1
      this.pagination.pageSize = 10
      this.loadData()
    },
    // 对话框关闭，清除校验
    handleDialogClose() {
      this.$refs.form.resetFields()
    },
    // 状态切换
    handleStatusChange(row) {
      this.request.put(`/user/${row.id}/status`, row.status ).then(res => {
        if (res.code === 200) {
          this.$message.success("操作成功")
          this.loadData()
        } else {
          this.$message.error("操作失败")
          // 恢复原状态
          row.status = row.status === 1 ? 0 : 1
        }
      })
    },
    // 导出
    handleExcelExport() {
      this.request.get('/user/export', {
        responseType: 'blob'  // 告知Ajax将返回数据处理成blob而非json
      }).then(res => {
        this.$message.success("正在导出...")
        // 为后端传来的blob临时创建下载链接
        const url = window.URL.createObjectURL(new Blob([res]))
        const link = document.createElement('a')
        link.href = url
        link.download = '用户数据.xlsx' // 设置下载文件名或从请求头获取
        document.body.appendChild(link)
        link.click()
        // 清理
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
      }).catch(error => {
        console.error('导出失败:', error)
        this.$message.error('导出失败，请重试')
      })
    },
    // 导入
    handleExcelImport(options) {
      const formData = new FormData()
      formData.append('file', options.file)

      this.request.post('/user/import', formData).then(res => {
        if (res.code === 200) {
          this.$message.success(res.msg)
          this.loadData() // 刷新数据
        } else {
          this.$message.error('导入失败')
        }
      }).catch(error => {
        console.error('导入失败:', error)
        this.$message.error('导入失败，请重试')
      })
    },
  }
}
</script>


<style>
.headerBg {
  background: #eee !important;
}
</style>
