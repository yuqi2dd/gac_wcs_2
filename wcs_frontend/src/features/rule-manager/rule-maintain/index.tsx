import { PageContainer, ProTable, DragSortTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import {
  App,
  Button,
  Card,
  Descriptions,
  Form,
  Input,
  Modal,
  Select,
  Space,
  Table,
} from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  maintainAddConditionDef,
  maintainAddRow,
  maintainAttributes,
  maintainCancelDeployApply,
  maintainCopyRow,
  maintainCreateTable,
  maintainDeployApply,
  maintainDetail,
  maintainEditRow,
  maintainEnumOptions,
  maintainHistory,
  maintainList,
  maintainModifyTableName,
  maintainMoveConditionDef,
  maintainMoveRowTo,
  maintainOpenEdit,
  maintainOpenHistoryEdit,
  maintainOperators,
  maintainRecoverRow,
  maintainRemoveConditionDef,
  maintainRemoveRow,
  maintainRemoveTable,
  maintainReset,
  maintainScript,
  maintainTable,
} from '../shared/api';
import {
  formatDeployMethod,
  formatModifyInfo,
  formatOperatorDisplay,
  formatRuleStatus,
  rowStatusBackground,
} from '../shared/labels';
import type {
  DecisionTable,
  DecisionTableRow,
  EnumOption,
  OperatorOption,
  RuleAttribute,
  RuleScript,
  RuleSetDetail,
  RuleSetHistoryItem,
  RuleSetTypeListItem,
} from '../shared/types';

/** 对齐 ReuiConstants / 旧 editRule.jsp 状态。 */
const STATUS_UNMODIFIED = 'rule.unmodified';
const STATUS_MODIFIED = 'rule.modified';
const STATUS_APPLIED_DEPLOYMENT = 'rule.appliedDeployment';
const STATUS_APPLIED_CANCEL_DEPLOYMENT = 'rule.appliedCancelDeployment';

type Mode = 'list' | 'detail' | 'table' | 'condition' | 'history';

/**
 * 规则维护：编辑会话内维护决策表、条件列、申请发布。
 */
