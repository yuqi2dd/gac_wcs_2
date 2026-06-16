import { DataTableConfig } from '@app/shared/components/data-table/data-table.component';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

export const batchWaiveInfoTableConfig: DataTableConfig = {
  cardTitle: '审批信息',
  column: 2,
  bordered: true,
  fields: [
    {
      title: '账户ID',
      field: '银行账号'
    },
    {
      title: '商业伙伴名称',
      field: 'customerName'
    },
    {
      title: '减免金额',
      field: 'totalWaiveAmt'
    },
    {
      title: '减免金额',
      field: 'waiveReason',
      span: 2
    },
    {
      title: '申请原因',
      field: 'waiveReason',
      span: 2
    },
    {
      title: '审批状态',
      field: 'isApprove'
    }
  ]
};
/**
 * 减免项列表配置 (waiverlist)
 */
export const waiverListConfig: AntTableConfig = {
  headers: [
    {
      title: '金额类型',
      field: 'waiveType',
      width: 150
    },
    {
      title: '金额',
      field: 'amtWhenWaive',
      width: 120
    },
    {
      title: '减免百分比',
      field: 'waivePercent',
      width: 120
    },
    {
      title: '减免金额',
      field: 'waiveAmt',
      width: 120
    },
    {
      title: '同步状态',
      field: 'isSyn',
      width: 120
    },
    {
      title: '同步信息',
      field: 'synMsg',
      width: 150
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageIndex: 0,
  pageSize: 0
};
