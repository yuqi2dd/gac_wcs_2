import {
  ModalForm,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type { CrudFieldConfig, CrudRecord, CrudSavePayload } from './types';

type CrudModalProps<
  TRecord extends CrudRecord,
  TSavePayload extends CrudSavePayload,
> = {
  entityName: string;
  mode: 'create' | 'edit';
  open: boolean;
  fields: CrudFieldConfig<TRecord>[];
  initialValues?: Partial<TRecord>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: TSavePayload) => Promise<void>;
};

/** 通用 CRUD 新增/编辑弹窗 */
export const CrudModal = <
  TRecord extends CrudRecord,
  TSavePayload extends CrudSavePayload,
>({
  entityName,
  mode,
  open,
  fields,
  initialValues,
  onOpenChange,
  onSubmit,
}: CrudModalProps<TRecord, TSavePayload>) => {
  const { t } = useTranslation();

  return (
    <ModalForm<TSavePayload>
      title={mode === 'create' ? t(`新增${entityName}`) : t(`编辑${entityName}`)}
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 720,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      {fields
        .filter((field) => !field.hideInForm)
        .map((field) => {
          const rules = field.required
            ? [{ required: true, message: t(`请输入${field.title}`) }]
            : undefined;

          if (field.component === 'textarea') {
            return (
              <ProFormTextArea
                key={field.dataIndex}
                name={field.dataIndex}
                label={t(field.title)}
                rules={rules}
                disabled={mode === 'edit' && field.disabledInEdit}
                fieldProps={{ rows: 3 }}
              />
            );
          }

          if (field.component === 'select') {
            return (
              <ProFormSelect
                key={field.dataIndex}
                name={field.dataIndex}
                label={t(field.title)}
                rules={rules}
                disabled={mode === 'edit' && field.disabledInEdit}
                options={(field.options ?? []).map((option) => ({
                  label: t(option.label),
                  value: option.value,
                }))}
              />
            );
          }

          return (
            <ProFormText
              key={field.dataIndex}
              name={field.dataIndex}
              label={t(field.title)}
              rules={rules}
              disabled={mode === 'edit' && field.disabledInEdit}
            />
          );
        })}
    </ModalForm>
  );
};
