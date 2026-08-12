import type { LitigationQueryOperator, LitigationQueryRow } from './types';
import type { ProColumns } from '@ant-design/pro-components';
import { Button } from 'antd';
import type { TFunction } from 'i18next';
import React from 'react';

export type LitigationQueryFieldConfig = {
  name: string;
  operatorName?: string;
  label: string;
  type: 'text' | 'money' | 'select' | 'date';
  optionGroup?: string;
  operators?: LitigationQueryOperator[];
  defaultOperator?: LitigationQueryOperator;
  maxLength?: number;
  advanced?: boolean;
};

export const textOperators: LitigationQueryOperator[] = ['=', 'like', 'in'];

/** 查询字段对齐旧 LitigationCase.queryFields；常用条件优先展示。 */
export const litigationQueryFields: LitigationQueryFieldConfig[] = [
  {
    name: 'contractNo',
    label: '合同号',
    type: 'text',
    maxLength: 10,
  },
  {
    name: 'businessPartnerName',
    operatorName: 'businessPartnerNameOperator',
    label: '借款人',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
    maxLength: 20,
  },
  {
    name: 'courtName',
    operatorName: 'courtNameOperator',
    label: '法院名称',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
  },
  {
    name: 'lawsuitSn',
    operatorName: 'lawsuitSnOperator',
    label: '诉讼编号',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
  },
  {
    name: 'regionCde',
    label: '区域',
    type: 'select',
    optionGroup: 'cityRegionList',
  },
  {
    name: 'litigaStatus',
    label: '诉讼案件状态',
    type: 'select',
    optionGroup: 'LitigaStatus',
  },
  {
    name: 'caseAcceptedTime',
    label: '案件受理时间',
    type: 'date',
    advanced: true,
  },
  {
    name: 'courtOpentimeFst',
    label: '开庭时间',
    type: 'date',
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
    name: 'cityNme',
    operatorName: 'cityNmeOperator',
    label: '城市',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'caseNbrFst',
    operatorName: 'caseNbrFstOperator',
    label: '一审案号',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'proposalNbr',
    operatorName: 'proposalNbrOperator',
    label: '申请号',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'businessPartnerNbr',
    operatorName: 'businessPartnerNbrOperator',
    label: '客户身份证',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
    maxLength: 18,
    advanced: true,
  },
  {
    name: 'agentName',
    operatorName: 'agentNameOperator',
    label: '外包公司名称/律师事务所',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: 'like',
    advanced: true,
  },
  {
    name: 'operatorLawyerName',
    operatorName: 'operatorLawyerNameOperator',
    label: '经办律师名称',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'propertyTypeCde',
    label: '客户房产类型',
    type: 'select',
    optionGroup: 'propertyTypeCde',
    advanced: true,
  },
  {
    name: 'signJurisdictionFlag',
    label: '是否已签署变更管辖权协议',
    type: 'select',
    optionGroup: 'YesOrNo',
    advanced: true,
  },
  {
    name: 'residueTotalAmt',
    label: '剩余金额',
    type: 'money',
    advanced: true,
  },
];

export const initialOperatorValues = Object.fromEntries(
  litigationQueryFields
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

/** 构造结果列，借款人脱敏展示，操作列固定在左侧。 */
export const buildLitigationQueryColumns = (
  t: TFunction,
  onView: (record: LitigationQueryRow) => void,
): ProColumns<LitigationQueryRow>[] => [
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
    title: t('借款人'),
    dataIndex: 'businessPartnerName',
    width: 120,
    render: (_, record) => maskedName(record.businessPartnerName),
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
    title: t('区域'),
    dataIndex: 'regionName',
    width: 100,
    render: (_, record) => record.regionName || '-',
  },
  {
    title: t('城市'),
    dataIndex: 'cityNme',
    width: 100,
    sorter: true,
    render: (_, record) => record.cityNme || '-',
  },
  {
    title: t('合同号'),
    dataIndex: 'contractNo',
    width: 140,
    render: (_, record) => record.contractNo || '-',
  },
  {
    title: t('核销标识'),
    dataIndex: 'writeOffFlag',
    width: 100,
    render: (_, record) => record.writeOffFlag || '-',
  },
  {
    title: t('收车状态'),
    dataIndex: 'repossStatus',
    width: 100,
    render: (_, record) => record.repossStatus || '-',
  },
  {
    title: t('法院类型'),
    dataIndex: 'courtType',
    width: 120,
    render: (_, record) => record.courtType || '-',
  },
  {
    title: t('法院名称'),
    dataIndex: 'courtName',
    width: 160,
    render: (_, record) => record.courtName || '-',
  },
  {
    title: t('诉讼阶段'),
    dataIndex: 'lawStep',
    width: 120,
    render: (_, record) => record.lawStep || '-',
  },
];
