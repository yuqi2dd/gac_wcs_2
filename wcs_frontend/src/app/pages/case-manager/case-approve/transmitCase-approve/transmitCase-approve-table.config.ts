import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * 审批表格配置
 */
export const transmitCaseInfoTableConfig: DataTableConfig = {
  cardTitle: '审批信息',
  column: 2,
  bordered: true,
  fields: [
    {
      title: '申请人',
      field: 'apply_man'
    },
    {
      title: '案件数量',
      field: 'case_num'
    },
    {
      title: '委托方',
      field: 'position_name'
    },
    {
      title: '指定案件',
      field: 'case_ids'
    },
    {
      title: '委托结束时间',
      field: 'case_end_date'
    },
    {
      title: '总逾期金额',
      field: 'total_amt'
    },
    {
      title: '平均逾期天数',
      field: 'avg_overday'
    },
    {
      title: '申请原因',
      field: 'memo'
    },
    {
      title: '备注',
      field: '_comments_control',
      template: undefined,
      span: 2
    }
  ]
};
