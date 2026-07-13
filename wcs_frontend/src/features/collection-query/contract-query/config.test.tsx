import { fireEvent, render, screen } from '@testing-library/react';
import type { TFunction } from 'i18next';
import React from 'react';
import { describe, expect, it, vi } from 'vitest';
import {
  buildContractQueryColumns,
  initialOperatorValues,
} from './config';
import type { ContractQueryRow } from './types';

const t = ((value: string) => value) as unknown as TFunction;

describe('contract-query config', () => {
  it('keeps legacy operator defaults', () => {
    expect(initialOperatorValues).toMatchObject({
      contractNoOperator: '=',
      businessPartnerNameOperator: '=',
      phoneNbrOperator: '=',
      vehicleRegNbrOperator: '=',
      businessPartnerNbrOperator: '=',
      dealerNmeOperator: '=',
      proposalNbrOperator: '=',
    });
  });

  it('masks business partner name in list columns', () => {
    const columns = buildContractQueryColumns(t, vi.fn());
    const businessPartnerNameColumn = columns.find(
      (column) => column.dataIndex === 'businessPartnerName',
    );

    expect(
      businessPartnerNameColumn?.renderText?.('张三', {
        contractId: '1',
      } as ContractQueryRow, 0),
    ).toBe('张*');
  });

  it('triggers view callback from operation column', () => {
    const onView = vi.fn();
    const columns = buildContractQueryColumns(t, onView);
    const operationColumn = columns[0];
    const record: ContractQueryRow = {
      contractId: '1001',
      contractNo: 'CN001',
    };

    render(
      <>{operationColumn.render?.(undefined, record, 0, undefined, undefined)}</>,
    );

    fireEvent.click(screen.getByRole('button', { name: '查看' }));
    expect(onView).toHaveBeenCalledWith(record);
  });
});
