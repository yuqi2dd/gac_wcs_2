import type { AgentCaseQueryOperator, AgentCaseQueryRow } from './types';
import type { ProColumns } from '@ant-design/pro-components';
import { Button } from 'antd';
import type { TFunction } from 'i18next';
import React from 'react';

export type AgentCaseQueryFieldConfig = {
  name: string;
  operatorName?: string;
  label: string;
  type: 'text' | 'integer' | 'money' | 'select' | 'date';
  optionGroup?: string;
  operators?: AgentCaseQueryOperator[];
  defaultOperator?: AgentCaseQueryOperator;
  advanced?: boolean;
};

export const textOperators: AgentCaseQueryOperator[] = ['=', 'like', 'in'];
export const compareOperators: AgentCaseQueryOperator[] = ['=', '<=', '>='];

/** 查询字段对齐旧 AgentCase.queryFields；常用条件优先展示。 */
export const agentCaseQueryFields: AgentCaseQueryFieldConfig[] = [
  {
    name: 'contractNo',
    operatorName: 'contractNoOperator',
    label: '合同号',
    type: 'text',
    operators: ['=', 'in'],
    defaultOperator: '=',
  },
  {
    name: 'businessPartnerName',
    operatorName: 'businessPartnerNameOperator',
    label: '当事人姓名',
    type: 'text',
    operators: ['='],
    defaultOperator: '=',
  },
  {
    name: 'agentName',
    operatorName: 'agentNameOperator',
    label: '外包公司名称',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: 'like',
  },
  {
    name: 'phoneNbr',
    operatorName: 'phoneNbrOperator',
    label: '电话号码',
    type: 'text',
    operators: ['='],
    defaultOperator: '=',
  },
  {
    name: 'customerPhoneNbr',
    operatorName: 'customerPhoneNbrOperator',
    label: '电话号码(WCS)',
    type: 'text',
    operators: ['='],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'vehicleRegNbr',
    operatorName: 'vehicleRegNbrOperator',
    label: '车牌号',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'dueDate',
    operatorName: 'dueDateOperator',
    label: '退案日期',
    type: 'date',
    operators: compareOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'categoryName',
    operatorName: 'categoryNameOperator',
    label: '队列名称',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: 'like',
    advanced: true,
  },
  {
    name: 'requestStatusCde',
    label: '合同状态',
    type: 'select',
    optionGroup: 'requestStatusCde',
    advanced: true,
  },
  {
    name: 'etStatus',
    label: 'ET状态',
    type: 'select',
    optionGroup: 'tfStatusList',
    advanced: true,
  },
  {
    name: 'balloonRestructureStatus',
    label: '百灵展期状态',
    type: 'select',
    optionGroup: 'tfStatusList',
    advanced: true,
  },
  {
    name: 'ptpResult',
    label: 'PTP标识',
    type: 'select',
    optionGroup: 'ptpResult',
    advanced: true,
  },
  {
    name: 'rentalTerms',
    operatorName: 'rentalTermsOperator',
    label: '贷款期数',
    type: 'integer',
    operators: compareOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'unPaidRentals',
    operatorName: 'unPaidRentalsOperator',
    label: '未偿还期数',
    type: 'integer',
    operators: compareOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'regionCde',
    label: '区域',
    type: 'select',
    optionGroup: 'cityRegionList',
    advanced: true,
  },
  {
    name: 'paymentDD',
    operatorName: 'paymentDDOperator',
    label: '合同还款日',
    type: 'integer',
    operators: compareOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'overdueDD',
    operatorName: 'overdueDDOperator',
    label: '逾期天数',
    type: 'integer',
    operators: ['=', '>='],
    defaultOperator: '>=',
    advanced: true,
  },
  {
    name: 'overdueDD1',
    operatorName: 'overdueDD1Operator',
    label: '逾期天数2',
    type: 'integer',
    operators: ['=', '<='],
    defaultOperator: '<=',
    advanced: true,
  },
  {
    name: 'stateNme',
    operatorName: 'stateNmeOperator',
    label: '省份',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'totalPaidAmt',
    operatorName: 'totalPaidAmtOperator',
    label: '收回总金额',
    type: 'money',
    operators: compareOperators,
    defaultOperator: '>=',
    advanced: true,
  },
  {
    name: 'buildingNme',
    operatorName: 'buildingNmeOperator',
    label: '地址(CMS)',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: 'like',
    advanced: true,
  },
  {
    name: 'addressDetail',
    operatorName: 'addressDetailOperator',
    label: '地址(WCS)',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: 'like',
    advanced: true,
  },
];