const RuleMaintainPage: React.FC = () => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const [mode, setMode] = useState<Mode>('list');
  const [detail, setDetail] = useState<RuleSetDetail>();
  const [table, setTable] = useState<DecisionTable>();
  const [history, setHistory] = useState<RuleSetHistoryItem[]>([]);
  const [historyRuleType, setHistoryRuleType] = useState<string>();
  const [attrs, setAttrs] = useState<RuleAttribute[]>([]);
  const [script, setScript] = useState<RuleScript>();
  const [scriptOpen, setScriptOpen] = useState(false);
  const [editRow, setEditRow] = useState<DecisionTableRow>();
  const [editOpen, setEditOpen] = useState(false);
  const [operatorsByType, setOperatorsByType] = useState<
    Record<string, OperatorOption[]>
  >({});
  const [enumOptionsByKey, setEnumOptionsByKey] = useState<
    Record<string, EnumOption[]>
  >({});
  const enumOptionsRef = React.useRef(enumOptionsByKey);
  enumOptionsRef.current = enumOptionsByKey;
  const [form] = Form.useForm();
  const [deployForm] = Form.useForm();

  useEffect(() => {
    const types = ['Number', 'String', 'Date', 'Boolean', 'ENum'];
    Promise.all(types.map((paramType) => maintainOperators(paramType)))
      .then((lists) => {
        const map: Record<string, OperatorOption[]> = {};
        types.forEach((paramType, idx) => {
          map[paramType] = lists[idx] || [];
        });
        setOperatorsByType(map);
      })
      .catch(() => {
        message.warning(t('运算符加载失败'));
      });
  }, [message, t]);

  /** 加载枚举；空结果或失败不永久缓存，便于 ListEnum 补齐后重试。 */
  const loadEnumKeys = async (keys: string[]) => {
    const unique = [...new Set(keys.filter(Boolean))];
    const missing = unique.filter((k) => {
      const cur = enumOptionsRef.current[k];
      return cur === undefined || cur.length === 0;
    });
    if (missing.length === 0) return;
    const entries = await Promise.all(
      missing.map(async (enumKey) => {
        try {
          const raw = await maintainEnumOptions(enumKey);
          // Ant Design Select 禁止 option.value 为 null/undefined，否则会出现“点了选不上”
          const cleaned = (raw || [])
            .filter(
              (o): o is EnumOption =>
                o != null && o.id != null && String(o.id) !== '',
            )
            .map((o) => ({
              id: String(o.id),
              label:
                o.label != null && String(o.label) !== ''
                  ? String(o.label)
                  : String(o.id),
            }));
          return [enumKey, cleaned] as const;
        } catch {
          message.warning(`${t('枚举加载失败')}：${enumKey}`);
          return null;
        }
      }),
    );
    setEnumOptionsByKey((prev) => {
      const next = { ...prev };
      entries.forEach((entry) => {
        if (!entry) return;
        const [k, v] = entry;
        next[k] = v;
      });
      return next;
    });
  };

  const collectTableEnumKeys = (data: DecisionTable) => [
    ...data.conditionColumns.map((c) => c.enumKey || ''),
    ...data.resultColumns.map((c) => c.enumKey || ''),
  ];

  /** 同步决策表，并回写规则集/决策表状态到详情。 */
  const applyTableChange = (data: DecisionTable) => {
    setTable(data);
    setDetail((prev) => {
      if (!prev) return prev;
      return {
        ...prev,
        status: data.ruleSetStatus || prev.status,
        tables: (prev.tables || []).map((t) =>
          t.key === data.tableKey
            ? { ...t, status: data.status || t.status }
            : t,
        ),
      };
    });
  };

  const backToDetail = async () => {
    if (!detail) {
      setMode('detail');
      return;
    }
    try {
      setDetail(await maintainDetail(detail.ruleType));
    } catch {
      // 保持现有 detail
    }
    setMode('detail');
  };

  /** 对齐旧 editTable.jsp ModifyTableName。 */
  const renameTable = async (tableKey: string, currentName?: string) => {
    if (!detail) return;
    const name = window.prompt(t('请输入决策表名称'), currentName || '');
    if (name == null) return;
    const trimmed = name.trim();
    if (!trimmed) {
      message.warning(t('请输入决策表名称'));
      return;
    }
    const data = await maintainModifyTableName(detail.ruleType, tableKey, trimmed);
    setDetail(data);
    setTable((prev) => {
      if (!prev || prev.tableKey !== tableKey) return prev;
      const item = (data.tables || []).find((x) => x.key === tableKey);
      return {
        ...prev,
        tableName: item?.name || trimmed,
        status: item?.status || prev.status,
        ruleSetStatus: data.status || prev.ruleSetStatus,
      };
    });
    message.success(t('表名已修改'));
  };

  const openEdit = async (ruleType: string) => {
    const data = await maintainOpenEdit(ruleType);
    setDetail(data);
    setMode('detail');
  };

  const openTable = async (ruleType: string, tableKey: string) => {
    const data = await maintainTable(ruleType, tableKey);
    applyTableChange(data);
    await loadEnumKeys(collectTableEnumKeys(data));
    setMode('table');
  };

  const openCondition = async (ruleType: string, tableKey: string) => {
    const [data, attributes] = await Promise.all([
      maintainTable(ruleType, tableKey),
      maintainAttributes(ruleType),
    ]);
    applyTableChange(data);
    setAttrs(attributes);
    setMode('condition');
  };

  const openHistory = async (ruleType: string) => {
    const data = await maintainHistory(ruleType);
    setHistory(data);
    setHistoryRuleType(ruleType);
    setMode('history');
  };

  const showScript = async () => {
    if (!detail) return;
    const data = await maintainScript(detail.ruleType);
    setScript(data);
    setScriptOpen(true);
  };

  const fillEditRowForm = (row: DecisionTableRow) => {
    // null 会让受控 Select 进入异常态，统一转成 undefined
    const normalize = (vals?: string[]) =>
      (vals || []).map((v) => (v == null || v === '' ? undefined : String(v)));
    form.setFieldsValue({
      operatorKeys: (row.operatorKeys || []).map((v) => v || undefined),
      conditionValues: normalize(row.conditionValues),
      resultValues: normalize(row.resultValues),
    });
  };

  const openEditRow = async (row: DecisionTableRow) => {
    if (!table) return;
    setEditRow(row);
    const enumKeys = collectTableEnumKeys(table);
    await loadEnumKeys(enumKeys);
    setEditOpen(true);
  };

  const handleDragSortEnd = async (
    beforeIndex: number,
    afterIndex: number,
    newDataSource: DecisionTableRow[],
  ) => {
    if (!detail || !table || beforeIndex === afterIndex) return;
    const prevTable = table;
    const moved = newDataSource[afterIndex];
    if (!moved) return;

    // 先本地重排（对齐 DragSortTable 用法），再后台持久化
    const nextRows = newDataSource.map((row, idx) => ({
      ...row,
      seq: String(idx + 1),
    }));
    setTable({
      ...table,
      rows: nextRows,
      status: STATUS_MODIFIED,
      ruleSetStatus: STATUS_MODIFIED,
    });
    setDetail((prev) =>
      prev
        ? {
            ...prev,
            status: STATUS_MODIFIED,
            tables: (prev.tables || []).map((t) =>
              t.key === table.tableKey ? { ...t, status: STATUS_MODIFIED } : t,
            ),
          }
        : prev,
    );

    try {
      applyTableChange(
        await maintainMoveRowTo(
          detail.ruleType,
          table.tableKey,
          moved.key,
          afterIndex + 1,
        ),
      );
      message.success(t('修改列表排序成功'));
    } catch {
      setTable(prevTable);
      message.error(t('调整顺序失败，已恢复'));
    }
  };

  const decisionColumns = useMemo((): ProColumns<DecisionTableRow>[] => {
    if (!table) return [];
    const cols: ProColumns<DecisionTableRow>[] = [
      {
        title: t('排序'),
        dataIndex: 'sort',
        width: 60,
        fixed: 'left',
        className: 'drag-visible',
        search: false,
      },
      {
        title: '#',
        dataIndex: 'seq',
        width: 60,
        search: false,
      },
      {
        title: t('操作'),
        key: 'op',
        fixed: 'left',
        width: 200,
        search: false,
        render: (_: unknown, row: DecisionTableRow) => (
          <Space wrap size={4}>
            <a onClick={() => openEditRow(row)}>{t('编辑')}</a>
            <a
              onClick={() => {
                if (!detail || !table) return;
                modal.confirm({
                  title: t('确认删除该行？'),
                  onOk: async () => {
                    applyTableChange(
                      await maintainRemoveRow(
                        detail.ruleType,
                        table.tableKey,
                        row.key,
                      ),
                    );
                  },
                });
              }}
            >
              {t('删除')}
            </a>
            <a
              onClick={async () => {
                if (!detail || !table) return;
                applyTableChange(
                  await maintainRecoverRow(detail.ruleType, table.tableKey, row.key),
                );
              }}
            >
              {t('恢复')}
            </a>
            <a
              onClick={async () => {
                if (!detail || !table) return;
                applyTableChange(
                  await maintainCopyRow(detail.ruleType, table.tableKey, row.key),
                );
              }}
            >
              {t('复制')}
            </a>
          </Space>
        ),
      },
    ];
    table.conditionColumns.forEach((col, idx) => {
      cols.push({
        title: col.note || col.key,
        search: false,
        render: (_: unknown, row: DecisionTableRow) =>
          formatOperatorDisplay(row.conditionDisplays?.[idx]),
      });
    });
    table.resultColumns.forEach((col, idx) => {
      cols.push({
        title: col.note || col.key,
        search: false,
        render: (_: unknown, row: DecisionTableRow) =>
          row.resultDisplays?.[idx] || row.resultValues?.[idx],
      });
    });
    return cols;
  }, [table, detail, t, modal]);

  const listColumns: ProColumns<RuleSetTypeListItem>[] = [
    {
      title: t('操作'),
      valueType: 'option',
      render: (_, row) => [
        <a key="e" onClick={() => openEdit(row.seq)}>
          {t('编辑')}
        </a>,
        <a key="h" onClick={() => openHistory(row.seq)}>
          {t('历史')}
        </a>,
      ],
    },
    { title: t('名称'), dataIndex: 'ruleSetName', search: false },
    { title: t('版本'), dataIndex: 'version', search: false },
    { title: t('描述'), dataIndex: 'description', search: false },
  ];

  const selectPopupContainer = (trigger: HTMLElement) =>
    (trigger.closest('.ant-modal-wrap') as HTMLElement) ||
    trigger.parentElement ||
    document.body;

  const renderValueField = (enumKey: string | undefined, fieldName: (string | number)[]) => {
    // 有 enumKey 一律下拉（任务队列 ruleTaskType 等），与旧 REUI SelectBox 对齐
    if (enumKey) {
      const options = enumOptionsByKey[enumKey] || [];
      const current = form.getFieldValue(fieldName);
      const currentStr =
        current == null || current === '' ? undefined : String(current);
      const optionList = options.map((o) => ({
        value: String(o.id),
        label: o.label,
      }));
      // 对齐旧 REUI：当前值不在枚举中时仍可选中展示（红色无效项效果简化为追加选项）
      if (
        currentStr &&
        !optionList.some((o) => o.value === currentStr)
      ) {
        optionList.unshift({ value: currentStr, label: currentStr });
      }
      return (
        <Form.Item name={fieldName} noStyle normalize={(v) => (v == null ? undefined : v)}>
          <Select
            style={{ width: 260 }}
            allowClear
            showSearch
            optionFilterProp="label"
            getPopupContainer={selectPopupContainer}
            placeholder={options.length ? undefined : t('加载选项中…')}
            options={optionList}
          />
        </Form.Item>
      );
    }
    return (
      <Form.Item name={fieldName} noStyle normalize={(v) => (v == null ? undefined : v)}>
        <Input style={{ width: 220 }} />
      </Form.Item>
    );
  };

  if (mode === 'history') {
    return (
      <PageContainer title={t('历史')} onBack={() => setMode('list')}>
        <ProTable<RuleSetHistoryItem>
          rowKey="ruleKey"
          search={false}
          pagination={false}
          dataSource={history}
          columns={[
            { title: t('版本'), dataIndex: 'ruleKey' },
            { title: t('修改人'), dataIndex: 'modifyUser' },
            { title: t('修改时间'), dataIndex: 'modifyTime' },
            { title: t('审批人'), dataIndex: 'approveUser' },
            { title: t('审批时间'), dataIndex: 'approveTime' },
            {
              title: t('发布方式'),
              dataIndex: 'deployMethod',
              render: (_, row) => formatDeployMethod(row.deployMethod),
            },
            { title: t('发布时间'), dataIndex: 'deployTime' },
            {
              title: t('操作'),
              valueType: 'option',
              render: (_, row) => [
                <a
                  key="edit"
                  onClick={async () => {
                    if (!historyRuleType) return;
                    const data = await maintainOpenHistoryEdit(
                      historyRuleType,
                      row.ruleKey,
                    );
                    setDetail(data);
                    setMode('detail');
                  }}
                >
                  {t('编辑')}
                </a>,
              ],
            },
          ]}
        />
      </PageContainer>
    );
  }

  if (mode === 'condition' && detail && table) {
    return (
      <PageContainer title={t('条件列定义')} onBack={() => backToDetail()}>
        <Space style={{ marginBottom: 12 }}>
          <Select
            style={{ width: 360 }}
            placeholder={t('选择属性')}
            options={attrs.map((a) => ({
              value: a.attr,
              label: `${a.entityNote || a.entityAlias || ''} / ${a.note || a.attr}`,
            }))}
            onSelect={async (attributeKey: string) => {
              applyTableChange(
                await maintainAddConditionDef({
                  ruleType: detail.ruleType,
                  tableKey: table.tableKey,
                  attributeKey,
                }),
              );
            }}
          />
          <Button onClick={() => openTable(detail.ruleType, table.tableKey)}>
            {t('编辑决策表')}
          </Button>
        </Space>
        <Table
          rowKey="key"
          pagination={false}
          dataSource={table.conditionColumns}
          columns={[
            { title: t('序号'), dataIndex: 'seq' },
            { title: t('属性'), dataIndex: 'attributeKey' },
            { title: t('名称'), dataIndex: 'note' },
            { title: t('类型'), dataIndex: 'paramTypeLabel' },
            { title: t('单位'), dataIndex: 'unit' },
            {
              title: t('操作'),
              render: (_, row) => (
                <Space>
                  <a
                    onClick={async () => {
                      applyTableChange(
                        await maintainMoveConditionDef({
                          ruleType: detail.ruleType,
                          tableKey: table.tableKey,
                          conditionDefKey: row.key,
                          up: true,
                        }),
                      );
                    }}
                  >
                    ↑
                  </a>
                  <a
                    onClick={async () => {
                      applyTableChange(
                        await maintainMoveConditionDef({
                          ruleType: detail.ruleType,
                          tableKey: table.tableKey,
                          conditionDefKey: row.key,
                          up: false,
                        }),
                      );
                    }}
                  >
                    ↓
                  </a>
                  <a
                    onClick={() => {
                      modal.confirm({
                        title: t('确认删除该条件列？'),
                        onOk: async () => {
                          applyTableChange(
                            await maintainRemoveConditionDef({
                              ruleType: detail.ruleType,
                              tableKey: table.tableKey,
                              conditionDefKey: row.key,
                            }),
                          );
                        },
                      });
                    }}
                  >
                    {t('删除')}
                  </a>
                </Space>
              ),
            },
          ]}
        />
      </PageContainer>
    );
  }

  if (mode === 'table' && detail && table) {
    return (
      <PageContainer
        title={`${t('决策表')} - ${table.tableName}（${formatRuleStatus(table.status)}）`}
        onBack={() => backToDetail()}
        extra={
          <Button
            type="primary"
            onClick={async () => {
              applyTableChange(await maintainAddRow(detail.ruleType, table.tableKey));
            }}
          >
            {t('新增行')}
          </Button>
        }
      >
        <div style={{ marginBottom: 8, fontSize: 13 }}>
          <span style={{ color: '#a0ca4e' }}>绿色</span>:新增{'  '}
          <span style={{ color: 'red' }}>红色</span>:修改{'  '}
          <span style={{ color: '#999' }}>灰色</span>:删除{'  '}
          <span style={{ color: '#c9a000', background: 'yellow', padding: '0 2px' }}>
            黄色
          </span>
          :新增并修改
          <span style={{ marginLeft: 12, color: '#888' }}>
            （{t('拖拽排序列手柄调整规则顺序')}）
          </span>
        </div>
        <DragSortTable<DecisionTableRow>
          rowKey="key"
          search={false}
          options={false}
          toolBarRender={false}
          pagination={false}
          dataSource={table.rows}
          columns={decisionColumns}
          scroll={{ x: true }}
          dragSortKey="sort"
          onDragSortEnd={handleDragSortEnd}
          onRow={(row) => {
            const bg = rowStatusBackground(row.statusCode);
            return {
              style: bg ? { backgroundColor: bg } : undefined,
            };
          }}
        />
        <Modal
          title={t('编辑行')}
          open={editOpen}
          destroyOnClose
          afterOpenChange={(open) => {
            if (open && editRow) {
              fillEditRowForm(editRow);
            }
          }}
          onCancel={() => setEditOpen(false)}
          onOk={async () => {
            const values = await form.validateFields();
            if (!editRow) return;
            const toList = (vals: unknown): string[] =>
              (Array.isArray(vals) ? vals : []).map((v) =>
                v == null || v === '' ? '' : String(v),
              );
            applyTableChange(
              await maintainEditRow({
                ruleType: detail.ruleType,
                tableKey: table.tableKey,
                rowKey: editRow.key,
                operatorKeys: toList(values.operatorKeys).map((v) => v || 'Others'),
                conditionValues: toList(values.conditionValues),
                resultValues: toList(values.resultValues),
              }),
            );
            setEditOpen(false);
          }}
          width={760}
          styles={{ body: { overflow: 'visible' } }}
        >
          <Form form={form} layout="horizontal" preserve={false}>
            {table.conditionColumns.map((col, idx) => {
              const paramType = col.paramType || 'Number';
              const opOptions = operatorsByType[paramType] || [];
              return (
                <div
                  key={col.key}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 8,
                    marginBottom: 10,
                    position: 'relative',
                  }}
                >
                  <span style={{ width: 160, flexShrink: 0 }}>
                    {col.note || col.key}
                  </span>
                  <Form.Item name={['operatorKeys', idx]} noStyle>
                    <Select
                      style={{ width: 160 }}
                      options={opOptions.map((op) => ({
                        value: op.key,
                        label: formatOperatorDisplay(op.note),
                      }))}
                      showSearch
                      optionFilterProp="label"
                      getPopupContainer={selectPopupContainer}
                    />
                  </Form.Item>
                  <Form.Item
                    noStyle
                    shouldUpdate={(prev, cur) =>
                      prev.operatorKeys?.[idx] !== cur.operatorKeys?.[idx]
                    }
                  >
                    {() => {
                      const opKey = form.getFieldValue(['operatorKeys', idx]);
                      const selected = opOptions.find((op) => op.key === opKey);
                      if (selected?.noParams) return null;
                      return renderValueField(col.enumKey, ['conditionValues', idx]);
                    }}
                  </Form.Item>
                </div>
              );
            })}
            {table.resultColumns.map((col, idx) => (
              <div
                key={col.key}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: 8,
                  marginBottom: 10,
                  position: 'relative',
                }}
              >
                <span style={{ width: 160, flexShrink: 0 }}>
                  {col.note || col.key}
                </span>
                <span style={{ width: 160 }} />
                {renderValueField(col.enumKey, ['resultValues', idx])}
              </div>
            ))}
          </Form>
        </Modal>
      </PageContainer>
    );
  }

  if (mode === 'detail' && detail) {
    const status = detail.status;
    const showAbandon =
      status === STATUS_UNMODIFIED || status === STATUS_MODIFIED;
    const showDeployApply = status === STATUS_MODIFIED;
    const showCancelApply =
      status === STATUS_APPLIED_DEPLOYMENT ||
      status === STATUS_APPLIED_CANCEL_DEPLOYMENT;

    return (
      <PageContainer
        title={detail.ruleSetName}
        onBack={() => setMode('list')}
        extra={
          <Space wrap>
            <Button onClick={showScript}>{t('测试脚本')}</Button>
            {showDeployApply && (
              <Button
                onClick={() => {
                  deployForm.resetFields();
                  modal.confirm({
                    title: t('申请发布'),
                    content: (
                      <Form form={deployForm} layout="vertical" style={{ marginTop: 16 }}>
                        <Form.Item
                          name="deployMethod"
                          label={t('发布方式')}
                          initialValue="0"
                          rules={[{ required: true }]}
                        >
                          <Select
                            options={[
                              { value: '0', label: t('不指定时间') },
                              { value: '1', label: t('指定时间') },
                            ]}
                          />
                        </Form.Item>
                        <Form.Item name="deployDate" label={t('发布日期')}>
                          <Input placeholder="yyyy-MM-dd" />
                        </Form.Item>
                      </Form>
                    ),
                    onOk: async () => {
                      const values = await deployForm.validateFields();
                      if (values.deployMethod === '1' && !values.deployDate) {
                        message.warning(t('请填写发布日期'));
                        return Promise.reject();
                      }
                      const data = await maintainDeployApply({
                        ruleType: detail.ruleType,
                        deployMethod: values.deployMethod,
                        deployDate: values.deployDate,
                      });
                      setDetail(data);
                      message.success(t('已提交审批'));
                    },
                  });
                }}
              >
                {t('申请发布')}
              </Button>
            )}
            {showCancelApply && (
              <Button
                onClick={() => {
                  modal.confirm({
                    title: t('确认撤销申请？'),
                    onOk: async () => {
                      setDetail(await maintainCancelDeployApply(detail.ruleType));
                      message.success(t('已撤销申请'));
                    },
                  });
                }}
              >
                {t('撤销申请')}
              </Button>
            )}
            {showAbandon && (
              <Button
                danger
                onClick={() => {
                  modal.confirm({
                    title: t('确认放弃修改？'),
                    onOk: async () => {
                      await maintainReset(detail.ruleType);
                      message.success(t('已放弃修改'));
                      setMode('list');
                    },
                  });
                }}
              >
                {t('放弃修改')}
              </Button>
            )}
          </Space>
        }
      >
        <Card size="small" title={t('规则集信息')} style={{ marginBottom: 16 }}>
          <Descriptions bordered size="small" column={1}>
            <Descriptions.Item label={t('名称')}>{detail.ruleSetName}</Descriptions.Item>
            <Descriptions.Item label={t('描述')}>{detail.description}</Descriptions.Item>
            <Descriptions.Item label={t('状态')}>
              {formatRuleStatus(detail.status)}
            </Descriptions.Item>
            <Descriptions.Item label={t('修改信息')}>
              {formatModifyInfo(detail.modifyUser, detail.modifyTime)}
            </Descriptions.Item>
            <Descriptions.Item label={t('审批信息')}>
              {formatModifyInfo(detail.approveUser, detail.approveTime)}
            </Descriptions.Item>
            <Descriptions.Item label={t('发布方式')}>
              {formatDeployMethod(detail.deployMethod)}
            </Descriptions.Item>
            <Descriptions.Item label={t('发布时间')}>
              {detail.preDeployTime || detail.deployTime}
            </Descriptions.Item>
          </Descriptions>
        </Card>

        <Card size="small" title={t('属性')} style={{ marginBottom: 16 }}>
          <Table
            rowKey={(r) => r.attr}
            size="small"
            pagination={false}
            dataSource={detail.attributes || []}
            columns={[
              {
                title: '#',
                width: 48,
                render: (_: unknown, __: RuleAttribute, index: number) => index + 1,
              },
              { title: t('实体'), dataIndex: 'entityNote' },
              { title: t('属性'), dataIndex: 'note' },
              { title: t('类型'), dataIndex: 'paramTypeLabel' },
              { title: t('单位'), dataIndex: 'unit' },
            ]}
          />
        </Card>

        <Card size="small" title={t('结果定义')} style={{ marginBottom: 16 }}>
          <Table
            rowKey="key"
            size="small"
            pagination={false}
            dataSource={detail.resultDefs || []}
            columns={[
              { title: '#', dataIndex: 'seq', width: 48 },
              { title: t('规则结果'), dataIndex: 'note' },
              {
                title: t('脚本'),
                dataIndex: 'script',
                ellipsis: true,
              },
              { title: t('单位'), dataIndex: 'unit', width: 80 },
            ]}
          />
        </Card>

        <Card
          size="small"
          title={t('决策表')}
          extra={
            <Button
              type="primary"
              size="small"
              onClick={async () => {
                const name = window.prompt(t('请输入决策表名称'), 'NewTable');
                if (!name) return;
                setDetail(await maintainCreateTable(detail.ruleType, name));
              }}
            >
              {t('新建决策表')}
            </Button>
          }
        >
          <ProTable
            search={false}
            pagination={false}
            toolBarRender={false}
            rowKey="key"
            dataSource={(detail.tables || []).filter((x) => x.status !== 'rule.deleted')}
            columns={[
              { title: t('序号'), dataIndex: 'seq' },
              { title: t('名称'), dataIndex: 'name' },
              {
                title: t('状态'),
                dataIndex: 'status',
                render: (_, row) => formatRuleStatus(row.status),
              },
              {
                title: t('操作'),
                valueType: 'option',
                render: (_, row) => [
                  <a key="c" onClick={() => openCondition(detail.ruleType, row.key)}>
                    {t('条件列')}
                  </a>,
                  <a key="e" onClick={() => openTable(detail.ruleType, row.key)}>
                    {t('规则')}
                  </a>,
                  <a
                    key="r"
                    onClick={() => renameTable(row.key, row.name)}
                  >
                    {t('修改表名')}
                  </a>,
                  <a
                    key="d"
                    onClick={() => {
                      modal.confirm({
                        title: t('确认删除该决策表？'),
                        onOk: async () => {
                          setDetail(
                            await maintainRemoveTable(detail.ruleType, row.key),
                          );
                        },
                      });
                    }}
                  >
                    {t('删除')}
                  </a>,
                ],
              },
            ]}
          />
        </Card>

        <Modal
          title={t('测试脚本')}
          open={scriptOpen}
          onCancel={() => setScriptOpen(false)}
          footer={null}
          width={800}
        >
          <p>
            <b>{t('校验结果')}：</b>
            {script?.checkResult}
          </p>
          <pre
            style={{
              maxHeight: 420,
              overflow: 'auto',
              background: '#f5f5f5',
              padding: 12,
            }}
          >
            {script?.content}
          </pre>
        </Modal>
      </PageContainer>
    );
  }

  return (
    <PageContainer title={t('编辑规则集')}>
      <ProTable<RuleSetTypeListItem>
        rowKey="seq"
        search={false}
        pagination={false}
        request={async () => {
          const data = await maintainList();
          return { data, success: true };
        }}
        columns={listColumns}
      />
    </PageContainer>
  );
};

export default RuleMaintainPage;
