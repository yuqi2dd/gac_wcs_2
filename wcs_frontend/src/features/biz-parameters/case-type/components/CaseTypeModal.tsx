import { ModalForm, ProFormText } from '@ant-design/pro-components';
import React from 'react';
import type { CaseTypeDto, CaseTypeSaveRequest } from '../types';

type CaseTypeModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<CaseTypeDto>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: CaseTypeSaveRequest) => Promise<void>;
};

export const CaseTypeModal: React.FC<CaseTypeModalProps> = ({
  mode,
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => (
  <ModalForm<CaseTypeSaveRequest>
    title={mode === 'create' ? '新增案件类型配置' : '编辑案件类型配置'}
    open={open}
    initialValues={initialValues}
    modalProps={{
      destroyOnHidden: true,
      maskClosable: false,
      width: 640,
    }}
    onOpenChange={onOpenChange}
    onFinish={async (values) => {
      await onSubmit(values);
      return true;
    }}
  >
    <ProFormText
      name="caseTypeId"
      label="案件类型ID"
      disabled={mode === 'edit'}
      rules={[
        { required: true, message: '请输入案件类型ID' },
        { max: 40, message: '案件类型ID不能超过40位' },
      ]}
    />
    <ProFormText
      name="caseTypeNameCn"
      label="案件类型名称"
      rules={[
        { required: true, message: '请输入案件类型名称' },
        { max: 100, message: '案件类型名称不能超过100位' },
      ]}
    />
    <ProFormText
      name="caseTypeNameEn"
      label="案件类型名称（英）"
      rules={[{ max: 100, message: '案件类型名称（英）不能超过100位' }]}
    />
  </ModalForm>
);
