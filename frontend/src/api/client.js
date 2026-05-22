import axios from 'axios';
import { message } from 'antd';

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000
});

function readUser() {
  const userText = localStorage.getItem('workorder_user');
  if (!userText) {
    return null;
  }
  try {
    return JSON.parse(userText);
  } catch (_error) {
    return null;
  }
}

http.interceptors.request.use((config) => {
  const user = readUser();
  if (user?.username) {
    config.headers['X-User'] = user.username;
  }
  if (user?.token) {
    config.headers.Authorization = `Bearer ${user.token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => {
    const payload = response.data;
    if (payload && typeof payload.success === 'boolean') {
      if (!payload.success) {
        message.error(payload.message || '请求失败');
        return Promise.reject(new Error(payload.message || '请求失败'));
      }
      return payload.data;
    }
    return payload;
  },
  (error) => {
    const backendMessage = error.response?.data?.message;
    const msg = backendMessage || error.message || '网络异常，请稍后重试';
    message.error(msg);
    return Promise.reject(error);
  }
);

export default http;
