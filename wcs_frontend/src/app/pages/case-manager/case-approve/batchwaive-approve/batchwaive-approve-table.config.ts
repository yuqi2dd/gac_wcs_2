import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * 审批表格配置
 */
export const batchWaiveInfoTableConfig: DataTableConfig = {
  cardTitle: '审批信息',
  column: 2,
  bordered: true,
  fields: [
    {
      title: '账户ID',
      field: '银行账号',
      template: undefined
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
      title: '审批人',
      field: '_approver_control',
      template: undefined,
      span: 2
    },
    {
      title: '备注',
      field: '_comments_control',
      template: undefined,
      span: 2
    }
  ]
};

/**
 * 表格配置
 */
export const waivehistoryModalConfig: AntTableConfig = {
  headers: [
    {
      title: '金额类型',
      field: 'waiveType',
      width: 120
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
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
