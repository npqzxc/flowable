import React, { useEffect, useMemo, useState } from 'react';
import { Button, Card, Form, Input, Select, Space, Spin, Typography, message } from 'antd';
import dayjs from 'dayjs';

import { formApi, processApi, userApi, workOrderApi } from '../api/modules';
import DynamicFormRenderer from '../components/DynamicFormRenderer';
import { startWorkOrderSchema } from '../utils/validators';

function normalizeFormData(values, schema) {
  const payload = { ...values };
  schema.forEach((field) => {
    if (field.type === 'date' && values[field.id]) {
      payload[field.id] = dayjs(values[field.id]).format('YYYY-MM-DD');
    }
  });
  return payload;
}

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

export default function WorkOrderLaunchPage() {
  const [processes, setProcesses] = useState([]);
  const [users, setUsers] = useState([]);
  const [loadingBase, setLoadingBase] = useState(true);
  const [schemaLoading, setSchemaLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const [meta, setMeta] = useState({
    title: '',
    processModelKey: '',
    ccUsers: []
  });
  const [schema, setSchema] = useState([]);

  const [form] = Form.useForm();

  async function loadBase() {
    setLoadingBase(true);
    try {
      const [processRes, userRes] = await Promise.all([processApi.list(), userApi.list()]);
      setProcesses(processRes || []);
      setUsers(userRes || []);
    } finally {
      setLoadingBase(false);
    }
  }

  useEffect(() => {
    loadBase();
  }, []);

  async function handleProcessChange(modelKey) {
    setMeta((prev) => ({ ...prev, processModelKey: modelKey }));
    setSchema([]);
    form.resetFields();

    if (!modelKey) {
      return;
    }

    setSchemaLoading(true);
    try {
      const process = await processApi.detail(modelKey);
      const latestForm = await formApi.latestByCode(process.formCode);
      setSchema(parseSchema(latestForm.latestSchemaJson));
    } finally {
      setSchemaLoading(false);
    }
  }

  const userOptions = useMemo(
    () =>
      users.map((user) => ({
        label: `${user.displayName} (${user.username})`,
        value: user.username
      })),
    [users]
  );

  async function submit() {
    const check = startWorkOrderSchema.safeParse({
      title: meta.title,
      processModelKey: meta.processModelKey
    });
    if (!check.success) {
      message.warning(check.error.issues[0].message);
      return;
    }

    if (schema.length === 0) {
      message.warning('当前流程未绑定可用表单');
      return;
    }

    const formValues = await form.validateFields();

    setSubmitting(true);
    try {
      await workOrderApi.start({
        title: meta.title,
        processModelKey: meta.processModelKey,
        formData: normalizeFormData(formValues, schema),
        ccUsers: meta.ccUsers
      });
      message.success('工单发起成功');
      setMeta({ title: '', processModelKey: meta.processModelKey, ccUsers: [] });
      form.resetFields();
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section>
      <Typography.Title level={3} style={{ marginTop: 0 }}>
        发起工单
      </Typography.Title>
      <Typography.Paragraph type="secondary">选择流程并填写动态表单，提交后自动进入审批流转。</Typography.Paragraph>

      <Card className="panel-card" loading={loadingBase}>
        <Space direction="vertical" style={{ width: '100%' }} size={14}>
          <Input
            value={meta.title}
            onChange={(event) => setMeta((prev) => ({ ...prev, title: event.target.value }))}
            placeholder="工单标题"
          />
          <Select
            placeholder="选择流程"
            value={meta.processModelKey || undefined}
            options={processes.map((item) => ({
              label: `${item.modelName} (${item.modelKey})`,
              value: item.modelKey
            }))}
            onChange={handleProcessChange}
          />
          <Select
            mode="multiple"
            value={meta.ccUsers}
            options={userOptions}
            onChange={(values) => setMeta((prev) => ({ ...prev, ccUsers: values }))}
            placeholder="选择抄送人（可选）"
          />

          <Card size="small" title="动态表单">
            {schemaLoading ? (
              <div style={{ display: 'flex', justifyContent: 'center', padding: '24px 0' }}>
                <Spin />
              </div>
            ) : (
              <Form form={form} layout="vertical">
                <DynamicFormRenderer schema={schema} />
              </Form>
            )}
          </Card>

          <Button type="primary" loading={submitting} onClick={submit}>
            提交工单
          </Button>
        </Space>
      </Card>
    </section>
  );
}
