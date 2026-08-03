import type { CaseDeferOperator, CaseDeferRow } from './types';
import type { ProColumns } from '@ant-design/pro-components';
import type { TFunction } from 'i18next';

/** 查询字段配置，对齐旧 OutCase QueryDefinition；advanced 字段默认折叠。
 * dueDateRange 为表单字段，提交时拆成 dueDate1/dueDate2。 */
export type CaseDeferFieldConfig = {
  name: keyof import('./types').CaseDeferQueryRequest | 'dueDateRange';
  operatorName?: string;
  labelKey: string;
  labelZh: string;
  labelEn: string;
  type: 'text' | 'select' | 'dateRange';
  optionGroup?: string;
  operators?: CaseDeferOperator[];
  defaultOperator?: CaseDeferOperator;
  /** 区域必填；用户/岗位只读由页面单独渲染。 */
  required?: boolean;
  readonly?: boolean;
  /** 默认折叠，需点「展开更多条件」后显示。 */
  advanced?: boolean;
};

export const textOperators: CaseDeferOperator[] = ['=', 'like', 'in'];

export const caseDeferFields: CaseDeferFieldConfig[] = [
  {
    name: 'agentId',
    labelKey: 'AgentInfomation.agentId',
    labelZh: '外包公司',
    labelEn: 'Agent ID',
    type: 'select',
    optionGroup: 'agentList',
  },
  {
    name: 'taskCategoryId',
    labelKey: 'OutsourceCase.taskCategoryId',
    labelZh: '任务队列',
    labelEn: 'Task Category',
    type: 'select',
    optionGroup: 'taskTypeName',
  },
  {
    name: 'regionCde',
    labelKey: 'CaseSumNew.regionCde',
    labelZh: '区域代码',
    labelEn: 'Region Code',
    type: 'select',
    optionGroup: 'cityRegionList',
    required: true,
  },
  {
    name: 'contractNo',
    operatorName: 'contractNoOperator',
    labelKey: 'CaseSumNew.contractNo',
    labelZh: '合同号',
    labelEn: 'Contract No.',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
  },
  {
    name: 'businessPartnerName',
    operatorName: 'businessPartnerNameOperator',
    labelKey: 'CaseSumNew.bpMain.businessPartnerNme',
    labelZh: '当事人',
    labelEn: 'Business Partner Name',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'dueDateRange',
    labelKey: 'OutsourceCase.dueDate',
    labelZh: '退案日期',
    labelEn: 'Due Date',
    type: 'dateRange',
    advanced: true,
  },
  {
    name: 'caseId',
    labelKey: 'CaseSumNew.caseId',
    labelZh: '案件ID',
    labelEn: 'Case ID',
    type: 'text',
    advanced: true,
  },
  {
    name: 'vehicleRegNbr',
    operatorName: 'vehicleRegNbrOperator',
    labelKey: 'CaseSumNew.vehicleRegNbr',
    labelZh: '车牌号',
    labelEn: 'Vehicle Reg Nbr',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'cityNme',
    operatorName: 'cityNmeOperator',
    labelKey: 'CaseSumNew.cityNme',
    labelZh: '城市',
    labelEn: 'City Name',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'stateNme',
    operatorName: 'stateNmeOperator',
    labelKey: 'CaseSumNew.stateNme',
    labelZh: '省份',
    labelEn: 'Province Name',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
];

/** 文本取字段默认运算符；退案日期范围固定 >= / <=。 */
export const initialOperatorValues = {
  dueDate1Operator: '>=' as CaseDeferOperator,
  dueDate2Operator: '<=' as CaseDeferOperator,
  ...Object.fromEntries(
    caseDeferFields
      .filter((field) => field.operatorName)
      .map((field) => [field.operatorName, field.defaultOperator ?? '=']),
  ),
};

/** 结果列表列，跳过旧结果中的 taskId/caseId 隐藏列（旧 JSP begin=2）。 */
export const buildCaseDeferColumns = (
  t: TFunction,
): ProColumns<CaseDeferRow>[] => [
  {
    title: t('区域'),
    dataIndex: 'regionName',
    width: 100,
  },
  {
    title: t('城市'),
    dataIndex: 'cityNme',
    width: 100,
  },
  {
    title: t('省份'),
    dataIndex: 'stateNme',
    width: 100,
  },
  {
    title: t('当事人'),
    dataIndex: 'businessPartnerName',
    width: 120,
    ellipsis: true,
  },
  {
    title: t('合同号'),
    dataIndex: 'contractNo',
    width: 140,
  },
  {
    title: t('逾期天数'),
    dataIndex: 'overdueDD',
    width: 90,
  },
  {
    title: t('逾期金额'),
    dataIndex: 'totalOdAmt',
    width: 110,
  },
  {
    title: t('外包公司名称/律师事务所'),
    dataIndex: 'agentName',
    width: 160,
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
