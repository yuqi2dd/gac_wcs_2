import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';
import { formatDate } from '@utils/date';
import { formatYesNo } from '@utils/format';

/**
 * 账户详细信息表格配置
 */
export const accountDetailTableConfig: DataTableConfig = {
  cardTitle: '账户详细信息',
  column: 4,
  bordered: true,
  fields: [
    {
      title: '账户号',
      field: '银行账号'
    },
    {
      title: '借据号',
      field: 'loanId'
    },
    {
      title: '客户证件号码',
      field: 'custIdNbr'
    },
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
      title: '账户状态',
      field: 'accountStatus'
    },
    {
      title: '账单创建日期',
      field: 'accountCreateDate',
      formatter: value => formatDate(value)
    },
    {
      title: '空客/账户额度',
      field: 'creditLimit'
    },
    {
      title: '授信状态',
      field: 'creditStatus'
    },
    {
      title: '入催原因',
      field: 'inReason'
    },
    {
      title: '入催日期',
      field: 'inDate',
      formatter: value => formatDate(value)
    },
    {
      title: '币种（税代人民币）',
      field: 'currency'
    },
    {
      title: '历史已结案总额',
      field: 'historyReducedAmt'
    },
    {
      title: '逾期本金全额',
      field: 'principleOverdueAmt'
    },
    {
      title: '逾期利息全额',
      field: 'interestOverdueAmt'
    },
    {
      title: '逾期总金额',
      field: 'overdueTotalAmt'
    },
    {
      title: '剩余本金',
      field: 'remainingPrincipal'
    },
    {
      title: '剩余利息',
      field: 'residualInterest'
    },
    {
      title: '剩余总金额',
      field: 'totalRemainingAmount'
    },
    {
      title: '剩余期数',
      field: 'overduePenaltyAmt'
    },
    {
      title: '已还本金',
      field: 'repaidPrincipal'
    },
    {
      title: '已还利息',
      field: 'interestPaid'
    },
    {
      title: '已还罚息',
      field: 'penaltyPaid'
    },
    {
      title: '已还金额',
      field: 'repaidAmount'
    },
    {
      title: '提前结清标识',
      field: 'etSettleFlag'
    },
    {
      title: '提前结清金额',
      field: 'etSettleAmt'
    },
    {
      title: '强制缩减清算标识',
      field: 'numberPeriods'
    },
    {
      title: '已还期数',
      field: 'numberPeriodsed'
    },
    {
      title: '剩余期数',
      field: 'numberOfRemainingPeriods'
    },
    {
      title: '应还期数',
      field: 'shouldPayTerms'
    },
    {
      title: '最后还款金额',
      field: 'lastPayAmt'
    },
    {
      title: '最后还款时间',
      field: 'lastPayTime',
      formatter: value => formatDate(value, 'yyyy-MM-dd HH:mm:ss')
    },
    {
      title: '代扣（代扣银行账户号）',
      field: 'custWithholdingCard'
    },
    {
      title: '代扣（代扣银行）',
      field: 'custWithholdingBank'
    },
    {
      title: '代扣账号',
      field: 'withholdAccount'
    },
    {
      title: '贷款机构编号',
      field: 'loanInstituteId'
    },
    {
      title: '是否首次还款逾期',
      field: 'isFirstRepaymentOverdue',
      span: 4,
      formatter: value => formatYesNo(value)
    }
  ]
};

// 账户列表表格配置
export const accountListTableConfig: AntTableConfig = {
  headers: [
    {
      title: '账户号',
      field: 'account_id'
    },
    {
      title: '账户类型',
      field: 'column4'
    },
    {
      title: '客户证件号码',
      field: 'cust_id_nbr'
    },
    {
      title: '逾期日期',
      field: 'overdue_date'
    },
    {
      title: '逾期天数',
      field: 'OVERDUE_DAYS'
    },
    {
      title: '逾期总金额',
      field: 'overdue_total_amt'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
