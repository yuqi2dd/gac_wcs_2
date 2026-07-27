import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { App, Button, Descriptions, Space, Table } from 'antd';
import React, { useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  exportRuleSet,
  queryRuleDetail,
  queryRuleList,
  queryRuleTable,
} from '../shared/api';
import {
  formatDeployMethod,
  formatModifyInfo,
  formatOperatorDisplay,
  formatRuleStatus,
} from '../shared/labels';
import type {
  DecisionTable,
  DecisionTableRow,
  RuleSetDetail,
  RuleSetTypeListItem,
} from '../shared/types';

type ViewMode = 'list' | 'detail' | 'table';

/**
 * 规则查询：只读查看当前发布版规则集、决策表，并支持导出。
 */
const RuleQueryPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [mode, setMode] = useState<ViewMode>('list');
  const [detail, setDetail] = useState<RuleSetDetail>();
  const [table, setTable] = useState<DecisionTable>();

  const openDetail = async (ruleType: string) => {
    const data = await queryRuleDetail(ruleType);
    setDetail(data);
    setMode('detail');
  };

  const openTable = async (ruleType: string, tableKey: string) => {
    const data = await queryRuleTable(ruleType, tableKey);
    setTable(data);
    setMode('table');
  };

  const handleExport = async () => {
    if (!detail) return;
    try {
      const blob = await exportRuleSet(detail.ruleType);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `${detail.ruleSetName}_${detail.version || 'export'}.xls`;
      a.click();
      window.URL.revokeObjectURL(url);
    } catch (e) {
      message.error((e as Error).message || t('导出失败'));
    }
  };

  const listColumns: ProColumns<RuleSetTypeListItem>[] = [
    {
      title: t('操作'),
      valueType: 'option',
      render: (_, row) => [
        <a key="view" onClick={() => openDetail(row.seq)}>
          {t('查看')}
        </a>,
      ],
    },
    { title: t('名称'), dataIndex: 'ruleSetName', search: false },
    { title: t('版本'), dataIndex: 'version', search: false },
    { title: t('描述'), dataIndex: 'description', search: false },
  ];

  const decisionColumns = useMemo(() => {
    if (!table) return [];
    const cols: {
      title: string;
      dataIndex: string;
      render?: (_: unknown, row: DecisionTableRow) => React.ReactNode;
    }[] = [{ title: '#', dataIndex: 'seq' }];
    table.conditionColumns.forEach((col, idx) => {
      cols.push({
        title: col.note || col.key,
        dataIndex: `c_${idx}`,
        render: (_, row) =>
          formatOperatorDisplay(row.conditionDisplays?.[idx] ?? ''),
      });
    });
    table.resultColumns.forEach((col, idx) => {
      cols.push({
        title: col.note || col.key,
        dataIndex: `r_${idx}`,
        render: (_, row) =>
          row.resultDisplays?.[idx] || row.resultValues?.[idx] || '',
      });
    });
    return cols;
  }, [table]);

  if (mode === 'table' && table) {
    return (
      <PageContainer
        title={`${t('决策表')} - ${table.tableNote || table.tableName}`}
        onBack={() => setMode('detail')}
      >
        <Table
          rowKey="key"
          pagination={false}
          dataSource={table.rows}
          columns={decisionColumns as any}
          scroll={{ x: true }}
        />
        <Button style={{ marginTop: 16 }} onClick={() => setMode('detail')}>
          {t('返回')}
        </Button>
      </PageContainer>
    );
  }

  if (mode === 'detail' && detail) {
    return (
      <PageContainer
        title={detail.ruleSetName}
        onBack={() => setMode('list')}
        extra={
          <Space>
            <Button onClick={handleExport}>{t('导出')}</Button>
            <Button onClick={() => setMode('list')}>{t('主菜单')}</Button>
          </Space>
        }
      >
        <Descriptions title={t('规则集信息')} bordered size="small" column={1}>
          <Descriptions.Item label={t('名称')}>{detail.ruleSetName}</Descriptions.Item>
          <Descriptions.Item label={t('描述')}>{detail.description}</Descriptions.Item>
          {detail.version ? (
            <Descriptions.Item label={t('版本')}>{detail.version}</Descriptions.Item>
          ) : null}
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
        <ProTable
          headerTitle={t('属性')}
          search={false}
          pagination={false}
          toolBarRender={false}
          rowKey={(r) => r.attr}
          dataSource={detail.attributes || []}
          style={{ marginTop: 16 }}
          columns={[
            {
              title: '#',
              width: 48,
              render: (_: unknown, __: unknown, index: number) => index + 1,
            },
            { title: t('实体'), dataIndex: 'entityNote' },
            { title: t('属性'), dataIndex: 'note' },
            { title: t('类型'), dataIndex: 'paramTypeLabel' },
            { title: t('单位'), dataIndex: 'unit' },
          ]}
        />
        <ProTable
          headerTitle={t('结果定义')}
          search={false}
          pagination={false}
          toolBarRender={false}
          rowKey="key"
          dataSource={detail.resultDefs || []}
          style={{ marginTop: 16 }}
          columns={[
            { title: '#', dataIndex: 'seq', width: 48 },
            { title: t('规则结果'), dataIndex: 'note' },
            { title: t('脚本'), dataIndex: 'script', ellipsis: true },
            { title: t('单位'), dataIndex: 'unit', width: 80 },
          ]}
        />
        <ProTable
          headerTitle={t('决策表')}
          search={false}
          pagination={false}
          toolBarRender={false}
          rowKey="key"
          dataSource={detail.tables}
          style={{ marginTop: 16 }}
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
                <a key="v" onClick={() => openTable(detail.ruleType, row.key)}>
                  {t('查看')}
                </a>,
              ],
            },
          ]}
        />
      </PageContainer>
    );
  }

  return (
    <PageContainer title={t('查看规则集')}>
      <ProTable<RuleSetTypeListItem>
        rowKey="seq"
        search={false}
        pagination={false}
        request={async () => {
          const data = await queryRuleList();
          return { data, success: true };
        }}
        columns={listColumns}
      />
    </PageContainer>
  );
};

export default RuleQueryPage;
