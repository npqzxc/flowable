import http from './client';

export const authApi = {
  login(payload) {
    return http.post('/auth/login', payload);
  }
};

export const userApi = {
  list() {
    return http.get('/users');
  }
};

export const formApi = {
  list() {
    return http.get('/forms');
  },
  detail(formId) {
    return http.get(`/forms/${formId}`);
  },
  latestByCode(formCode) {
    return http.get(`/forms/by-code/${formCode}/latest`);
  },
  create(payload) {
    return http.post('/forms', payload);
  },
  addVersion(formId, payload) {
    return http.post(`/forms/${formId}/versions`, payload);
  }
};

export const processApi = {
  list() {
    return http.get('/processes');
  },
  detail(modelKey) {
    return http.get(`/processes/${modelKey}`);
  },
  deploy(payload) {
    return http.post('/processes/deploy', payload);
  }
};

export const workOrderApi = {
  start(payload) {
    return http.post('/workorders/start', payload);
  },
  mine() {
    return http.get('/workorders/mine');
  },
  todo() {
    return http.get('/workorders/todo');
  },
  done() {
    return http.get('/workorders/done');
  },
  cc() {
    return http.get('/workorders/cc');
  },
  approve(taskId, payload) {
    return http.post(`/workorders/tasks/${taskId}/approve`, payload || {});
  },
  reject(taskId, payload) {
    return http.post(`/workorders/tasks/${taskId}/reject`, payload || {});
  },
  detail(workOrderId) {
    return http.get(`/workorders/${workOrderId}`);
  }
};
