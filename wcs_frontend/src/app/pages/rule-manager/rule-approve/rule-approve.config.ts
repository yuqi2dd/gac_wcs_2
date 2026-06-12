import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

export const ruleApproveTableConfig: AntTableConfig = {
  headers: [
    {
      title: '操作',
      field: 'operationTpl',
      tdTemplate: undefined,
      width: 120
    },
    {
      title: '序号',
      field: 'displaySeq',
      width: 80
    },
    {
      title: '名称',
      field: 'ruleSetName'
    },
    {
      title: '版本',
      field: 'curRuleSetSeq'
    },
    {
      title: '描述',
      field: 'description'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
