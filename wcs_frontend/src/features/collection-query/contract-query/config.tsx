import type {
  ContractQueryOperator,
  ContractQueryRow,
} from './types';
import type { ProColumns } from '@ant-design/pro-components';
import { Button, Tag } from 'antd';
import type { TFunction } from 'i18next';
import React from 'react';

export type ContractQueryFieldConfig = {
  name: string;
  operatorName?: string;
  label: string;
  type: 'text' | 'select';
  optionGroup?: string;
  operators?: ContractQueryOperator[];
  defaultOperator?: ContractQueryOperator;
  advanced?: boolean;
};

export const textOperators: ContractQueryOperator[] = ['=', 'like', 'in'];

export const contractQueryFields: ContractQueryFieldConfig[] = [
  {
    name: 'contractNo',
    operatorName: 'contractNoOperator',
    label: '合同号',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
  },
  {
    name: 'businessPartnerName',
    operatorName: 'businessPartnerNameOperator',
    label: '当事人',
    type: 'text',
    operators: ['='],
    defaultOperator: '=',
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
    name: 'vehicleRegNbr',
    operatorName: 'vehicleRegNbrOperator',
    label: '车牌号',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
  },
  {
    name: 'businessPartnerNbr',
    operatorName: 'businessPartnerNbrOperator',
    label: '身份证号',
    type: 'text',
    operators: ['='],
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'dealerNme',
    operatorName: 'dealerNmeOperator',
    label: '经销商',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'absFlag',
    label: 'ABS标识',
    type: 'select',
    optionGroup: 'yesOrNo',
    advanced: true,
  },
  {
    name: 'cityCde',
    label: '城市',
    type: 'select',
    optionGroup: 'cityCodeList',
    advanced: true,
  },
  {
    name: 'proposalNbr',
    operatorName: 'proposalNbrOperator',
    label: '申请件编号',
    type: 'text',
    operators: textOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'idCardCde',
    label: '证件类型',
    type: 'select',
    optionGroup: 'idTypeCdeList',
    advanced: true,
  },
];

export const initialOperatorValues = Object.fromEntries(
  contractQueryFields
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

const renderFlag = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  const color = value === 'Y' ? 'processing' : 'default';
  return <Tag color={color}>{value}</Tag>;
};

export const buildContractQueryColumns = (
  t: TFunction,
  onView: (record: ContractQueryRow) => void,
): ProColumns<ContractQueryRow>[] => [
  {
    title: t('操作'),
    valueType: 'option',
    width: 80,
    fixed: 'left',
    render: (_, record) => (
      <Button type="link" onClick={() => onView(record)}>
        {t('查看')}
      </Button>
    ),
  },
  {
    title: t('合同号'),
    dataIndex: 'contractNo',
    width: 120,
    sorter: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('当事人'),
    dataIndex: 'businessPartnerName',
    width: 130,
    sorter: true,
    renderText: (value?: string | null) => maskedName(value),
  },
  {
    title: t('合同状态'),
    dataIndex: 'requestStatusDesc',
    width: 140,
    sorter: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('金融产品名称'),
    dataIndex: 'financialProductName',
    width: 180,
    sorter: true,
    ellipsis: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('外包标识'),
    dataIndex: 'outsourceFlag',
    width: 80,
    render: (_, record) => renderFlag(record.outsourceFlag),
  },
  {
    title: t('ABS标识'),
    dataIndex: 'absFlag',
    width: 80,
    render: (_, record) => renderFlag(record.absFlag),
  },
  {
    title: t('核销标识'),
    dataIndex: 'writeOffFlag',
    width: 80,
    render: (_, record) => renderFlag(record.writeOffFlag),
  },
];
