import type { CaseQueryOperator, CaseQueryRow } from './types';
import type { ProColumns } from '@ant-design/pro-components';
import { Button, Tag } from 'antd';
import type { TFunction } from 'i18next';
import React from 'react';

export type CaseQueryFieldConfig = {
  name: string;
  operatorName?: string;
  label: string;
  type: 'text' | 'integer' | 'money' | 'select';
  optionGroup?: string;
  operators?: CaseQueryOperator[];
  defaultOperator?: CaseQueryOperator;
  advanced?: boolean;
};

export const textOperators: CaseQueryOperator[] = ['=', 'like', 'in'];
export const compareOperators: CaseQueryOperator[] = ['=', '<=', '>='];

export const caseQueryFields: CaseQueryFieldConfig[] = [
  { name: 'contractNo', operatorName: 'contractNoOperator', label: '合同号', type: 'text', operators: textOperators, defaultOperator: '=' },
  { name: 'businessPartnerName', operatorName: 'businessPartnerNameOperator', label: '借款人', type: 'text', operators: ['=', 'like'], defaultOperator: '=' },
  { name: 'phoneNbr', operatorName: 'phoneNbrOperator', label: '电话号码', type: 'text', operators: ['=', 'like'], defaultOperator: '=' },
  { name: 'vehicleRegNbr', operatorName: 'vehicleRegNbrOperator', label: '车牌号', type: 'text', operators: textOperators, defaultOperator: '=' , advanced: true},
  { name: 'businessPartnerNbr', operatorName: 'businessPartnerNbrOperator', label: '身份证', type: 'text', operators: ['=', 'like'], defaultOperator: '=' },
  { name: 'dealerNme', operatorName: 'dealerNmeOperator', label: '经销商', type: 'text', operators: textOperators, defaultOperator: '=', advanced: true },
  { name: 'absFlag', label: 'ABS标识', type: 'select', optionGroup: 'yesOrNo', advanced: true },
  { name: 'requestStatusCde', label: '合同状态', type: 'text', advanced: true },
  { name: 'etStatus', label: 'ET状态', type: 'select', optionGroup: 'tfStatusList', advanced: true },
  { name: 'restructureStatus', label: '展期状态', type: 'select', optionGroup: 'tfStatusList', advanced: true },
  { name: 'ptpResult', label: '承诺兑现标识', type: 'select', optionGroup: 'ptpResult', advanced: true },
  { name: 'unPaidRentals', label: '未偿还期数', type: 'integer', advanced: true },
  { name: 'rentalTerms', label: '贷款期数', type: 'integer', advanced: true },
  { name: 'paymentDD', operatorName: 'paymentDDOperator', label: '还款日', type: 'integer', operators: compareOperators, defaultOperator: '=', advanced: true },
  { name: 'overdueDD', operatorName: 'overdueDDOperator', label: '逾期天数', type: 'integer', operators: compareOperators, defaultOperator: '>=', advanced: true },
  { name: 'overdueDD1', operatorName: 'overdueDD1Operator', label: '逾期天数2', type: 'integer', operators: compareOperators, defaultOperator: '<=', advanced: true },
  { name: 'regionCde', label: '区域', type: 'text', advanced: true },
  { name: 'stateNme', operatorName: 'stateNmeOperator', label: '省份', type: 'text', operators: textOperators, defaultOperator: '=', advanced: true },
  { name: 'signJurisdictionFlag', label: '是否收到管辖权协议', type: 'select', optionGroup: 'yesOrNo', advanced: true },
  { name: 'residuePrincipalAmt', operatorName: 'residuePrincipalAmtOperator', label: '未到期本金', type: 'money', operators: compareOperators, defaultOperator: '>=', advanced: true },
  { name: 'buildingNme', operatorName: 'buildingNmeOperator', label: '地址', type: 'text', operators: ['=', 'like'], defaultOperator: 'like', advanced: true },
  { name: 'userId', label: '当前催收员', type: 'text', advanced: true },
  { name: 'reasonCode', label: '是否强制入催', type: 'select', optionGroup: 'collType', advanced: true },
];

