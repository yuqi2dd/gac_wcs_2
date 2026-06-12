import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * 还款流水列表表格配置（摘要列表，仅展示关键列）
 */
export const paymentListTableConfig: AntTableConfig = {
  headers: [
    {
      title: '还款日期',
      field: 'paymentDate'
    },
    {
      title: '还款金额',
      field: 'paymentAmount'
    },
    {
      title: '过账日期',
      field: 'transactionPostingDate'
    },
    {
      title: '账户号',
      field: 'accountNumber'
    },
    {
      title: '桶号/账龄段',
      field: 'bucket'
    },
    {
      title: '记录序号',
      field: 'recordSequence'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};

/**
 * 还款流水详情配置（key-value 展示全部 28 字段）
 */
export const paymentDetailTableConfig: DataTableConfig = {
  cardTitle: '还款流水详情',
  column: 4,
  bordered: true,
  fields: [
    // --- 基础标识 ---
    {
      title: '账户号',
      field: 'accountNumber'
    },
    {
      title: '还款日期',
      field: 'paymentDate'
    },
    {
      title: '记录序号',
      field: 'recordSequence'
    },
    {
      title: '记录类型',
      field: 'recordType'
    },
    // --- 基本信息 ---
    {
      title: '还款金额',
      field: 'paymentAmount'
    },
    {
      title: '过账日期',
      field: 'transactionPostingDate'
    },
    {
      title: '账单日期',
      field: 'statementDate'
    },
    {
      title: '还款时间',
      field: 'paymentTime'
    },
    {
      title: '桶号/账龄段',
      field: 'bucket'
    },
    {
      title: '批次号',
      field: 'batchNumber'
    },
    {
      title: '批次序号',
      field: 'batchSequence'
    },
    // --- 消费类（Retail）已出账未付 ---
    {
      title: '消费已出账未付利息',
      field: 'rtlUnpaidBilledInt'
    },
    {
      title: '消费已出账未付服务费',
      field: 'rtlUnpaidBilledSvchg'
    },
    {
      title: '消费已出账未付杂费',
      field: 'rtlUnpaidBilledMiscelFee'
    },
    {
      title: '消费已出账未付保险费',
      field: 'rtlUnpaidBilledInsurance'
    },
    {
      title: '消费已出账未付会员费',
      field: 'rtlUnpaidBilledMembJoin'
    },
    // --- 消费类（Retail）当期 ---
    {
      title: '消费当期余额',
      field: 'retailCtdBal'
    },
    {
      title: '消费当期利息调整',
      field: 'retailCtdInterestAdj'
    },
    {
      title: '消费当期服务费',
      field: 'retailCtdSvcChg'
    },
    {
      title: '消费当期杂费',
      field: 'retailCtdMscFee'
    },
    {
      title: '消费当期保险费',
      field: 'retailCtdInsFee'
    },
    {
      title: '消费当期会员费',
      field: 'retailCtdMembJoinFee'
    },
    // --- 预借现金类（Cash）已出账未付 ---
    {
      title: '预借现金已出账未付本金',
      field: 'cashUnpaidBilledAdvances'
    },
    {
      title: '预借现金已出账未付利息',
      field: 'cashUnpaidBilledInt'
    },
    {
      title: '预借现金已出账未付服务费',
      field: 'cashUnpaidBilledSvchg'
    },
    // --- 预借现金类（Cash）当期 ---
    {
      title: '预借现金当期余额',
      field: 'cashCtdBal'
    },
    {
      title: '预借现金当期利息调整',
      field: 'cashCtdInterestAdj'
    },
    {
      title: '预借现金当期服务费',
      field: 'cashCtdSvcChg',
      span: 4
    }
  ]
};
