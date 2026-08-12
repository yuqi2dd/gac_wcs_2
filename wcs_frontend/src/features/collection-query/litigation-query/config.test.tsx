import { fireEvent, render, screen } from '@testing-library/react';
import type { TFunction } from 'i18next';
import React from 'react';
import { describe, expect, it, vi } from 'vitest';
import {
  buildLitigationQueryColumns,
  initialOperatorValues,
} from './config';
import type { LitigationQueryRow } from './types';

const t = ((value: string) => value) as unknown as TFunction;

describe('litigation-query config', () => {
  it('keeps legacy operator defaults', () => {
    expect(initialOperatorValues).toMatchObject({
      businessPartnerNameOperator: '=',
      courtNameOperator: '=',
      lawsuitSnOperator: '=',
      agentNameOperator: 'like',
    });
  });

  it('masks business partner name in list columns', () => {
    const columns = buildLitigationQueryColumns(t, vi.fn());
    const nameColumn = columns.find(
      (column) => column.dataIndex === 'businessPartnerName',
    );

    expect(
      nameColumn?.render?.(
        '张三',
        { caseId: '1', businessPartnerName: '张三' } as LitigationQueryRow,
        0,
        {} as never,
      ),
    ).toBe('张*');
  });

  it('triggers view callback from operation column', () => {
    const onView = vi.fn();
    const columns = buildLitigationQueryColumns(t, onView);
    const actionColumn = columns[0];
    const record = { caseId: 'CASE-1', contractNo: 'CN001' } as LitigationQueryRow;
    render(actionColumn?.render?.('', record, 0, {} as never) as React.ReactElement);
    fireEvent.click(screen.getByText('查看'));
    expect(onView).toHaveBeenCalledWith(record);
  });
});
