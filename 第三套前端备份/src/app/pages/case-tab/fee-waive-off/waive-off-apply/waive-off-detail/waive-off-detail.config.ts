import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

export const waiveOffDetailTableConfig: AntTableConfig = {
  headers: [
    { title: '银行账号', field: 'account_id', width: 140 },
    { title: '逾期本金', field: 'overdue_bj', width: 140 },
    { title: '逾期利息', field: 'overdue_lx', width: 140 },
    { title: '逾期罚息', field: 'overdue_fx', width: 140 },
    { title: '逾期总金额', field: 'overdue_total_amt', width: 140 },
    { title: '剩余总金额', field: 'total_remaining_amount', width: 160 },
    { title: '放弃本金', field: 'waive_pricipal_amt', width: 160 },
    { title: '放弃利息', field: 'waive_interest_amt', width: 160 },
    { title: '放弃罚息', field: 'waive_charge_amt', width: 160 }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
