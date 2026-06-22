import { Table } from 'antd';
import { createStyles } from 'antd-style';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import type { TabPageField } from '@/components/FieldGrid';
import { FieldGrid } from '@/components/FieldGrid';
import { TabPageSection } from '@/features/tab-page/components/TabPageSection';
import { useTabPageStyles } from '@/features/tab-page/styles';
import type {
  WriteoffRepaymentInterestHistoryRow,
  WriteoffRepaymentRecord,
  WriteoffRepaymentTabDto,
} from '@/features/tab-page/writeoffRepayment/types';
import { formatAmountValue } from '@/utils/format';

type WriteoffRepaymentPanelProps = {
  data?: WriteoffRepaymentTabDto;
  loading: boolean;
};

const usePanelStyles = createStyles(({ css }) => ({
  highlightRow: css`
    td {
      background: #fff1f0 !important;
    }
  `,
}));

const displayAmount = (value?: string | null) =>
  formatAmountValue(value) ?? '-';

const displayText = (value?: string | null) => value || '-';

export const WriteoffRepaymentPanel: React.FC<WriteoffRepaymentPanelProps> = ({
  data,
  loading,
}) => {
  const { t } = useTranslation();
  const { styles: tabStyles } = useTabPageStyles();
  const { styles } = usePanelStyles();

  const basicInfoFields = useMemo<TabPageField[]>(() => {
    const info = data?.basicInfo;
    return [
      { label: '合同号', value: displayText(info?.contractNo) },
      { label: '申请核销本金', value: displayAmount(info?.applyPrincipal) },
      { label: '申请核销利息', value: displayAmount(info?.applyInterest) },
      { label: '申请核销费用', value: displayAmount(info?.applyCharge) },
      { label: '申请核销罚息', value: displayAmount(info?.applyPenalty) },
      { label: '总核销金额', value: displayAmount(info?.totalWriteoffAmt) },
      {
        label: '当前结清金额',
        value: displayAmount(info?.currentSettlementAmt),
      },
      { label: 'CMS核销时间', value: displayText(info?.cmsWriteoffDate) },
      { label: 'CMS包本金', value: displayAmount(info?.cmsPackagePrincipal) },
      { label: 'CMS包利息', value: displayAmount(info?.cmsPackageInterest) },
      { label: 'CMS包费用', value: displayAmount(info?.cmsPackageCharge) },
      { label: '包本金', value: displayAmount(info?.packagePrincipal) },
      { label: '包利息', value: displayAmount(info?.packageInterest) },
      { label: '包费用', value: displayAmount(info?.packageCharge) },
      { label: 'WCS利息', value: displayAmount(info?.wcsInterest) },
      { label: 'WCS费用', value: displayAmount(info?.wcsCharge) },
      {
        label: '核销后不再追偿标识',
        value: displayText(info?.ncaWriteoffFlag),
      },
      { label: '申请核销时间', value: displayText(info?.applyDate) },
      { label: '审批通过时间', value: displayText(info?.approvedDate) },
      { label: '逾期利率', value: displayText(info?.interestRate) },
      {
        label: '核销状态',
        value: displayText(info?.writeoffStatus),
      },
      {
        label: 'WCS核销审批备注',
        value: displayText(info?.wcsApproveMemo),
      },
      {
        label: 'CMS核销备注',
        value: displayText(info?.cmsWriteoffMemo),
      },
      { label: '诉讼费', value: displayAmount(info?.litigationFee) },
      {
        label: '核销后拖车费',
        value: displayAmount(info?.afterWriteoffRepossessionFees),
      },
      { label: '最大金额', value: displayAmount(info?.maxAmount) },
    ];
  }, [data?.basicInfo]);

  return (
    <div className={tabStyles.root}>
      <TabPageSection title={t('核销基础信息')}>
        <FieldGrid fields={basicInfoFields} />
      </TabPageSection>

      <TabPageSection title={t('还款记录')}>
        <Table<WriteoffRepaymentRecord>
          size="small"
          title={() => (t('还款记录'))}
          rowKey={(record, index) => record.entryId || String(index)}
          pagination={false}
          loading={loading}
          dataSource={data?.repaymentRecords ?? []}
          locale={{ emptyText: t('暂无还款记录') }}
          rowClassName={(record) =>
            record.highlighted ? styles.highlightRow : ''
          }
          scroll={{ x: 1380 }}
          summary={() => (
            <Table.Summary>
              <Table.Summary.Row>
                <Table.Summary.Cell index={0}>
                {t('合计')}: {displayAmount(data?.repaymentTotals?.totalRepaymentAmt)}
                </Table.Summary.Cell>
                <Table.Summary.Cell index={1}>
                  {displayAmount(
                    data?.repaymentTotals?.totalDeductPackagePrincipal,
                  )}
                </Table.Summary.Cell>
                <Table.Summary.Cell index={2}>
                  {displayAmount(
                    data?.repaymentTotals?.totalDeductPackageInterest,
                  )}
                </Table.Summary.Cell>
                <Table.Summary.Cell index={3}>
                  {displayAmount(data?.repaymentTotals?.totalDeductWcsInterest)}
                </Table.Summary.Cell>
                <Table.Summary.Cell index={4} colSpan={7} />
              </Table.Summary.Row>
            </Table.Summary>
          )}
          columns={[
            {
              title: t('还款金额'),
              dataIndex: 'repaymentAmt',
              render: (value) =>
                displayAmount(value as string | null | undefined),
            },
            {
              title: t('抵扣包本金'),
              dataIndex: 'deductPackagePrincipal',
              render: (value) =>
                displayAmount(value as string | null | undefined),
            },
            {
              title: t('抵扣包利息'),
              dataIndex: 'deductPackageInterest',
              render: (value) =>
                displayAmount(value as string | null | undefined),
            },
            {
              title: t('抵扣核销利息'),
              dataIndex: 'deductWcsInterest',
              render: (value) =>
                displayAmount(value as string | null | undefined),
            },
            {
              title: t('还款人'),
              dataIndex: 'repaymentPerson',
              render: (value) =>
                displayText(value as string | null | undefined),
            },
            {
              title: t('入账时间'),
              dataIndex: 'entryTime',
              render: (value) =>
                displayText(value as string | null | undefined),
            },
            {
              title: t('入账人'),
              dataIndex: 'entryPerson',
              render: (value) =>
                displayText(value as string | null | undefined),
            },
            {
              title: t('入账状态'),
              dataIndex: 'postedFlag',
              render: (value) =>
                displayText(value as string | null | undefined),
            },
            {
              title: t('冲回人'),
              dataIndex: 'gobackUser',
              render: (value) =>
                displayText(value as string | null | undefined),
            },
            {
              title: t('冲回时间'),
              dataIndex: 'gobackTime',
              render: (value) =>
                displayText(value as string | null | undefined),
            },
            {
              title: t('冲回状态'),
              dataIndex: 'gobackStatus',
              render: (value) =>
                displayText(value as string | null | undefined),
            },
          ]}
        />
      </TabPageSection>

      <TabPageSection title={t('利息测算历史')}>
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
              render: (value) =>
                displayAmount(value as string | null | undefined),
            },
            {
              title: t('包利息'),
              dataIndex: 'packageInterest',
              render: (value) =>
                displayAmount(value as string | null | undefined),
            },
            {
              title: t('包费用'),
              dataIndex: 'packageCharge',
              render: (value) =>
                displayAmount(value as string | null | undefined),
            },
            {
              title: t('WCS利息'),
              dataIndex: 'wcsInterest',
              render: (value) =>
                displayAmount(value as string | null | undefined),
            },
            {
              title: t('日期'),
              dataIndex: 'wcsDate',
              render: (value) =>
                displayText(value as string | null | undefined),
            },
          ]}
        />
      </TabPageSection>
    </div>
  );
};
