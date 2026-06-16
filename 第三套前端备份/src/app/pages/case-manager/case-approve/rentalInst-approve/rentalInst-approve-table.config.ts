import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * 审批表格配置
 */
export const rentalInstInfoTableConfig: DataTableConfig = {
  cardTitle: '审批信息',
  column: 2,
  bordered: true,
  fields: [
    {
      title: '账户ID',
      field: '银行账号'
    },
    {
      title: '客户名称',
      field: 'customerName'
    },
    {
      title: '月供ID',
      field: 'RENTAL_ID'
    },
    {
      title: '利息金额',
      field: 'INTEREST_AMT'
    },
    {
      title: '减免百分比',
      field: 'waivePercent'
    },
    {
      title: '减免金额',
      field: 'waiveAmt'
    },
    {
      title: '申请原因',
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
