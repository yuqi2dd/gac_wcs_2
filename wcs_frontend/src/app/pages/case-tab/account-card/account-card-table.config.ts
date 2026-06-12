import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';
import { formatDate } from '@utils/date';

/**
 * 账户卡片详细信息表格配置
 */
export const accountCardDetailTableConfig: DataTableConfig = {
  cardTitle: '账户卡片详细信息',
  column: 4,
  bordered: true,
  fields: [
    {
      title: '卡号',
      field: 'crdnbr'
    },
    {
      title: '账户号',
      field: 'crdacct'
    },
    {
      title: '客户名称',
      field: 'crdcustnm'
    },
    {
      title: '身份证号码',
      field: 'crdcust'
    },
    {
      title: '银行',
      field: 'crdbank'
    },
    {
      title: '拼音刻印名',
      field: 'crdembl1'
    },
    {
      title: '消费验证模式',
      field: 'crdpinbase'
    },
    {
      title: '旧卡号(或新卡号)',
      field: 'crdnewnbr'
    },
    {
      title: '发卡日期',
      field: 'crdfirstopendt',
      formatter: value => formatDate(value)
    },
    {
      title: '卡片有效日期',
      field: 'crdexpdte',
      formatter: value => formatDate(value)
    },
    {
      title: '年费产生日期',
      field: 'crddtmemb',
      formatter: value => formatDate(value)
    },
    {
      title: '前一次卡片标志',
      field: 'crdprvblk'
    },
    {
      title: '前一次卡片标志日期',
      field: 'crdprvbldt',
      formatter: value => formatDate(value)
    },
    {
      title: '前一次卡片标志停止日期',
      field: 'crdprvbdte',
      formatter: value => formatDate(value)
    },
    {
      title: '卡版面代号',
      field: 'crdfmtid'
    },
    {
      title: '推广活动代码',
      field: 'cardcpgcde'
    },
    {
      title: '卡类',
      field: 'crdpdtnbr'
    },
    {
      title: '销售渠道代码',
      field: 'cardsrccde'
    },
    {
      title: '推广人员代码',
      field: 'crdabuser'
    },
    {
      title: '卡片标志日期',
      field: 'crdblkdte',
      formatter: value => formatDate(value)
    }
  ]
};

// 卡片列表表格配置
export const cardListTableConfig: AntTableConfig = {
  headers: [
    {
      title: '卡号',
      field: 'crdnbr'
    },
    {
      title: '账户号',
      field: 'crdacct'
    },
    {
      title: '客户名称',
      field: 'crdcustnm'
    },
    {
      title: '身份证号码',
      field: 'crdcust'
    },
    {
      title: '银行',
      field: 'crdbank'
    },
    {
      title: '卡类',
      field: 'crdpdtnbr'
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