export const initialOperatorValues = Object.fromEntries(
  agentCaseQueryFields
    .filter((field) => field.operatorName)
    .map((field) => [field.operatorName, field.defaultOperator ?? '=']),
);

const maskedName = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  if (value.length <= 1) {
    return '*';
  }
  return `${value.slice(0, 1)}${'*'.repeat(Math.min(value.length - 1, 3))}`;
};

export const buildAgentCaseQueryColumns = (
  t: TFunction,
  onView: (record: AgentCaseQueryRow) => void,
): ProColumns<AgentCaseQueryRow>[] => [
  {
    title: t('操作'),
    valueType: 'option',
    width: 90,
    fixed: 'left',
    render: (_, record) => (
      <Button type="link" onClick={() => onView(record)}>
        {t('查看')}
      </Button>
    ),
  },
  {
    title: t('区域'),
    dataIndex: 'regionName',
    width: 100,
    render: (_, record) => record.regionName || '-',
  },
  {
    title: t('城市'),
    dataIndex: 'cityNme',
    width: 100,
    render: (_, record) => record.cityNme || '-',
  },
  {
    title: t('省份'),
    dataIndex: 'stateNme',
    width: 100,
    render: (_, record) => record.stateNme || '-',
  },
  {
    title: t('借款人'),
    dataIndex: 'businessPartnerName',
    width: 120,
    sorter: true,
    render: (_, record) => maskedName(record.businessPartnerName),
  },
  {
    title: t('合同号'),
    dataIndex: 'contractNo',
    width: 140,
    sorter: true,
    render: (_, record) => record.contractNo || '-',
  },
  {
    title: t('逾期天数'),
    dataIndex: 'overdueDD',
    width: 100,
    sorter: true,
    render: (_, record) => record.overdueDD || '-',
  },
  {
    title: t('逾期金额'),
    dataIndex: 'totalOdAmt',
    width: 120,
    sorter: true,
    render: (_, record) => record.totalOdAmt || '-',
  },
  {
    title: t('外包公司'),
    dataIndex: 'agentName',
    width: 140,
    sorter: true,
    render: (_, record) => record.agentName || '-',
  },
  {
    title: t('手别'),
    dataIndex: 'hand',
    width: 80,
    render: (_, record) => record.hand || '-',
  },
  {
    title: t('外包日期'),
    dataIndex: 'placDate',
    width: 120,
    sorter: true,
    render: (_, record) => record.placDate || '-',
  },
  {
    title: t('退案日期'),
    dataIndex: 'dueDate',
    width: 120,
    sorter: true,
    render: (_, record) => record.dueDate || '-',
  },
  {
    title: t('外包金额'),
    dataIndex: 'placAmount',
    width: 120,
    render: (_, record) => record.placAmount || '-',
  },
  {
    title: t('诉讼标识'),
    dataIndex: 'litigaFlag',
    width: 100,
    render: (_, record) => record.litigaFlag || '-',
  },
  {
    title: t('核销标识'),
    dataIndex: 'writeOffFlag',
    width: 100,
    render: (_, record) => record.writeOffFlag || '-',
  },
  {
    title: t('代购人姓名'),
    dataIndex: 'strawbuyerName',
    width: 120,
    render: (_, record) => record.strawbuyerName || '-',
  },
  {
    title: t('任务队列名称'),
    dataIndex: 'taskCategoryNameCn',
    width: 140,
    render: (_, record) => record.taskCategoryNameCn || '-',
  },
  {
    title: t('M1风险等级'),
    dataIndex: 'riskLevel',
    width: 110,
    render: (_, record) => record.riskLevel || '-',
  },
  {
    title: t('欺诈标识'),
    dataIndex: 'fraudCode',
    width: 100,
    render: (_, record) => record.fraudCode || '-',
  },
];
