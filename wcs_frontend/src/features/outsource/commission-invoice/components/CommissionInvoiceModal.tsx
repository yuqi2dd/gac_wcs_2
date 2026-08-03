import {
  ModalForm,
  ProFormDatePicker,
  ProFormDigit,
  ProFormSelect,
  ProFormUploadButton,
} from '@ant-design/pro-components';
import { App } from 'antd';
import type { UploadFile } from 'antd/es/upload/interface';
import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { CommissionInvoiceOption } from '../types';

const MAX_FILE_BYTES = 3500 * 1024;
const ALLOWED_EXTENSIONS = [
  '.zip',
  '.pdf',
  '.jpg',
  '.png',
  '.rar',
  '.docx',
  '.doc',
  '.jpeg',
  '.msg',
  '.mp3',
  '.gif',
  '.xls',
  '.xlsx',
  '.tif',
  '.heic',
  '.wav',
  '.wps',
];

type FormValues = {
  companyId: string;
  settlementAmt: number;
  settlementMonth: string;
  file: UploadFile[];
};

type CommissionInvoiceModalProps = {
  open: boolean;
  agents: CommissionInvoiceOption[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: {
    companyId: string;
    settlementAmt: number;
    settlementMonth: string;
    file: File;
  }) => Promise<void>;
};

/**
 * 新增外包佣金发票弹窗。
 * 校验金额、月份与附件后，提交 multipart 上传。
 */
export const CommissionInvoiceModal: React.FC<CommissionInvoiceModalProps> = ({
  open,
  agents,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const [submitting, setSubmitting] = useState(false);

  return (
    <ModalForm<FormValues>
      title={t('新增外包佣金发票')}
      open={open}
      loading={submitting}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 560,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        const file = values.file?.[0]?.originFileObj;
        if (!file) {
          message.warning(t('请选择文件'));
          return false;
        }
        if (file.size > MAX_FILE_BYTES) {
          message.warning(t('文件大小不能超过 3.5 M'));
          return false;
        }
        const lowerName = file.name.toLowerCase();
        const allowed = ALLOWED_EXTENSIONS.some((ext) =>
          lowerName.endsWith(ext),
        );
        if (!allowed) {
          message.warning(t('不允许上传该类型文件'));
          return false;
        }

        // 与旧页确认上传一致
        const confirmed = await new Promise<boolean>((resolve) => {
          modal.confirm({
            title: t('是否确认上传此文件？'),
            onOk: () => resolve(true),
            onCancel: () => resolve(false),
          });
        });
        if (!confirmed) {
          return false;
        }

        setSubmitting(true);
        try {
          await onSubmit({
            companyId: values.companyId,
            settlementAmt: values.settlementAmt,
            settlementMonth: values.settlementMonth,
            file: file as File,
          });
          return true;
        } finally {
          setSubmitting(false);
        }
      }}
    >
      <ProFormSelect
        name="companyId"
        label={t('外包公司名称')}
        options={agents.map((item) => ({
          value: item.value,
          label: item.label,
        }))}
        rules={[{ required: true, message: t('外包公司名称不可为空') }]}
      />
      <ProFormDigit
        name="settlementAmt"
        label={t('结算服务费金额')}
        min={0}
        fieldProps={{ precision: 2 }}
        rules={[
          { required: true, message: t('结算服务费金额不可为空') },
          {
            validator: async (_, value) => {
              if (value === undefined || value === null || value === '') {
                return;
              }
              if (Number.isNaN(Number(value))) {
                throw new Error(t('结算服务费金额必须为数字'));
              }
              if (Number(value) < 0) {
                throw new Error(t('结算服务费金额必须大于等于 0'));
              }
            },
          },
        ]}
      />
      <ProFormDatePicker.Month
        name="settlementMonth"
        label={t('结算服务费月份')}
        fieldProps={{ format: 'YYYY-MM', style: { width: '100%' } }}
        rules={[{ required: true, message: t('结算服务费月份不可为空') }]}
        transform={(value) => ({
          settlementMonth:
            typeof value === 'string'
              ? value
              : value?.format?.('YYYY-MM') || value,
        })}
      />
      <ProFormUploadButton
        name="file"
        label={t('选择文件')}
        max={1}
        accept={ALLOWED_EXTENSIONS.join(',')}
        fieldProps={{
          beforeUpload: () => false,
          maxCount: 1,
        }}
        rules={[{ required: true, message: t('请选择文件') }]}
      />
    </ModalForm>
  );
};
