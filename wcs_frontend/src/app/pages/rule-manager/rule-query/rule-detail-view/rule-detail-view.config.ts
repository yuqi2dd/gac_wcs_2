import { DataTableConfig } from '@app/shared/components/data-table/data-table.component';
import { formatDate } from '@app/utils/date';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

export const ruleInfoConfig: DataTableConfig = {
  cardTitle: '规则集信息',
  column: 4,
  bordered: true,
  fields: [
    {
      title: '规则集名称',
      field: 'note'
    },
    {
      title: '描述',
      field: 'description'
    },
    {
      title: '版本号',
      field: 'curRuleSetSeq'
    },
    {
      title: '发布方式',
      field: 'deployMethod'
    },
    {
      title: '发布时间',
      field: 'deployTime',
      formatter: value => formatDate(value, 'yyyy-MM-dd HH:mm:ss')
    },
    {
      title: '修改信息',
      field: 'modifyInfo'
    },
    {
      title: '审批信息',
      field: 'approveInfo'
    }
  ]
};

/**
 * 信息配置
 */
export const decisionTableConfig: AntTableConfig = {
  headers: [
    {
      title: '序号',
      field: 'displaySeq',
      width: 80
    },
    {
      title: '规则集名称',
      field: 'name'
    },
    {
      title: '状态',
      field: 'status'
    },
    {
      title: '操作',
      field: 'operation',
      tdTemplate: undefined,
      width: 100
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
