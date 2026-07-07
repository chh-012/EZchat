module.exports = {
    lintOnSave:false,
    devServer: {
        proxy: {
            '/api': {
                target: 'http://localhost:9090',
                pathRewrite: {'^/api': ''},//表示发请求后将/api变为空
            },
        }
    }
}
/*
前端解决跨域。
module.exports = {
    lintOnSave:false,
    devServer: {
      proxy: {
        '/api': {
          target: 'http://localhost:9090',
          pathRewrite:{'^/api':''},//表示发请求后将/api变为空
          changeOrigin: true
        },
      }
    }
  }
*/
