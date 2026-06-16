import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 信息配置
 */
export const ruleHistoryConfig: AntTableConfig = {
  headers: [
    {
      title: '查看',
      field: 'operationTpl',
      tdTemplate: undefined,
      width: 80
    },
    {
      title: '序号',
      field: 'displaySeq',
      width: 80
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
      field: 'deployTime'
    },
    {
      title: '申请用户',
      field: 'modifyUser'
    },
    {
      title: '审批用户',
      field: 'approveUser'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
