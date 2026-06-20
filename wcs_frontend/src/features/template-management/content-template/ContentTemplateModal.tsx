import {
  ModalForm,
  ProFormRadio,
  ProFormText,
  ProFormTextArea,
  type ProFormInstance,
} from '@ant-design/pro-components';
import { Button, Modal, Select, Space } from 'antd';
import type { TextAreaRef } from 'antd/es/input/TextArea';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import type {
  ManagedTemplateFeatureConfig,
  ManagedTemplateFormValues,
  ManagedTemplateRecord,
  ManagedTemplateSaveRequest,
  OptionItem,
} from './types';

const INVALID_TEMPLATE_ID_PATTERN = /[~'!@#$%^&*()\-+=:]/;

const getLegacyTextLength = (value: string) =>
  Array.from(value).reduce(
    (total, char) =>
      total + (char.charCodeAt(0) < 27 || char.charCodeAt(0) > 126 ? 2 : 1),
    0,
  );

const toFormValues = (
  record: Partial<ManagedTemplateRecord> | undefined,
  contentTypeName: string,
  defaultDisableFlag: string,
): ManagedTemplateFormValues => ({
  contentTemplateId: record?.contentTemplateId,
  contentTemplateName: record?.contentTemplateName ?? '',
  contentTypeName: record?.contentTypeName ?? contentTypeName,
  contentTemplateDocument: record?.contentTemplateDocument ?? '',
  disableFlag: record?.disableFlag ?? defaultDisableFlag,
});

type ContentTemplateModalProps = {
  config: ManagedTemplateFeatureConfig;
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<ManagedTemplateRecord>;
  contentTypeName: string;
  defaultDisableFlag: string;
  disableFlagOptions: OptionItem[];
  placeholderOptions: OptionItem[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: ManagedTemplateSaveRequest) => Promise<void>;
};

export const ContentTemplateModal: React.FC<ContentTemplateModalProps> = ({
  config,
  mode,
  open,
  initialValues,
  contentTypeName,
  defaultDisableFlag,
  disableFlagOptions,
  placeholderOptions,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();
  const formRef = useRef<ProFormInstance<ManagedTemplateFormValues> | undefined>(
    undefined,
  );
  const textAreaRef = useRef<TextAreaRef>(null);
  const [placeholderModalOpen, setPlaceholderModalOpen] = useState(false);
  const [selectedPlaceholder, setSelectedPlaceholder] = useState<
    string | undefined
  >();

  useEffect(() => {
    if (placeholderModalOpen) {
      setSelectedPlaceholder(placeholderOptions[0]?.value);
    }
  }, [placeholderModalOpen, placeholderOptions]);

  const insertPlaceholder = () => {
    if (!selectedPlaceholder) {
      return;
    }

    const token = `[[${selectedPlaceholder}]]`;
    const currentValue =
      formRef.current?.getFieldValue('contentTemplateDocument') ?? '';
    const textarea = textAreaRef.current?.resizableTextArea?.textArea;
    const start = textarea?.selectionStart ?? currentValue.length;
    const end = textarea?.selectionEnd ?? currentValue.length;
    const nextValue =
      currentValue.slice(0, start) + token + currentValue.slice(end);

    formRef.current?.setFieldValue('contentTemplateDocument', nextValue);
    setPlaceholderModalOpen(false);

    window.requestAnimationFrame(() => {
      const activeTextArea = textAreaRef.current?.resizableTextArea?.textArea;
      if (!activeTextArea) {
        return;
      }
      const nextCursor = start + token.length;
      activeTextArea.focus();
      activeTextArea.setSelectionRange(nextCursor, nextCursor);
    });
  };

  return (
    <>
      <ModalForm<ManagedTemplateFormValues>
        formRef={formRef}
        title={mode === 'create' ? t(config.createTitle) : t(config.editTitle)}
        open={open}
        initialValues={toFormValues(
          initialValues,
          contentTypeName,
          defaultDisableFlag,
        )}
        modalProps={{
          destroyOnHidden: true,
          maskClosable: false,
          width: 760,
        }}
        onOpenChange={onOpenChange}
        onFinish={async (values) => {
          await onSubmit({
            contentTemplateId: values.contentTemplateId?.trim(),
            contentTemplateName: values.contentTemplateName.trim(),
            contentTemplateDocument: values.contentTemplateDocument,
            disableFlag: config.showDisableFlag
              ? values.disableFlag
              : defaultDisableFlag,
          });
          return true;
        }}
      >
        <ProFormText
          name="contentTemplateId"
          label={t('模板代码')}
          disabled={mode === 'edit'}
          rules={[
            { required: true, message: t('请输入模板代码') },
            {
              validator: async (_, value?: string) => {
                const normalized = value?.trim() ?? '';
                if (normalized.length !== 8) {
                  throw new Error(t('模板代码必须为8位'));
                }
                if (INVALID_TEMPLATE_ID_PATTERN.test(normalized)) {
                  throw new Error(t('模板代码包含非法字符'));
                }
              },
            },
          ]}
        />
        <ProFormText
          name="contentTypeName"
          label={t('模板类型')}
          disabled
          fieldProps={{ value: contentTypeName }}
        />
        <ProFormText
          name="contentTemplateName"
          label={t('模板名称')}
          rules={[
            { required: true, message: t('请输入模板名称') },
            {
              validator: async (_, value?: string) => {
                const normalized = value?.trim() ?? '';
                if (!normalized) {
                  throw new Error(t('请输入模板名称'));
                }
                if (normalized.length >= 30) {
                  throw new Error(t('模板名称长度必须小于30'));
                }
              },
            },
          ]}
        />
        {config.showDisableFlag ? (
          <ProFormRadio.Group
            name="disableFlag"
            label={t('停用标识')}
            options={disableFlagOptions}
            rules={[{ required: true, message: t('请选择停用标识') }]}
          />
        ) : null}
        <ProFormTextArea
          name="contentTemplateDocument"
          label={t('模板内容')}
          fieldProps={{ rows: 8, ref: textAreaRef }}
          extra={
            <Space>
              <Button onClick={() => setPlaceholderModalOpen(true)}>
                {t('插入属性')}
              </Button>
            </Space>
          }
          rules={[
            { required: true, message: t('请输入模板内容') },
            {
              validator: async (_rule: unknown, value?: string) => {
                if (!value) {
                  throw new Error(t('请输入模板内容'));
                }
                if (getLegacyTextLength(value) >= 500) {
                  throw new Error(t('模板内容长度必须小于500'));
                }
              },
            },
          ]}
        />
      </ModalForm>

      <Modal
        title={t('插入属性')}
        open={placeholderModalOpen}
        onCancel={() => setPlaceholderModalOpen(false)}
        onOk={insertPlaceholder}
        destroyOnHidden
      >
        <Select
          style={{ width: '100%' }}
          showSearch
          value={selectedPlaceholder}
          options={placeholderOptions}
          onChange={setSelectedPlaceholder}
          placeholder={t('请选择属性')}
          optionFilterProp="label"
        />
      </Modal>
    </>
  );
};
