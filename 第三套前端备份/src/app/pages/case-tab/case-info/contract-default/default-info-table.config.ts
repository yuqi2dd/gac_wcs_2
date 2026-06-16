import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

/**
 * 获取默认短信号码表格配置
 */
export function getDefaultSmsTableConfig(): AntTableConfig {
  return {
    headers: [
      {
        title: '角色',
        field: 'role'
      },
      {
        title: '姓名',
        field: 'name'
      },
      {
        title: '手机号码',
        field: 'mobilePhone'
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
}

/**
 * 获取默认邮寄地址表格配置
 */
export function getDefaultAddressTableConfig(): AntTableConfig {
  return {
    headers: [
      {
        title: '角色',
        field: 'role'
      },
      {
        title: '姓名',
        field: 'name'
      },
      {
        title: '地址',
        field: 'address'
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
}
