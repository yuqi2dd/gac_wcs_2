import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { App, Button, Form, Input, Modal, Select, Space, Typography } from 'antd';
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { createDataSelectorApi } from './api';
import type {
  ConditionDef,
  DataSelectorListResponse,
  DataSelectorPageConfig,
  DataSelectorRowListItem,
  ResultOption,
} from './types';

type FormCondition = {
  operator?: string;
  value?: string;
};

type FormValues = {
  resultId?: string;
  conditions: Record<string, FormCondition>;
};

const RISK_OPTIONS = [
  { value: '1', label: '1级' },
  { value: '2', label: '2级' },
  { value: '3', label: '3级' },
  { value: '4', label: '4级' },
  { value: '5', label: '5级' },
];

const LOW_RISK_OPTIONS = [
  { value: '', label: '-' },
  { value: 'Y', label: '是' },
  { value: 'N', label: '否' },
];

/**
 * 短信/信函规则页：交互对齐规则维护「决策表」——列表网格 + 行编辑弹窗。
 */
const DataSelectorConditionPage: React.FC<{ config: DataSelectorPageConfig }> = ({
  config,
}) => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const api = useMemo(
    () => createDataSelectorApi(config.apiPrefix),
    [config.apiPrefix],
  );

  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<DataSelectorListResponse>();
  const [editOpen, setEditOpen] = useState(false);
  const [editingRow, setEditingRow] = useState<DataSelectorRowListItem | null>(
    null,
  );
  const [resultOptions, setResultOptions] = useState<ResultOption[]>([]);
  const [saving, setSaving] = useState(false);
  const [form] = Form.useForm<FormValues>();

  const loadList = useCallback(async () => {
    setLoading(true);
    try {
      const list = await api.list();
      setData(list);
    } catch (e) {
      message.error((e as Error).message || t('加载失败'));
    } finally {
      setLoading(false);
    }
  }, [api, message, t]);

  useEffect(() => {
    void loadList();
  }, [loadList]);

  const selectPopupContainer = (trigger: HTMLElement) =>
    (trigger.closest('.ant-modal-wrap') as HTMLElement) ||
    trigger.parentElement ||
    document.body;

  /** 组装弹窗默认表单值（新增用默认运算符，编辑用行数据）。 */
  const buildFormValues = (
    defs: ConditionDef[],
    row?: DataSelectorRowListItem | null,
    preferredResultId?: string,
  ): FormValues => {
    const conditions: Record<string, FormCondition> = {};
    for (const def of defs) {
      const col = row?.columns?.[def.columnName];
      conditions[def.name] = {
        operator: col?.columnOperator ?? def.operators[0] ?? '',
        value:
          col?.columnValue ??
          (def.name === 'RISK_LEVEL' ? '1' : ''),
      };
    }
    return {
      resultId: preferredResultId ?? row?.rowResult,
      conditions,
    };
  };

  const fillEditForm = (
    defs: ConditionDef[],
    row: DataSelectorRowListItem | null,
    options: ResultOption[],
  ) => {
    const preferred =
      row?.rowResult ||
      (options.length > 0 ? options[0].value : undefined);
    form.setFieldsValue(buildFormValues(defs, row, preferred));
  };

  const openCreate = async () => {
    if (!data) return;
    setEditingRow(null);
    try {
      const options = await api.resultOptions();
      setResultOptions(options);
      setEditOpen(true);
    } catch (e) {
      message.error((e as Error).message || t('加载模板失败'));
    }
  };

  const openEditRow = async (row: DataSelectorRowListItem) => {
    try {
      const detail = await api.detail(row.rowId);
      setEditingRow(row);
      setResultOptions(detail.resultOptions);
      // 用 detail 回填，保证与后端一致
      const merged: DataSelectorRowListItem = {
        ...row,
        rowResult: detail.rowResult,
        rowResultName: detail.rowResultName,
        columns: detail.columns,
      };
      setEditingRow(merged);
      setEditOpen(true);
    } catch (e) {
      message.error((e as Error).message || t('加载详情失败'));
    }
  };

  const handleDelete = (row: DataSelectorRowListItem) => {
    modal.confirm({
      title: t('确认删除该行？'),
      onOk: async () => {
        await api.remove(row.rowId);
        message.success(t('删除成功'));
        await loadList();
      },
    });
  };

  const handleSave = async () => {
    try {
      const values = await form.validateFields();
      const defs = data?.conditionDefs ?? [];
      const conditions = defs.map((def) => ({
        name: def.name,
        operator: values.conditions?.[def.name]?.operator ?? '',
        value: values.conditions?.[def.name]?.value ?? '',
      }));

      let filled = 0;
      for (const def of defs) {
        const raw = (values.conditions?.[def.name]?.value ?? '').replace(
          /\s+/g,
          '',
        );
        const op = values.conditions?.[def.name]?.operator ?? '';
        if (!raw || !op) {
          if (def.type === 'Integer' && def.required) {
            message.error(t(`[${def.label}]不能为空`));
            return;
          }
          continue;
        }
        filled += 1;
        if (def.type === 'Integer' && !/^\d+$/.test(raw)) {
          message.error(t(`[${def.label}]取值错误`));
          return;
        }
      }
      if (filled > 7) {
        message.error(t('条件列过多'));
        return;
      }
      if (!values.resultId) {
        message.error(t('[选择结果]不能为空'));
        return;
      }
      const selected = resultOptions.find((o) => o.value === values.resultId);
      const payload = {
        resultId: values.resultId,
        resultName: selected?.label ?? values.resultId,
        conditions,
      };

      setSaving(true);
      if (editingRow?.rowId) {
        await api.update(editingRow.rowId, payload);
      } else {
        await api.create(payload);
      }
      message.success(t('保存成功'));
      setEditOpen(false);
      await loadList();
    } catch (e) {
      if ((e as { errorFields?: unknown }).errorFields) {
        return;
      }
      message.error((e as Error).message || t('保存失败'));
    } finally {
      setSaving(false);
    }
  };

  const renderValueControl = (def: ConditionDef) => {
    if (def.name === 'RISK_LEVEL') {
      return (
        <Select
          style={{ minWidth: 200, flex: 1 }}
          options={RISK_OPTIONS}
          getPopupContainer={selectPopupContainer}
        />
      );
    }
    if (def.name === 'LOW_RISK_FLAG') {
      return (
        <Select
          style={{ minWidth: 200, flex: 1 }}
          options={LOW_RISK_OPTIONS}
          allowClear={false}
          getPopupContainer={selectPopupContainer}
        />
      );
    }
    return <Input style={{ minWidth: 200, flex: 1 }} maxLength={200} />;
  };

  const columns = useMemo((): ProColumns<DataSelectorRowListItem>[] => {
    const defs = data?.conditionDefs ?? [];
    const cols: ProColumns<DataSelectorRowListItem>[] = [
      {
        title: '#',
        width: 56,
        search: false,
        render: (_v, _r, index) => index + 1,
      },
      {
        title: t('操作'),
        key: 'op',
        fixed: 'left',
        width: 120,
        search: false,
        render: (_, row) => (
          <Space size={4} wrap>
            <a onClick={() => void openEditRow(row)}>{t('编辑')}</a>
            <a onClick={() => handleDelete(row)}>{t('删除')}</a>
          </Space>
        ),
      },
    ];
    for (const def of defs) {
      cols.push({
        title: def.label,
        key: def.columnName,
        search: false,
        render: (_, row) => {
          const col = row.columns?.[def.columnName];
          if (!col) return null;
          return (
            <span>
              <Typography.Text type="danger" strong>
                {col.columnOperator}
              </Typography.Text>{' '}
              {col.columnValue}
            </span>
          );
        },
      });
    }
    cols.push({
      title: t('选择结果'),
      dataIndex: 'rowResultName',
      search: false,
    });
    return cols;
  }, [data?.conditionDefs, t]);

  const pageTitle = data?.tableName
    ? `${config.title} - ${data.tableName}`
    : config.title;

  return (
    <PageContainer
      title={pageTitle}
      extra={
        <Button type="primary" onClick={() => void openCreate()}>
          {t('新增行')}
        </Button>
      }
    >
      <ProTable<DataSelectorRowListItem>
        rowKey="rowId"
        loading={loading}
        search={false}
        options={false}
        toolBarRender={false}
        pagination={false}
        dataSource={data?.rows ?? []}
        columns={columns}
        scroll={{ x: true }}
      />

      <Modal
        title={editingRow ? t('编辑行') : t('新增行')}
        open={editOpen}
        destroyOnHidden
        confirmLoading={saving}
        width={760}
        styles={{ body: { overflow: 'visible' } }}
        afterOpenChange={(open) => {
          if (open && data) {
            fillEditForm(data.conditionDefs, editingRow, resultOptions);
          }
        }}
        onCancel={() => setEditOpen(false)}
        onOk={() => void handleSave()}
      >
        <Form form={form} layout="horizontal" preserve={false}>
          {(data?.conditionDefs ?? []).map((def) => (
            <div
              key={def.name}
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: 8,
                marginBottom: 10,
                position: 'relative',
              }}
            >
              <span style={{ width: 160, flexShrink: 0 }}>
                {def.label}
                {def.type === 'Integer' && def.required ? (
                  <Typography.Text type="danger"> *</Typography.Text>
                ) : null}
              </span>
              <Form.Item
                name={['conditions', def.name, 'operator']}
                noStyle
              >
                <Select
                  style={{ width: 160 }}
                  options={(def.operators ?? []).map((op) => ({
                    value: op,
                    label: op || '-',
                  }))}
                  getPopupContainer={selectPopupContainer}
                />
              </Form.Item>
              <Form.Item
                name={['conditions', def.name, 'value']}
                noStyle
                rules={
                  def.type === 'Integer' && def.required
                    ? [
                        {
                          required: true,
                          message: t(`[${def.label}]不能为空`),
                        },
                      ]
                    : undefined
                }
              >
                {renderValueControl(def)}
              </Form.Item>
            </div>
          ))}
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: 8,
              marginBottom: 10,
            }}
          >
            <span style={{ width: 160, flexShrink: 0 }}>
              {t('选择结果')}
              <Typography.Text type="danger"> *</Typography.Text>
            </span>
            <span style={{ width: 160 }} />
            <Form.Item
              name="resultId"
              noStyle
              rules={[
                { required: true, message: t('[选择结果]不能为空') },
              ]}
            >
              <Select
                style={{ minWidth: 200, flex: 1 }}
                options={resultOptions.map((o) => ({
                  value: o.value,
                  label: o.label,
                }))}
                showSearch
                optionFilterProp="label"
                getPopupContainer={selectPopupContainer}
              />
            </Form.Item>
          </div>
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default DataSelectorConditionPage;
