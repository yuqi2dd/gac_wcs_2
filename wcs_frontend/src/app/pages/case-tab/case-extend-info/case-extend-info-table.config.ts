import { DataTableConfig } from '@shared/components/data-table/data-table.component';
import { formatDate } from '@utils/date';

export const caseExtendInfoTableConfig: DataTableConfig = {
  cardTitle: '案件扩展信息',
  column: 4,
  bordered: true,
  fields: [
    {
      title: 'TDR 分期计划',
      field: 'tdrInstallmentPlan'
    },
    {
      title: '风险等级',
      field: 'riskLevel'
    },
    {
      title: '核销标志',
      field: 'writeOffFlag'
    },
    {
      title: '核销日期',
      field: 'writeOffDate',
      formatter: value => formatDate(value)
    },
    {
      title: '冲销标志',
      field: 'chargeOffFlag'
    },
    {
      title: '封锁代码',
      field: 'blockCode'
    },
    {
      title: 'TDR 标志',
      field: 'tdrFlag'
    },
    {
      title: '首次付款违约',
      field: 'firstPaymentDefault'
    },
    {
      title: '申请评分',
      field: 'applicationScore'
    },
    {
      title: '行为评分',
      field: 'behaviourScore'
    },
    {
      title: '备忘录',
      field: 'memo'
    },
    {
      title: 'PTP 违约次数',
      field: 'ptpBrokenCount'
    }
  ]
};
