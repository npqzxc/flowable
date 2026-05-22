import React, { useEffect, useMemo, useState } from 'react';
import { Card, Col, Empty, Row, Skeleton, Statistic, Table, Typography } from 'antd';

import { workOrderApi } from '../api/modules';

export default function DashboardPage() {
  const [loading, setLoading] = useState(true);
  const [mine, setMine] = useState([]);
  const [todo, setTodo] = useState([]);
  const [done, setDone] = useState([]);
  const [cc, setCc] = useState([]);

  async function fetchData() {
    setLoading(true);
    try {
      const [mineRes, todoRes, doneRes, ccRes] = await Promise.all([
        workOrderApi.mine(),
        workOrderApi.todo(),
        workOrderApi.done(),
        workOrderApi.cc()
      ]);
      setMine(mineRes || []);
      setTodo(todoRes || []);
      setDone(doneRes || []);
      setCc(ccRes || []);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    fetchData();
  }, []);

  const latest = useMemo(() => [...mine].slice(0, 5), [mine]);

  return (
    <section>
      <Typography.Title level={3} style={{ marginTop: 0 }}>
        工作台
      </Typography.Title>
      <Typography.Paragraph type="secondary">
        查看审批负载、工单进度和待处理事项。
      </Typography.Paragraph>

      <Row gutter={[16, 16]}>
        <Col xs={24} md={12} xl={6}>
          <Card className="panel-card">
            {loading ? <Skeleton active paragraph={false} /> : <Statistic title="我的待办" value={todo.length} />}
          </Card>
        </Col>
        <Col xs={24} md={12} xl={6}>
          <Card className="panel-card">
            {loading ? <Skeleton active paragraph={false} /> : <Statistic title="我的已办" value={done.length} />}
          </Card>
        </Col>
        <Col xs={24} md={12} xl={6}>
          <Card className="panel-card">
            {loading ? <Skeleton active paragraph={false} /> : <Statistic title="我的抄送" value={cc.length} />}
          </Card>
        </Col>
        <Col xs={24} md={12} xl={6}>
          <Card className="panel-card">
            {loading ? <Skeleton active paragraph={false} /> : <Statistic title="我发起的工单" value={mine.length} />}
          </Card>
        </Col>
      </Row>

      <Card className="panel-card" style={{ marginTop: 16 }}>
        <Typography.Title level={5} style={{ marginTop: 0 }}>
          最近发起工单
        </Typography.Title>
        {loading ? (
          <Skeleton active paragraph={{ rows: 5 }} />
        ) : latest.length === 0 ? (
          <Empty description="暂无工单数据" />
        ) : (
          <Table
            rowKey="id"
            pagination={false}
            dataSource={latest}
            columns={[
              { title: '工单ID', dataIndex: 'id', width: 90 },
              { title: '工单标题', dataIndex: 'title' },
              { title: '流程编码', dataIndex: 'processModelKey' },
              { title: '状态', dataIndex: 'status', width: 120 },
              { title: '当前节点', dataIndex: 'currentTaskName', width: 180 }
            ]}
          />
        )}
      </Card>
    </section>
  );
}
