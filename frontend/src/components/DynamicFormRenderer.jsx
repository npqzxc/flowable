import React from 'react';
import { DatePicker, Form, Input, InputNumber } from 'antd';

export default function DynamicFormRenderer({ schema = [], disabled = false }) {
  return (
    <>
      {schema.map((field) => {
        const commonProps = {
          key: field.id,
          name: field.id,
          label: field.label,
          rules: field.required ? [{ required: true, message: `请输入${field.label}` }] : []
        };

        if (field.type === 'textarea') {
          return (
            <Form.Item {...commonProps}>
              <Input.TextArea rows={4} placeholder={field.placeholder || `请输入${field.label}`} disabled={disabled} />
            </Form.Item>
          );
        }

        if (field.type === 'number') {
          return (
            <Form.Item {...commonProps}>
              <InputNumber style={{ width: '100%' }} placeholder={field.placeholder || `请输入${field.label}`} disabled={disabled} />
            </Form.Item>
          );
        }

        if (field.type === 'date') {
          return (
            <Form.Item {...commonProps}>
              <DatePicker style={{ width: '100%' }} placeholder={field.placeholder || `请选择${field.label}`} disabled={disabled} />
            </Form.Item>
          );
        }

        return (
          <Form.Item {...commonProps}>
            <Input placeholder={field.placeholder || `请输入${field.label}`} disabled={disabled} />
          </Form.Item>
        );
      })}
    </>
  );
}
