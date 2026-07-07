<template>
  <div>
    <div style="margin: 10px 0">
      <el-input style="width: 200px" placeholder="请输入名称" suffix-icon="el-icon-search" v-model="searchForm.name"></el-input>
      <el-button class="ml-10" type="primary" @click="handleSearch">搜索</el-button>
      <el-button class="ml-10" type="warning" @click="handleReset">重置</el-button>
    </div>

    <div style="margin: 10px 0">
      <el-button type="primary" @click="handleAdd">新增 </el-button>
      <el-button class="ml-10" type="danger" @click="handleDeleteBatch">批量删除 </el-button>
    </div>

    <el-table :data="tableData" border stripe :header-cell-class-name="'headerBg'"  @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="名称"></el-table-column>
      <el-table-column prop="flag" label="唯一标识"></el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column label="操作"  width="280" align="center">
        <template slot-scope="scope">
          <el-button type="info" @click="handleSetRoleMenu(scope.row)">分配菜单</el-button>
          <el-button type="success" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="padding: 10px 0">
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

    <el-dialog title="角色信息" :visible.sync="dialogVisible" width="30%" @close="handleDialogClose">
      <el-form label-width="80px" size="small" :model="form" :rules="rules" ref="form">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="唯一标识">
          <el-input v-model="form.flag" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="菜单分配" :visible.sync="menuDialogVis" width="30%">
      <el-tree
          :props="props"
          :data="menuData"
          show-checkbox
          node-key="id"
          ref="tree"
          :default-expanded-keys="expends"
          :default-checked-keys="checks">
         <span class="custom-tree-node" slot-scope="{ node, data }">
            <span><i :class="data.icon"></i> {{ data.name }}</span>
         </span>
      </el-tree>
      <div slot="footer" class="dialog-footer">
        <el-button @click="menuDialogVis = false">取 消</el-button>
        <el-button type="primary" @click="setRoleMenu">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "Role",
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
        name: "",
      },

      // 对话框
      dialogVisible: false,
      isEdit: false,

      // 表单数据
      form: {},

      roles: [],

      // 表单验证规则
      rules: {
        name: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
        ]
      },

      menuDialogVis: false,
      menuData: [],
      props: {
        label: 'name',
      },
      expends: [],
      checks: [],
      roleId: 0,
      roleFlag: '',
      ids: []
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.request.get("/role/page", {
        params: {
          currentPage: this.pagination.currentPage,
          pageSize: this.pagination.pageSize,
          name: this.searchForm.name,
        }
      }).then(res => {
        this.tableData = res.data.records
        this.pagination.total = res.data.total
      })

      this.request.get("/menu/ids").then(res => {
        this.ids = res.data
      })

    },
    // 提交表单
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) return
        // 根据isEdit标志决定使用POST还是PUT请求
        const request = this.isEdit
            ? this.request.put("/role", this.form)
            : this.request.post("/role", this.form)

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
    handleAdd() {
      this.isEdit = false
      this.form = {}
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEdit = true
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm("确定要删除吗?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then( () => {
        this.request.delete(`/role/${row.id}`).then(res => {
          if (res.code === 200) {
            this.$message.success("删除成功")
            this.loadData()
          } else {
            this.$message.error("删除失败")
          }
        })
      }).catch( () => {})
    },
    handleSelectionChange(val) {
      this.multipleSelection = val
    },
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
        let ids = this.multipleSelection.map(v => v.id)
        this.request.delete("/role/batch", {data: ids}).then(res => {
          if (res.code === 200) {
            this.$message.success("批量删除成功")
            this.loadData()
          } else {
            this.$message.error("批量删除失败")
          }
        })
      }).catch( () => {} )
    },
    handleSearch(){
      this.pagination.currentPage = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm.name = ""
      this.pagination.currentPage = 1
      this.pagination.pageSize = 10
      this.loadData()
    },
    handleSizeChange(pageSize) {
      this.pagination.pageSize = pageSize
      this.pagination.currentPage = 1
      this.loadData()
    },
    handleCurrentChange(currentPage) {
      this.pagination.currentPage = currentPage
      this.loadData()
    },
    handleDialogClose() {
      this.$refs.form.resetFields()
    },
    async handleSetRoleMenu(row) {
      this.roleId = row.id
      this.roleFlag = row.flag
      // 请求菜单数据

      let menuResult = await this.request.get("/menu")
      this.menuData = menuResult.data
      // 把后台返回的菜单数据处理成id数组（一级）
      this.expends = this.menuData.map(v => v.id)


      let roleMenuResult = await this.request.get(`/roleMenu/${this.roleId}`)
      this.checks = roleMenuResult.data
      this.menuDialogVis = true
      this.ids.forEach(id => {
        if (!this.checks.includes(id)) {
          // 可能会报错：Uncaught (in promise) TypeError: Cannot read properties of undefined (reading 'setChecked')
          this.$nextTick(() => {
            this.$refs.tree.setChecked(id, false)
          })
        }
      })
    },
    setRoleMenu() {
      this.request.post(`/roleMenu/${this.roleId}`, this.$refs.tree.getCheckedKeys()).then(res => {
        if (res.code === 200) {
          this.$message.success("绑定成功")
          this.menuDialogVis = false

          // 操作管理员角色后需要重新登录
          if (this.roleFlag === 'ROLE_ADMIN') {
            this.$store.commit("logout")
          }
        } else {
          this.$message.error(res.msg)
        }
      })
    }
  }
}
</script>


<style>
.headerBg {
  background: #eee!important;
}
</style>
