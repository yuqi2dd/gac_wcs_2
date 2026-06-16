import {
  ModalForm,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import type { RuleObject } from 'antd/es/form';
import type {
  CategoryPositionCandidateDto,
  CategoryPositionCreateRequest,
  CategoryPositionDetailDto,
  CategoryPositionUpdateRequest,
} from '../types';

type CategoryPositionModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<CategoryPositionDetailDto>;
  candidates?: CategoryPositionCandidateDto[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (
    values: CategoryPositionCreateRequest | CategoryPositionUpdateRequest,
  ) => Promise<void>;
};

export const CategoryPositionModal: React.FC<CategoryPositionModalProps> = ({
  mode,
  open,
  initialValues,
  candidates,
  onOpenChange,
  onSubmit,
}) => (
  <ModalForm<CategoryPositionCreateRequest>
    title={mode === 'create' ? '新增队列岗位权重' : '编辑岗位权重'}
    open={open}
    initialValues={initialValues}
    modalProps={{
      destroyOnHidden: true,
      maskClosable: false,
      width: 620,
    }}
    onOpenChange={onOpenChange}
    onFinish={async (values) => {
      await onSubmit(values);
      return true;
    }}
  >
    {mode === 'edit' ? (
      <ProFormText name="positionId" label="岗位ID" disabled />
    ) : (
      <ProFormSelect
        name="positionId"
        label="岗位"
        options={(candidates ?? []).map((item) => ({
          value: item.positionId,
          label: `${item.positionId}${item.positionName ? ` / ${item.positionName}` : ''}`,
        }))}
        rules={[{ required: true, message: '请选择岗位' }]}
      />
    )}
    <ProFormDigit
      name="power"
      label="权重"
      min={0}
      max={999}
      precision={0}
      fieldProps={{ precision: 0 }}
      rules={[
        { required: true, message: '请输入权重' },
        {
          validator: async (_rule: RuleObject, value: unknown) => {
            if (
              value === undefined ||
              value === null ||
              !Number.isInteger(Number(value)) ||
              Number(value) < 0 ||
              Number(value) > 999
            ) {
              throw new Error('权重必须为 0-999 的整数');
            }
          },
        },
      ]}
    />
  </ModalForm>
);
