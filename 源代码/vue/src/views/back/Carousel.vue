<template>
  <div>
    <div style="margin: 10px 0">
      <el-input style="width: 200px" placeholder="请输入图片url" suffix-icon="el-icon-search" v-model="searchForm.url"></el-input>
      <el-button class="ml-10" type="primary" @click="handleSearch">搜索</el-button>
      <el-button class="ml-10" type="warning" @click="handleReset">重置</el-button>
    </div>

    <div style="margin: 10px 0">
      <el-button type="primary" @click="handleAdd">新增 </el-button>
      <el-button type="danger"  @click="handleDeleteBatch">批量删除 </el-button>
    </div>

    <el-table :data="tableData" border stripe :header-cell-class-name="'headerBg'"  @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="id" label="ID" width="80" sortable></el-table-column>
      <el-table-column label="图片"><template slot-scope="scope"><el-image style="width: 100px; height: 100px" :src="scope.row.url" :preview-src-list="[scope.row.url]"></el-image></template></el-table-column>
      <el-table-column prop="link" label="跳转链接"></el-table-column>

      <el-table-column label="操作"  width="180" align="center">
        <template slot-scope="scope">
          <el-button type="success" @click="handleEdit(scope.row)">编辑 </el-button>
          <el-button type="danger"  @click="handleDelete(scope.row)">删除</el-button>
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
    <!--编辑对话框-->
    <el-dialog title="轮播图信息" :visible.sync="dialogVisible" width="40%" :close-on-click-modal="false" @close="handleDialogClose">
      <el-form label-width="140px" size="small" style="width: 85%;" :model="form" :rules="rules" ref="form">
        <el-form-item label="图片" prop="url">
          <el-upload
              action=""
              class="avatar-uploader"
              :http-request="handleUpload"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
          >
            <img v-if="form.url" :src="form.url" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item prop="link" label="跳转链接">
          <el-input v-model="form.link" autocomplete="off"></el-input>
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
  name: "Carousel",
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
        url: "",
      },

      // 对话框
      dialogVisible: false,
      isEdit: false,

      // 表单数据
      form: {},

     // 表单验证规则
      rules: {
        url: [
          { required: true, message: '请选择图片', trigger: 'change'}
        ],
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.request.get("/carousel/page", {
        params: {
          currentPage: this.pagination.currentPage,
          pageSize: this.pagination.pageSize,
          url: this.searchForm.url,
        }
      }).then(res => {
        this.tableData = res.data.records
        this.pagination.total = res.data.total
      })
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
    handleAdd() {
      this.isEdit = false
      //未通过v-model绑定的值需设置初始值获取响应式
      this.form = {
        url: '',
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEdit = true
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) return
        const request = this.isEdit
            ? this.request.put("/carousel", this.form)
            : this.request.post("/carousel", this.form)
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
        this.request.delete(`/carousel/${row.id}`).then(res => {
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
        this.request.delete("/carousel/batch", { data :  ids  }).then(res => {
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
      this.searchForm.url = ""
      this.pagination.currentPage = 1
      this.pagination.pageSize = 10
      this.loadData()
    },
    // 对话框关闭，清除校验
    handleDialogClose() {
      this.$refs.form.resetFields()
    },
    // 文件上传前的验证
    beforeAvatarUpload(file) {
      const isJPG = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif'
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isJPG) {
        this.$message.error('上传图片只能是 JPG/PNG/GIF 格式!')
        return false
      }
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 2MB!')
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
          this.form.url = res.data
          this.$message.success('上传成功!')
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
.headerBg {
  background: #eee!important;
}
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