export const initialOperatorValues = Object.fromEntries(
  caseQueryFields
    .filter((field) => field.operatorName)
    .map((field) => [field.operatorName, field.defaultOperator ?? '=']),
);

const archived = (record: CaseQueryRow) => record.lastArchiveRestoreFlag === 'ARCHIVE';

const maskedName = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  if (value.length <= 1) {
    return '*';
  }
  return `${value.slice(0, 1)}${'*'.repeat(Math.min(value.length - 1, 3))}`;
};

const visibleValue = (
  record: CaseQueryRow,
  value?: React.ReactNode,
  keepWhenArchived = false,
) => (archived(record) && !keepWhenArchived ? '-' : value || '-');

export const buildCaseQueryColumns = (
  t: TFunction,
  onView: (record: CaseQueryRow) => void,
  onRestore: (record: CaseQueryRow) => void,
): ProColumns<CaseQueryRow>[] => [
  {
    title: t('操作'),
    valueType: 'option',
    width: 90,
    fixed: 'left',
    render: (_, record) => archived(record) ? (
      <Button type="link" onClick={() => onRestore(record)}>
        {t('恢复')}
      </Button>
    ) : (
      <Button type="link" onClick={() => onView(record)}>
        {t('查看')}
      </Button>
    ),
  },
  {
    title: t('借款人'),
    dataIndex: 'businessPartnerName',
    width: 120,
    render: (_, record) => visibleValue(record, maskedName(record.businessPartnerName)),
  },
  {
    title: t('合同号'),
    dataIndex: 'contractNo',
    width: 140,
    render: (_, record) => visibleValue(record, record.contractNo, true),
  },
  {
    title: t('JL标识'),
    dataIndex: 'jlFlag',
    width: 90,
    render: (_, record) => visibleValue(record, record.jlFlag),
  },
  {
    title: t('逾期天数'),
    dataIndex: 'overdueDD',
    width: 100,
    sorter: true,
    render: (_, record) => visibleValue(record, record.overdueDD),
  },
  {
    title: t('逾期金额'),
    dataIndex: 'totalOdAmt',
    width: 120,
    sorter: true,
    render: (_, record) => visibleValue(record, record.totalOdAmt),
  },
  {
    title: t('城市'),
    dataIndex: 'cityNme',
    width: 100,
    render: (_, record) => visibleValue(record, record.cityNme),
  },
  {
    title: t('最近催收代码'),
    dataIndex: 'lastCollectionCode',
    width: 130,
    render: (_, record) => visibleValue(record, record.lastCollectionCode),
  },
  {
    title: t('承诺兑现'),
    dataIndex: 'ptpResult',
    width: 110,
    render: (_, record) => visibleValue(record, record.ptpResult),
  },
  {
    title: t('合同状态'),
    dataIndex: 'requestStatusDsc',
    width: 130,
    render: (_, record) => visibleValue(record, record.requestStatusDsc),
  },
  {
    title: t('展期状态'),
    dataIndex: 'balloonRestructureStatus',
    width: 110,
    render: (_, record) => visibleValue(record, record.balloonRestructureStatus),
  },
  {
    title: t('外包标识'),
    dataIndex: 'outsourceFlag',
    width: 100,
    render: (_, record) => visibleValue(record, record.outsourceFlag),
  },
  {
    title: t('ABS标识'),
    dataIndex: 'absFlag',
    width: 100,
    render: (_, record) => visibleValue(record, record.absFlag),
  },
  {
    title: t('核销标识'),
    dataIndex: 'writeOffFlag',
    width: 100,
    render: (_, record) => visibleValue(record, record.writeOffFlag),
  },
  {
    title: t('归档恢复状态'),
    dataIndex: 'lastArchiveRestoreFlag',
    width: 130,
    render: (_, record) => record.lastArchiveRestoreFlag ? (
      <Tag color={archived(record) ? 'warning' : 'processing'}>
        {record.lastArchiveRestoreFlag}
      </Tag>
    ) : '-',
  },
];
