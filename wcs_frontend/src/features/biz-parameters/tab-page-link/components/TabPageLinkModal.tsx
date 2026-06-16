import {
  ModalForm,
  ProFormDigit,
  ProFormSelect,
} from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import type {
  TabPageLinkCreatePayload,
  TabPageLinkPreAddResponse,
  TabPageLinkRecord,
} from '../types';

type TabPageLinkModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<TabPageLinkRecord> & { position?: string | null };
  preAdd: TabPageLinkPreAddResponse;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: TabPageLinkCreatePayload) => Promise<void>;
};

const toOption = (item: { id: string; nameCn: string; nameEn?: string | null }) => ({
  label: item.nameCn || item.nameEn || item.id,
  value: item.id,
});

export const TabPageLinkModal: React.FC<TabPageLinkModalProps> = ({
  mode,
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
  const typeOptions = [
    { label: '案件类型', value: 'C' },
    { label: '任务类型', value: 'T' },
  ];
  const isSmeOptions = [
    { label: '零售', value: '0' },
    { label: 'SME', value: '1' },
  ];

  return (
    <ModalForm<TabPageLinkCreatePayload>
      title={mode === 'create' ? t('新增案件Tab页配置') : t('编辑案件Tab页配置')}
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
        options={typeOptions}
        fieldProps={{
          onChange: (value) => setType(String(value)),
        }}
        rules={[{ required: true, message: t('请选择类型') }]}
      />
      <ProFormSelect
        name="isSme"
        label={t('零售/SME')}
        options={isSmeOptions}
        rules={[{ required: true, message: t('请选择零售/SME') }] }
      />
      <ProFormSelect
        name="tabPageCode"
        label={t('案件Tab页')}
        options={(preAdd.tabPageList ?? []).map((item) => ({
          label: item.tabPageName || item.tabPageNameEn || item.tabPageCode,
          value: item.tabPageCode,
        }))}
        rules={[{ required: true, message: t('请选择案件Tab页') }]}
      />
      <ProFormSelect
        name="caseTypeId"
        label={t('阶段')}
        options={(preAdd.caseTypeList ?? []).map(toOption)}
        disabled={isCaseType}
      />
      <ProFormSelect
        name="taskCategoryId"
        label={t('任务队列')}
        options={(preAdd.taskCategoryList ?? []).map(toOption)}
        disabled={isCaseType}
      />
      <ProFormSelect
        name="position"
        label={t('岗位')}
        options={(preAdd.positionList ?? []).map(toOption)}
      />
      <ProFormDigit
        name="pageOrder"
        label={t('排序')}
        fieldProps={{ min: 0, precision: 0 }}
      />
    </ModalForm>
  );
};
