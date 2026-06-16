import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

export const smsRuleTableConfig: AntTableConfig = {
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
      title: '风险级别',
      field: 'riskLevel'
    },
    {
      title: '逾期天数',
      field: 'overdueDays'
    },
    {
      title: '敏感客户标识',
      field: 'sensitiveCustomerFlag'
    },
    {
      title: '国籍',
      field: 'nationality'
    },
    {
      title: '卡类型',
      field: 'cardType'
    },
    {
      title: '申请评分',
      field: 'applicationScore'
    },
    {
      title: '行为评分',
      field: 'behaviorScore'
    },
    {
      title: '逾期金额',
      field: 'balanceAmount'
    },
    {
      title: '选择结果',
      field: 'resultTpl',
      tdTemplate: undefined
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
