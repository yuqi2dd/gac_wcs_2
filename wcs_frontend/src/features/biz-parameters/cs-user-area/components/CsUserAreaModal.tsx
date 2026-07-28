import {
  ModalForm,
  ProFormDependency,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import type { RuleObject } from 'antd/es/form';
import { useTranslation } from 'react-i18next';
import type {
  CsUserAreaDto,
  CsUserAreaOption,
  CsUserAreaSaveRequest,
  CsUserAreaUpdateRequest,
} from '../types';

type CsUserAreaModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<CsUserAreaDto>;
  positions: CsUserAreaOption[];
  areas: CsUserAreaOption[];
  taskCategories: CsUserAreaOption[];
  types: CsUserAreaOption[];
  outsourceLitigaFlags: CsUserAreaOption[];
  users: CsUserAreaOption[];
  onOpenChange: (open: boolean) => void;
  onPositionChange: (positionId?: string) => void;
  onSubmit: (
    values: CsUserAreaSaveRequest | CsUserAreaUpdateRequest,
  ) => Promise<void>;
};

const toSelectOptions = (items: CsUserAreaOption[]) =>
  items.map((item) => ({
    value: item.value,
    label: item.labelI18N || item.labelCn || item.labelEn || item.value,
  }));

export const CsUserAreaModal: React.FC<CsUserAreaModalProps> = ({
  mode,
  open,
  initialValues,
  positions,
  areas,
  taskCategories,
  types,
  outsourceLitigaFlags,
  users,
  onOpenChange,
  onPositionChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<CsUserAreaSaveRequest>
      title={t(mode === 'create' ? '新增专员区域映射' : '编辑专员区域映射')}
      open={open}
      layout="vertical"
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 600,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit({
          ...values,
          odDaysStart: Number(values.odDaysStart),
          odDaysEnd: Number(values.odDaysEnd),
        });
        return true;
      }}
    >
      {mode === 'create' ? (
        <>
          <ProFormSelect
            name="positionId"
            label={t('岗位')}
            options={toSelectOptions(positions)}
            rules={[{ required: true, message: t('请选择岗位') }]}
            fieldProps={{
              onChange: (value) => {
                onPositionChange(typeof value === 'string' ? value : undefined);
              },
            }}
          />
          <ProFormSelect
            name="userId"
            label={t('用户')}
            options={toSelectOptions(users)}
            rules={[{ required: true, message: t('请选择用户') }]}
          />
          <ProFormSelect
            name="areaCode"
            label={t('区域')}
            options={toSelectOptions(areas)}
            rules={[{ required: true, message: t('请选择区域') }]}
          />
          <ProFormSelect
            name="taskCategory"
            label={t('专员类型')}
            options={toSelectOptions(taskCategories)}
            rules={[{ required: true, message: t('请选择专员类型') }]}
          />
          <ProFormSelect
            name="type"
            label={t('类型')}
            options={toSelectOptions(types)}
            rules={[{ required: true, message: t('请选择类型') }]}
          />
          <ProFormSelect
            name="outsourceLitigaFlag"
            label={t('外包诉讼标识')}
            options={toSelectOptions(outsourceLitigaFlags)}
            rules={[{ required: true, message: t('请选择外包诉讼标识') }]}
          />
        </>
      ) : (
        <>
          <ProFormText name="positionNameI18N" label={t('岗位')} disabled />
          <ProFormText name="userNameI18N" label={t('用户')} disabled />
          <ProFormText name="areaNameI18N" label={t('区域')} disabled />
          <ProFormText name="taskCategoryLabel" label={t('专员类型')} disabled />
          <ProFormText name="typeLabel" label={t('类型')} disabled />
          <ProFormText
            name="outsourceLitigaFlagLabel"
            label={t('外包诉讼标识')}
            disabled
          />
        </>
      )}
      <ProFormDigit
        name="odDaysStart"
        label={t('逾期天数起始值')}
        min={0}
        precision={0}
        fieldProps={{ precision: 0 }}
        rules={[{ required: true, message: t('请输入逾期天数起始值') }]}
      />
      <ProFormDependency name={['odDaysStart', 'odDaysEnd']}>
        {({ odDaysStart }) => (
          <ProFormDigit
            name="odDaysEnd"
            label={t('逾期天数结束值')}
            min={0}
            precision={0}
            fieldProps={{ precision: 0 }}
            rules={[
              { required: true, message: t('请输入逾期天数结束值') },
              {
                validator: async (_rule: RuleObject, value: unknown) => {
                  if (
                    value === undefined ||
                    value === null ||
                    odDaysStart === undefined ||
                    odDaysStart === null
                  ) {
                    return;
                  }
                  if (Number(odDaysStart) >= Number(value)) {
                    throw new Error(t('逾期天数起始值必须小于结束值'));
                  }
                },
              },
            ]}
          />
        )}
      </ProFormDependency>
    </ModalForm>
  );
};
