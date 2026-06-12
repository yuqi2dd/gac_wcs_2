import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * originalRate表格配置
 */
export const originalAgentRateConfig: AntTableConfig = {
  headers: [
    {
      title: '外包公司ID',
      field: 'agent_id'
    },
    {
      title: '外包公司名称',
      field: 'agent_name'
    },
    {
      title: 'M 1',
      field: 'rate_first'
    },
    {
      title: 'M 2',
      field: 'rate_second'
    },
    {
      title: 'M 3',
      field: 'rate_third'
    },
    {
      title: 'M 4',
      field: 'rate_four'
    },
    {
      title: 'M 5',
      field: 'rate_five'
    },
    {
      title: 'M 6',
      field: 'rate_six'
    },
    {
      title: 'M 6 - 12',
      field: 'rate_seven'
    },
    {
      title: 'M 12 以上',
      field: 'rate_eight'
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
 * applicationRate表格配置
 */
export const applicationAgentRateConfig: AntTableConfig = {
  headers: [
    {
      title: '代理商ID',
      field: 'agent_id'
    },
    {
      title: '外包公司名称',
      field: 'agent_name'
    },
    {
      title: 'M 1',
      field: 'rate_first'
    },
    {
      title: 'M 2',
      field: 'rate_second'
    },
    {
      title: 'M 3',
      field: 'rate_third'
    },
    {
      title: 'M 4',
      field: 'rate_four'
    },
    {
      title: 'M 5',
      field: 'rate_five'
    },
    {
      title: 'M 6',
      field: 'rate_six'
    },
    {
      title: 'M 6 - 12',
      field: 'rate_seven'
    },
    {
      title: 'M 12 以上',
      field: 'rate_eight'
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
 * 审批表格配置
 */
export const approveTableConfig: DataTableConfig = {
  cardTitle: '审批信息',
  column: 2,
  bordered: true,
  fields: [
    {
      title: '申请人',
      field: 'applyMan',
      span: 2
    },
    {
      title: '申请原因',
      field: 'memo',
      span: 2
    },
    {
      title: '审批人',
      field: '_approver_control',
      template: undefined,
      span: 2
    },
    {
      title: '备注',
      field: '_comments_control',
      template: undefined,
      span: 2
    }
  ]
};
