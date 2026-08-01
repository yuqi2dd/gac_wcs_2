import {
  downloadCollectionTaskFieldExport,
  getCollectionTaskFieldExportOptions,
  submitCollectionTaskFieldExport,
} from './api';
import type { CollectionFieldExportOptionsResponse } from './types';
import { App, Button, Drawer, Form, Input, Select, Space } from 'antd';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

type FieldExportDrawerProps = {
  open: boolean;
  taskId: string;
  onClose: () => void;
  onSuccess?: () => Promise<void> | void;
};

type FieldExportFormValues = {
  templateId?: string;
};

/**
 * 任务详情「实地文书导出」抽屉。
 * 对齐旧 FieldDocList.jsp：选择文书类型后即时生成并下载单份 docx。
 */
const FieldExportDrawer: React.FC<FieldExportDrawerProps> = ({
  open,
  taskId,
  onClose,
  onSuccess,
}) => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const [form] = Form.useForm<FieldExportFormValues>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionFieldExportOptionsResponse>();

  const loadOptions = async () => {
    setLoading(true);
    try {
      const response = await getCollectionTaskFieldExportOptions(taskId);
      setOptions(response);
      form.setFieldsValue({
        templateId: response.selectedTemplateId || undefined,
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
    const templateLabel =
      options?.templates.find((item) => item.value === values.templateId)?.label ||
      values.templateId ||
      '';
    const confirmed = await new Promise<boolean>((resolve) => {
      modal.confirm({
        title: t('确认导出实地文书'),
        content: t('确认导出文书模板：{{template}}？', { template: templateLabel }),
        onOk: () => resolve(true),
        onCancel: () => resolve(false),
      });
    });
    if (!confirmed) {
      return;
    }

    setSubmitting(true);
    try {
      const result = await submitCollectionTaskFieldExport(taskId, {
        templateId: values.templateId!,
      });
      message.success(t('实地文书已生成'));
      try {
        await downloadCollectionTaskFieldExport(taskId, result.relativePath, result.fileName);
      } catch (error) {
        message.warning(error instanceof Error ? error.message : t('实地文书已生成，但下载失败'));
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
      title={t('实地文书导出')}
      width={560}
      open={open}
      onClose={onClose}
      destroyOnClose
      loading={loading}
      footer={
        <Space>
          <Button onClick={onClose}>{t('取消')}</Button>
          <Button type="primary" loading={submitting} onClick={() => void handleSubmit()}>
            {t('导出')}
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
            label={t('文书模板')}
            name="templateId"
            rules={[{ required: true, message: t('请选择模板') }]}
          >
            <Select placeholder={t('请选择模板')} options={templateOptions} />
          </Form.Item>
        </Form>
      )}
    </Drawer>
  );
};

export default FieldExportDrawer;
