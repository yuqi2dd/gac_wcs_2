import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * 交易流水列表表格配置（摘要列表，仅展示关键列）
 */
export const transactionListTableConfig: AntTableConfig = {
  headers: [
    {
      title: '交易参考号',
      field: 'transactionReferenceNumber'
    },
    {
      title: '交易日期',
      field: 'transactionDate'
    },
    {
      title: '交易描述',
      field: 'description'
    },
    {
      title: '交易金额',
      field: 'transactionAmount'
    },
    {
      title: '交易类型',
      field: 'transactionType'
    },
    {
      title: '账户号',
      field: 'accountNumber'
    },
    {
      title: '过账日期',
      field: 'postingDate'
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
 * 交易流水详情配置（key-value 展示全部 26 字段）
 */
export const transactionDetailTableConfig: DataTableConfig = {
  cardTitle: '交易详情',
  column: 4,
  bordered: true,
  fields: [
    // --- 基础标识 ---
    {
      title: '账户号',
      field: 'accountNumber'
    },
    {
      title: '卡号',
      field: 'cardNumber'
    },
    {
      title: '交易参考号',
      field: 'transactionReferenceNumber'
    },
    {
      title: '交易日期',
      field: 'transactionDate'
    },
    // --- 交易信息 ---
    {
      title: '交易描述',
      field: 'description'
    },
    {
      title: '交易金额',
      field: 'transactionAmount'
    },
    {
      title: '本币金额',
      field: 'transactionAmountLocal'
    },
    {
      title: '交易类型',
      field: 'transactionType'
    },
    {
      title: '交易类型描述',
      field: 'transactionTypeDescription'
    },
    {
      title: '交易分类',
      field: 'transactionCategory'
    },
    {
      title: '交易来源代码',
      field: 'transactionSourceCode'
    },
    {
      title: '冲正标识',
      field: 'reversalIndicator'
    },
    // --- 日期与币种 ---
    {
      title: '过账日期',
      field: 'postingDate'
    },
    {
      title: '过账币种',
      field: 'postingCurrency'
    },
    {
      title: '交易币种代码',
      field: 'transactionCurrencyCode'
    },
    {
      title: '输入时间',
      field: 'inputTime'
    },
    // --- 授权与批次 ---
    {
      title: '授权码',
      field: 'authorizationCode'
    },
    {
      title: '批次代码',
      field: 'batchCode'
    },
    {
      title: '批次序号',
      field: 'batchSequence'
    },
    {
      title: 'POS录入方式',
      field: 'posEntryMode'
    },
    // --- 商户信息 ---
    {
      title: '商户代码',
      field: 'merchantCode'
    },
    {
      title: '商户类型',
      field: 'merchantType'
    },
    {
      title: '商户城市',
      field: 'merchantCity'
    },
    {
      title: '商户国家',
      field: 'merchantCountry'
    },
    // --- 终端与收单 ---
    {
      title: '终端',
      field: 'terminalId'
    },
    {
      title: '收单参考号',
      field: 'acquirerReferenceNumber',
      span: 4
    }
  ]
};
