import axios from 'axios'
import router from "@/router";
import ElementUI from 'element-ui';
//非ajax请求如<img src="">中，src以/api前缀即可发送到后端
const request = axios.create({
    baseURL: '/api',
    timeout: 30000
})

// request 拦截器
// 可以自请求发送前对请求做一些处理
// 比如统一加token，对请求参数统一加密
request.interceptors.request.use(config => {
    // 关键：判断请求数据是否为FormData（文件上传场景）Content-Type为multipart/form-data;
    if (!(config.data instanceof FormData)) {
        // 只有非FormData数据，才设置application/json头
        config.headers['Content-Type'] = 'application/json;charset=utf-8';
    }
    let user = localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : null
    if (user) {
        config.headers['token'] = user.token;  // 设置请求头
    }

    return config
}, error => {
    return Promise.reject(error)
});

// response 拦截器
// 可以在接口响应后统一处理结果
request.interceptors.response.use(
    response => {
        let res = response.data;
        // 如果是返回的文件
        if (response.config.responseType === 'blob') {
            return res
        }
        // 兼容服务端返回的字符串数据
        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res
        }
        // 统一处理非200的业务错误（401在下面单独处理）
        if (res && typeof res.code !== 'undefined' && res.code !== 200 && res.code !== 401) {
            ElementUI.Message({
                message: res.msg || '操作失败',
                type: 'error'
            });
            return Promise.reject(res);
        }
        // 当权限验证不通过的时候给出提示
        if (res.code === 401) {
            ElementUI.Message({
                message: res.msg || '权限不足，请重新登录',
                type: 'error'
            });
            // 清除localStorage中的用户信息
            localStorage.removeItem("user");
            localStorage.removeItem("menus")
            router.push("/login")
            return Promise.reject(res); //不传组件
        }
        return res;
    },
    error => {
        console.log(error) // for debug
        return Promise.reject(error)
    }
)
export default request

