import {
  ModalForm,
  ProFormDependency,
  type ProFormInstance,
  ProFormSelect,
} from '@ant-design/pro-components';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import type {
  ChannelTemplateAuthRecord,
  ChannelTemplateAuthSaveRequest,
  OptionItem,
} from '../types';

type ChannelTemplateAuthModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<ChannelTemplateAuthRecord>;
  taskCategoryOptions: OptionItem[];
  contentTypeOptions: OptionItem[];
  contentTemplateOptions: OptionItem[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: ChannelTemplateAuthSaveRequest) => Promise<void>;
};

export const ChannelTemplateAuthModal: React.FC<
  ChannelTemplateAuthModalProps
> = ({
  mode,
  open,
  initialValues,
  taskCategoryOptions,
  contentTypeOptions,
  contentTemplateOptions,
  onOpenChange,
  onSubmit,
}) => {
  const formRef = useRef<
    ProFormInstance<ChannelTemplateAuthSaveRequest> | undefined
  >(undefined);
  const [selectedContentTypeId, setSelectedContentTypeId] = useState<
    string | undefined
  >(initialValues?.contentTypeId);

  useEffect(() => {
    if (open) {
      setSelectedContentTypeId(initialValues?.contentTypeId);
    }
  }, [initialValues?.contentTypeId, open]);

  const filteredTemplateOptions = useMemo(
    () =>
      contentTemplateOptions.filter(
        (item) => item.extra?.contentTypeId === selectedContentTypeId,
      ),
    [contentTemplateOptions, selectedContentTypeId],
  );

  return (
    <ModalForm<ChannelTemplateAuthSaveRequest>
      formRef={formRef}
      title={mode === 'create' ? '新增渠道模板权限管理' : '编辑渠道模板权限管理'}
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 680,
      }}
      onOpenChange={onOpenChange}
      onValuesChange={(changedValues) => {
        if ('contentTypeId' in changedValues) {
          setSelectedContentTypeId(changedValues.contentTypeId);
          formRef.current?.setFieldValue('contentTemplateId', undefined);
        }
      }}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      <ProFormSelect
        name="taskCategoryId"
        label="任务队列名称"
        disabled={mode === 'edit'}
        options={taskCategoryOptions}
        rules={[{ required: true, message: '请选择任务队列名称' }]}
      />
      <ProFormSelect
        name="contentTypeId"
        label="模板类型"
        options={contentTypeOptions}
        rules={[{ required: true, message: '请选择模板类型' }]}
      />
      <ProFormDependency name={['contentTypeId']}>
        {({ contentTypeId }) => (
          <ProFormSelect
            name="contentTemplateId"
            label="模板名称"
            options={filteredTemplateOptions}
            disabled={!contentTypeId}
            rules={[{ required: true, message: '请选择模板名称' }]}
            fieldProps={{ showSearch: true }}
          />
        )}
      </ProFormDependency>
    </ModalForm>
  );
};
