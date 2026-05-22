import React, { useEffect, useState } from 'react';
import { Button, Card, Drawer, Skeleton, Space, Table, Tag, Timeline, Typography } from 'antd';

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

export default function WorkOrderHistoryPage() {
  const [loading, setLoading] = useState(true);
  const [items, setItems] = useState([]);
  const [detail, setDetail] = useState(null);
  const [detailVisible, setDetailVisible] = useState(false);
  const [detailLoading, setDetailLoading] = useState(false);

  async function loadMine() {
    setLoading(true);
    try {
      const mine = await workOrderApi.mine();
      setItems(mine || []);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadMine();
  }, []);

  async function openDetail(workOrderId) {
    setDetailVisible(true);
    setDetailLoading(true);
    try {
      const res = await workOrderApi.detail(workOrderId);
      setDetail(res);
    } finally {
      setDetailLoading(false);
    }
  }

  return (
    <section>
      <Typography.Title level={3} style={{ marginTop: 0 }}>
        我的工单
      </Typography.Title>
      <Typography.Paragraph type="secondary">查看我发起的工单状态与审批历史。</Typography.Paragraph>

      <Card className="panel-card">
        {loading ? (
          <Skeleton active paragraph={{ rows: 8 }} />
        ) : (
          <Table
            rowKey="id"
            dataSource={items}
            columns={[
              { title: '工单ID', dataIndex: 'id', width: 90 },
              { title: '标题', dataIndex: 'title' },
              { title: '流程编码', dataIndex: 'processModelKey', width: 160 },
              {
                title: '状态',
                dataIndex: 'status',
                width: 120,
                render: (status) => <Tag color={statusColor(status)}>{status}</Tag>
              },
              { title: '当前节点', dataIndex: 'currentTaskName', width: 150 },
              {
                title: '操作',
                width: 100,
                render: (_, record) => (
                  <Button type="link" onClick={() => openDetail(record.id)}>
                    详情
                  </Button>
                )
              }
            ]}
          />
        )}
      </Card>

      <Drawer title={detail ? `工单详情 #${detail.id}` : '工单详情'} width={560} open={detailVisible} onClose={() => setDetailVisible(false)}>
        {detailLoading || !detail ? (
          <Skeleton active paragraph={{ rows: 8 }} />
        ) : (
          <Space direction="vertical" style={{ width: '100%' }} size={16}>
            <Card size="small" title="基础信息">
              <p>标题：{detail.title}</p>
              <p>发起人：{detail.applicantUsername}</p>
              <p>状态：{detail.status}</p>
              <p>当前节点：{detail.currentTaskName || '已结束'}</p>
            </Card>
            <Card size="small" title="表单内容">
              <pre style={{ margin: 0, whiteSpace: 'pre-wrap' }}>{JSON.stringify(detail.formData || {}, null, 2)}</pre>
            </Card>
            <Card size="small" title="审批流转">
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
