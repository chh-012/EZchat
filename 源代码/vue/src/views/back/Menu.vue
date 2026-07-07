<template>
  <div>
    <div style="margin: 10px 0">
      <el-input style="width: 200px" placeholder="请输入名称" suffix-icon="el-icon-search" v-model="searchForm.name"></el-input>
      <el-button class="ml-10" type="primary" @click="handleSearch">搜索</el-button>
      <el-button class="ml-10" type="warning" @click="handleReset">重置</el-button>
    </div>

    <div style="margin: 10px 0">
      <el-button type="primary" @click="handleAdd(null)">新增 </el-button>
      <el-button class="ml-10" type="danger" @click="handleDeleteBatch">批量删除 </el-button>
    </div>
    <!--:tree-props指定子菜单字段名 -->
    <el-table :data="tableData" border stripe :header-cell-class-name="'headerBg'"
              row-key="id" :tree-props="{ children: 'children' }"
              default-expand-all @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="名称"></el-table-column>
      <el-table-column prop="path" label="路径"></el-table-column>
      <el-table-column prop="pagePath" label="页面路径"></el-table-column>
      <el-table-column label="图标" class-name="fontSize18" align="center" label-class-name="fontSize12">
        <template slot-scope="scope">
          <span :class="scope.row.icon" />
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column prop="sortNum" label="顺序"></el-table-column>
      <el-table-column label="操作"  width="300" align="center">
        <template slot-scope="scope">
          <el-button type="primary" @click="handleAdd(scope.row)" v-if="!scope.row.pid && !scope.row.path">新增子菜单</el-button>
          <el-button type="success" @click="handleEdit(scope.row)">编辑 </el-button>
          <el-button type="danger" @click="handleDelete(scope.row)">删除 </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="菜单信息" :visible.sync="dialogVisible" width="30%" @close="handleDialogClose">
      <el-form label-width="80px" size="small" :model="form" ref="form" :rules="rules">
        <el-form-item label="名称" prop="name" >
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="路径">
          <el-input v-model="form.path"></el-input>
        </el-form-item>
        <el-form-item label="页面路径">
          <el-input v-model="form.pagePath"></el-input>
        </el-form-item>
        <el-form-item label="图标">
          <el-select clearable v-model="form.icon" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in options" :key="item.name" :label="item.name" :value="item.value">
              <i :class="item.value" /> {{ item.name }}
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="顺序">
          <el-input v-model="form.sortNum"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description"></el-input>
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
  name: "Menu",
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

      options: [],

      rules: {
        name: [
          { required: true, message: '请输入名称', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.request.get("/menu", {
        params: {
          name: this.searchForm.name,
        }
      }).then(res => {
        this.tableData = res.data
        this.pagination.total = res.data.total
      })
      // 请求图标的数据
      this.request.get("/menu/icons").then(res => {
        this.options = res.data
      })
    },
    // 提交表单
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) return
        // 根据isEdit标志决定使用POST还是PUT请求
        const request = this.isEdit
            ? this.request.put("/menu", this.form)
            : this.request.post("/menu", this.form)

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
    handleAdd(row) {
      this.isEdit = false;
      this.dialogVisible = true
      this.form = {}
      if (row) {
        this.form.pid = row.id
      }
    },
    handleEdit(row) {
      this.isEdit = true;
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm("确定要删除吗?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then( () => {
        this.request.delete(`/menu/${row.id}`).then(res => {
          if (res.code === 200) {
            this.$message.success("删除成功")
            this.loadData()
          } else {
            this.$message.error("删除失败")
          }
        })
      }).catch(() => {})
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
        let ids = this.multipleSelection.map(v => v.id)  // [{}, {}, {}] => [1,2,3]
        this.request.delete("/menu/batch", {data: ids}).then(res => {
          if (res.code === 200) {
            this.$message.success("批量删除成功")
            this.loadData()
          } else {
            this.$message.error("批量删除失败")
          }
        })
      }).catch(() => {})
    },
    handleSearch() {
      this.loadData()
    },
    handleReset() {
      this.searchForm.name = ""
      this.pagination.currentPage = 1
      this.pagination.pageSize = 10
      this.loadData()
    },
    // 对话框关闭，清除校验
    handleDialogClose() {
      this.$refs.form.resetFields()
    }
  }
}
</script>


<style>
.headerBg {
  background: #eee!important;
}
.fontSize18{
  font-size: 18px;
}
.fontSize12{
  font-size: 12px;
}
</style>
