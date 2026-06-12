import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 客户合同列表表格配置
 */
export const feeResultsTableConfig: AntTableConfig = {
  headers: [
    {
      title: '银行账号',
      field: 'account_id',
      width: 150
    },
    {
      title: '逾期本金',
      field: 'principle_overdue_amt',
      width: 150
    },
    {
      title: '逾期利息',
      field: 'interest_overdue_amt',
      width: 150
    },
    {
      title: '逾期罚息',
      field: 'column19',
      width: 120
    },
    {
      title: '逾期总金额',
      field: 'overdue_total_amt',
      width: 150
    },
    {
      title: '剩余总金额',
      field: 'total_remaining_amount',
      width: 150
    },
    {
      title: '逾期天数',
      field: 'overdue_days',
      width: 100
    }
  ],
  total: 0,
  showCheckbox: true,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};

/**
 * 减免历史信息表格配置
 */
export const waiveoffHistoryTableConfig: AntTableConfig = {
  headers: [
    {
      title: '申请人',
      field: 'apply_man'
    },
    {
      title: '申请金额',
      field: 'waiving_amt'
    },
    {
      title: '已减免金额',
      field: 'waived_amt'
    },
    {
      title: '申请时间',
      field: 'create_date'
    },
    {
      title: '减免类型',
      field: 'waive_type'
    }
    // 注意：减免凭证、查看详情、操作列将通过 ngAfterViewInit 动态添加模板
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
