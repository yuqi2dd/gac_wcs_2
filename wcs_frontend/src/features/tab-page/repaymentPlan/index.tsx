import { type ProColumns, ProTable } from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getRepaymentPlanTab } from '@/features/tab-page/repaymentPlan/api';
import type { RepaymentPlanRow, RepaymentPlanTabDto } from '@/features/tab-page/repaymentPlan/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { Card, Empty, Skeleton } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const formatAmount = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toFixed(2) : value;
};

const RepaymentPlanTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [data, setData] = useState<RepaymentPlanTabDto>();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!detail.caseId) {
      return;
    }
    setLoading(true);
    getRepaymentPlanTab(detail.caseId, detail.taskId, detail.taskCategoryId)
      .then(setData)
      .finally(() => setLoading(false));
  }, [detail.caseId, detail.taskCategoryId, detail.taskId]);

  const columns = useMemo<ProColumns<RepaymentPlanRow>[]>(
    () => [
      { title: t('还款期号'), dataIndex: 'rentalId', width: 100 },
      { title: t('还款日'), dataIndex: 'paymentDate', width: 120 },
      {
        title: t('月应付本金'),
        dataIndex: 'principalSettledAmt',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      {
        title: t('月应付利息'),
        dataIndex: 'interestSettledAmt',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      {
        title: t('月息'),
        dataIndex: 'monthlyInterestAmt',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      {
        title: t('复合利息'),
        dataIndex: 'compoundInterestAmt',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      {
        title: t('月还款额'),
        dataIndex: 'rentalAmt',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      {
        title: t('结算金额'),
        dataIndex: 'settleAmt',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      {
        title: t('未结清本金金额'),
        dataIndex: 'principalOutstandingAmt',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      { title: t('实际还款日期'), dataIndex: 'actualPaymentDate', align: 'right' },
      { title: t('逾期天数'), dataIndex: 'overdueDays', align: 'right' },
    ],
    [t],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载还款计划。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 6 }} />;
  }

  return (
    <div className={styles.root}>
      <Card title={t('还款计划')} size="small">
        <ProTable<RepaymentPlanRow>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) => `${record.rentalId}-${index}`}
          pagination={false}
          loading={loading}
          dataSource={data?.rows ?? []}
          locale={{ emptyText: t('暂无还款计划') }}
          scroll={{ x: 1320 }}
          columns={columns}
        />
      </Card>
    </div>
  );
};

export default RepaymentPlanTab;
