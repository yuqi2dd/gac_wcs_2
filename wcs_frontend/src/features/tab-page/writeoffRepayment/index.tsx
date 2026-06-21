import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getWriteoffRepaymentTab } from '@/features/tab-page/writeoffRepayment/api';
import type {
  WriteoffRepaymentBasicInfo,
  WriteoffRepaymentInterestHistoryRow,
  WriteoffRepaymentRecord,
  WriteoffRepaymentTabDto,
} from '@/features/tab-page/writeoffRepayment/types';
import {
  ProDescriptions,
  type ProDescriptionsItemProps,
} from '@ant-design/pro-components';
import { Empty, Skeleton, Table } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  section: css`
    display: flex;
    flex-direction: column;
    gap: 12px;
  `,
  title: css`
    font-size: 15px;
    font-weight: 600;
    color: ${token.colorTextHeading};
  `,
  highlightRow: css`
    td {
      background: #fff1f0 !important;
    }
  `,
  memoText: css`
    white-space: pre-wrap;
    word-break: break-word;
  `,
}));

const formatAmount = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toFixed(2) : value;
};

const renderValue = (value?: string | null) => value || '-';

/**
 * 渲染“核销后还款”页签。
 *
 * 组件只依赖任务详情里的 caseId 发起只读查询，
 * 后端已经完成状态翻译和金额汇总，前端主要负责分区展示和高亮提示。
 */
const WriteoffRepaymentTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const [data, setData] = useState<WriteoffRepaymentTabDto>();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!detail.caseId) {
      return;
    }
    // 页签数据完全跟随当前案件切换，右键刷新页签时也会重新触发这次请求。
    setLoading(true);
    getWriteoffRepaymentTab(detail.caseId, detail.taskId, detail.taskCategoryId)
      .then(setData)
      .finally(() => setLoading(false));
  }, [detail.caseId, detail.taskCategoryId, detail.taskId]);

  const basicInfoColumns = useMemo<ProDescriptionsItemProps<WriteoffRepaymentBasicInfo>[]>(
    () => [
      { title: t('合同号'), dataIndex: 'contractNo', renderText: renderValue },
      { title: t('申请核销本金'), dataIndex: 'applyPrincipal', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('申请核销利息'), dataIndex: 'applyInterest', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('申请核销费用'), dataIndex: 'applyCharge', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('申请核销罚息'), dataIndex: 'applyPenalty', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('总核销金额'), dataIndex: 'totalWriteoffAmt', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('当前结清金额'), dataIndex: 'currentSettlementAmt', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('CMS核销时间'), dataIndex: 'cmsWriteoffDate', renderText: renderValue },
      { title: t('CMS包本金'), dataIndex: 'cmsPackagePrincipal', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('CMS包利息'), dataIndex: 'cmsPackageInterest', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('CMS包费用'), dataIndex: 'cmsPackageCharge', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('包本金'), dataIndex: 'packagePrincipal', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('包利息'), dataIndex: 'packageInterest', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('包费用'), dataIndex: 'packageCharge', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('WCS利息'), dataIndex: 'wcsInterest', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('WCS费用'), dataIndex: 'wcsCharge', renderText: (value) => formatAmount(value as string | null | undefined) },
      { title: t('核销后不再追偿标识'), dataIndex: 'ncaWriteoffFlag', renderText: renderValue },
      { title: t('申请核销时间'), dataIndex: 'applyDate', renderText: renderValue },
      { title: t('审批通过时间'), dataIndex: 'approvedDate', renderText: renderValue },
      { title: t('逾期利率'), dataIndex: 'interestRate', renderText: renderValue },
      {
        title: t('核销状态'),
        dataIndex: 'writeoffStatus',
        span: 2,
        render: (_, record) => <span className={styles.memoText}>{renderValue(record?.writeoffStatus)}</span>,
      },
      {
        title: t('WCS核销审批备注'),
        dataIndex: 'wcsApproveMemo',
        span: 2,
        render: (_, record) => <span className={styles.memoText}>{renderValue(record?.wcsApproveMemo)}</span>,
      },
      {
        title: t('CMS核销备注'),
        dataIndex: 'cmsWriteoffMemo',
        span: 2,
        render: (_, record) => <span className={styles.memoText}>{renderValue(record?.cmsWriteoffMemo)}</span>,
      },
      { title: t('诉讼费'), dataIndex: 'litigationFee', renderText: (value) => formatAmount(value as string | null | undefined) },
      {
        title: t('核销后拖车费'),
        dataIndex: 'afterWriteoffRepossessionFees',
        renderText: (value) => formatAmount(value as string | null | undefined),
      },
      { title: t('最大金额'), dataIndex: 'maxAmount', renderText: (value) => formatAmount(value as string | null | undefined) },
    ],
    [styles.memoText, t],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载核销后还款。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 10 }} />;
  }

  return (
    <div className={styles.root}>
      <div className={styles.section}>
        <div className={styles.title}>{t('核销基础信息')}</div>
        <ProDescriptions<WriteoffRepaymentBasicInfo>
          column={4}
          bordered
          size="small"
          columns={basicInfoColumns}
          dataSource={data?.basicInfo ?? {}}
          emptyText={t('无')}
        />
      </div>

      <div className={styles.section}>
        <div className={styles.title}>{t('还款记录')}</div>
        <Table<WriteoffRepaymentRecord>
          size="small"
          rowKey={(record, index) => record.entryId || String(index)}
          pagination={false}
          loading={loading}
          dataSource={data?.repaymentRecords ?? []}
          locale={{ emptyText: t('暂无还款记录') }}
          // 冲回后的还款记录需要整行高亮，帮助坐席快速识别异常/撤回流水。
          rowClassName={(record) => (record.highlighted ? styles.highlightRow : '')}
          scroll={{ x: 1380 }}
          summary={() => (
            <Table.Summary>
              <Table.Summary.Row>
                <Table.Summary.Cell index={0}>{t('合计')}</Table.Summary.Cell>
                <Table.Summary.Cell index={1} align="right">
                  {formatAmount(data?.repaymentTotals?.totalRepaymentAmt)}
                </Table.Summary.Cell>
                <Table.Summary.Cell index={2} align="right">
                  {formatAmount(data?.repaymentTotals?.totalDeductPackagePrincipal)}
                </Table.Summary.Cell>
                <Table.Summary.Cell index={3} align="right">
                  {formatAmount(data?.repaymentTotals?.totalDeductPackageInterest)}
                </Table.Summary.Cell>
                <Table.Summary.Cell index={4} align="right">
                  {formatAmount(data?.repaymentTotals?.totalDeductWcsInterest)}
                </Table.Summary.Cell>
                <Table.Summary.Cell index={5} colSpan={7} />
              </Table.Summary.Row>
            </Table.Summary>
          )}
          columns={[
            {
              title: t('还款金额'),
              dataIndex: 'repaymentAmt',
              align: 'right',
              render: (value) => formatAmount(value as string | null | undefined),
            },
            {
              title: t('抵扣包本金'),
              dataIndex: 'deductPackagePrincipal',
              align: 'right',
              render: (value) => formatAmount(value as string | null | undefined),
            },
            {
              title: t('抵扣包利息'),
              dataIndex: 'deductPackageInterest',
              align: 'right',
              render: (value) => formatAmount(value as string | null | undefined),
            },
            {
              title: t('抵扣核销利息'),
              dataIndex: 'deductWcsInterest',
              align: 'right',
              render: (value) => formatAmount(value as string | null | undefined),
            },
            { title: t('还款人'), dataIndex: 'repaymentPerson', render: (value) => renderValue(value as string | null | undefined) },
            { title: t('入账时间'), dataIndex: 'entryTime', render: (value) => renderValue(value as string | null | undefined) },
            { title: t('入账人'), dataIndex: 'entryPerson', render: (value) => renderValue(value as string | null | undefined) },
            { title: t('入账状态'), dataIndex: 'postedFlag', render: (value) => renderValue(value as string | null | undefined) },
            { title: t('冲回人'), dataIndex: 'gobackUser', render: (value) => renderValue(value as string | null | undefined) },
            { title: t('冲回时间'), dataIndex: 'gobackTime', render: (value) => renderValue(value as string | null | undefined) },
            { title: t('冲回状态'), dataIndex: 'gobackStatus', render: (value) => renderValue(value as string | null | undefined) },
          ]}
        />
      </div>

      <div className={styles.section}>
        <div className={styles.title}>{t('利息测算历史')}</div>
        <Table<WriteoffRepaymentInterestHistoryRow>
          size="small"
          rowKey={(record, index) => `${record.wcsDate || 'row'}-${index}`}
          pagination={false}
          loading={loading}
          dataSource={data?.interestHistory ?? []}
          locale={{ emptyText: t('暂无利息测算历史') }}
          scroll={{ x: 860 }}
          columns={[
            {
              title: t('包本金'),
              dataIndex: 'packagePrincipal',
              align: 'right',
              render: (value) => formatAmount(value as string | null | undefined),
            },
            {
              title: t('包利息'),
              dataIndex: 'packageInterest',
              align: 'right',
              render: (value) => formatAmount(value as string | null | undefined),
            },
            {
              title: t('包费用'),
              dataIndex: 'packageCharge',
              align: 'right',
              render: (value) => formatAmount(value as string | null | undefined),
            },
            {
              title: t('WCS利息'),
              dataIndex: 'wcsInterest',
              align: 'right',
              render: (value) => formatAmount(value as string | null | undefined),
            },
            { title: t('日期'), dataIndex: 'wcsDate', render: (value) => renderValue(value as string | null | undefined) },
          ]}
        />
      </div>
    </div>
  );
};

export default WriteoffRepaymentTab;
