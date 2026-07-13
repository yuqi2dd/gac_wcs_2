import { act, renderHook, waitFor } from '@testing-library/react';
import type { TFunction } from 'i18next';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { useContractDesensitization } from './controller';

const {
  messageSuccess,
  messageError,
  getDesensitizationEnabled,
  getDesensitizationWhiteList,
  getContractApprovalStatus,
  applyContractDesensitization,
  startContractViewing,
} = vi.hoisted(() => ({
  messageSuccess: vi.fn(),
  messageError: vi.fn(),
  getDesensitizationEnabled: vi.fn(),
  getDesensitizationWhiteList: vi.fn(),
  getContractApprovalStatus: vi.fn(),
  applyContractDesensitization: vi.fn(),
  startContractViewing: vi.fn(),
}));

vi.mock('antd', () => ({
  App: {
    useApp: () => ({
      message: {
        success: messageSuccess,
        error: messageError,
      },
    }),
  },
}));

vi.mock('./api', () => ({
  getDesensitizationEnabled,
  getDesensitizationWhiteList,
  getContractApprovalStatus,
  applyContractDesensitization,
  startContractViewing,
}));

const t = ((value: string) => value) as unknown as TFunction;

describe('useContractDesensitization', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.useRealTimers();
  });

  it('stays unavailable when contract number is missing', async () => {
    const { result } = renderHook(() => useContractDesensitization(undefined, t));

    await waitFor(() => {
      expect(result.current.mode).toBe('unavailable');
    });
    expect(getDesensitizationEnabled).not.toHaveBeenCalled();
  });

  it('switches to direct mode when approval is globally closed', async () => {
    getDesensitizationEnabled.mockResolvedValue({ open: false, result: 'CLOSED' });
    getDesensitizationWhiteList.mockResolvedValue({ whiteList: false, result: 'N' });

    const { result } = renderHook(() => useContractDesensitization('CN001', t));

    await waitFor(() => {
      expect(result.current.mode).toBe('direct');
      expect(result.current.revealSensitive).toBe(true);
    });
  });

  it('switches to direct mode when current user is whitelisted', async () => {
    getDesensitizationEnabled.mockResolvedValue({ open: true, result: 'OPEN' });
    getDesensitizationWhiteList.mockResolvedValue({ whiteList: true, result: 'Y' });

    const { result } = renderHook(() => useContractDesensitization('CN001', t));

    await waitFor(() => {
      expect(result.current.mode).toBe('direct');
      expect(result.current.revealSensitive).toBe(true);
    });
  });

  it('keeps fields masked while approval is pending', async () => {
    getDesensitizationEnabled.mockResolvedValue({ open: true, result: 'OPEN' });
    getDesensitizationWhiteList.mockResolvedValue({ whiteList: false, result: 'N' });
    getContractApprovalStatus.mockResolvedValue({
      status: 'PENDING',
      result: 'PENDING',
    });

    const { result } = renderHook(() => useContractDesensitization('CN001', t));

    await waitFor(() => {
      expect(result.current.mode).toBe('pending');
      expect(result.current.revealSensitive).toBe(false);
    });
  });

  it('maps rejected and apply_failed back to masked apply mode', async () => {
    getDesensitizationEnabled.mockResolvedValue({ open: true, result: 'OPEN' });
    getDesensitizationWhiteList.mockResolvedValue({ whiteList: false, result: 'N' });

    for (const status of ['REJECTED', 'APPLY_FAILED']) {
      getContractApprovalStatus.mockResolvedValueOnce({
        status,
        result: status,
      });

      const { result, unmount } = renderHook(() =>
        useContractDesensitization(`CN-${status}`, t),
      );

      await waitFor(() => {
        expect(result.current.mode).toBe('apply');
        expect(result.current.revealSensitive).toBe(false);
        expect(result.current.approvalStatus?.status).toBe(status);
      });

      unmount();
    }
  });

  it('counts down viewing state and falls back to approved after expiry', async () => {
    vi.useFakeTimers();
    getDesensitizationEnabled.mockResolvedValue({ open: true, result: 'OPEN' });
    getDesensitizationWhiteList.mockResolvedValue({ whiteList: false, result: 'N' });
    getContractApprovalStatus.mockResolvedValue({
      status: 'APPROVED_VIEWING',
      result: 'APPROVED_VIEWING',
      remainingSeconds: 2,
    });

    const { result } = renderHook(() => useContractDesensitization('CN001', t));

    await act(async () => {
      await Promise.resolve();
      await Promise.resolve();
    });
    expect(result.current.mode).toBe('viewing');
    expect(result.current.revealSensitive).toBe(true);

    await act(async () => {
      vi.advanceTimersByTime(2000);
      await Promise.resolve();
    });

    expect(result.current.mode).toBe('approved');
    expect(result.current.revealSensitive).toBe(false);
    expect(result.current.approvalStatus?.status).toBe('APPROVED_EXPIRED');
  });

  it('starts viewing after approval and refreshes the viewing state', async () => {
    getDesensitizationEnabled.mockResolvedValue({ open: true, result: 'OPEN' });
    getDesensitizationWhiteList.mockResolvedValue({ whiteList: false, result: 'N' });
    getContractApprovalStatus
      .mockResolvedValueOnce({
        status: 'APPROVED_NOT_STARTED',
        result: 'APPROVED_NOT_STARTED',
      })
      .mockResolvedValueOnce({
        status: 'APPROVED_VIEWING',
        result: 'APPROVED_VIEWING',
        remainingSeconds: 120,
      });
    startContractViewing.mockResolvedValue({ success: true, result: 'OK' });

    const { result } = renderHook(() => useContractDesensitization('CN001', t));

    await waitFor(() => {
      expect(result.current.mode).toBe('approved');
    });

    await act(async () => {
      await result.current.runPrimaryAction();
    });

    await waitFor(() => {
      expect(startContractViewing).toHaveBeenCalledWith('CN001');
      expect(result.current.mode).toBe('viewing');
      expect(result.current.revealSensitive).toBe(true);
    });
    expect(messageSuccess).toHaveBeenCalledWith('已开始本次敏感信息查看');
  });

  it('does not show success when start viewing still refreshes to expired state', async () => {
    getDesensitizationEnabled.mockResolvedValue({ open: true, result: 'OPEN' });
    getDesensitizationWhiteList.mockResolvedValue({ whiteList: false, result: 'N' });
    getContractApprovalStatus
      .mockResolvedValueOnce({
        status: 'APPROVED_EXPIRED',
        result: 'APPROVED_EXPIRED',
      })
      .mockResolvedValueOnce({
        status: 'APPROVED_EXPIRED',
        result: 'APPROVED_EXPIRED',
      });
    startContractViewing.mockResolvedValue({ success: true, result: 'OK' });

    const { result } = renderHook(() => useContractDesensitization('CN001', t));

    await waitFor(() => {
      expect(result.current.mode).toBe('approved');
    });

    await act(async () => {
      await result.current.runPrimaryAction();
    });

    expect(messageSuccess).not.toHaveBeenCalledWith('已开始本次敏感信息查看');
    expect(messageError).toHaveBeenCalledWith('开始查看失败');
    expect(result.current.approvalStatus?.status).toBe('APPROVED_EXPIRED');
  });

  it('submits a fresh apply request and stays masked until approval', async () => {
    getDesensitizationEnabled.mockResolvedValue({ open: true, result: 'OPEN' });
    getDesensitizationWhiteList.mockResolvedValue({ whiteList: false, result: 'N' });
    getContractApprovalStatus
      .mockResolvedValueOnce({
        status: 'NONE',
        result: 'NONE',
      })
      .mockResolvedValueOnce({
        status: 'PENDING',
        result: 'PENDING',
      });
    applyContractDesensitization.mockResolvedValue({
      success: true,
      result: 'OK',
      message: null,
    });

    const { result } = renderHook(() => useContractDesensitization('CN001', t));

    await waitFor(() => {
      expect(result.current.mode).toBe('apply');
    });

    await act(async () => {
      await result.current.runPrimaryAction();
    });

    await waitFor(() => {
      expect(applyContractDesensitization).toHaveBeenCalledWith('CN001');
      expect(result.current.mode).toBe('pending');
      expect(result.current.revealSensitive).toBe(false);
    });
    expect(messageSuccess).toHaveBeenCalledWith('脱敏申请已提交，等待审批');
  });
});
