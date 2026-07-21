import type {
  TaskQueryOperator,
  TaskQueryRow,
} from './types';
import type { ProColumns } from '@ant-design/pro-components';
import { Button, Tag } from 'antd';
import dayjs from 'dayjs';
import type { TFunction } from 'i18next';
import React from 'react';

export type TaskQueryFieldConfig = {
  name: string;
  operatorName?: string;
  label: string;
  type: 'text' | 'integer' | 'money' | 'select';
  optionGroup?: string;
  operators?: TaskQueryOperator[];
  defaultOperator?: TaskQueryOperator;
  advanced?: boolean;
};

export const textOperators: TaskQueryOperator[] = ['=', 'like', 'in'];
export const compareOperators: TaskQueryOperator[] = ['=', '<=', '>='];

export const taskQueryFields: TaskQueryFieldConfig[] = [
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
    label: '借款人',
    type: 'text',
    operators: ['=', 'like'],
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
    name: 'taskCategoryId',
    label: '任务队列',
    type: 'select',
    optionGroup: 'taskCategories',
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
    label: '客户身份证',
    type: 'text',
    operators: ['='],
    defaultOperator: '=',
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
    name: 'requestStatusCde',
    label: '合同状态',
    type: 'select',
    optionGroup: 'requestStatusCde',
  },
  {
    name: 'etStatus',
    label: 'ET状态',
    type: 'select',
    optionGroup: 'etStatuses',
    advanced: true,
  },
  {
    name: 'restructureStatus',
    label: '展期状态',
    type: 'select',
    optionGroup: 'restructureStatuses',
    advanced: true,
  },
  {
    name: 'ptpResult',
    label: 'PTP标识',
    type: 'select',
    optionGroup: 'ptpResults',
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
    name: 'rentalTerms',
    operatorName: 'rentalTermsOperator',
    label: '贷款期数',
    type: 'integer',
    operators: compareOperators,
    defaultOperator: '=',
    advanced: true,
  },
  {
    name: 'paymentDD',
    operatorName: 'paymentDDOperator',
    label: '还款日',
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
    operators: compareOperators,
    defaultOperator: '>=',
  },
  {
    name: 'overdueDD1',
    operatorName: 'overdueDD1Operator',
    label: '逾期天数2',
    type: 'integer',
    operators: compareOperators,
    defaultOperator: '<=',
    advanced: true,
  },
  {
    name: 'regionCde',
    label: '区域代码',
    type: 'select',
    optionGroup: 'regions',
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
    name: 'signJurisdictionFlag',
    label: '是否已签署变更管辖权协议',
    type: 'select',
    optionGroup: 'yesOrNo',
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
    name: 'occupationDsc',
    operatorName: 'occupationDscOperator',
    label: '职业类型',
    type: 'text',
    operators: ['=', 'like'],
    defaultOperator: '=',
    advanced: true,
  },

  {
    name: 'financedAmt',
    operatorName: 'financedAmtOperator',
    label: '贷款金额',
    type: 'money',
    operators: compareOperators,
    defaultOperator: '>=',
    advanced: true,
  },
];

export const initialOperatorValues = Object.fromEntries(
  taskQueryFields
    .filter((field) => field.operatorName)
    .map((field) => [field.operatorName, field.defaultOperator ?? '=']),
);

const DATE_TIME_FORMAT = 'YYYY-MM-DD HH:mm:ss';

const statusMap: Record<string, string> = {
  '0300': '待处理',
  '0410': '已处理',
  '0420': '处理中',
  '0500': '已关闭',
};

const statusColorMap: Record<string, string> = {
  '0300': 'default',
  '0410': 'success',
  '0420': 'processing',
  '0500': 'warning',
};

const formatAmount = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toLocaleString('zh-CN') : value;
};

const formatDateTime = (value?: string | null) => {
  if (!value) {
    return '-';
  }
  const parsed = dayjs(value);
  return parsed.isValid() ? parsed.format(DATE_TIME_FORMAT) : value;
};

const formatPtpResult = (t: TFunction, value?: string | null) => {
  if (!value) {
    return '-';
  }
  const translated = t(value);
  return translated === value ? value : translated;
};


export const buildTaskQueryColumns = (
  t: TFunction,
  onView: (record: TaskQueryRow) => void,
): ProColumns<TaskQueryRow>[] => [
  {
    title: t('操作'),
    valueType: 'option',
    width: 80,
    fixed: 'left',
    render: (_, record) => (
      <Button type="link" onClick={() => onView(record)}>
        {t('处理')}
      </Button>
    ),
  },
  {
    title: t('借款人'),
    dataIndex: 'businessPartnerName',
    width: 120,
    sorter: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('合同号'),
    dataIndex: 'contractNo',
    width: 140,
    sorter: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('省份'),
    dataIndex: 'stateNme',
    width: 110,
    sorter: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('城市'),
    dataIndex: 'cityNme',
    width: 110,
    sorter: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('逾期天数'),
    dataIndex: 'overdueDD',
    width: 100,
    sorter: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('贷款金额'),
    dataIndex: 'financedAmt',
    width: 120,
    sorter: true,
    renderText: (value?: string | null) => formatAmount(value),
  },
  {
    title: t('未偿本金'),
    dataIndex: 'odPricipalAmt',
    width: 120,
    sorter: true,
    renderText: (value?: string | null) => formatAmount(value),
  },
  {
    title: t('剩余金额'),
    dataIndex: 'residueTotalAmt',
    width: 120,
    sorter: true,
    renderText: (value?: string | null) => formatAmount(value),
  },
  {
    title: t('车型'),
    dataIndex: 'assetModelDsc',
    width: 160,
    ellipsis: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('首付比例'),
    dataIndex: 'cashDepositPct',
    width: 100,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('职业类型'),
    dataIndex: 'occupationDsc',
    width: 120,
    ellipsis: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('经销商'),
    dataIndex: 'dealerNme',
    width: 160,
    sorter: true,
    ellipsis: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('产品'),
    dataIndex: 'financialProductNme',
    width: 160,
    ellipsis: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('约会时间'),
    dataIndex: 'appointDate',
    width: 170,
    sorter: true,
    renderText: (value?: string | null) => formatDateTime(value),
  },
  {
    title: t('PTP标识'),
    dataIndex: 'ptpResult',
    width: 120,
    render: (_, record) => formatPtpResult(t, record.ptpResult),
  },
  {
    title: t('最近行动代码'),
    dataIndex: 'lastCollectionCode',
    width: 140,
    ellipsis: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('最近行动时间'),
    dataIndex: 'lastCollectionTime',
    width: 170,
    sorter: true,
    renderText: (value?: string | null) => formatDateTime(value),
  },
  {
    title: t('任务队列名称'),
    dataIndex: 'taskCategoryName',
    width: 170,
    sorter: true,
    ellipsis: true,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('任务状态'),
    dataIndex: 'status',
    width: 110,
    render: (_, record) => {
      if (!record.status) {
        return '-';
      }
      const label = statusMap[record.status] ?? record.status;
      return <Tag color={statusColorMap[record.status] ?? 'default'}>{t(label)}</Tag>;
    },
  },
  {
    title: t('收车状态'),
    dataIndex: 'repossStatus',
    width: 110,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('外包标识'),
    dataIndex: 'outsourceFlag',
    width: 100,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('ABS标识'),
    dataIndex: 'absFlag',
    width: 100,
    renderText: (value?: string | null) => value || '-',
  },
  {
    title: t('核销标识'),
    dataIndex: 'writeOffFlag',
    width: 120,
    renderText: (value?: string | null) => value || '-',
  },
];
