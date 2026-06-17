import {
  closeClosingCollectionTask,
  closeManualCollectionTask,
  getNextCollectionTask,
} from '@/features/case-manager/collection-tasks/api';
import type {
  CollectionTaskDetailDto,
  CollectionTaskQueryRequest,
} from '@/features/case-manager/collection-tasks/types';
import {
  CheckOutlined,
  CloseCircleOutlined,
  StepForwardOutlined,
} from '@ant-design/icons';
import { App, Button, DatePicker, Drawer, Form, Input, Select, Space } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';

type CollectionActionDrawerProps = {
  detail: CollectionTaskDetailDto;
  open: boolean;
  queryParams: CollectionTaskQueryRequest;
  onClose: () => void;
  onNext: (taskId: string, taskCategoryId?: string | null, type?: string | null) => Promise<void>;
  onClosed: () => void;
};

const CollectionActionDrawer: React.FC<CollectionActionDrawerProps> = ({
  detail,
  open,
  queryParams,
  onClose,
  onNext,
  onClosed,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [form] = Form.useForm();

  const goNext = async () => {
    const next = await getNextCollectionTask(detail.taskId, queryParams);
    await onNext(next.taskId, next.taskCategoryId, next.type);
  };

  return (
    <Drawer
      title={t('催收行动')}
      width={420}
      open={open}
      onClose={onClose}
      destroyOnClose
      footer={
        <Space>
          <Button
            icon={<CheckOutlined />}
            type="primary"
            onClick={async () => {
              await form.validateFields();
              message.success(t('催收行动已确认'));
              onClose();
            }}
          >
            {t('确认')}
          </Button>
          <Button
            icon={<StepForwardOutlined />}
            onClick={async () => {
              await form.validateFields();
              message.success(t('催收行动已确认，正在处理下一条'));
              await goNext();
              onClose();
            }}
          >
            {t('确认并处理下一条')}
          </Button>
          <Button onClick={goNext}>{t('跳过')}</Button>
        </Space>
      }
    >
      <Form form={form} layout="vertical">
        <Form.Item
          label={t('行动代码')}
          name="collectionCode"
          rules={[{ required: true, message: t('请选择行动代码') }]}
        >
          <Select
            placeholder={t('请选择')}
            options={[
              { label: t('电话催收'), value: 'PHONE' },
              { label: t('短信提醒'), value: 'SMS' },
              { label: t('外访跟进'), value: 'VISIT' },
            ]}
          />
        </Form.Item>
        <Form.Item label={t('承诺金额')} name="ptpAmount">
          <Input placeholder={t('请输入')} />
        </Form.Item>
        <Form.Item label={t('承诺时间')} name="ptpDate">
          <DatePicker showTime style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item label={t('联系人')} name="linkMan">
          <Select
            placeholder={t('请选择')}
            options={[
              { label: t('本人'), value: 'SELF' },
              { label: t('家人'), value: 'FAMILY' },
              { label: t('其他联系人'), value: 'OTHER' },
            ]}
          />
        </Form.Item>
        <Form.Item label={t('联系方式')} name="linkMethod">
          <Select
            placeholder={t('请选择')}
            options={[
              { label: t('电话'), value: 'PHONE' },
              { label: t('短信'), value: 'SMS' },
              { label: t('微信'), value: 'WECHAT' },
            ]}
          />
        </Form.Item>
        <Form.Item label={t('提醒时间')} name="notifyDate">
          <DatePicker showTime style={{ width: '100%' }} />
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
            {t('关闭手工任务')}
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
