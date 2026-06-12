import { DataTableConfig } from '@shared/components/data-table/data-table.component';
import { formatDate } from '@utils/date';
import { formatYesNo } from '@utils/format';

/**
 * 逾期信息表格配置
 */
export const overdueInfoTableConfig: DataTableConfig = {
  cardTitle: '逾期信息',
  column: 4,
  bordered: true,
  fields: [
    {
      title: '逾期日期',
      field: 'overdueDate',
      formatter: value => formatDate(value)
    },
    {
      title: '逾期天数',
      field: 'overdueDays'
    },
    {
      title: '最后还款日期',
      field: 'lastPaymentDate',
      formatter: value => formatDate(value)
    },
    {
      title: '最后还款金额',
      field: 'lastPaymentAmount'
    },
    {
      title: '催收状态',
      field: 'collectionStatus'
    },
    {
      title: '逾期总额',
      field: 'totalOdAmount'
    },
    {
      title: '逾期本金',
      field: 'odPrincipleAmount'
    },
    {
      title: '逾期利息',
      field: 'overdueInterest'
    },
    {
      title: '逾期费用',
      field: 'odCharge'
    },
    {
      title: '提前结算',
      field: 'settlementInAdvance'
    },
    {
      title: '未付本金',
      field: 'unpaidPrincipal'
    },
    {
      title: '月结本金',
      field: 'monthlySettledPrincipal'
    },
    {
      title: '月结金额',
      field: 'monthlySettledAmount'
    },
    {
      title: '还款日期',
      field: 'paymentDate',
      formatter: value => formatDate(value)
    },
    {
      title: '逾期状态',
      field: 'overdueStatus',
      formatter: value => formatYesNo(value)
    },
    {
      title: '最大逾期天数',
      field: 'maxOverdueDays'
    },
    {
      title: '逾期天数统计',
      field: 'overdueDaysCount'
    },
    {
      title: '逾期次数统计',
      field: 'overdueTimesCount'
    },
    {
      title: '首次还款违约',
      field: 'firstPaymentDefault',
      formatter: value => formatYesNo(value)
    },
    {
      title: '首次还款日期',
      field: 'firstPaymentDate',
      formatter: value => formatDate(value)
    }
  ]
};
