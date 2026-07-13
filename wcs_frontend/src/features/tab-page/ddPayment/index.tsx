import { type ProColumns, ProTable } from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  getSensitiveDisplayValue,
  useContractDesensitizationContext,
} from '@/features/desensitization/contract-viewing';
import { exportDdPaymentTab, getDdPaymentTab } from '@/features/tab-page/ddPayment/api';
import type {
  DdPaymentFilter,
  DdPaymentRow,
  DdPaymentTabDto,
} from '@/features/tab-page/ddPayment/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { saveBlob } from '@/utils';
import { Button, Card, Empty, Select, Skeleton, Space, Tooltip, message } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const useRowStyles = createStyles(({ token, css }) => ({
  rowDanger: css`
    color: ${token.colorError};
  `,
  rowWarning: css`
    color: ${token.colorWarning};
  `,
  memoHighlight: css`
    display: block;
    background: #d3d3d3;
    padding: 0 8px;
  `,
  ellipsis: css`
    display: block;
    max-width: 260px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  `,
}));

const formatAmount = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toFixed(2) : value;
};

/** 还款信息页签只消费共享脱敏状态，避免和其他详情页签出现不同步的查看结果。 */
const DdPaymentTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles: tabStyles } = useTabPageStyles();
  const { styles, cx } = useRowStyles();
  const { revealSensitive } = useContractDesensitizationContext();
  const [filter, setFilter] = useState<DdPaymentFilter>('success');
  const [data, setData] = useState<DdPaymentTabDto>();
  const [loading, setLoading] = useState(false);
  const [exporting, setExporting] = useState(false);

  const load = async (nextFilter: DdPaymentFilter) => {
    if (!detail.caseId) {
      return;
    }
    setLoading(true);
    try {
      const result = await getDdPaymentTab(
        detail.caseId,
        nextFilter,
        detail.taskId,
        detail.taskCategoryId,
      );
      setData(result);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!detail.caseId) {
      return;
    }
    setFilter('success');
    void load('success');
  }, [detail.caseId, detail.taskCategoryId, detail.taskId]);

  const columns = useMemo<ProColumns<DdPaymentRow>[]>(
    () => [
      { title: t('扣款日期'), dataIndex: 'valueDate', width: 130 },
      {
        title: t('扣款金额'),
        dataIndex: 'paymentAmount',
        align: 'right',
        width: 130,
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      {
        title: t('还款人'),
        dataIndex: 'payerName',
        width: 140,
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'ddPayment.rows.payerName',
            revealSensitive,
          }),
      },
      { title: t('银行编号'), dataIndex: 'bankCode', width: 120 },
      {
        title: t('银行账号'),
        dataIndex: 'payerAccountNo',
        width: 180,
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'ddPayment.rows.payerAccountNo',
            revealSensitive,
          }),
      },
      {
        title: t('扣款结果'),
        dataIndex: 'deductionResult',
        width: 140,
        render: (dom) => (dom === 'DirectDeposit' ? '' : ((dom as string | null | undefined) ?? '-')),
      },
      {
        title: t('银行备注'),
        dataIndex: 'bankMemo',
        render: (dom, record) => {
          const text = (dom as string | null | undefined) ?? '-';
          const shouldHighlight = record.deductionResult !== '00001';
          return (
            <Tooltip title={text}>
              <span className={cx(styles.ellipsis, shouldHighlight ? styles.memoHighlight : undefined)}>
                {text}
              </span>
            </Tooltip>
          );
        },
      },
    ],
    [cx, revealSensitive, styles.ellipsis, styles.memoHighlight, t],
  );

  const handleExport = async () => {
    if (!detail.caseId) {
      return;
    }
    setExporting(true);
    try {
      const result = await exportDdPaymentTab(
        detail.caseId,
        'success',
        detail.taskId,
        detail.taskCategoryId,
      );
      saveBlob(result.blob, result.fileName);
      message.success(t('导出成功'));
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('导出失败'));
    } finally {
      setExporting(false);
    }
  };

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载还款信息。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 6 }} />;
  }

  return (
    <div className={tabStyles.root}>
      <Card
        title={t('还款信息')}
        size="small"
        extra={
          <Space wrap>
            <Select<DdPaymentFilter>
              value={filter}
              onChange={setFilter}
              style={{ width: 180 }}
              options={[
                { value: 'success', label: t('成功') },
                { value: 'failure', label: t('失败') },
              ]}
            />
            <Button onClick={() => void load(filter)} loading={loading}>
              {t('查询')}
            </Button>
            {filter === 'success' && data?.exportable ? (
              <Button onClick={() => void handleExport()} loading={exporting}>
                {t('导出')}
              </Button>
            ) : null}
          </Space>
        }
      >
        <ProTable<DdPaymentRow>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) =>
            `${record.valueDate}-${record.payerAccountNo}-${record.deductionResult}-${index}`
          }
          loading={loading}
          pagination={false}
          dataSource={data?.rows ?? []}
          locale={{ emptyText: t('暂无还款信息') }}
          rowClassName={(record) => {
            if (record.receiptStatus === 'C') {
              return styles.rowDanger;
            }
            if (record.receiptStatus === 'D') {
              return styles.rowWarning;
            }
            return '';
          }}
          scroll={{ x: 1080 }}
          columns={columns}
        />
      </Card>
    </div>
  );
};

export default DdPaymentTab;
