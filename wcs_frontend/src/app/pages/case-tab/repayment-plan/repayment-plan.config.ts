import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * 还款计划列表表格配置（摘要列表，仅展示关键列）
 */
export const repaymentListTableConfig: AntTableConfig = {
  headers: [
    {
      title: '还款期号',
      field: 'repaymentPeriod'
    },
    {
      title: '还款日',
      field: 'repaymentDate'
    },
    {
      title: '月还款金额',
      field: 'monthlyPayableAmount'
    },
    {
      title: '逾期天数',
      field: 'overdueDays'
    },
    {
      title: '结算金额',
      field: 'settlementAmount'
    },
    {
      title: '账户编号',
      field: '银行账号'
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

/**
 * 还款计划详情配置（key-value 展示全部 19 字段）
 */
export const repaymentDetailTableConfig: DataTableConfig = {
  cardTitle: '还款计划详情',
  column: 4,
  bordered: true,
  fields: [
    // --- PK 字段 ---
    {
      title: '账户编号',
      field: '银行账号'
    },
    {
      title: '还款期号',
      field: 'repaymentPeriod'
    },
    {
      title: '还款日',
      field: 'repaymentDate'
    },
    {
      title: '逾期天数',
      field: 'overdueDays'
    },
    // --- 月供明细 ---
    {
      title: '月应付本金',
      field: 'monthlyPayablePrincipal'
    },
    {
      title: '月应付利息',
      field: 'monthlyPayableInterest'
    },
    {
      title: '月息',
      field: 'monthlyInterest'
    },
    {
      title: '月还款金额',
      field: 'monthlyPayableAmount'
    },
    // --- 本金/利息/罚息 ---
    {
      title: '本金',
      field: 'principal'
    },
    {
      title: '利息',
      field: 'interest'
    },
    {
      title: '违约金',
      field: 'penalty'
    },
    {
      title: '结算金额',
      field: 'settlementAmount'
    },
    // --- 结清信息 ---
    {
      title: '实际还款日期',
      field: 'settlementDate'
    },
    {
      title: '订单金额',
      field: 'orderAmount'
    },
    {
      title: '账单周期',
      field: 'billingCycle'
    },
    {
      title: '总分期期数',
      field: 'totalInstallmentTerm'
    },
    // --- 方案编码 ---
    {
      title: '方案代码',
      field: 'programCode'
    },
    {
      title: '产品代码',
      field: 'productCode'
    },
    {
      title: '付款方案代码',
      field: 'paymentSchemeCode',
      span: 4
    }
  ]
};
