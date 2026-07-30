import { Space, Tag } from 'antd';
import React from 'react';
import {
  getRowChangeStatusMeta,
  ROW_CHANGE_STATUS_LEGEND,
} from './labels';

/** 决策表行变更状态 Tag。 */
export const RowChangeStatusTag: React.FC<{ statusCode?: string | null }> = ({
  statusCode,
}) => {
  const meta = getRowChangeStatusMeta(statusCode);
  if (!meta) return null;
  return <Tag color={meta.tagColor}>{meta.label}</Tag>;
};

/** 顶部图例：与行内 Tag 一致。 */
export const RowChangeStatusLegend: React.FC<{ extra?: React.ReactNode }> = ({
  extra,
}) => (
  <div
    style={{
      marginBottom: 8,
      display: 'flex',
      flexWrap: 'wrap',
      alignItems: 'center',
      gap: 8,
      fontSize: 13,
      color: '#666',
    }}
  >
    <span>变更状态：</span>
    <Space size={4} wrap>
      {ROW_CHANGE_STATUS_LEGEND.map((code) => {
        const meta = getRowChangeStatusMeta(code)!;
        return (
          <Tag key={code} color={meta.tagColor}>
            {meta.label}
          </Tag>
        );
      })}
    </Space>
    {extra}
  </div>
);
