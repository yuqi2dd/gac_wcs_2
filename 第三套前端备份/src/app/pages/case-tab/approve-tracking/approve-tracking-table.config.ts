import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { formatDateTime } from '@utils/date';

export const approveTrackingTableConfig: AntTableConfig = {
  headers: [
    {
      title: '借款人',
      field: 'borrower'
    },
    {
      title: '账户编号',
      field: '银行账号'
    },
    {
      title: '申请标题',
      field: 'title',
      width: 300
    },
    {
      title: '申请人',
      field: 'applyMan'
    },
    {
      title: '审批节点',
      field: 'nodeName'
    },
    {
      title: '创建时间',
      field: 'createDate',
      formatter: value => formatDateTime(value)
    },
    {
      title: '状态',
      field: 'statusText'
    },
    {
      title: '当前审批人',
      field: 'currentUser'
    },
    {
      title: '最后审批时间',
      field: 'lastApproveDate',
      formatter: value => formatDateTime(value)
    },
    {
      title: '备注',
      field: 'memo'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: true,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
