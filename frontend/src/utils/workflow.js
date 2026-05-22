export function uid(prefix) {
  return `${prefix}_${Math.random().toString(36).slice(2, 9)}`;
}

export function createFieldByType(type) {
  const id = uid('field');
  const defaults = {
    input: { label: '单行输入', placeholder: '请输入内容' },
    textarea: { label: '多行输入', placeholder: '请输入详细内容' },
    number: { label: '数字输入', placeholder: '请输入数字' },
    date: { label: '日期选择', placeholder: '请选择日期' }
  };

  return {
    id,
    type,
    label: defaults[type]?.label || '字段',
    placeholder: defaults[type]?.placeholder || '',
    required: true
  };
}

export function createNodeTemplate() {
  return {
    id: uid('node'),
    name: '审批节点',
    assignee: ''
  };
}

export function buildBpmnXml(modelKey, modelName, nodes) {
  const safeKey = modelKey || 'PROCESS_DEMO';
  const safeName = modelName || '流程示例';

  const parts = [];
  parts.push('<?xml version="1.0" encoding="UTF-8"?>');
  parts.push(
    '<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:flowable="http://flowable.org/bpmn" targetNamespace="http://www.example.com/workorder">'
  );
  parts.push(`<process id="${safeKey}" name="${safeName}" isExecutable="true">`);
  parts.push('<startEvent id="startEvent" name="开始"/>');

  nodes.forEach((node, index) => {
    const taskId = `task_${index + 1}`;
    const gatewayId = `gateway_${index + 1}`;

    parts.push(`<userTask id="${taskId}" name="${node.name || `审批${index + 1}`}" flowable:assignee="${node.assignee || ''}">`);
    parts.push('<extensionElements>');
    parts.push(
      '<flowable:taskListener event="create" class="com.example.workorder.flowable.DefaultTaskCreateListener"/>'
    );
    parts.push('</extensionElements>');
    parts.push('</userTask>');
    parts.push(`<exclusiveGateway id="${gatewayId}" name="${node.name || `审批${index + 1}`}结果"/>`);
  });

  parts.push('<endEvent id="end_approved" name="审批通过"/>');
  parts.push('<endEvent id="end_rejected" name="审批驳回"/>');

  if (nodes.length === 0) {
    parts.push('<sequenceFlow id="flow_start_approved" sourceRef="startEvent" targetRef="end_approved"/>');
  } else {
    parts.push('<sequenceFlow id="flow_start_task_1" sourceRef="startEvent" targetRef="task_1"/>');
  }

  nodes.forEach((_, index) => {
    const taskId = `task_${index + 1}`;
    const gatewayId = `gateway_${index + 1}`;
    const nextTaskId = `task_${index + 2}`;

    parts.push(`<sequenceFlow id="flow_${taskId}_${gatewayId}" sourceRef="${taskId}" targetRef="${gatewayId}"/>`);

    if (index === nodes.length - 1) {
      parts.push(
        `<sequenceFlow id="flow_${gatewayId}_approved" sourceRef="${gatewayId}" targetRef="end_approved"><conditionExpression xsi:type="tFormalExpression"><![CDATA[${'${approved}'}]]></conditionExpression></sequenceFlow>`
      );
    } else {
      parts.push(
        `<sequenceFlow id="flow_${gatewayId}_${nextTaskId}" sourceRef="${gatewayId}" targetRef="${nextTaskId}"><conditionExpression xsi:type="tFormalExpression"><![CDATA[${'${approved}'}]]></conditionExpression></sequenceFlow>`
      );
    }

    parts.push(
      `<sequenceFlow id="flow_${gatewayId}_rejected" sourceRef="${gatewayId}" targetRef="end_rejected"><conditionExpression xsi:type="tFormalExpression"><![CDATA[${'${!approved}'}]]></conditionExpression></sequenceFlow>`
    );
  });

  parts.push('</process>');
  parts.push('</definitions>');

  return parts.join('');
}
