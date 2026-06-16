import {
  ModalForm,
  ProFormDigit,
  ProFormSelect,
} from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import type {
  OperationLinkCreatePayload,
  OperationLinkPreAddResponse,
  OperationLinkRecord,
} from '../types';

type OperationLinkModalProps = {
  open: boolean;
  initialValues?: Partial<OperationLinkRecord>;
  preAdd: OperationLinkPreAddResponse;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: OperationLinkCreatePayload) => Promise<void>;
};

const toOption = (item: { id: string; nameCn: string; nameEn?: string | null }) => ({
  label: item.nameCn || item.nameEn || item.id,
  value: item.id,
});

export const OperationLinkModal: React.FC<OperationLinkModalProps> = ({
  open,
  initialValues,
  preAdd,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();
  const [type, setType] = useState('T');

  useEffect(() => {
    setType(initialValues?.type || 'T');
  }, [initialValues, open]);

  const isCaseType = type === 'C';
  const operateOptions = (preAdd.operateList ?? []).map(toOption);
  const caseTypeOptions = (preAdd.caseTypeList ?? []).map(toOption);
  const taskCategoryOptions = (preAdd.taskCategoryList ?? []).map(toOption);
  const positionOptions = (preAdd.positionList ?? []).map(toOption);

  return (
    <ModalForm<OperationLinkCreatePayload>
      title={t('新增功能按钮配置')}
      open={open}
      initialValues={{
        type: 'T',
        isSme: '0',
        ...initialValues,
      }}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 760,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit({
          ...values,
          caseTypeId: isCaseType ? null : values.caseTypeId ?? null,
          taskCategoryId: isCaseType ? null : values.taskCategoryId ?? null,
        });
        return true;
      }}
    >
      <ProFormSelect
        name="type"
        label={t('类型')}
        options={[
          { label: t('案件类型'), value: 'C' },
          { label: t('任务类型'), value: 'T' },
        ]}
        fieldProps={{
          onChange: (value) => setType(String(value)),
        }}
        rules={[{ required: true, message: t('请选择类型') }]}
      />
      <ProFormSelect
        name="isSme"
        label={t('零售/SME')}
        options={[
          { label: t('零售'), value: '0' },
          { label: 'SME', value: '1' },
        ]}
        rules={[{ required: true, message: t('请选择零售/SME') }]}
      />
      <ProFormSelect
        name="operateCode"
        label={t('功能按钮')}
        options={operateOptions}
        rules={[{ required: true, message: t('请选择功能按钮') }]}
      />
      <ProFormSelect
        name="caseTypeId"
        label={t('阶段')}
        options={caseTypeOptions}
        disabled={isCaseType}
      />
      <ProFormSelect
        name="taskCategoryId"
        label={t('任务队列')}
        options={taskCategoryOptions}
        disabled={isCaseType}
      />
      <ProFormSelect
        name="position"
        label={t('岗位')}
        options={positionOptions}
      />
      <ProFormDigit
        name="buttonOrder"
        label={t('排序')}
        fieldProps={{ precision: 0 }}
      />
    </ModalForm>
  );
};
