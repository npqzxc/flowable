import React, { useEffect, useMemo, useState } from 'react';
import {
  Button,
  Card,
  Col,
  Divider,
  Empty,
  Form,
  Input,
  List,
  Row,
  Select,
  Space,
  Switch,
  Typography,
  message,
  Skeleton
} from 'antd';
import { DeleteOutlined, ArrowUpOutlined, ArrowDownOutlined, SaveOutlined } from '@ant-design/icons';

import { formApi } from '../api/modules';
import DynamicFormRenderer from '../components/DynamicFormRenderer';
import { createFieldByType } from '../utils/workflow';
import { formMetaSchema } from '../utils/validators';

const paletteItems = [
  { type: 'input', label: '单行输入' },
  { type: 'textarea', label: '多行输入' },
  { type: 'number', label: '数字输入' },
  { type: 'date', label: '日期选择' }
];

function parseSchema(schemaJson) {
  if (!schemaJson) {
    return [];
  }
  try {
    const parsed = JSON.parse(schemaJson);
    return Array.isArray(parsed) ? parsed : [];
  } catch (_error) {
    return [];
  }
}

export default function FormDesignerPage() {
  const [forms, setForms] = useState([]);
  const [loadingForms, setLoadingForms] = useState(true);
  const [saving, setSaving] = useState(false);
  const [selectedFormId, setSelectedFormId] = useState(null);

  const [meta, setMeta] = useState({
    formCode: '',
    formName: '',
    description: ''
  });
  const [fields, setFields] = useState([]);

  const [previewForm] = Form.useForm();

  async function loadForms() {
    setLoadingForms(true);
    try {
      const list = await formApi.list();
      setForms(list || []);
    } finally {
      setLoadingForms(false);
    }
  }

  useEffect(() => {
    loadForms();
  }, []);

  async function handleSelectExisting(formId) {
    setSelectedFormId(formId || null);
    if (!formId) {
      setMeta({ formCode: '', formName: '', description: '' });
      setFields([]);
      return;
    }
    const detail = await formApi.detail(formId);
    setMeta({
      formCode: detail.formCode || '',
      formName: detail.formName || '',
      description: detail.description || ''
    });
    const latestSchema = detail.versions?.[0]?.schemaJson || '[]';
    setFields(parseSchema(latestSchema));
  }

  function updateField(fieldId, patch) {
    setFields((prev) => prev.map((field) => (field.id === fieldId ? { ...field, ...patch } : field)));
  }

  function moveField(fieldId, direction) {
    setFields((prev) => {
      const idx = prev.findIndex((field) => field.id === fieldId);
      if (idx < 0) {
        return prev;
      }
      const target = direction === 'up' ? idx - 1 : idx + 1;
      if (target < 0 || target >= prev.length) {
        return prev;
      }
      const copied = [...prev];
      const [current] = copied.splice(idx, 1);
      copied.splice(target, 0, current);
      return copied;
    });
  }

  async function saveForm() {
    const parsed = formMetaSchema.safeParse(meta);
    if (!parsed.success) {
      message.warning(parsed.error.issues[0].message);
      return;
    }
    if (fields.length === 0) {
      message.warning('请至少添加一个表单字段');
      return;
    }

    setSaving(true);
    try {
      const payload = {
        ...meta,
        schemaJson: JSON.stringify(fields)
      };

      if (selectedFormId) {
        await formApi.addVersion(selectedFormId, { schemaJson: payload.schemaJson });
        message.success('表单新版本发布成功');
      } else {
        const created = await formApi.create(payload);
        setSelectedFormId(created.id);
        message.success('表单创建成功');
      }
      await loadForms();
    } finally {
      setSaving(false);
    }
  }

  const previewSchema = useMemo(() => fields, [fields]);

  return (
    <section>
      <Typography.Title level={3} style={{ marginTop: 0 }}>
        表单设计器
      </Typography.Title>
      <Typography.Paragraph type="secondary">支持拖拽组件生成动态表单并进行版本管理。</Typography.Paragraph>

      <Row gutter={[16, 16]}>
        <Col xs={24} xl={7}>
          <Card className="panel-card" title="基础信息">
            <Space direction="vertical" style={{ width: '100%' }} size={12}>
              <Select
                allowClear
                placeholder="选择已存在表单（用于发布新版本）"
                value={selectedFormId || undefined}
                onChange={handleSelectExisting}
                options={forms.map((form) => ({
                  label: `${form.formName} (${form.formCode})`,
                  value: form.id
                }))}
              />
              <Input
                placeholder="表单编码，例如 LEAVE_FORM"
                value={meta.formCode}
                disabled={Boolean(selectedFormId)}
                onChange={(event) => setMeta((prev) => ({ ...prev, formCode: event.target.value }))}
              />
              <Input
                placeholder="表单名称"
                value={meta.formName}
                onChange={(event) => setMeta((prev) => ({ ...prev, formName: event.target.value }))}
              />
              <Input.TextArea
                rows={3}
                placeholder="表单描述"
                value={meta.description}
                onChange={(event) => setMeta((prev) => ({ ...prev, description: event.target.value }))}
              />
              <Button type="primary" icon={<SaveOutlined />} loading={saving} onClick={saveForm}>
                {selectedFormId ? '发布新版本' : '创建表单'}
              </Button>
            </Space>
          </Card>

          <Card className="panel-card" title="字段组件" style={{ marginTop: 16 }}>
            <Space direction="vertical" style={{ width: '100%' }}>
              {paletteItems.map((item) => (
                <Card
                  key={item.type}
                  size="small"
                  className="draggable-item"
                  draggable
                  onDragStart={(event) => event.dataTransfer.setData('fieldType', item.type)}
                  style={{ border: '1px dashed #7fa7ba', cursor: 'grab' }}
                >
                  {item.label}
                </Card>
              ))}
            </Space>
          </Card>

          <Card className="panel-card" title="表单列表" style={{ marginTop: 16 }}>
            {loadingForms ? (
              <Skeleton active paragraph={{ rows: 5 }} />
            ) : forms.length === 0 ? (
              <Empty description="暂无表单" />
            ) : (
              <List
                dataSource={forms}
                renderItem={(item) => (
                  <List.Item
                    style={{ cursor: 'pointer' }}
                    onClick={() => handleSelectExisting(item.id)}
                    actions={[<span key="version">v{item.latestVersion}</span>]}
                  >
                    <List.Item.Meta title={item.formName} description={item.formCode} />
                  </List.Item>
                )}
              />
            )}
          </Card>
        </Col>

        <Col xs={24} xl={17}>
          <Card className="panel-card" title="拖拽画布">
            <section
              className="canvas-grid"
              onDragOver={(event) => event.preventDefault()}
              onDrop={(event) => {
                event.preventDefault();
                const type = event.dataTransfer.getData('fieldType');
                if (type) {
                  setFields((prev) => [...prev, createFieldByType(type)]);
                }
              }}
            >
              {fields.length === 0 ? (
                <Typography.Text type="secondary">将左侧组件拖入此区域构建表单。</Typography.Text>
              ) : (
                <Space direction="vertical" size={10} style={{ width: '100%' }}>
                  {fields.map((field, index) => (
                    <Card
                      key={field.id}
                      size="small"
                      title={`字段 ${index + 1}`}
                      extra={
                        <Space>
                          <Button
                            icon={<ArrowUpOutlined />}
                            disabled={index === 0}
                            onClick={() => moveField(field.id, 'up')}
                          />
                          <Button
                            icon={<ArrowDownOutlined />}
                            disabled={index === fields.length - 1}
                            onClick={() => moveField(field.id, 'down')}
                          />
                          <Button
                            icon={<DeleteOutlined />}
                            danger
                            onClick={() => setFields((prev) => prev.filter((item) => item.id !== field.id))}
                          />
                        </Space>
                      }
                    >
                      <Row gutter={8}>
                        <Col xs={24} md={8}>
                          <Input
                            value={field.id}
                            addonBefore="ID"
                            onChange={(event) => updateField(field.id, { id: event.target.value })}
                          />
                        </Col>
                        <Col xs={24} md={8}>
                          <Input
                            value={field.label}
                            addonBefore="标签"
                            onChange={(event) => updateField(field.id, { label: event.target.value })}
                          />
                        </Col>
                        <Col xs={24} md={8}>
                          <Input
                            value={field.placeholder || ''}
                            addonBefore="提示"
                            onChange={(event) => updateField(field.id, { placeholder: event.target.value })}
                          />
                        </Col>
                      </Row>
                      <Divider />
                      <Space>
                        <Typography.Text type="secondary">必填</Typography.Text>
                        <Switch
                          checked={Boolean(field.required)}
                          onChange={(checked) => updateField(field.id, { required: checked })}
                        />
                        <Typography.Text type="secondary">类型：{field.type}</Typography.Text>
                      </Space>
                    </Card>
                  ))}
                </Space>
              )}
            </section>
          </Card>

          <Card className="panel-card" title="实时预览" style={{ marginTop: 16 }}>
            {previewSchema.length === 0 ? (
              <Empty description="请先设计字段" />
            ) : (
              <Form form={previewForm} layout="vertical">
                <DynamicFormRenderer schema={previewSchema} disabled />
              </Form>
            )}
          </Card>
        </Col>
      </Row>
    </section>
  );
}
