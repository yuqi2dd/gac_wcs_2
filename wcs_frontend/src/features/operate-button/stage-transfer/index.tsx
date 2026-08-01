import {
  getCollectionTaskStageTransferOptions,
  submitCollectionTaskStageTransfer,
} from './api';
import type { CollectionStageTransferOptionsResponse } from './types';
import { App, Button, Drawer, Form, Input, Radio, Select, Space } from 'antd';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

type StageTransferDrawerProps = {
  open: boolean;
  taskId: string;
  onClose: () => void;
  /** 申请成功后仅关弹窗；不对齐 getNextTask / 刷新详情 */
  onSuccess?: () => Promise<void> | void;
};

type StageTransferFormValues = {
  expectedTo?: string;
  approver?: string;
  comment?: string;
};

/** 申请侧核销阶段码（连字符），与审批侧 PRE_WRTOFF 不同 */
const STAGE_WRITEOFF = 'PRE-WRTOFF';

/**
 * 任务详情「转阶段申请」抽屉。
 * 对齐旧 stagetransfer.jsp：选目标阶段与上级审批人，提交后写审批流，不改当前任务。
 */
const StageTransferDrawer: React.FC<StageTransferDrawerProps> = ({
  open,
  taskId,
  onClose,
  onSuccess,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [form] = Form.useForm<StageTransferFormValues>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionStageTransferOptionsResponse>();

  const loadOptions = async () => {
    setLoading(true);
    try {
      const response = await getCollectionTaskStageTransferOptions(taskId);
      setOptions(response);
      const firstApprover = response.approvers?.[0]?.value;
      form.setFieldsValue({
        expectedTo: undefined,
        approver: firstApprover,
        comment: undefined,
      });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!open) {
      form.resetFields();
      setOptions(undefined);
      return;
    }
    void loadOptions();
  }, [form, open, taskId]);

  const handleSubmit = async () => {
    const values = await form.validateFields();
    const expectedTo = values.expectedTo;
    if (!expectedTo) {
      message.warning(t('请选择转入阶段！'));
      return;
    }
    if (!values.approver) {
      message.warning(t('请选择审批人！'));
      return;
    }
    // ABS=Y 禁止申请转核销（对齐旧 JSP 硬编码）
    if (expectedTo === STAGE_WRITEOFF && (options?.absFlag || '').toUpperCase() === 'Y') {
      message.warning(t('ABS标识为“Y”,该案件不能申请转核销'));
      return;
    }
    const comment = (values.comment || '').trim();
    if (comment.length > 500) {
      message.warning(t('备注不能超过500个字符'));
      return;
    }

    setSubmitting(true);
    try {
      await submitCollectionTaskStageTransfer(taskId, {
        expectedTo,
        approver: values.approver,
        ...(comment ? { comment } : {}),
      });
      message.success(t('转阶段申请已提交'));
      onClose();
      await onSuccess?.();
    } finally {
      setSubmitting(false);
    }
  };

  const stageOptions = (options?.stageOptions ?? []).map((item) => ({
    label: item.label || item.value,
    value: item.value,
  }));
  const approverOptions = (options?.approvers ?? []).map((item) => ({
    label: item.label || item.value,
    value: item.value,
  }));

  return (
    <Drawer
      title={t('转阶段申请')}
      width={480}
      open={open}
      onClose={onClose}
      destroyOnClose
      loading={loading}
      footer={
        <Space>
          <Button onClick={onClose}>{t('取消')}</Button>
          <Button type="primary" loading={submitting} onClick={() => void handleSubmit()}>
            {t('确定')}
          </Button>
        </Space>
      }
    >
      <Form form={form} layout="vertical">
        <Form.Item label={t('当前催收阶段')}>
          <Input value={options?.currentStageLabel || ''} disabled />
        </Form.Item>
        <Form.Item label={t('当前用户')}>
          <Input value={options?.taskAssignee || ''} disabled />
        </Form.Item>
        <Form.Item
          label={t('转催收阶段至')}
          name="expectedTo"
          rules={[{ required: true, message: t('请选择转入阶段！') }]}
        >
          <Radio.Group options={stageOptions} />
        </Form.Item>
        <Form.Item
          label={t('审批人')}
          name="approver"
          rules={[{ required: true, message: t('请选择审批人！') }]}
        >
          <Select
            placeholder={t('请选择审批人！')}
            options={approverOptions}
            allowClear
            showSearch
            optionFilterProp="label"
          />
        </Form.Item>
        <Form.Item
          label={t('备注')}
          name="comment"
          rules={[{ max: 500, message: t('备注不能超过500个字符') }]}
        >
          <Input.TextArea rows={6} maxLength={500} showCount placeholder={t('备注')} />
        </Form.Item>
      </Form>
    </Drawer>
  );
};

export default StageTransferDrawer;
