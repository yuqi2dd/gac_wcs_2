import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * ACCOUNT LIST表格配置
 */
export const waiveoffApproveInfoConfig: AntTableConfig = {
  headers: [
    {
      title: '银行账号',
      field: 'account_id'
    },
    {
      title: '逾期本金全额',
      field: 'principle_overdue_amt'
    },
    {
      title: '逾期利息全额',
      field: 'interest_overdue_amt'
    },
    {
      title: '剩余期数',
      field: 'column19'
    },
    {
      title: '逾期总金额',
      field: 'overdue_total_amt'
    },
    {
      title: '未清余额',
      field: 'total_remaining_amount'
    },
    {
      title: '放弃本金',
      field: 'waive_pricipal_amt'
    },
    {
      title: '放弃利息',
      field: 'waive_interest_amt'
    },
    {
      title: '放弃罚息',
      field: 'waive_charge_amt'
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
 * 案件详情表格配置
 */
export const waiveoffApproveTableConfig: DataTableConfig = {
  cardTitle: '申请详情',
  column: 2,
  bordered: true,
  fields: [
    {
      title: 'caseId',
      field: 'caseId'
    },
    {
      title: '申请机构',
      field: 'institute'
    },
    {
      title: '申请人',
      field: 'applyMan'
    },
    {
      title: '减免类型',
      field: 'waive_type'
    },
    {
      title: '减免比率',
      field: 'waive_percent'
    },
    {
      title: '减免总金额',
      field: 'totalWaive'
    },
    {
      title: '申请原因',
      field: 'memo'
    },
    {
      title: '附件信息',
      field: 'fileId',
      template: undefined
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
