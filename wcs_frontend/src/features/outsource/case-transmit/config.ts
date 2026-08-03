import type { CaseTransmitFilters, CaseTransmitRecord } from './types';
import type { ProColumns } from '@ant-design/pro-components';
import type { TFunction } from 'i18next';

export type CaseTransmitOperator = '=' | 'like' | 'in' | '<=' | '>=';

/** 查询字段配置；advanced 字段默认折叠。dueDateRange 为表单字段，提交时拆成 dueDate1/dueDate2。 */
export type CaseTransmitFieldConfig = {
  name: keyof CaseTransmitFilters | 'dueDateRange';
  operatorName?: keyof CaseTransmitFilters;
  labelZh: string;
  type: 'text' | 'select' | 'dateRange';
  optionGroup?: 'agents' | 'taskCategories' | 'regions';
  operators?: CaseTransmitOperator[];
  defaultOperator?: CaseTransmitOperator;
  required?: boolean;
  advanced?: boolean;
};

export const textOperators: CaseTransmitOperator[] = ['=', 'like', 'in'];

export const caseTransmitFields: CaseTransmitFieldConfig[] = [
  {
    name: 'agentId',
    labelZh: '外包公司',
    type: 'select',
    optionGroup: 'agents',
  },
  {
    name: 'taskCategoryId',
    labelZh: '任务队列',
    type: 'select',
    optionGroup: 'taskCategories',
  },
  {
    name: 'regionCde',
    labelZh: '区域代码',
    type: 'select',
    optionGroup: 'regions',
    required: true,
  },
  {
    name: 'contractNo',
    operatorName: 'contractNoOp',
    labelZh: '合同号',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
  },
  {
    name: 'bpName',
    operatorName: 'bpNameOp',
    labelZh: '当事人',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'dueDateRange',
    labelZh: '退案日期',
    type: 'dateRange',
    advanced: true,
  },
  {
    name: 'caseId',
    operatorName: 'caseIdOp',
    labelZh: '案件ID',
    type: 'text',
    operators: ['='],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'vehicleRegNbr',
    operatorName: 'vehicleRegNbrOp',
    labelZh: '车牌号',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'cityNme',
    operatorName: 'cityNmeOp',
    labelZh: '城市',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'stateNme',
    operatorName: 'stateNmeOp',
    labelZh: '省份',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
];

/** 下拉条件固定 =；文本取字段默认运算符；退案日期范围固定 >= / <=。 */
export const initialOperatorValues: Partial<CaseTransmitFilters> = {
  agentIdOp: '=',
  taskCategoryIdOp: '=',
  regionCdeOp: '=',
  dueDate1Op: '>=',
  dueDate2Op: '<=',
  ...Object.fromEntries(
    caseTransmitFields
      .filter((field) => field.operatorName)
      .map((field) => [field.operatorName!, field.defaultOperator ?? '=']),
  ),
};

export const buildCaseTransmitColumns = (
  t: TFunction,
): ProColumns<CaseTransmitRecord>[] => [
  {
    title: t('区域'),
    dataIndex: 'regionName',
    width: 100,
  },
  {
    title: t('城市'),
    dataIndex: 'cityName',
    width: 100,
  },
  {
    title: t('省份'),
    dataIndex: 'stateName',
    width: 100,
  },
  {
    title: t('当事人'),
    dataIndex: 'businessPartnerName',
    width: 140,
    ellipsis: true,
  },
  {
    title: t('合同号'),
    dataIndex: 'contractNo',
    width: 140,
    ellipsis: true,
  },
  {
    title: t('逾期天数'),
    dataIndex: 'overdueDays',
    width: 90,
  },
  {
    title: t('逾期金额'),
    dataIndex: 'totalOdAmt',
    width: 110,
  },
  {
    title: t('外包公司'),
    dataIndex: 'agentName',
    width: 140,
    ellipsis: true,
  },
  {
    title: t('手别'),
    dataIndex: 'hand',
    width: 70,
  },
  {
    title: t('外包日期'),
    dataIndex: 'placDate',
    width: 110,
  },
  {
    title: t('退案日期'),
    dataIndex: 'dueDate',
    width: 110,
  },
  {
    title: t('外包金额'),
    dataIndex: 'placAmount',
    width: 110,
  },
  {
    title: t('任务队列名称'),
    dataIndex: 'taskCategoryName',
    width: 140,
    ellipsis: true,
  },
];
