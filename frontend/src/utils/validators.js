import { z } from 'zod';

export const loginSchema = z.object({
  username: z.string().min(1, '请输入用户名'),
  password: z.string().min(1, '请输入密码')
});

export const formMetaSchema = z.object({
  formCode: z
    .string()
    .min(2, '表单编码至少2位')
    .max(64, '表单编码最多64位')
    .regex(/^[A-Z0-9_]+$/, '表单编码仅支持大写字母、数字、下划线'),
  formName: z.string().min(2, '表单名称至少2位').max(128, '表单名称最多128位'),
  description: z.string().max(512, '描述最多512位').optional().or(z.literal(''))
});

export const processMetaSchema = z.object({
  modelKey: z
    .string()
    .min(2, '流程编码至少2位')
    .max(64, '流程编码最多64位')
    .regex(/^[A-Z0-9_]+$/, '流程编码仅支持大写字母、数字、下划线'),
  modelName: z.string().min(2, '流程名称至少2位').max(128, '流程名称最多128位'),
  formCode: z.string().min(1, '请选择绑定表单'),
  description: z.string().max(512, '描述最多512位').optional().or(z.literal(''))
});

export const startWorkOrderSchema = z.object({
  title: z.string().min(2, '工单标题至少2位').max(128, '工单标题最多128位'),
  processModelKey: z.string().min(1, '请选择流程')
});
