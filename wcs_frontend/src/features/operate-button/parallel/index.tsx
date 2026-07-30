import {
  getCollectionTaskParallelOptions,
  submitCollectionTaskParallel,
} from './api';
import type {
  CollectionParallelOption,
  CollectionParallelOptionsResponse,
} from './types';
import { App, Button, Drawer, Form, Input, Select, Space } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type ParallelDrawerProps = {
  open: boolean;
  taskId: string;
  onClose: () => void;
  onSuccess?: () => Promise<void> | void;
};

type ParallelFormValues = {
  stage?: string;
  targetTaskCategoryId?: string;
  targetPositionId?: string;
  targetUserId?: string;
  memo?: string;
};

const toSelectOptions = (items: CollectionParallelOption[] | undefined) =>
  (items ?? []).map((item) => ({
    label: item.label || item.labelEn || item.value,
    value: item.value,
  }));

/**
 * 任务详情「并行催收」抽屉。
 * 对齐旧 newparallel.jsp：展示当前阶段/处理人，级联选择目标阶段与队列后直接建任务。
 */
const ParallelDrawer: React.FC<ParallelDrawerProps> = ({
  open,
  taskId,
  onClose,
  onSuccess,
}) => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const [form] = Form.useForm<ParallelFormValues>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionParallelOptionsResponse>();

  const stageOptions = useMemo(() => toSelectOptions(options?.stages), [options?.stages]);
  const categoryOptions = useMemo(
    () => toSelectOptions(options?.categories),
    [options?.categories],
  );
  const positionOptions = useMemo(
    () => toSelectOptions(options?.positions),
    [options?.positions],
  );
  const userOptions = useMemo(() => toSelectOptions(options?.users), [options?.users]);
  const userRequired = (options?.users?.length ?? 0) > 0;

  const syncFormValues = (response: CollectionParallelOptionsResponse) => {
    const currentMemo = form.getFieldValue('memo');
    const nextUserId =
      response.users.find((item) => item.value === form.getFieldValue('targetUserId'))?.value ??
      response.users[0]?.value;

    form.setFieldsValue({
      stage: response.selectedStage || undefined,
      targetTaskCategoryId: response.selectedTaskCategoryId || undefined,
      targetPositionId: response.selectedPositionId || undefined,
      targetUserId: nextUserId,
      memo: currentMemo,
    });
  };

  const loadOptions = async (
    stage?: string,
    targetTaskCategoryId?: string,
    targetPositionId?: string,
  ) => {
    setLoading(true);
    try {
      const response = await getCollectionTaskParallelOptions(
        taskId,
        stage,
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

  const handleStageChange = async (value: string) => {
    form.setFieldsValue({
      stage: value,
      targetTaskCategoryId: undefined,
      targetPositionId: undefined,
      targetUserId: undefined,
    });
    await loadOptions(value);
  };

  const handleCategoryChange = async (value: string) => {
    form.setFieldsValue({
      targetTaskCategoryId: value,
      targetPositionId: undefined,
      targetUserId: undefined,
    });
    await loadOptions(form.getFieldValue('stage'), value);
  };

  const handlePositionChange = async (value: string) => {
    form.setFieldsValue({
      targetPositionId: value,
      targetUserId: undefined,
    });
    await loadOptions(
      form.getFieldValue('stage'),
      form.getFieldValue('targetTaskCategoryId'),
      value,
    );
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    if ((options?.stages?.length ?? 0) === 0) {
      message.warning(t('当前案件已覆盖全部可并行阶段，无法再发起并行催收'));
      return;
    }
    if ((options?.positions?.length ?? 0) === 0) {
      message.warning(t('目标任务队列下没有可转发的岗位。'));
      return;
    }

    const stageLabel =
      options?.stages.find((item) => item.value === values.stage)?.label ||
      values.stage ||
      '';
    const currentStages = options?.currentStages || '-';
    const confirmed = await new Promise<boolean>((resolve) => {
      modal.confirm({
        title: t('确认并行催收'),
        content: t('当前案件所在催收阶段：{{currentStages}}确认是否发起并行{{stage}}?', {
          currentStages,
          stage: stageLabel,
        }),
        onOk: () => resolve(true),
        onCancel: () => resolve(false),
      });
    });
    if (!confirmed) {
      return;
    }

    setSubmitting(true);
    try {
      await submitCollectionTaskParallel(taskId, {
        stage: values.stage,
        targetTaskCategoryId: values.targetTaskCategoryId!,
        targetPositionId: values.targetPositionId!,
        ...(values.targetUserId ? { targetUserId: values.targetUserId } : {}),
        ...(values.memo ? { memo: values.memo } : {}),
      });
      message.success(t('并行催收已发起'));
      onClose();
      await onSuccess?.();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Drawer
      title={t('并行催收')}
      width={480}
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
        <Form.Item label={t('当前催收阶段')}>
          <Input value={options?.currentStages || '-'} disabled />
        </Form.Item>
        <Form.Item label={t('当前处理人')}>
          <Input value={options?.currentAssignee || '-'} disabled />
        </Form.Item>
        <Form.Item
          label={t('目标阶段')}
          name="stage"
          rules={[{ required: true, message: t('请选择目标阶段') }]}
        >
          <Select
            placeholder={t('请选择')}
            options={stageOptions}
            onChange={(value) => void handleStageChange(value)}
          />
        </Form.Item>
        <Form.Item
          label={t('任务队列')}
          name="targetTaskCategoryId"
          rules={[{ required: true, message: t('请选择目标任务队列') }]}
        >
          <Select
            placeholder={t('请选择')}
            options={categoryOptions}
            onChange={(value) => void handleCategoryChange(value)}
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
        <Form.Item
          label={t('处理人')}
          name="targetUserId"
          rules={
            userRequired
              ? [{ required: true, message: t('请选择处理人') }]
              : undefined
          }
        >
          <Select
            allowClear={!userRequired}
            disabled={!userRequired}
            options={userOptions}
            placeholder={
              userRequired
                ? `${t('请选择')}${t('处理人')}`
                : t('当前目标队列无需指定处理人')
            }
          />
        </Form.Item>
        <Form.Item
          label={t('备注')}
          name="memo"
          rules={[
            {
              max: 800,
              message: t('备注最大长度为800字符'),
            },
          ]}
        >
          <Input.TextArea rows={6} placeholder={t('请输入备注')} maxLength={800} showCount />
        </Form.Item>
      </Form>
    </Drawer>
  );
};

export default ParallelDrawer;
