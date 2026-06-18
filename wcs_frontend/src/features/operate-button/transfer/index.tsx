import {
  getCollectionTaskTransferOptions,
  transferCollectionTask,
} from '@/features/case-manager/collection-tasks/api';
import type {
  CollectionTaskTransferOption,
  CollectionTaskTransferOptionsResponse,
} from '@/features/case-manager/collection-tasks/types';
import { App, Button, Drawer, Form, Select, Space } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type TransferDrawerProps = {
  open: boolean;
  taskId: string;
  onClose: () => void;
  onSuccess?: () => Promise<void> | void;
};

const toSelectOptions = (items: CollectionTaskTransferOption[] | undefined) =>
  (items ?? []).map((item) => ({
    label: item.label || item.labelEn || item.value,
    value: item.value,
  }));

const TransferDrawer: React.FC<TransferDrawerProps> = ({ open, taskId, onClose, onSuccess }) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [form] = Form.useForm<{
    targetTaskCategoryId?: string;
    targetPositionId?: string;
    targetUserId?: string;
  }>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionTaskTransferOptionsResponse>();

  const taskCategoryOptions = useMemo(
    () => toSelectOptions(options?.taskCategories),
    [options?.taskCategories],
  );
  const positionOptions = useMemo(() => toSelectOptions(options?.positions), [options?.positions]);
  const userOptions = useMemo(() => toSelectOptions(options?.users), [options?.users]);

  const syncFormValues = (
    response: CollectionTaskTransferOptionsResponse,
    preferredUserId?: string,
  ) => {
    const nextUserId =
      preferredUserId && response.users.some((item) => item.value === preferredUserId)
        ? preferredUserId
        : undefined;

    form.setFieldsValue({
      targetTaskCategoryId: response.selectedTaskCategoryId || undefined,
      targetPositionId: response.selectedPositionId || undefined,
      targetUserId: nextUserId,
    });
  };

  const loadOptions = async (targetTaskCategoryId?: string, targetPositionId?: string) => {
    setLoading(true);
    try {
      const response = await getCollectionTaskTransferOptions(
        taskId,
        targetTaskCategoryId,
        targetPositionId,
      );
      setOptions(response);
      syncFormValues(response);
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

  const handleTaskCategoryChange = async (value: string) => {
    form.setFieldsValue({
      targetTaskCategoryId: value,
      targetPositionId: undefined,
      targetUserId: undefined,
    });
    await loadOptions(value);
  };

  const handlePositionChange = async (value: string) => {
    const targetTaskCategoryId = form.getFieldValue('targetTaskCategoryId');
    form.setFieldsValue({
      targetPositionId: value,
      targetUserId: undefined,
    });
    await loadOptions(targetTaskCategoryId, value);
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    if ((options?.positions?.length ?? 0) === 0) {
      message.warning(t('目标任务队列下没有可转发的岗位。'));
      return;
    }

    setSubmitting(true);
    try {
      await transferCollectionTask({
        taskId,
        targetTaskCategoryId: values.targetTaskCategoryId!,
        targetPositionId: values.targetPositionId!,
        ...(values.targetUserId ? { targetUserId: values.targetUserId } : {}),
      });
      message.success(t('任务转发成功'));
      onClose();
      await onSuccess?.();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Drawer
      title={t('任务转发')}
      width={420}
      open={open}
      onClose={onClose}
      destroyOnClose
      loading={loading}
      footer={
        <Space>
          <Button onClick={onClose}>{t('取消')}</Button>
          <Button type="primary" loading={submitting} onClick={() => void handleSubmit()}>
            {t('确认')}
          </Button>
        </Space>
      }
    >
      <Form form={form} layout="vertical">
        <Form.Item
          label={t('目标任务队列')}
          name="targetTaskCategoryId"
          rules={[{ required: true, message: t('请选择目标任务队列') }]}
        >
          <Select
            placeholder={t('请选择')}
            options={taskCategoryOptions}
            onChange={(value) => void handleTaskCategoryChange(value)}
          />
        </Form.Item>
        <Form.Item
          label={t('目标岗位')}
          name="targetPositionId"
          rules={[{ required: true, message: t('请选择目标岗位') }]}
        >
          <Select
            placeholder={
              positionOptions.length > 0 ? t('请选择') : t('目标任务队列下没有可转发的岗位')
            }
            options={positionOptions}
            disabled={positionOptions.length === 0}
            onChange={(value) => void handlePositionChange(value)}
          />
        </Form.Item>
        <Form.Item label={t('目标用户')} name="targetUserId">
          <Select
            allowClear
            placeholder={userOptions.length > 0 ? t('请选择') : t('该岗位下没有可选用户')}
            options={userOptions}
            disabled={positionOptions.length === 0}
          />
        </Form.Item>
      </Form>
    </Drawer>
  );
};

export default TransferDrawer;
