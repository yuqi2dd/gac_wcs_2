import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { formatDate } from '@app/utils/date';

/**
 * 审批节点表格配置
 */
export const approveTraceListConfig: AntTableConfig = {
  headers: [
    {
      title: '审批节点名称',
      field: 'nodeDefName'
    },
    {
      title: '用户名',
      field: 'userNameCn'
    },
    {
      title: '审批日期',
      field: 'handleTime',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    {
      title: '备注',
      field: 'comments'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
