import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import request from "@/utils/request";
import ElementUI from 'element-ui';
import 'element-ui/lib/theme-chalk/index.css';
import './assets/gloable.css'
Vue.use(ElementUI, { size: "mini" });
//配置弹窗维持时间（全局默认1秒）
const elementMessage = Vue.prototype.$message;
const wrapMessage = (fn) => (options) => {
  const config = typeof options === 'string' 
    ? { message: options, duration: 1000 }
    : { duration: 1000, ...options };
  return fn(config);
};

Vue.prototype.$message = wrapMessage(elementMessage);
['success', 'warning', 'info', 'error'].forEach(type => {
  Vue.prototype.$message[type] = wrapMessage(elementMessage[type]);
});

Vue.prototype.request=request
Vue.config.productionTip = false

new Vue({
  store,
  router,
  render: h => h(App),
}).$mount('#app')
