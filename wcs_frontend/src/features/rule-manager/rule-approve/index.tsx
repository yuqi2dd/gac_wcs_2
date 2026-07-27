import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { App, Button, Card, Descriptions, Modal, Space, Table } from 'antd';
import React, { useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  approveDetail,
  approveList,
  approvePass,
  approveReject,
  approveScript,
  approveTable,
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
  RuleAttribute,
  RuleScript,
  RuleSetDetail,
  RuleSetTypeListItem,
} from '../shared/types';

type Mode = 'list' | 'detail' | 'table';

/**
 * 规则审批与发布：审批/驳回待审规则集。
 */
const RuleApprovePage: React.FC = () => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const [mode, setMode] = useState<Mode>('list');
  const [detail, setDetail] = useState<RuleSetDetail>();
  const [table, setTable] = useState<DecisionTable>();
  const [script, setScript] = useState<RuleScript>();
  const [scriptOpen, setScriptOpen] = useState(false);
  const [reloadKey, setReloadKey] = useState(0);

  const openDetail = async (ruleType: string) => {
    const data = await approveDetail(ruleType);
    setDetail(data);
    setMode('detail');
  };

  const openTable = async (ruleType: string, tableKey: string) => {
    const data = await approveTable(ruleType, tableKey);
    setTable(data);
    setMode('table');
  };

  const decisionColumns = useMemo(() => {
    if (!table) return [];
    const cols: any[] = [{ title: '#', dataIndex: 'seq' }];
    table.conditionColumns.forEach((col, idx) => {
      cols.push({
        title: col.note || col.key,
        render: (_: unknown, row: DecisionTableRow) =>
          formatOperatorDisplay(row.conditionDisplays?.[idx]),
      });
    });
    table.resultColumns.forEach((col, idx) => {
      cols.push({
        title: col.note || col.key,
        render: (_: unknown, row: DecisionTableRow) =>
          row.resultDisplays?.[idx] || row.resultValues?.[idx],
      });
    });
    return cols;
  }, [table]);

  const listColumns: ProColumns<RuleSetTypeListItem>[] = [
    {
      title: t('操作'),
      valueType: 'option',
      render: (_, row) => [
        <a key="a" onClick={() => openDetail(row.seq)}>
          {t('审批')}
        </a>,
      ],
    },
    { title: t('名称'), dataIndex: 'ruleSetName', search: false },
    { title: t('版本'), dataIndex: 'version', search: false },
    { title: t('描述'), dataIndex: 'description', search: false },
    {
      title: t('状态'),
      dataIndex: 'status',
      search: false,
      render: (_, row) => formatRuleStatus(row.status),
    },
  ];

  if (mode === 'table' && table) {
    return (
      <PageContainer title={`${t('决策表')} - ${table.tableName}`} onBack={() => setMode('detail')}>
        <div style={{ marginBottom: 8, fontSize: 13 }}>
          <span style={{ color: '#a0ca4e' }}>绿色</span>:新增{' '}
          <span style={{ color: 'red' }}>红色</span>:修改{' '}
          <span style={{ color: '#999' }}>灰色</span>:删除{' '}
          <span style={{ color: '#c9a000', background: 'yellow', padding: '0 2px' }}>
            黄色
          </span>
          :新增并修改
        </div>
        <Table
          rowKey="key"
          pagination={false}
          dataSource={table.rows}
          columns={decisionColumns}
          scroll={{ x: true }}
          onRow={(row: DecisionTableRow) => {
            const bg = rowStatusBackground(row.statusCode);
            return {
              style: bg ? { backgroundColor: bg } : undefined,
            };
          }}
        />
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
            <Button
              onClick={async () => {
                setScript(await approveScript(detail.ruleType));
                setScriptOpen(true);
              }}
            >
              {t('测试脚本')}
            </Button>
            <Button
              type="primary"
              onClick={() => {
                modal.confirm({
                  title: t('确认审批通过？'),
                  onOk: async () => {
                    await approvePass(detail.ruleType);
                    message.success(t('审批通过'));
                    setMode('list');
                    setReloadKey((k) => k + 1);
                  },
                });
              }}
            >
              {t('通过')}
            </Button>
            <Button
              danger
              onClick={() => {
                modal.confirm({
                  title: t('确认驳回？'),
                  onOk: async () => {
                    await approveReject(detail.ruleType);
                    message.success(t('已驳回'));
                    setMode('list');
                    setReloadKey((k) => k + 1);
                  },
                });
              }}
            >
              {t('驳回')}
            </Button>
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
              { title: t('脚本'), dataIndex: 'script', ellipsis: true },
              { title: t('单位'), dataIndex: 'unit', width: 80 },
            ]}
          />
        </Card>

        <Card size="small" title={t('决策表')}>
          <ProTable
            search={false}
            pagination={false}
            toolBarRender={false}
            rowKey="key"
            dataSource={detail.tables}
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
          <pre style={{ maxHeight: 420, overflow: 'auto', background: '#f5f5f5', padding: 12 }}>
            {script?.content}
          </pre>
        </Modal>
      </PageContainer>
    );
  }

  return (
    <PageContainer title={t('规则集审批与发布')}>
      <ProTable<RuleSetTypeListItem>
        key={reloadKey}
        rowKey="seq"
        search={false}
        pagination={false}
        request={async () => {
          const data = await approveList();
          return { data, success: true };
        }}
        columns={listColumns}
      />
    </PageContainer>
  );
};

export default RuleApprovePage;
