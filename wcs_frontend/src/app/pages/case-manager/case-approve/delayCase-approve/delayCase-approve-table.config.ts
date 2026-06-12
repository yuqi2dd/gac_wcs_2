import { formatDate } from '@app/utils/date';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * 审批表格配置
 */
export const delayCaseInfoTableConfig: DataTableConfig = {
  cardTitle: '审批信息',
  column: 2,
  bordered: true,
  fields: [
    // {
    //   title: 'caseApprove.field.positionname',
    //   field: 'position_name'
    // },
    {
      title: '申请人',
      field: 'applyMan'
    },
    {
      title: '任务截止日期',
      field: 'caseDeadEndDate',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    {
      title: '展延日期',
      field: 'delay_date',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    {
      title: '逾期天数',
      field: 'overdueDD'
    },
    {
      title: '申请原因',
      field: 'memo',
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
