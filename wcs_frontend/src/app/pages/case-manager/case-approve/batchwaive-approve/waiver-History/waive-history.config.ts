import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 信息配置
 */
export const waivehistoryModalConfig: AntTableConfig = {
  headers: [
    {
      title: '减免类型',
      field: 'waiveType',
      width: 120
    },
    {
      title: '减免金额',
      field: 'waiveAmt',
      width: 120
    },
    {
      title: '减免百分比',
      field: 'waivePercent',
      width: 120
    },
    {
      title: '申请人',
      field: 'proposer',
      width: 120
    },
    {
      title: '申请时间',
      field: 'createDt',
      width: 120
    },
    {
      title: '月供ID',
      field: 'waiveRental',
      width: 120
    },
    {
      title: '费用类型名称',
      field: 'chargeCode',
      width: 120
    },
    {
      title: '审批状态',
      field: 'isApprove',
      width: 120
    },
    {
      title: '同步状态',
      field: 'hasSyn',
      width: 120
    },
    {
      title: 'CMS反馈信息',
      field: 'synMsg',
      width: 120
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
