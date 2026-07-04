import { type ProColumns, ProTable } from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getOutsourcingInfoTab } from '@/features/tab-page/outsourcingInfo/api';
import type {
  OutsourcingInfoCurrent,
  OutsourcingInfoHistoryRow,
  OutsourcingInfoTabDto,
} from '@/features/tab-page/outsourcingInfo/types';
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

const hasCurrentData = (current?: OutsourcingInfoCurrent | null) =>
  Boolean(
    current
    && Object.values(current).some((value) => value !== null && value !== undefined && value !== ''),
  );

const OutsourcingInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [data, setData] = useState<OutsourcingInfoTabDto>();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!detail.caseId || !detail.positionId) {
      return;
    }
    setLoading(true);
    getOutsourcingInfoTab(detail.caseId, detail.positionId)
      .then(setData)
      .finally(() => setLoading(false));
  }, [detail.caseId, detail.positionId]);

  const currentColumns = useMemo<ProColumns<OutsourcingInfoCurrent>[]>(
    () => [
      { title: t('当前外包公司'), dataIndex: 'currentOutsourcingCompany' },
      { title: t('委托事项'), dataIndex: 'commitment' },
      { title: t('当前手别'), dataIndex: 'currentHand' },
      { title: t('委案日期'), dataIndex: 'placDate' },
      { title: t('退案日期'), dataIndex: 'dueDate' },
      {
        title: t('委案金额'),
        dataIndex: 'placAmount',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      { title: t('外包公司对接人'), dataIndex: 'outsourcingRepresentative' },
      { title: t('联系电话'), dataIndex: 'contactPhone' },
      { title: t('委派逾期天数'), dataIndex: 'assignOverdueDd' },
      { title: t('委派人'), dataIndex: 'assignPerson' },
    ],
    [t],
  );

  const historyColumns = useMemo<ProColumns<OutsourcingInfoHistoryRow>[]>(
    () => [
      { title: t('外包公司'), dataIndex: 'company' },
      { title: t('委托事项'), dataIndex: 'commitment' },
      { title: t('手别'), dataIndex: 'hand' },
      { title: t('委案日期'), dataIndex: 'placDate' },
      { title: t('退案日期'), dataIndex: 'dueDate' },
      {
        title: t('委案金额'),
        dataIndex: 'placAmount',
        align: 'right',
        render: (dom) => formatAmount(dom as string | null | undefined),
      },
      { title: t('委派逾期天数'), dataIndex: 'assignOverdueDd' },
      { title: t('委派人'), dataIndex: 'assignPerson' },
    ],
    [t],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载外包信息。')} />;
  }

  if (!detail.positionId) {
    return <Empty description={t('当前任务缺少岗位ID，无法加载外包信息。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  const currentData = data?.currentOutsourcing;
  const showCurrent = hasCurrentData(currentData);

  return (
    <div className={styles.root}>
      <Card title={t('外包信息')} size="small">
        <ProTable<OutsourcingInfoCurrent>
          size="small"
          search={false}
          options={false}
          pagination={false}
          loading={loading}
          rowKey={() => 'current'}
          dataSource={showCurrent && currentData ? [currentData] : []}
          locale={{ emptyText: t('暂无数据') }}
          scroll={{ x: 1380 }}
          columns={currentColumns}
        />
      </Card>

      {data?.historyVisible ? (
        <Card title={t('历史外包信息')} size="small">
          <ProTable<OutsourcingInfoHistoryRow>
            size="small"
            search={false}
            options={false}
            pagination={false}
            loading={loading}
            rowKey={(record, index) => `${record.company ?? 'history'}-${index}`}
            dataSource={data?.historyRecords ?? []}
            locale={{ emptyText: t('暂无数据') }}
            scroll={{ x: 1100 }}
            columns={historyColumns}
          />
        </Card>
      ) : null}
    </div>
  );
};

export default OutsourcingInfoTab;
