import React, { useEffect, useMemo, useState } from 'react';
import {
  Button,
  Card,
  Col,
  Empty,
  Input,
  List,
  Row,
  Select,
  Space,
  Typography,
  message,
  Skeleton
} from 'antd';
import { SaveOutlined, PlusOutlined } from '@ant-design/icons';

import { formApi, processApi, userApi } from '../api/modules';
import ProcessCanvas from '../components/ProcessCanvas';
import { buildBpmnXml, createNodeTemplate } from '../utils/workflow';
import { processMetaSchema } from '../utils/validators';

export default function ProcessDesignerPage() {
  const [forms, setForms] = useState([]);
  const [users, setUsers] = useState([]);
  const [processes, setProcesses] = useState([]);
  const [loadingBase, setLoadingBase] = useState(true);
  const [saving, setSaving] = useState(false);

  const [meta, setMeta] = useState({
    modelKey: '',
    modelName: '',
    description: '',
    formCode: ''
  });
  const [nodes, setNodes] = useState([]);

  async function loadBase() {
    setLoadingBase(true);
    try {
      const [formsRes, usersRes, processRes] = await Promise.all([formApi.list(), userApi.list(), processApi.list()]);
      setForms(formsRes || []);
      setUsers(usersRes || []);
      setProcesses(processRes || []);
    } finally {
      setLoadingBase(false);
    }
  }

  useEffect(() => {
    loadBase();
  }, []);

  function addNode() {
    setNodes((prev) => [...prev, createNodeTemplate()]);
  }

  function reorderNode(dragId, targetId) {
    setNodes((prev) => {
      const dragIdx = prev.findIndex((node) => node.id === dragId);
      const targetIdx = prev.findIndex((node) => node.id === targetId);
      if (dragIdx < 0 || targetIdx < 0 || dragIdx === targetIdx) {
        return prev;
      }
      const next = [...prev];
      const [dragNode] = next.splice(dragIdx, 1);
      next.splice(targetIdx, 0, dragNode);
      return next;
    });
  }

  async function deploy() {
    const parsed = processMetaSchema.safeParse(meta);
    if (!parsed.success) {
      message.warning(parsed.error.issues[0].message);
      return;
    }
    if (nodes.length === 0) {
      message.warning('至少添加一个审批节点');
      return;
    }
    if (nodes.some((node) => !node.assignee)) {
      message.warning('请为每个审批节点选择审批人');
      return;
    }

    setSaving(true);
    try {
      const bpmnXml = buildBpmnXml(meta.modelKey, meta.modelName, nodes);
      await processApi.deploy({
        ...meta,
        bpmnXml
      });
      message.success('流程部署成功');
      await loadBase();
    } finally {
      setSaving(false);
    }
  }

  const bpmnPreview = useMemo(() => buildBpmnXml(meta.modelKey, meta.modelName, nodes), [meta.modelKey, meta.modelName, nodes]);

  return (
    <section>
      <Typography.Title level={3} style={{ marginTop: 0 }}>
        流程设计器
      </Typography.Title>
      <Typography.Paragraph type="secondary">
        自研流程节点拖拽画布，可配置审批人并生成 BPMN 2.0 XML 后直接部署到 Flowable。
      </Typography.Paragraph>

      <Row gutter={[16, 16]}>
        <Col xs={24} xl={8}>
          <Card className="panel-card" title="流程元信息">
            <Space direction="vertical" style={{ width: '100%' }} size={12}>
              <Input
                value={meta.modelKey}
                onChange={(event) => setMeta((prev) => ({ ...prev, modelKey: event.target.value }))}
                placeholder="流程编码，例如 LEAVE_PROCESS"
              />
              <Input
                value={meta.modelName}
                onChange={(event) => setMeta((prev) => ({ ...prev, modelName: event.target.value }))}
                placeholder="流程名称"
              />
              <Select
                placeholder="选择绑定表单"
                value={meta.formCode || undefined}
                options={forms.map((form) => ({
                  label: `${form.formName} (${form.formCode})`,
                  value: form.formCode
                }))}
                onChange={(value) => setMeta((prev) => ({ ...prev, formCode: value }))}
              />
              <Input.TextArea
                rows={3}
                value={meta.description}
                onChange={(event) => setMeta((prev) => ({ ...prev, description: event.target.value }))}
                placeholder="流程说明"
              />
              <Button type="primary" icon={<SaveOutlined />} loading={saving} onClick={deploy}>
                部署流程
              </Button>
            </Space>
          </Card>

          <Card className="panel-card" title="节点素材" style={{ marginTop: 16 }}>
            <Space direction="vertical" style={{ width: '100%' }}>
              <Card
                size="small"
                className="draggable-item"
                draggable
                onDragStart={(event) => event.dataTransfer.setData('paletteType', 'approval-node')}
                style={{ border: '1px dashed #7fa7ba' }}
              >
                审批节点（拖拽至画布）
              </Card>
              <Button icon={<PlusOutlined />} onClick={addNode}>
                点击添加审批节点
              </Button>
            </Space>
          </Card>

          <Card className="panel-card" title="已部署流程" style={{ marginTop: 16 }}>
            {loadingBase ? (
              <Skeleton active paragraph={{ rows: 6 }} />
            ) : processes.length === 0 ? (
              <Empty description="暂无流程" />
            ) : (
              <List
                size="small"
                dataSource={processes}
                renderItem={(item) => (
                  <List.Item>
                    <List.Item.Meta
                      title={`${item.modelName} (v${item.versionNo})`}
                      description={`${item.modelKey} / 表单 ${item.formCode}`}
                    />
                  </List.Item>
                )}
              />
            )}
          </Card>
        </Col>

        <Col xs={24} xl={16}>
          <Card className="panel-card" title="流程画布">
            <ProcessCanvas
              nodes={nodes}
              users={users}
              onDropPalette={addNode}
              onReorder={reorderNode}
              onChangeNode={(nodeId, patch) =>
                setNodes((prev) => prev.map((node) => (node.id === nodeId ? { ...node, ...patch } : node)))
              }
              onRemove={(nodeId) => setNodes((prev) => prev.filter((node) => node.id !== nodeId))}
            />
          </Card>

          <Card className="panel-card" title="BPMN 2.0 预览" style={{ marginTop: 16 }}>
            <Input.TextArea value={bpmnPreview} rows={16} readOnly />
          </Card>
        </Col>
      </Row>
    </section>
  );
}
