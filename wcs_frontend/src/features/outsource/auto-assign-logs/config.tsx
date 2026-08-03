import type { ProColumns } from '@ant-design/pro-components';
import type { TFunction } from 'i18next';
import React from 'react';
import type { AutoAssignLogRow } from './types';

/** 列表页外包类型映射（与旧 JSP 展示一致） */
export const PLAC_TYPE_LABELS: Record<string, string> = {
  O: '逾期外包',
  A: '全额外包',
  C: '部分外包',
};

/** 是否成功选项 */
export const SUCCESS_OPTIONS = [
  { label: '成功', value: '1' },
  { label: '失败', value: '0' },
];

/**
 * 将外包类型码转为列表展示文案。
 * 未知码原样返回，避免掩盖脏数据。
 */
export const formatPlacType = (value?: string | null) => {
  if (!value) {
    return '--';
  }
  return PLAC_TYPE_LABELS[value] ?? value;
};

/**
 * 将是否成功码转为中文文案。
 */
export const formatSuccess = (value?: string | null) => {
  if (value === '1') {
    return '成功';
  }
  if (value === '0') {
    return '失败';
  }
  return value || '--';
};

/**
 * 金额千分位两位小数；空值显示占位。
 */
export const formatAmount = (value?: number | string | null) => {
  if (value === null || value === undefined || value === '') {
    return '--';
  }
  const num = Number(value);
  if (Number.isNaN(num)) {
    return String(value);
  }
  return num.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
};

/**
 * 构造结果列表列定义。
 * 长文本列使用 ellipsis，悬停由 ProTable 默认 tooltip 展示完整内容。
 */
export const buildAutoAssignLogColumns = (
  t: TFunction,
): ProColumns<AutoAssignLogRow>[] => [
  {
    title: t('委案日期'),
    dataIndex: 'assignDate',
    width: 170,
    search: false,
    renderText: (value) => value || '--',
  },
  {
    title: t('合同号'),
    dataIndex: 'contractNo',
    width: 140,
    search: false,
    renderText: (value) => value || '--',
  },
  {
    title: t('逾期天数'),
    dataIndex: 'overdueDd',
    width: 90,
    search: false,
    align: 'center',
    renderText: (value) =>
      value === null || value === undefined ? '--' : String(value),
  },
  {
    title: t('BR号'),
    dataIndex: 'proposalNbr',
    width: 120,
    search: false,
    renderText: (value) => value || '--',
  },
  {
    title: t('省份'),
    dataIndex: 'stateNme',
    width: 100,
    search: false,
    renderText: (value) => value || '--',
  },
  {
    title: t('外包类型'),
    dataIndex: 'placType',
    width: 110,
    search: false,
    renderText: (value) => t(formatPlacType(value as string | null)),
  },
  {
    title: t('外包金额'),
    dataIndex: 'placAmount',
    width: 120,
    search: false,
    align: 'right',
    renderText: (value) => formatAmount(value as number | string | null),
  },
  {
    title: t('岗位ID'),
    dataIndex: 'positionId',
    width: 110,
    search: false,
    renderText: (value) => value || '--',
  },
  {
    title: t('OCA公司名称'),
    dataIndex: 'agentName',
    width: 140,
    search: false,
    ellipsis: true,
    renderText: (value) => value || '--',
  },
  {
    title: t('手别'),
    dataIndex: 'hand',
    width: 80,
    search: false,
    renderText: (value) => value || '--',
  },
  {
    title: t('命中层级'),
    dataIndex: 'hitLevel',
    width: 90,
    search: false,
    align: 'center',
    renderText: (value) =>
      value === null || value === undefined ? '--' : String(value),
  },
  {
    title: t('命中描述'),
    dataIndex: 'remark',
    width: 180,
    search: false,
    ellipsis: true,
    renderText: (value) => value || '--',
  },
  {
    title: t('是否成功'),
    dataIndex: 'isSuccess',
    width: 90,
    search: false,
    align: 'center',
    render: (_, record) => {
      const label = formatSuccess(record.isSuccess);
      if (label === '成功') {
        return <span style={{ color: 'green' }}>{t('成功')}</span>;
      }
      if (label === '失败') {
        return <span style={{ color: 'red' }}>{t('失败')}</span>;
      }
      return label === '--' ? '--' : t(label, { defaultValue: label });
    },
  },
  {
    title: t('失败原因'),
    dataIndex: 'failReason',
    width: 140,
    search: false,
    ellipsis: true,
    renderText: (value) => value || '--',
  },
  {
    title: t('退案日期'),
    dataIndex: 'dueDate',
    width: 120,
    search: false,
    renderText: (value) => value || '--',
  },
  {
    title: t('派案人'),
    dataIndex: 'assignPerson',
    width: 110,
    search: false,
    renderText: (value) => value || '--',
  },
];
