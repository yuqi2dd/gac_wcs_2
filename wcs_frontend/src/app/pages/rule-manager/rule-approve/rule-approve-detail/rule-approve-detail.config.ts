import { DataTableConfig } from '@app/shared/components/data-table/data-table.component';
import { formatDate } from '@app/utils/date';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';

// 规则集信息配置
export const RuleInfoConfig: DataTableConfig = {
  cardTitle: '规则集信息',
  column: 4,
  bordered: true,
  fields: [
    {
      title: '规则集名称',
      field: 'note'
    },
    {
      title: '描述',
      field: 'description'
    },
    {
      title: '批次状态',
      field: 'status'
    },
    {
      title: '修改信息',
      field: 'modifyInfo'
    },
    {
      title: '审批信息',
      field: 'approveInfo'
    },
    {
      title: '发布方式',
      field: 'deployMethod'
    },
    {
      title: '发布时间',
      field: 'preDeployTime',
      formatter: value => formatDate(value, 'yyyy-MM-dd HH:mm:ss')
    }
  ]
};

/**
 * 属性信息配置
 */
export const AttributeTableConfig: AntTableConfig = {
  headers: [
    {
      title: '#',
      field: 'displaySeq',
      width: 80
    },
    {
      title: '实体',
      field: 'Entity'
    },
    {
      title: '属性',
      field: 'Attribute'
    },
    {
      title: '类型',
      field: 'Type'
    },
    {
      title: '单位',
      field: 'Unit'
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
 * 条件列配置
 */
export const ConditionColumnConfig: AntTableConfig = {
  headers: [
    {
      title: '#',
      field: 'displaySeq',
      width: 80
    },
    {
      title: '规则结果',
      field: 'RuleResult'
    },
    {
      title: '脚本',
      field: 'Script'
    },
    {
      title: '单位',
      field: 'ConditionUnit'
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
 * 决策表配置
 */
export const DecisionTableConfig: AntTableConfig = {
  headers: [
    {
      title: '操作',
      field: 'operation',
      tdTemplate: undefined,
      width: 400
    },
    {
      title: '名称',
      field: 'DecisionName'
    },
    {
      title: '批次状态',
      field: 'DecisionStatus'
    },
    {
      title: '操作',
      field: 'operation',
      tdTemplate: undefined
    }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
