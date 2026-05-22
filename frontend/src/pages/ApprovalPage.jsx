import React, { useEffect, useState } from 'react';
import {
  Button,
  Card,
  Drawer,
  Form,
  Input,
  Modal,
  Space,
  Table,
  Tabs,
  Tag,
  Timeline,
  Typography,
  Skeleton
} from 'antd';

import { workOrderApi } from '../api/modules';

function statusColor(status) {
  if (status === 'APPROVED') {
    return 'success';
  }
  if (status === 'REJECTED') {
    return 'error';
  }
  if (status === 'RUNNING') {
    return 'processing';
  }
  return 'default';
}

export default function ApprovalPage() {
  const [loading, setLoading] = useState(true);
  const [todo, setTodo] = useState([]);
  const [done, setDone] = useState([]);
  const [cc, setCc] = useState([]);

  const [actionModal, setActionModal] = useState({ open: false, taskId: null, type: null });
  const [actionLoading, setActionLoading] = useState(false);
  const [actionForm] = Form.useForm();

  const [detailVisible, setDetailVisible] = useState(false);
  const [detailLoading, setDetailLoading] = useState(false);
  const [detail, setDetail] = useState(null);

  async function loadAll() {
    setLoading(true);
    try {
      const [todoRes, doneRes, ccRes] = await Promise.all([workOrderApi.todo(), workOrderApi.done(), workOrderApi.cc()]);
      setTodo(todoRes || []);
      setDone(doneRes || []);
      setCc(ccRes || []);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAll();
  }, []);

  async function openDetail(workOrderId) {
    setDetailVisible(true);
    setDetailLoading(true);
    try {
      const data = await workOrderApi.detail(workOrderId);
      setDetail(data);
    } finally {
      setDetailLoading(false);
    }
  }

  async function submitAction() {
    const values = await actionForm.validateFields();
    setActionLoading(true);
    try {
      if (actionModal.type === 'approve') {
        await workOrderApi.approve(actionModal.taskId, values);
      } else {
        await workOrderApi.reject(actionModal.taskId, values);
      }
      setActionModal({ open: false, taskId: null, type: null });
      actionForm.resetFields();
      await loadAll();
    } finally {
      setActionLoading(false);
    }
  }

  const commonColumns = [
    { title: '工单ID', dataIndex: 'id', width: 90 },
    { title: '标题', dataIndex: 'title' },
    { title: '发起人', dataIndex: 'applicantUsername', width: 120 },
    { title: '当前节点', dataIndex: 'currentTaskName', width: 150 },
    {
      title: '状态',
      dataIndex: 'status',
      width: 120,
      render: (status) => <Tag color={statusColor(status)}>{status}</Tag>
    },
    {
      title: '详情',
      width: 100,
      render: (_, record) => (
        <Button type="link" onClick={() => openDetail(record.id)}>
          查看
        </Button>
      )
    }
  ];

  return (
    <section>
      <Typography.Title level={3} style={{ marginTop: 0 }}>
        审批中心
      </Typography.Title>
      <Typography.Paragraph type="secondary">处理待办任务，查看已办与抄送信息。</Typography.Paragraph>

      <Card className="panel-card">
        {loading ? (
          <Skeleton active paragraph={{ rows: 8 }} />
        ) : (
          <Tabs
            items={[
              {
                key: 'todo',
                label: `待办 (${todo.length})`,
                children: (
                  <Table
                    rowKey={(record) => `${record.id}_${record.taskId}`}
                    dataSource={todo}
                    columns={[
                      ...commonColumns,
                      {
                        title: '审批',
                        width: 170,
                        render: (_, record) => (
                          <Space>
                            <Button
                              type="primary"
                              size="small"
                              onClick={() => setActionModal({ open: true, taskId: record.taskId, type: 'approve' })}
                            >
                              通过
                            </Button>
                            <Button
                              danger
                              size="small"
                              onClick={() => setActionModal({ open: true, taskId: record.taskId, type: 'reject' })}
                            >
                              驳回
                            </Button>
                          </Space>
                        )
                      }
                    ]}
                  />
                )
              },
              {
                key: 'done',
                label: `已办 (${done.length})`,
                children: <Table rowKey={(record) => `${record.id}_${record.taskId}`} dataSource={done} columns={commonColumns} />
              },
              {
                key: 'cc',
                label: `抄送 (${cc.length})`,
                children: <Table rowKey={(record) => `${record.id}_${record.ccCreatedAt}`} dataSource={cc} columns={commonColumns} />
              }
            ]}
          />
        )}
      </Card>

      <Modal
        title={actionModal.type === 'approve' ? '审批通过' : '审批驳回'}
        open={actionModal.open}
        onCancel={() => setActionModal({ open: false, taskId: null, type: null })}
        onOk={submitAction}
        confirmLoading={actionLoading}
      >
        <Form form={actionForm} layout="vertical">
          <Form.Item name="commentText" label="审批意见" rules={[{ max: 1024, message: '审批意见最多1024字' }]}>
            <Input.TextArea rows={4} placeholder="请输入审批意见" />
          </Form.Item>
        </Form>
      </Modal>

      <Drawer
        title={detail ? `工单详情 #${detail.id}` : '工单详情'}
        width={560}
        open={detailVisible}
        onClose={() => setDetailVisible(false)}
      >
        {detailLoading || !detail ? (
          <Skeleton active paragraph={{ rows: 8 }} />
        ) : (
          <Space direction="vertical" style={{ width: '100%' }} size={16}>
            <Card size="small" title="基础信息">
              <p>标题：{detail.title}</p>
              <p>发起人：{detail.applicantUsername}</p>
              <p>流程：{detail.processModelKey}</p>
              <p>状态：{detail.status}</p>
              <p>当前节点：{detail.currentTaskName || '已结束'}</p>
            </Card>

            <Card size="small" title="表单数据">
              <pre style={{ margin: 0, whiteSpace: 'pre-wrap' }}>{JSON.stringify(detail.formData || {}, null, 2)}</pre>
            </Card>

            <Card size="small" title="审批记录">
              <Timeline
                items={(detail.approvalRecords || []).map((item) => ({
                  color: item.action === 'REJECT' ? 'red' : 'blue',
                  children: `${item.createdAt || ''} - ${item.approverUsername} ${item.action} ${item.commentText || ''}`
                }))}
              />
            </Card>
          </Space>
        )}
      </Drawer>
    </section>
  );
}
