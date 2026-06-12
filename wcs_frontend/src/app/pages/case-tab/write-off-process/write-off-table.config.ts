import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';
import { formatDate } from '@utils/date';

/**
 * 账户详细信息表格配置
 */
export const writeoffTableConfig: DataTableConfig = {
  cardTitle: '核销基本信息',
  column: 4,
  bordered: true,
  fields: [
    {
      title: '账户',
      field: '银行账号'
    },
    {
      title: '核销前本金',
      field: 'applyPricipal'
    },
    {
      title: '核销前利息',
      field: 'applyInterest'
    },
    {
      title: '核销前费用',
      field: 'applyCharge'
    },

    {
      title: '核销前罚息',
      field: 'applyPenalty'
    },
    {
      title: '总核销金额',
      field: 'totalWriteOffAmt'
    },
    {
      title: '当前结清金额',
      field: 'currSettlementAmt'
    },
    {
      title: '核销日期',
      field: 'cmswriteoffdate',
      formatter: value => formatDate(value)
    },

    {
      title: '核销本金',
      field: 'cmsPackagePrincipal'
    },
    {
      title: '核销利息',
      field: 'cmsPackageInterest'
    },
    {
      title: '核销费用',
      field: 'cmsPackageCharge'
    },
    {
      title: '冲账后本金',
      field: 'packagePrincipal'
    },

    {
      title: '冲账后利息',
      field: 'packageInterest'
    },
    {
      title: '冲账后费用',
      field: 'packageCharge'
    },
    {
      title: 'WCS产生利息',
      field: 'wcsInterest'
    },
    {
      title: 'WCS产生费用',
      field: 'wcsCharge'
    },

    {
      title: '核销不再追偿标识',
      field: 'ncaWriteoffFlag'
    },
    {
      title: '申请时间',
      field: 'applyDate',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    {
      title: '申请CMS核销时间',
      field: 'approvedDate',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    // {
    //   title: 'writeoffs.field.INTEREST_RTE',
    //   field: 'INTEREST_RTE'
    // },
    {
      title: '核销状态',
      field: 'status'
    },
    {
      title: 'WCS核销申请备注',
      field: 'cmsremark'
    },
    // {
    //   title: 'writeoffs.field.litiFee',
    //   field: 'litiFee'
    // },
    {
      title: '核销后收车费',
      field: 'parkingFee'
    }
  ]
};

/**
 * 还款记录表格配置
 */
export const repaymentRecordTableConfig: AntTableConfig = {
  headers: [
    {
      title: '还款金额',
      field: 'repaymentAmt'
    },
    {
      title: '还款人',
      field: 'repaymentPnme'
    },
    {
      title: '还款时间',
      field: 'entryTime',
      formatter: value => formatDate(value, 'yyyy-MM-dd HH:mm:ss')
    },
    {
      title: '录入人',
      field: 'userId'
    },
    {
      title: '已入账标识',
      field: 'entryFlag'
    },
    {
      title: '撤销人',
      field: 'gobackUser'
    },
    {
      title: '撤销时间',
      field: 'gobackTime',
      formatter: value => formatDate(value, 'yyyy-MM-dd HH:mm:ss')
    },
    {
      title: '撤销状态',
      field: 'gobackStatus'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};

/**
 * 利息计算查看表格配置
 */
export const interestCalculaViewTableConfig: AntTableConfig = {
  headers: [
    {
      title: '冲账后本金',
      field: 'packagePrincipal'
    },
    {
      title: '冲账后利息',
      field: 'packageInterest'
    },
    {
      title: '冲账后费用',
      field: 'packageCharge'
    },
    {
      title: 'WCS产生利息',
      field: 'wcsInterest'
    },
    {
      title: '日期',
      field: 'cmswriteoffdate'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: true,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
