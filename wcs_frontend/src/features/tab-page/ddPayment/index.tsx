import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { exportDdPaymentTab, getDdPaymentTab } from '@/features/tab-page/ddPayment/api';
import type {
  DdPaymentFilter,
  DdPaymentRow,
  DdPaymentTabDto,
} from '@/features/tab-page/ddPayment/types';
import { Button, Empty, Select, Skeleton, Space, Table, Tooltip, message } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 12px;
  `,
  toolbar: css`
    display: flex;
    justify-content: space-between;
    gap: 12px;
    flex-wrap: wrap;
  `,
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

const maskValue = (value?: string | null, sensitiveType?: 'name' | 'bankAccount') => {
  if (!value) {
    return '-';
  }
  if (!sensitiveType) {
    return value;
  }
  if (value.length <= 4) {
    return '*'.repeat(value.length);
  }
  if (sensitiveType === 'name') {
    return `${value.slice(0, 1)}${'*'.repeat(Math.max(value.length - 1, 1))}`;
  }
  return `${value.slice(0, 3)}${'*'.repeat(Math.max(value.length - 6, 3))}${value.slice(-3)}`;
};

const formatAmount = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toFixed(2) : value;
};

const DdPaymentTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles, cx } = useStyles();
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
      const url = window.URL.createObjectURL(result.blob);
      const anchor = document.createElement('a');
      anchor.href = url;
      anchor.download = result.fileName;
      document.body.appendChild(anchor);
      anchor.click();
      anchor.remove();
      window.URL.revokeObjectURL(url);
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
    <div className={styles.root}>
      <div className={styles.toolbar}>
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
      </div>

      <Table<DdPaymentRow>
        size="small"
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
        columns={[
          { title: t('扣款日期'), dataIndex: 'valueDate', width: 130 },
          {
            title: t('扣款金额'),
            dataIndex: 'paymentAmount',
            align: 'right',
            width: 130,
            render: (value) => formatAmount(value as string | null | undefined),
          },
          {
            title: t('还款人'),
            dataIndex: 'payerName',
            width: 140,
            render: (value) => maskValue(value as string | null | undefined, 'name'),
          },
          { title: t('银行编号'), dataIndex: 'bankCode', width: 120 },
          {
            title: t('银行账号'),
            dataIndex: 'payerAccountNo',
            width: 180,
            render: (value) => maskValue(value as string | null | undefined, 'bankAccount'),
          },
          {
            title: t('扣款结果'),
            dataIndex: 'deductionResult',
            width: 140,
            render: (value) => (value === 'DirectDeposit' ? '' : (value ?? '-')),
          },
          {
            title: t('银行备注'),
            dataIndex: 'bankMemo',
            render: (value, record) => {
              const text = value ?? '-';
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
        ]}
      />
    </div>
  );
};

export default DdPaymentTab;
