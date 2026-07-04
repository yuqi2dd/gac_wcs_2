import {
  ModalForm,
  type ProColumns,
  ProFormSelect,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import type { FeeWaiveoffApplyItem } from '@/features/tab-page/feeWaiveoff/types';
import type { FormInstance } from 'antd';
import { Input } from 'antd';
import { createStyles } from 'antd-style';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';

const useStyles = createStyles(({ css }) => ({
  amountInput: css`
    width: 140px;
  `,
}));

export type SelectedItem = FeeWaiveoffApplyItem & {
  itemKey: string;
  label: string;
};

export type ApplyModalValues = {
  approverKey?: string;
  reason?: string;
};

export type ApplyFormModalProps = {
  open: boolean;
  form: FormInstance<ApplyModalValues>;
  saving: boolean;
  approverOptions: { value: string; label: string }[];
  selectedItems: SelectedItem[];
  onClose: () => void;
  onSubmit: (values: ApplyModalValues) => Promise<boolean | void>;
  onWaiveAmountChange: (itemKey: string, waiveAmount: string) => void;
};

export const ApplyFormModal: React.FC<ApplyFormModalProps> = ({
  open,
  form,
  saving,
  approverOptions,
  selectedItems,
  onClose,
  onSubmit,
  onWaiveAmountChange,
}) => {
  const { t } = useTranslation();
  const { styles } = useStyles();

  const selectedItemColumns = useMemo<ProColumns<SelectedItem>[]>(
    () => [
      { title: t('项目'), dataIndex: 'label' },
      { title: t('可减免金额'), dataIndex: 'baseAmount' },
      {
        title: t('申请金额'),
        render: (_, row) => (
          <Input
            className={styles.amountInput}
            value={row.waiveAmount}
            onChange={(event) => onWaiveAmountChange(row.itemKey, event.target.value)}
          />
        ),
      },
    ],
    [onWaiveAmountChange, styles.amountInput, t],
  );

  return (
    <ModalForm<ApplyModalValues>
      form={form}
      open={open}
      title={t('发起费用减免申请')}
      width={920}
      modalProps={{
        destroyOnClose: true,
        onCancel: onClose,
      }}
      onOpenChange={(visible) => {
        if (!visible) {
          onClose();
        }
      }}
      loading={saving}
      onFinish={onSubmit}
    >
      <ProFormSelect
        name="approverKey"
        label={t('审批人')}
        rules={[{ required: true, message: t('请选择审批人') }]}
        showSearch
        options={approverOptions}
      />
      <ProFormTextArea
        name="reason"
        label={t('减免原因')}
        rules={[{ required: true, message: t('请输入减免原因') }]}
        fieldProps={{ rows: 3, maxLength: 500, showCount: true }}
      />
      <ProTable<SelectedItem>
        size="small"
        search={false}
        options={false}
        rowKey="itemKey"
        pagination={false}
        dataSource={selectedItems}
        columns={selectedItemColumns}
      />
    </ModalForm>
  );
};
