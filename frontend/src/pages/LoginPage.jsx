import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button, Card, Form, Input, Space, Typography, message } from 'antd';
import { LockOutlined, UserOutlined } from '@ant-design/icons';

import { useAuth } from '../context/AuthContext';
import { loginSchema } from '../utils/validators';

export default function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [loading, setLoading] = useState(false);

  async function onFinish(values) {
    const parsed = loginSchema.safeParse(values);
    if (!parsed.success) {
      message.warning(parsed.error.issues[0].message);
      return;
    }

    setLoading(true);
    try {
      await login(values);
      message.success('登录成功');
      navigate('/', { replace: true });
    } finally {
      setLoading(false);
    }
  }

  return (
    <main
      style={{
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: 16,
        background:
          'linear-gradient(135deg, rgba(0,111,143,0.09) 0%, rgba(255,255,255,0.95) 55%, rgba(30,146,84,0.08) 100%)'
      }}
    >
      <Card
        className="panel-card"
        style={{ width: 420, boxShadow: '0 18px 40px rgba(10, 42, 62, 0.12)' }}
        title={
          <Space direction="vertical" size={0}>
            <Typography.Title level={3} style={{ margin: 0 }}>
              工单管理系统
            </Typography.Title>
            <Typography.Text type="secondary">请输入账号密码进入审批平台</Typography.Text>
          </Space>
        }
      >
        <Form layout="vertical" onFinish={onFinish}>
          <Form.Item name="username" label="用户名" rules={[{ required: true, message: '请输入用户名' }]}>
            <Input prefix={<UserOutlined />} placeholder="请输入用户名" />
          </Form.Item>
          <Form.Item name="password" label="密码" rules={[{ required: true, message: '请输入密码' }]}>
            <Input.Password prefix={<LockOutlined />} placeholder="请输入密码" />
          </Form.Item>
          <Button type="primary" htmlType="submit" block loading={loading}>
            登录
          </Button>
        </Form>

      </Card>
    </main>
  );
}
