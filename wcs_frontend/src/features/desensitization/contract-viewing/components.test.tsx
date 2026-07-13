import { render, screen } from '@testing-library/react';
import React from 'react';
import { describe, expect, it, vi } from 'vitest';
import {
  ContractDesensitizationActionButton,
  ContractDesensitizationCountdownTag,
  ContractDesensitizationStatusAlert,
} from './components';
import type { ContractDesensitizationState } from './types';

vi.mock('react-i18next', () => ({
  useTranslation: () => ({
    t: (value: string, params?: Record<string, unknown>) =>
      value.replace('{{seconds}}', String(params?.seconds ?? '')),
  }),
}));

const buildState = (
  overrides: Partial<ContractDesensitizationState> = {},
): ContractDesensitizationState => ({
  contractNo: 'CN001',
  loading: false,
  actionLoading: false,
  revealSensitive: false,
  mode: 'apply',
  remainingSeconds: undefined,
  approvalStatus: undefined,
  refresh: vi.fn().mockResolvedValue(undefined),
  runPrimaryAction: vi.fn().mockResolvedValue(undefined),
  ...overrides,
});

describe('contract-viewing components', () => {
  it('shows missing contract warning when contract number is unavailable', () => {
    render(
      <ContractDesensitizationStatusAlert
        state={buildState({ contractNo: undefined, mode: 'unavailable' })}
      />,
    );

    expect(screen.getByText('当前详情缺少合同号')).toBeInTheDocument();
  });

  it('renders pending action button as disabled', () => {
    render(
      <ContractDesensitizationActionButton
        state={buildState({ mode: 'pending' })}
      />,
    );

    expect(screen.getByRole('button', { name: /待审批/ })).toBeDisabled();
  });

  it('renders start viewing action for approved state', () => {
    render(
      <ContractDesensitizationActionButton
        state={buildState({ mode: 'approved' })}
      />,
    );

    expect(screen.getByRole('button', { name: /开始查看/ })).toBeEnabled();
  });

  it('renders countdown tag only while viewing', () => {
    const { rerender } = render(
      <ContractDesensitizationCountdownTag
        state={buildState({ mode: 'viewing', remainingSeconds: 30 })}
      />,
    );

    expect(screen.getByText('剩余 30 秒')).toBeInTheDocument();

    rerender(
      <ContractDesensitizationCountdownTag
        state={buildState({ mode: 'apply' })}
      />,
    );

    expect(screen.queryByText('剩余 30 秒')).not.toBeInTheDocument();
  });
});
