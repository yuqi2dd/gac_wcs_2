import { App, Button, Drawer, Form, Input, Select, Space } from 'antd';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  getCollectionTaskStrawOptions,
  submitCollectionTaskStraw,
} from './api';
import type {
  CollectionTaskStrawOptionsResponse,
  CollectionTaskStrawRequest,
} from './types';

type StrawDrawerProps = {
  open: boolean;
  taskId: string;
  onClose: () => void;
  onSuccess?: (
    refreshScope: 'detail' | 'taskList' | 'caseList',
  ) => Promise<void> | void;
};

type StrawFormValues = CollectionTaskStrawRequest;

const HAS_STRAWBUYER_OPTIONS = [
  { label: 'T', value: 'T' },
  { label: 'F', value: 'F' },
] as const;

const hasFullWidthChars = (value?: string) =>
  Array.from(value ?? '').some((char) => char.charCodeAt(0) > 255);

/**
 * 任务详情「代购信息」抽屉。
 * 对齐旧 StrawBuyerInfoMaintain.jsp：PreUpdate 装载、Update 保存，并在 F 场景清空明细字段。
 */
const StrawDrawer: React.FC<StrawDrawerProps> = ({
  open,
  taskId,
  onClose,
  onSuccess,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [form] = Form.useForm<StrawFormValues>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionTaskStrawOptionsResponse>();

  const hasStrawbuyer = Form.useWatch('hasStrawbuyer', form) ?? 'F';
  const detailEnabled = hasStrawbuyer === 'T';

  const loadOptions = async () => {
    setLoading(true);
    try {
      const response = await getCollectionTaskStrawOptions(taskId);
      setOptions(response);
      form.setFieldsValue({
        hasStrawbuyer: response.hasStrawbuyer || 'F',
        strawbuyerName: response.strawbuyerName ?? undefined,
        strawbuyerIdNumber: response.strawbuyerIdNumber ?? undefined,
        strawbuyerContactPhone: response.strawbuyerContactPhone ?? undefined,
        strawbuyerResidentialAddress:
          response.strawbuyerResidentialAddress ?? undefined,
        strawbuyerWorkAddress: response.strawbuyerWorkAddress ?? undefined,
        strawbuyerUnitAddress: response.strawbuyerUnitAddress ?? undefined,
      });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!open) {
      setOptions(undefined);
      form.resetFields();
      return;
    }
    void loadOptions();
  }, [form, open, taskId]);

  const clearDetailFields = () => {
    form.setFieldsValue({
      strawbuyerName: undefined,
      strawbuyerIdNumber: undefined,
      strawbuyerContactPhone: undefined,
      strawbuyerResidentialAddress: undefined,
      strawbuyerWorkAddress: undefined,
      strawbuyerUnitAddress: undefined,
    });
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      const response = await submitCollectionTaskStraw(taskId, {
        ...values,
        hasStrawbuyer: values.hasStrawbuyer ?? 'F',
      });
      message.success(t('代购信息已保存'));
      onClose();
      await onSuccess?.(response.refreshScope);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Drawer
      title={t('代购信息')}
      width={720}
      open={open}
      onClose={onClose}
      destroyOnClose
      loading={loading}
      footer={
        <Space>
          <Button onClick={onClose}>{t('取消')}</Button>
          <Button
            type="primary"
            loading={submitting}
            onClick={() => void handleSubmit()}
          >
            {t('确定')}
          </Button>
        </Space>
      }
    >
      <Form
        form={form}
        layout="vertical"
        onValuesChange={(changedValues) => {
          // 对齐旧页面：切换为 F 时立刻清空并禁用代购人明细字段。
          if (
            'hasStrawbuyer' in changedValues &&
            changedValues.hasStrawbuyer === 'F'
          ) {
            clearDetailFields();
          }
        }}
      >
        {options?.contractNo ? (
          <Form.Item label={t('合同号')}>
            <Input value={options.contractNo} disabled />
          </Form.Item>
        ) : null}
        <Form.Item
          label={t('代购标识')}
          name="hasStrawbuyer"
          rules={[{ required: true, message: t('请选择代购标识') }]}
        >
          <Select options={HAS_STRAWBUYER_OPTIONS} />
        </Form.Item>
        <Form.Item
          label={t('代购人姓名')}
          name="strawbuyerName"
          rules={[{ max: 50, message: t('长度不能超过50') }]}
        >
          <Input maxLength={50} disabled={!detailEnabled} />
        </Form.Item>
        <Form.Item
          label={t('代购人证件号')}
          name="strawbuyerIdNumber"
          rules={[
            { max: 50, message: t('长度不能超过50') },
            {
              validator: async (_, value?: string) => {
                if (hasFullWidthChars(value)) {
                  return Promise.reject(new Error(t('代购人证件号格式不正确')));
                }
                return Promise.resolve();
              },
            },
          ]}
        >
          <Input maxLength={50} disabled={!detailEnabled} />
        </Form.Item>
        <Form.Item
          label={t('联系电话')}
          name="strawbuyerContactPhone"
          rules={[
            { max: 50, message: t('长度不能超过50') },
            {
              validator: async (_, value?: string) => {
                if (hasFullWidthChars(value)) {
                  return Promise.reject(new Error(t('联系电话格式不正确')));
                }
                return Promise.resolve();
              },
            },
          ]}
        >
          <Input maxLength={50} disabled={!detailEnabled} />
        </Form.Item>
        <Form.Item
          label={t('居住地址')}
          name="strawbuyerResidentialAddress"
          rules={[{ max: 100, message: t('长度不能超过100') }]}
        >
          <Input maxLength={100} disabled={!detailEnabled} />
        </Form.Item>
        <Form.Item
          label={t('工作地址')}
          name="strawbuyerWorkAddress"
          rules={[{ max: 100, message: t('长度不能超过100') }]}
        >
          <Input maxLength={100} disabled={!detailEnabled} />
        </Form.Item>
        <Form.Item
          label={t('单位地址')}
          name="strawbuyerUnitAddress"
          rules={[{ max: 100, message: t('长度不能超过100') }]}
        >
          <Input maxLength={100} disabled={!detailEnabled} />
        </Form.Item>
      </Form>
    </Drawer>
  );
};

export default StrawDrawer;
