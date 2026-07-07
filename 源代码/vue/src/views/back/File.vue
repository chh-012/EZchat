<template>
  <div>
    <div style="margin: 10px 0">
      <el-input style="width: 200px" placeholder="请输入名称" suffix-icon="el-icon-search" v-model="searchForm.name"></el-input>
      <el-button class="ml-10" type="primary" @click="handleSearch">搜索</el-button>
      <el-button type="warning" @click="handleReset">重置</el-button>
    </div>
    <div style="margin: 10px 0">
      <el-upload
          action=""
          style="display: inline-block"
          :http-request="handleUpload"
          :show-file-list="false"
          :before-upload="beforeAvatarUpload"
      >
      <el-button type="primary" >上传文件</el-button>
      </el-upload>
      <el-button class="ml-10" type="danger" @click="handleDeleteBatch">批量删除</el-button>
    </div>
    <el-table :data="tableData" border stripe :header-cell-class-name="'headerBg'"
              @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="文件名称"></el-table-column>
      <el-table-column prop="type" label="文件类型"></el-table-column>
      <el-table-column prop="size" label="文件大小(kb)"></el-table-column>
<!--      <el-table-column label="预览">
        <template slot-scope="scope">
          <el-button type="primary" @click="preview(scope.row)">预览</el-button>
        </template>
      </el-table-column>-->
      <el-table-column label="操作" width="200" align="center">
        <template slot-scope="scope">
          <el-button type="primary" @click="handleDownload(scope.row)">下载</el-button>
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

  </div>
</template>

<script>
export default {
  name: "File",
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
        name: ''
      },

    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.request.get("/file/page", {
        params: {
          currentPage: this.pagination.currentPage,
          pageSize: this.pagination.pageSize,
          name: this.searchForm.name,
        }
      }).then(res => {
        this.tableData = res.data.records
        this.pagination.total = res.data.total
      })
    },
    handleDelete(row) {
      this.$confirm("确定要删除吗?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then( () => {
        this.request.put(`/file/${row.id}/isDelete`).then(res => {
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
        this.request.put("/file/batch", ids).then(res => {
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
    // 文件上传
    handleUpload(options) {
      this.$message.success('开始上传文件: ' + options.file.name)
      const formData = new FormData()
      formData.append('file', options.file)

      this.request.post('/file/upload', formData).then(res => {
        if (res.code === 200) {
          this.$message.success('文件上传成功!')
          this.loadData()
        } else {
          this.$message.error('上传失败')
        }
      }).catch(error => {
        console.error('上传失败:', error)
        this.$message.error('上传失败，请重试')
      })
    },
    // 文件上传前的验证
    beforeAvatarUpload(file) {
      // 文件大小限制 (10MB)
      const maxSize = 10 * 1024 * 1024
      if (file.size > maxSize) {
        this.$message.error('文件大小不能超过10MB!')
        return false
      }
      return true
    },
    // 文件下载
    handleDownload(row) {
      this.$message.success('开始下载文件: ' + row.name)
      // 创建一个隐藏的下载链接
      const link = document.createElement('a')
      link.href = row.url
      link.download = row.name || 'download'
      link.style.display = 'none'

      // 添加到页面并触发下载
      document.body.appendChild(link)
      link.click()

      // 清理
      document.body.removeChild(link)
    },
    // 文件预览
    preview(row) {
    }
  }
}
</script>

<style scoped>

</style>
