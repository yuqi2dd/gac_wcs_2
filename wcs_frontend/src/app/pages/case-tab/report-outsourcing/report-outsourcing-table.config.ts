import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { formatDate } from '@utils/date';

/**
 * 外包信息表格配置
 */
export const outsourceTableConfig: AntTableConfig = {
  headers: [
    {
      title: '当前外包公司',
      field: 'currentOutsourcingCompany'
    },
    {
      title: '委托事项',
      field: 'commitment'
    },
    {
      title: '当前手别',
      field: 'currentHand'
    },
    {
      title: '外包日期',
      field: 'placDate',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    {
      title: '退案日期',
      field: 'dueDate',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    {
      title: '外包金额',
      field: 'placAmount'
    },
    {
      title: '外包公司对接人',
      field: 'currentOutsourcingCompany'
    },
    {
      title: '联系电话',
      field: 'ContactPhone'
    },
    {
      title: '派案时逾期天数',
      field: 'AssignOverdueDD'
    },
    {
      title: '派案人',
      field: 'AssignPerson'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};

/**
 * 历史外部信息表格配置
 */
export const outsourceHistoryTableConfig: AntTableConfig = {
  headers: [
    {
      title: '外包公司',
      field: 'company'
    },
    {
      title: '委托事项',
      field: 'commitment'
    },
    {
      title: '手别',
      field: 'hand'
    },
    {
      title: '外包日期',
      field: 'placDate',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    {
      title: '退案日期',
      field: 'dueDate',
      formatter: value => formatDate(value, 'yyyy-MM-dd')
    },
    {
      title: '外包金额',
      field: 'placAmount'
    },
    {
      title: '派案时逾期天数',
      field: 'AssignOverdueDD'
    },
    {
      title: '派案人',
      field: 'AssignPerson'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: true,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
