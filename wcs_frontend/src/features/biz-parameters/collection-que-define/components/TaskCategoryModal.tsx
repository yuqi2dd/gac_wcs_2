import {
  ModalForm,
  ProFormRadio,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import type {
  TaskCaseTypeDto,
  TaskCategoryDto,
  TaskCategorySaveRequest,
} from '../types';

const yesNoOptions = [
  { label: 'Y', value: 'Y' },
  { label: 'N', value: 'N' },
];

const assignMethodOptions = [
  { label: 'USER', value: 'USER' },
  { label: 'GROUP', value: 'GROUP' },
];

const assignStrategyOptions = [
  { label: 'ROUNDROBIN', value: 'ROUNDROBIN' },
  { label: 'COUNTAMOUNTBALANCE', value: 'COUNTAMOUNTBALANCE' },
];

type TaskCategoryModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<TaskCategoryDto>;
  caseTypeList: TaskCaseTypeDto[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: TaskCategorySaveRequest) => Promise<void>;
};

export const TaskCategoryModal: React.FC<TaskCategoryModalProps> = ({
  mode,
  open,
  initialValues,
  caseTypeList,
  onOpenChange,
  onSubmit,
}) => (
  <ModalForm<TaskCategorySaveRequest>
    title={mode === 'create' ? '新增任务类型配置' : '编辑任务类型配置'}
    open={open}
    initialValues={{
      hangupFlag: 'N',
      assignMethod: 'USER',
      assignStrategy: 'ROUNDROBIN',
      isSysCategory: 'N',
      ...initialValues,
    }}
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
    <ProFormText
      name="taskCategoryId"
      label="任务队列ID"
      disabled={mode === 'edit'}
      rules={[
        { required: true, message: '请输入任务队列ID' },
        { max: 40, message: '任务队列ID不能超过40位' },
      ]}
    />
    <ProFormSelect
      name="caseTypeId"
      label="案件类型"
      options={caseTypeList.map((item) => ({
        value: item.caseTypeId,
        label: `${item.caseTypeId}${item.caseTypeNameCn ? ` / ${item.caseTypeNameCn}` : ''}`,
      }))}
      rules={[{ required: true, message: '请选择案件类型' }]}
    />
    <ProFormText
      name="taskCategoryNameCn"
      label="任务队列名称"
      rules={[
        { required: true, message: '请输入任务队列名称' },
        { max: 100, message: '任务队列名称不能超过100位' },
      ]}
    />
    <ProFormText
      name="taskCategoryNameEn"
      label="任务队列名称（英）"
      rules={[{ max: 100, message: '任务队列名称（英）不能超过100位' }]}
    />
    <ProFormRadio.Group
      name="hangupFlag"
      label="暂挂标识"
      options={yesNoOptions}
    />
    <ProFormSelect
      name="assignMethod"
      label="分配方式"
      options={assignMethodOptions}
    />
    <ProFormSelect
      name="assignStrategy"
      label="分配策略"
      options={assignStrategyOptions}
    />
    <ProFormText name="hand" label="人工处理标识" />
    <ProFormRadio.Group
      name="isSysCategory"
      label="是否系统队列"
      options={yesNoOptions}
    />
  </ModalForm>
);
