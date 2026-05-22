import React from 'react';
import { Button, Card, Input, Select, Space, Typography } from 'antd';
import { DeleteOutlined, ArrowLeftOutlined, ArrowRightOutlined } from '@ant-design/icons';

export default function ProcessCanvas({ nodes, users, onDropPalette, onReorder, onChangeNode, onRemove }) {
  return (
    <section
      className="canvas-grid"
      onDragOver={(event) => event.preventDefault()}
      onDrop={(event) => {
        event.preventDefault();
        const type = event.dataTransfer.getData('paletteType');
        if (type === 'approval-node') {
          onDropPalette();
        }
      }}
      style={{ position: 'relative' }}
    >
      {nodes.length === 0 ? (
        <Typography.Text type="secondary">将左侧“审批节点”拖拽到此区域开始设计流程。</Typography.Text>
      ) : null}

      <div style={{ display: 'flex', gap: 16, alignItems: 'flex-start', minHeight: 160 }}>
        {nodes.map((node, index) => (
          <div
            key={node.id}
            className="node-card draggable-item"
            draggable
            onDragStart={(event) => event.dataTransfer.setData('dragNodeId', node.id)}
            onDragOver={(event) => event.preventDefault()}
            onDrop={(event) => {
              event.preventDefault();
              const dragNodeId = event.dataTransfer.getData('dragNodeId');
              if (dragNodeId && dragNodeId !== node.id) {
                onReorder(dragNodeId, node.id);
              }
            }}
          >
            <Card
              size="small"
              title={`审批节点 ${index + 1}`}
              extra={
                <Button
                  type="text"
                  size="small"
                  danger
                  icon={<DeleteOutlined />}
                  onClick={() => onRemove(node.id)}
                />
              }
              bodyStyle={{ padding: 10 }}
            >
              <Space direction="vertical" style={{ width: '100%' }} size={8}>
                <Input
                  value={node.name}
                  onChange={(event) => onChangeNode(node.id, { name: event.target.value })}
                  placeholder="节点名称"
                />
                <Select
                  placeholder="选择审批人"
                  options={users.map((user) => ({
                    label: `${user.displayName} (${user.username})`,
                    value: user.username
                  }))}
                  value={node.assignee || undefined}
                  onChange={(value) => onChangeNode(node.id, { assignee: value })}
                />
                <Space size={6}>
                  <Button
                    icon={<ArrowLeftOutlined />}
                    disabled={index === 0}
                    onClick={() => onReorder(node.id, nodes[index - 1].id)}
                  >
                    左移
                  </Button>
                  <Button
                    icon={<ArrowRightOutlined />}
                    disabled={index === nodes.length - 1}
                    onClick={() => onReorder(node.id, nodes[index + 1].id)}
                  >
                    右移
                  </Button>
                </Space>
              </Space>
            </Card>
          </div>
        ))}
      </div>

      {nodes.length > 1 ? (
        <svg
          viewBox={`0 0 ${nodes.length * 196} 80`}
          width="100%"
          height="80"
          style={{ marginTop: 8 }}
          aria-label="流程节点连接线"
        >
          {nodes.slice(0, -1).map((node, index) => {
            const x1 = index * 196 + 164;
            const x2 = (index + 1) * 196 + 20;
            return (
              <g key={`line_${node.id}`}>
                <line x1={x1} y1={36} x2={x2} y2={36} stroke="#69a6c2" strokeWidth="2.5" />
                <polygon points={`${x2 - 8},31 ${x2},36 ${x2 - 8},41`} fill="#69a6c2" />
              </g>
            );
          })}
        </svg>
      ) : null}
    </section>
  );
}
