import {
  closeClosingCollectionTask,
  closeManualCollectionTask,
  getCollectionActionOptions,
  saveCollectionAction,
} from '@/features/case-manager/collection-tasks/api';
import type {
  CollectionActionOption,
  CollectionActionOptionsResponse,
  CollectionTaskDetailDto,
} from '@/features/case-manager/collection-tasks/types';
import {
  CheckOutlined,
  CloseCircleOutlined,
  StepForwardOutlined,
} from '@ant-design/icons';
import { App, Button, DatePicker, Drawer, Form, Input, Select, Space } from 'antd';
import type { Dayjs } from 'dayjs';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type CollectionActionDrawerProps = {
  detail: CollectionTaskDetailDto;
  open: boolean;
  onClose: () => void;
  onNext: () => Promise<void>;
  onClosed: () => void;
  /** 确认保存成功后刷新当前详情 */
  onSaved: () => Promise<void> | void;
};

type CollectionActionFormValues = {
  collectionCode?: string;
  ptpAmount?: string;
  ptpDate?: Dayjs;
  linkMan?: string;
  linkMethod?: string;
  notifyDate?: Dayjs;
  memo?: string;
};

const DATE_TIME_FMT = 'YYYY-MM-DD HH:mm:ss';

/**
 * 任务处理催收行动抽屉：行动代码、PTP、联系人方式与确认/跳过。
 */
