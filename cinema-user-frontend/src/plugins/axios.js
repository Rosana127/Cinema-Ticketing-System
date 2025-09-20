"use strict";

import Vue from 'vue';
import axios from "axios";

// 创建axios实例配置
let config = {

  baseURL: process.env.VUE_APP_API_BASE_URL || '',

  timeout: 60 * 1000,

  withCredentials: false
};

const _axios = axios.create(config);

// 请求拦截器，添加请求前的处理逻辑，如添加请求头、处理参数等
_axios.interceptors.request.use(
    function (config) {
      // 假设从localStorage获取token并添加到请求头（按实际项目认证情况调整）
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    },
    function (error) {
      return Promise.reject(error);
    }
);

// 响应拦截器，处理响应数据、错误等情况
_axios.interceptors.response.use(
    function (response) {
      // 可根据状态码等对响应进行处理，比如统一判断错误提示
      if (response.status === 200) {
        return response;
      } else {
        console.error('请求出错，状态码：', response.status);
        return Promise.reject(response);
      }
    },
    function (error) {
      return Promise.reject(error);
    }
);

// 定义插件对象及安装方法，用于将axios集成到Vue项目
const AxiosPlugin = {
  install(Vue, options) {
    // 将axios实例挂载到Vue构造函数上，可通过Vue.axios访问
    Vue.axios = _axios;
    // 将axios实例挂载到window对象上，方便非Vue组件代码中使用
    window.axios = _axios;
    // 通过Vue.prototype将axios和$axios挂载到Vue组件实例上，方便组件内使用
    Vue.prototype.$axios = _axios;
    Vue.prototype.axios = _axios;
  }
};

// 使用插件将axios集成到Vue项目中
Vue.use(AxiosPlugin);

// 导出axios实例
export default _axios;