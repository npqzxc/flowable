import React from 'react';
import { Layout, Menu, Typography, Space, Button, Tag } from 'antd';
import {
  FileTextOutlined,
  ApartmentOutlined,
  RocketOutlined,
  CheckCircleOutlined,
  HistoryOutlined,
  HomeOutlined,
  LogoutOutlined
} from '@ant-design/icons';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';

import { useAuth } from '../context/AuthContext';

const { Header, Sider, Content } = Layout;

export default function AppLayout() {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, logout } = useAuth();

  const allItems = [
    { key: '/', icon: <HomeOutlined />, label: '工作台' },
    { key: '/forms', icon: <FileTextOutlined />, label: '表单设计' },
    { key: '/processes', icon: <ApartmentOutlined />, label: '流程设计' },
    { key: '/launch', icon: <RocketOutlined />, label: '发起工单' },
    { key: '/approvals', icon: <CheckCircleOutlined />, label: '审批中心' },
    { key: '/history', icon: <HistoryOutlined />, label: '我的工单' }
  ];

  const menuItems =
    user?.roleCode === 'ADMIN'
      ? allItems
      : allItems.filter((item) => item.key !== '/forms' && item.key !== '/processes');

  return (
    <Layout className="page-shell">
      <Sider width={250} style={{ background: 'transparent', borderRight: '1px solid #d7e5ef' }}>
        <header style={{ padding: '22px 18px 14px' }}>
          <Typography.Title level={4} style={{ margin: 0, color: '#003d57' }}>
            工单管理系统
          </Typography.Title>
          <Typography.Text type="secondary">Flowable 审批闭环平台</Typography.Text>
        </header>
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
          style={{
            background: 'transparent',
            borderInlineEnd: 'none',
            fontSize: 15,
            paddingInline: 10
          }}
        />
      </Sider>
      <Layout>
        <Header
          style={{
            background: 'rgba(255,255,255,0.78)',
            borderBottom: '1px solid #d7e5ef',
            paddingInline: 20,
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center'
          }}
        >
          <Typography.Text style={{ color: '#4f6173' }}>
            当前路径：{menuItems.find((item) => item.key === location.pathname)?.label || '工作台'}
          </Typography.Text>
          <Space>
            <Tag color={user?.roleCode === 'ADMIN' ? 'cyan' : 'green'}>{user?.roleCode}</Tag>
            <Typography.Text>{user?.displayName}</Typography.Text>
            <Button
              icon={<LogoutOutlined />}
              onClick={() => {
                logout();
                navigate('/login', { replace: true });
              }}
            >
              退出
            </Button>
          </Space>
        </Header>
        <Content style={{ padding: 20 }}>
          <main>
            <section className="fade-in">
              <Outlet />
            </section>
          </main>
        </Content>
      </Layout>
    </Layout>
  );
}