const CollectionActionDrawer: React.FC<CollectionActionDrawerProps> = ({
  detail,
  open,
  onClose,
  onNext,
  onClosed,
  onSaved,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [form] = Form.useForm<CollectionActionFormValues>();
  const [loadingOptions, setLoadingOptions] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionActionOptionsResponse>();
  const [selectedCode, setSelectedCode] = useState<CollectionActionOption>();

  const ptpEnabled = selectedCode?.ptpFlag === 'Y';

  const collectionCodeOptions = useMemo(
    () =>
      (options?.collectionCodes ?? []).map((item) => ({
        value: item.value,
        label: item.label || item.value,
      })),
    [options?.collectionCodes],
  );

  const linkManOptions = useMemo(
    () =>
      (options?.linkMan ?? []).map((item) => ({
        value: item.value,
        label: item.label || item.value,
      })),
    [options?.linkMan],
  );

  const linkMethodOptions = useMemo(
    () =>
      (options?.linkMethod ?? []).map((item) => ({
        value: item.value,
        label: item.label || item.value,
      })),
    [options?.linkMethod],
  );

  useEffect(() => {
    if (!open) {
      return;
    }
    let cancelled = false;
    const loadOptions = async () => {
      setLoadingOptions(true);
      try {
        const response = await getCollectionActionOptions(detail.taskId);
        if (cancelled) {
          return;
        }
        setOptions(response);
        form.resetFields();
        setSelectedCode(undefined);
        if (response.linkMan?.[0]?.value) {
          form.setFieldValue('linkMan', response.linkMan[0].value);
        }
        if (response.linkMethod?.[0]?.value) {
          form.setFieldValue('linkMethod', response.linkMethod[0].value);
        }
      } catch (error) {
        if (!cancelled) {
          message.error(error instanceof Error ? error.message : t('加载催收行动选项失败'));
        }
      } finally {
        if (!cancelled) {
          setLoadingOptions(false);
        }
      }
    };
    void loadOptions();
    return () => {
      cancelled = true;
    };
  }, [detail.taskId, form, message, open, t]);

  /** 选中行动代码后切换 PTP 可用性，并按预约天数预填约会时间。 */
  const handleCollectionCodeChange = (value?: string) => {
    const code = (options?.collectionCodes ?? []).find((item) => item.value === value);
    setSelectedCode(code);
    form.setFieldsValue({
      ptpAmount: undefined,
      ptpDate: undefined,
    });
    if (!code) {
      return;
    }
    const base = options?.businessDateTime
      ? dayjs(options.businessDateTime, DATE_TIME_FMT)
      : dayjs();
    const appointDay = Number(code.appointDay ?? 0);
    if (base.isValid()) {
      form.setFieldValue('notifyDate', base.add(Number.isFinite(appointDay) ? appointDay : 0, 'day'));
    }
  };

  const buildPayload = async (getNext: boolean) => {
    const values = await form.validateFields();
    const code = (options?.collectionCodes ?? []).find(
      (item) => item.value === values.collectionCode,
    );
    if (!code) {
      throw new Error(t('请选择行动代码'));
    }
    if (code.ptpFlag === 'Y') {
      const amount = String(values.ptpAmount ?? '').trim();
      if (!amount || !/^\d+(\.\d{1,2})?$/.test(amount)) {
        throw new Error(t('请输入正确的承诺金额'));
      }
      if (!values.ptpDate) {
        throw new Error(t('请选择承诺日期'));
      }
    }
    return {
      collectionCodeId: code.value,
      ptpFlag: code.ptpFlag || 'N',
      ptpAmount: values.ptpAmount?.trim(),
      ptpDate: values.ptpDate ? values.ptpDate.format(DATE_TIME_FMT) : undefined,
      linkMan: values.linkMan,
      linkMethod: values.linkMethod,
      notifyDate: values.notifyDate ? values.notifyDate.format(DATE_TIME_FMT) : undefined,
      memo: values.memo,
      getNext,
    };
  };

  const handleConfirm = async (getNext: boolean) => {
    setSubmitting(true);
    try {
      const payload = await buildPayload(getNext);
      const result = await saveCollectionAction(detail.taskId, payload);
      message.success(t('催收行动已确认'));
      onClose();
      if (result.closeReview) {
        onClosed();
        return;
      }
      if (getNext) {
        await onNext();
        return;
      }
      await onSaved();
    } catch (error) {
      if (error instanceof Error && error.message) {
        message.error(error.message);
      }
    } finally {
      setSubmitting(false);
    }
  };

  const handleSkip = async () => {
    setSubmitting(true);
    try {
      await onNext();
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Drawer
      title={t('催收行动')}
      width={460}
      open={open}
      onClose={onClose}
      destroyOnClose
      footer={
        <Space wrap>
          <Button
            icon={<CheckOutlined />}
            type="primary"
            loading={submitting}
            disabled={loadingOptions}
            onClick={() => void handleConfirm(false)}
          >
            {t('确认')}
          </Button>
          <Button
            icon={<StepForwardOutlined />}
            loading={submitting}
            disabled={loadingOptions}
            onClick={() => void handleConfirm(true)}
          >
            {t('确认&处理下一任务')}
          </Button>
          <Button loading={submitting} onClick={() => void handleSkip()}>
            {t('跳过&处理下一任务')}
          </Button>
        </Space>
      }
    >
      <Form form={form} layout="vertical" disabled={loadingOptions || submitting}>
        <Form.Item
          label={t('行动代码')}
          name="collectionCode"
          rules={[{ required: true, message: t('请选择行动代码') }]}
        >
          <Select
            showSearch
            optionFilterProp="label"
            placeholder={t('请选择')}
            options={collectionCodeOptions}
            onChange={handleCollectionCodeChange}
          />
        </Form.Item>
        <Form.Item
          label={t('承诺金额')}
          name="ptpAmount"
          rules={
            ptpEnabled
              ? [
                  { required: true, message: t('请输入承诺金额') },
                  {
                    pattern: /^\d+(\.\d{1,2})?$/,
                    message: t('请输入正确的承诺金额'),
                  },
                ]
              : undefined
          }
        >
          <Input placeholder={t('请输入')} disabled={!ptpEnabled} />
        </Form.Item>
        <Form.Item
          label={t('承诺日期')}
          name="ptpDate"
          rules={ptpEnabled ? [{ required: true, message: t('请选择承诺日期') }] : undefined}
        >
          <DatePicker
            showTime
            style={{ width: '100%' }}
            format={DATE_TIME_FMT}
            disabled={!ptpEnabled}
          />
        </Form.Item>
        <Form.Item label={t('联系人')} name="linkMan">
          <Select placeholder={t('请选择')} options={linkManOptions} />
        </Form.Item>
        <Form.Item label={t('联系方式')} name="linkMethod">
          <Select placeholder={t('请选择')} options={linkMethodOptions} />
        </Form.Item>
        <Form.Item label={t('约会时间')} name="notifyDate">
          <DatePicker showTime style={{ width: '100%' }} format={DATE_TIME_FMT} />
        </Form.Item>
        <Form.Item label={t('备注')} name="memo">
          <Input.TextArea rows={5} placeholder={t('请输入')} />
        </Form.Item>
      </Form>

      <Space direction="vertical" style={{ width: '100%' }}>
        {detail.canCloseManual ? (
          <Button
            block
            danger
            icon={<CloseCircleOutlined />}
            onClick={async () => {
              await closeManualCollectionTask(detail.taskId);
              message.success(t('任务已手工关闭'));
              onClosed();
            }}
          >
            {t('关闭该任务')}
          </Button>
        ) : null}
        {detail.canCloseClosing ? (
          <Button
            block
            danger
            icon={<CloseCircleOutlined />}
            onClick={async () => {
              await closeClosingCollectionTask(detail.taskId);
              message.success(t('关闭队列任务已关闭'));
              onClosed();
            }}
          >
            {t('关闭关闭队列任务')}
          </Button>
        ) : null}
      </Space>
    </Drawer>
  );
};

export default CollectionActionDrawer;
