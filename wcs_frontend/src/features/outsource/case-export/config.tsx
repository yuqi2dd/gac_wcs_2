import type { CaseExportOperator, CaseExportRow } from './types';
import type { ProColumns } from '@ant-design/pro-components';
import type { TFunction } from 'i18next';
import type { Dayjs } from 'dayjs';

/**
 * 查询字段配置；advanced 字段默认折叠。
 * dueDateRange 为表单字段，提交时拆成 dueDate1/dueDate2。
 */
export type CaseExportFieldConfig = {
  name: keyof CaseExportQueryFormValues;
  operatorName?: keyof CaseExportQueryFormValues;
  labelZh: string;
  type: 'text' | 'select' | 'dateRange';
  optionGroup?: 'agents' | 'taskCategories' | 'regions';
  operators?: CaseExportOperator[];
  defaultOperator?: CaseExportOperator;
  required?: boolean;
  advanced?: boolean;
};

export type CaseExportQueryFormValues = {
  agentId?: string;
  taskCategoryId?: string;
  dueDateRange?: [Dayjs, Dayjs] | null;
  dueDate1?: string;
  dueDate1Operator?: CaseExportOperator;
  dueDate2?: string;
  dueDate2Operator?: CaseExportOperator;
  caseId?: string;
  vehicleRegNbr?: string;
  vehicleRegNbrOperator?: CaseExportOperator;
  businessPartnerName?: string;
  businessPartnerNameOperator?: CaseExportOperator;
  contractNo?: string;
  contractNoOperator?: CaseExportOperator;
  cityNme?: string;
  cityNmeOperator?: CaseExportOperator;
  stateNme?: string;
  stateNmeOperator?: CaseExportOperator;
  regionCde?: string;
  orderBy?: string;
  orderSort?: 'asc' | 'desc';
};

export const textOperators: CaseExportOperator[] = ['=', 'like', 'in'];

export const caseExportFields: CaseExportFieldConfig[] = [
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
    operatorName: 'contractNoOperator',
    labelZh: '合同号',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
  },
  {
    name: 'businessPartnerName',
    operatorName: 'businessPartnerNameOperator',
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
    labelZh: '案件ID',
    type: 'text',
    advanced: true,
  },
  {
    name: 'vehicleRegNbr',
    operatorName: 'vehicleRegNbrOperator',
    labelZh: '车牌号',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'cityNme',
    operatorName: 'cityNmeOperator',
    labelZh: '城市',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'stateNme',
    operatorName: 'stateNmeOperator',
    labelZh: '省份',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
];

export const initialOperatorValues: Partial<CaseExportQueryFormValues> = {
  dueDate1Operator: '>=',
  dueDate2Operator: '<=',
  vehicleRegNbrOperator: '=',
  businessPartnerNameOperator: '=',
  contractNoOperator: '=',
  cityNmeOperator: '=',
  stateNmeOperator: '=',
  orderBy: 'dueDate',
  orderSort: 'asc',
};

/** 结果列表列，对齐旧 resultFields。 */
export const buildCaseExportColumns = (
  t: TFunction,
): ProColumns<CaseExportRow>[] => [
  {
    title: t('区域'),
    dataIndex: 'regionName',
    width: 100,
    ellipsis: true,
  },
  {
    title: t('城市'),
    dataIndex: 'cityNme',
    width: 100,
    ellipsis: true,
  },
  {
    title: t('省份'),
    dataIndex: 'stateNme',
    width: 100,
    ellipsis: true,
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
    dataIndex: 'overdueDD',
    width: 100,
  },
  {
    title: t('逾期金额'),
    dataIndex: 'totalOdAmt',
    width: 120,
  },
  {
    title: t('外包公司名称'),
    dataIndex: 'agentName',
    width: 160,
    ellipsis: true,
  },
  {
    title: t('手别'),
    dataIndex: 'hand',
    width: 80,
  },
  {
    title: t('外包日期'),
    dataIndex: 'placDate',
    width: 120,
  },
  {
    title: t('退案日期'),
    dataIndex: 'dueDate',
    width: 120,
  },
  {
    title: t('外包金额'),
    dataIndex: 'placAmount',
    width: 120,
  },
  {
    title: t('任务队列名称'),
    dataIndex: 'taskCategoryNameCn',
    width: 140,
    ellipsis: true,
  },
];
