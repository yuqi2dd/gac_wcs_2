import { getCollectionTaskSmsOptions, submitCollectionTaskSms } from './api';
import type { CollectionSmsOptionsResponse } from './types';
import { App, Button, Drawer, Form, Input, Radio, Select, Space } from 'antd';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

type SmsDrawerProps = {
  open: boolean;
  taskId: string;
  onClose: () => void;
  onSuccess?: () => Promise<void> | void;
};

type SmsFormValues = {
  templateId?: string;
  receiverMode?: string;
  receiverKey?: string;
  customPhone?: string;
  smsContent?: string;
};

/** 对齐旧 JSP：非 ASCII 按 2 字节计，总长不超过 1000 */
const smsByteLength = (text: string) => text.replace(/[^\x00-\xff]/g, '__').length;

/**
 * 任务详情「短信」抽屉。
 * 对齐旧 SMS.jsp：选模板/收件人预览正文，支持自定义号码，提交写渠道记录。
 */
const SmsDrawer: React.FC<SmsDrawerProps> = ({ open, taskId, onClose, onSuccess }) => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const [form] = Form.useForm<SmsFormValues>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionSmsOptionsResponse>();

  const receiverMode = Form.useWatch('receiverMode', form) ?? '0';

  const loadOptions = async (templateId?: string, receiverKey?: string) => {
    setLoading(true);
    try {
      const response = await getCollectionTaskSmsOptions(taskId, templateId, receiverKey);
      setOptions(response);
      form.setFieldsValue({
        templateId: response.selectedTemplateId || undefined,
        receiverKey: response.selectedReceiverKey || undefined,
        receiverMode: form.getFieldValue('receiverMode') || '0',
        smsContent: response.smsContent || '',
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
    form.setFieldsValue({ receiverMode: '0' });
    void loadOptions();
  }, [form, open, taskId]);

  const handleTemplateChange = async (value: string) => {
    form.setFieldsValue({ templateId: value });
    await loadOptions(value, form.getFieldValue('receiverKey'));
  };

  const handleReceiverChange = async (value: string) => {
    form.setFieldsValue({ receiverKey: value });
    await loadOptions(form.getFieldValue('templateId'), value);
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    if (options?.noTemplate) {
      message.warning(t('不存在模板'));
      return;
    }
    if (options?.noPhoneNbr && values.receiverMode !== '1') {
      message.warning(t('无可用手机号码'));
      return;
    }

    const content = (values.smsContent || '').trim();
    if (!content) {
      message.warning(t('请添加催收短信内容！'));
      return;
    }
    if (smsByteLength(content) > 1000) {
      message.warning(t('短信内容不能超过500个字符！'));
      return;
    }
    if (values.receiverMode === '1') {
      const phone = (values.customPhone || '').trim();
      if (!phone) {
        message.warning(t('手机号码不能为空！'));
        return;
      }
      if (!/^1\d{10}$/.test(phone)) {
        message.warning(t('请输入正确的手机号或电话号码'));
        return;
      }
    }

    const templateLabel =
      options?.templates.find((item) => item.value === values.templateId)?.label ||
      values.templateId ||
      '';
    const confirmed = await new Promise<boolean>((resolve) => {
      modal.confirm({
        title: t('确认发送短信'),
        content: t('确认发送短信模板：{{template}}？', { template: templateLabel }),
        onOk: () => resolve(true),
        onCancel: () => resolve(false),
      });
    });
    if (!confirmed) {
      return;
    }

    setSubmitting(true);
    try {
      await submitCollectionTaskSms(taskId, {
        templateId: values.templateId!,
        receiverMode: values.receiverMode || '0',
        ...(values.receiverMode === '1'
          ? { customPhone: values.customPhone!.trim() }
          : { receiverKey: values.receiverKey }),
        smsContent: content,
      });
      message.success(t('短信发送成功！'));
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
  const receiverOptions = (options?.receivers ?? []).map((item) => ({
    label: item.label || item.phoneNbr || item.receiverKey,
    value: item.receiverKey,
  }));

  return (
    <Drawer
      title={t('短信')}
      width={520}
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
        <Form form={form} layout="vertical" initialValues={{ receiverMode: '0' }}>
          {options?.contractNo ? (
            <Form.Item label={t('合同号')}>
              <Input value={options.contractNo} disabled />
            </Form.Item>
          ) : null}
          <Form.Item
            label={t('短信通知模板')}
            name="templateId"
            rules={[{ required: true, message: t('请选择模板') }]}
          >
            <Select
              placeholder={t('请选择模板')}
              options={templateOptions}
              onChange={(value) => void handleTemplateChange(value)}
            />
          </Form.Item>
          <Form.Item label={t('收件方式')} name="receiverMode">
            <Radio.Group>
              <Radio value="0">{t('请选择手机号码')}</Radio>
              <Radio value="1">{t('自定义号码')}</Radio>
            </Radio.Group>
          </Form.Item>
          {receiverMode === '1' ? (
            <Form.Item
              label={t('手机号码')}
              name="customPhone"
              rules={[{ required: true, message: t('手机号码不能为空！') }]}
            >
              <Input placeholder={t('请输入手机号码')} maxLength={11} />
            </Form.Item>
          ) : (
            <Form.Item
              label={t('请选择手机号码')}
              name="receiverKey"
              rules={[{ required: true, message: t('请选择手机号码') }]}
            >
              <Select
                placeholder={
                  options?.noPhoneNbr ? t('无可用手机号码') : t('请选择手机号码')
                }
                options={receiverOptions}
                disabled={options?.noPhoneNbr}
                onChange={(value) => void handleReceiverChange(value)}
              />
            </Form.Item>
          )}
          <Form.Item
            label={t('内容栏')}
            name="smsContent"
            rules={[{ required: true, message: t('请添加催收短信内容！') }]}
          >
            <Input.TextArea rows={8} placeholder={t('请添加催收短信内容！')} />
          </Form.Item>
        </Form>
      )}
    </Drawer>
  );
};

export default SmsDrawer;
