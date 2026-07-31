import {
  downloadCollectionTaskLetter,
  getCollectionTaskLetterOptions,
  submitCollectionTaskLetter,
} from './api';
import type { CollectionLetterOptionsResponse } from './types';
import { App, Button, Drawer, Form, Input, Radio, Select, Space } from 'antd';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

type LetterDrawerProps = {
  open: boolean;
  taskId: string;
  onClose: () => void;
  onSuccess?: () => Promise<void> | void;
};

type LetterFormValues = {
  templateId?: string;
  receiverKey?: string;
};

/**
 * 任务详情「信函」抽屉。
 * 对齐旧 Letter.jsp：选模板与通讯地址后生成 Word 落盘，并提供下载。
 */
const LetterDrawer: React.FC<LetterDrawerProps> = ({
  open,
  taskId,
  onClose,
  onSuccess,
}) => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const [form] = Form.useForm<LetterFormValues>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionLetterOptionsResponse>();

  const loadOptions = async () => {
    setLoading(true);
    try {
      const response = await getCollectionTaskLetterOptions(taskId);
      setOptions(response);
      form.setFieldsValue({
        templateId: response.selectedTemplateId || undefined,
        receiverKey: response.selectedReceiverKey || undefined,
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
    if (options?.noTemplate) {
      message.warning(t('不存在模板'));
      return;
    }
    if (options?.noAddress) {
      message.warning(t('无可用通讯地址'));
      return;
    }

    const templateLabel =
      options?.templates.find((item) => item.value === values.templateId)?.label ||
      values.templateId ||
      '';
    const confirmed = await new Promise<boolean>((resolve) => {
      modal.confirm({
        title: t('确认发送信函'),
        content: t('确认发送信函模板：{{template}}？', { template: templateLabel }),
        onOk: () => resolve(true),
        onCancel: () => resolve(false),
      });
    });
    if (!confirmed) {
      return;
    }

    setSubmitting(true);
    try {
      const result = await submitCollectionTaskLetter(taskId, {
        templateId: values.templateId!,
        receiverKey: values.receiverKey!,
      });
      message.success(t('信函已生成'));
      try {
        await downloadCollectionTaskLetter(
          taskId,
          result.relativePath,
          result.fileName,
        );
      } catch (error) {
        message.warning(
          error instanceof Error ? error.message : t('信函已生成，但下载失败'),
        );
      }
      onClose();
      await onSuccess?.();
    } finally {
      setSubmitting(false);
    }
  };

  const templateOptions = (options?.templates ?? []).map((item) => ({
    label: item.label || item.value,
    value: item.value,
  }));

  return (
    <Drawer
      title={t('信函')}
      width={560}
      open={open}
      onClose={onClose}
      destroyOnClose
      loading={loading}
      footer={
        <Space>
          <Button onClick={onClose}>{t('取消')}</Button>
          <Button type="primary" loading={submitting} onClick={() => void handleSubmit()}>
            {t('发送')}
          </Button>
        </Space>
      }
    >
      {options?.noTemplate ? (
        <div>{t('不存在模板')}</div>
      ) : (
        <Form form={form} layout="vertical">
          {options?.contractNo ? (
            <Form.Item label={t('合同号')}>
              <Input value={options.contractNo} disabled />
            </Form.Item>
          ) : null}
          <Form.Item
            label={t('信函模板')}
            name="templateId"
            rules={[{ required: true, message: t('请选择模板') }]}
          >
            <Select placeholder={t('请选择模板')} options={templateOptions} />
          </Form.Item>
          <Form.Item
            label={t('通讯地址')}
            name="receiverKey"
            rules={[{ required: true, message: t('请选择通讯地址') }]}
          >
            {options?.noAddress ? (
              <div>{t('无可用通讯地址')}</div>
            ) : (
              <Radio.Group style={{ width: '100%' }}>
                <Space direction="vertical" style={{ width: '100%' }}>
                  {(options?.receivers ?? []).map((item) => (
                    <Radio key={item.receiverKey} value={item.receiverKey}>
                      {item.label || item.receiverKey}
                    </Radio>
                  ))}
                </Space>
              </Radio.Group>
            )}
          </Form.Item>
        </Form>
      )}
    </Drawer>
  );
};

export default LetterDrawer;
