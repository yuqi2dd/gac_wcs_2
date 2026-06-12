import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 最终减免信息配置
 */
export const approvalResultModalConfig: AntTableConfig = {
  headers: [
    {
      title: '减免比率',
      field: 'waivePercent',
      width: 120
    },
    {
      title: '已减免金额',
      field: 'waiveAmt',
      width: 120
    },
    {
      title: '申请原因',
      field: 'waiveReason',
      width: 120
    },
    {
      title: '审批状态',
      field: 'isApprove',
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
