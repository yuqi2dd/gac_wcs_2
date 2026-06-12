import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 信息配置
 */
export const ruleEditConditionConfig: AntTableConfig = {
  headers: [
    {
      title: '操作',
      field: 'operationTpl',
      tdTemplate: undefined,
      width: 220
    },
    {
      title: '属性',
      field: 'entityNote',
      width: 400
    },
    {
      title: '类型',
      field: 'paramTypeNote'
    },
    {
      title: '单位',
      field: 'unit'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
