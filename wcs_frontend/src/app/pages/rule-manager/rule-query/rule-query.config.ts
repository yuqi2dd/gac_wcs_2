import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 信息配置
 */
export const ruleQueryConfig: AntTableConfig = {
  headers: [
    {
      title: '查看',
      field: 'operationTpl',
      tdTemplate: undefined,
      width: 100
    },
    {
      title: '序号',
      field: 'displaySeq',
      width: 80
    },
    {
      title: '规则集名称',
      field: 'ruleSetName'
    },
    {
      title: '版本号',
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
