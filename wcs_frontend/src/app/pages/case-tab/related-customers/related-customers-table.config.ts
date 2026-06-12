import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

export const relatedCustomersTableConfig: AntTableConfig = {
  headers: [
    {
      title: '客户姓名',
      field: 'customer_name'
    },
    {
      title: '客户ID',
      field: 'customer_id',
      width: 160
    },
    {
      title: '案件号',
      field: 'case_id',
      width: 190
    },
    {
      title: '电话号码',
      field: 'cust_mobile_phone',
      width: 160
    },
    {
      title: '证件号码',
      field: 'cust_id_nbr',
      width: 170
    },
    {
      title: '单位地址',
      field: 'address_detail'
    },
    {
      title: '联系方式是否关联',
      field: 'phone_relate'
    },
    {
      title: '客户证件号码是否关联',
      field: 'customer_id_nbr_relate'
    },
    {
      title: '地址是否关联',
      field: 'address_relate'
    },
    {
      title: '关联数量',
      field: 'relate_num'
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
