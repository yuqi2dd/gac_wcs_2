import {
  applyContractDesensitization,
  getContractApprovalStatus,
  getDesensitizationEnabled,
  getDesensitizationWhiteList,
  startContractViewing,
} from './api';
import type {
  ApprovalStatusResponse,
  ContractDesensitizationState,
  DesensitizationMode,
} from './types';
import { App } from 'antd';
import React, { useContext, useEffect, useMemo, useState } from 'react';
import type { TFunction } from 'i18next';

const noopAsync = async () => {};

const defaultState: ContractDesensitizationState = {
  contractNo: undefined,
  loading: false,
  actionLoading: false,
  revealSensitive: false,
  mode: 'unavailable',
  remainingSeconds: undefined,
  approvalStatus: undefined,
  refresh: noopAsync,
  runPrimaryAction: noopAsync,
};

export const ContractDesensitizationContext =
  React.createContext<ContractDesensitizationState>(defaultState);

export const useContractDesensitizationContext = () =>
  useContext(ContractDesensitizationContext);

/**
 * 统一维护合同维度的脱敏授权状态。
 * 详情页容器调用一次即可，让多个页签共享白名单、审批状态、开始查看和倒计时结果。
 */
export const useContractDesensitization = (
  contractNo: string | null | undefined,
  t: TFunction,
) => {
  const { message } = App.useApp();
  const normalizedContractNo = useMemo(
    () => contractNo?.trim() || undefined,
    [contractNo],
  );
  const [loading, setLoading] = useState(false);
  const [actionLoading, setActionLoading] = useState(false);
  const [approvalStatus, setApprovalStatus] = useState<ApprovalStatusResponse>();
  const [revealSensitive, setRevealSensitive] = useState(false);
  const [mode, setMode] = useState<DesensitizationMode>('unavailable');
  const [remainingSeconds, setRemainingSeconds] = useState<number>();

  const refreshApprovalStatus = async (nextContractNo: string) => {
    const status = await getContractApprovalStatus(nextContractNo);
    setApprovalStatus(status);
    if (status.status === 'APPROVED_VIEWING') {
      setRevealSensitive(true);
      setMode('viewing');
      setRemainingSeconds(status.remainingSeconds ?? undefined);
      return status;
    }

    setRevealSensitive(false);
    setRemainingSeconds(undefined);
    if (status.status === 'PENDING') {
      setMode('pending');
    } else if (status.status.startsWith('APPROVED')) {
      setMode('approved');
    } else {
      setMode('apply');
    }
    return status;
  };

  const refresh = async () => {
    if (!normalizedContractNo) {
      setApprovalStatus(undefined);
      setRevealSensitive(false);
      setMode('unavailable');
      setRemainingSeconds(undefined);
      return;
    }

    setLoading(true);
    try {
      // 审批关闭或命中白名单时，详情页直接展示敏感字段，不再查询审批流状态。
      const [enabled, whiteList] = await Promise.all([
        getDesensitizationEnabled(),
        getDesensitizationWhiteList(),
      ]);
      if (!enabled.open || whiteList.whiteList) {
        setApprovalStatus(undefined);
        setRevealSensitive(true);
        setMode('direct');
        setRemainingSeconds(undefined);
        return;
      }

      await refreshApprovalStatus(normalizedContractNo);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void refresh();
  }, [normalizedContractNo]);

  useEffect(() => {
    if (mode !== 'viewing' || !remainingSeconds) {
      return;
    }

    const timer = window.setInterval(() => {
      setRemainingSeconds((current) => {
        if (!current || current <= 1) {
          window.clearInterval(timer);
          // 查看时段到期后恢复遮罩，但保留“已审批可再次开始查看”的状态。
          setRevealSensitive(false);
          setMode('approved');
          setApprovalStatus((previous) =>
            previous
              ? {
                  ...previous,
                  status: 'APPROVED_EXPIRED',
                  result: 'APPROVED_EXPIRED',
                  remainingSeconds: undefined,
                }
              : previous,
          );
          return undefined;
        }
        return current - 1;
      });
    }, 1000);

    return () => window.clearInterval(timer);
  }, [mode, remainingSeconds]);

  const runPrimaryAction = async () => {
    if (!normalizedContractNo || mode === 'unavailable' || mode === 'pending') {
      return;
    }

    setActionLoading(true);
    try {
      if (mode === 'approved') {
        const response = await startContractViewing(normalizedContractNo);
        if (!response.success) {
          throw new Error(t('开始查看失败'));
        }
        const latestStatus = await refreshApprovalStatus(normalizedContractNo);
        if (latestStatus.status !== 'APPROVED_VIEWING') {
          throw new Error(t('开始查看失败'));
        }
        message.success(t('已开始本次敏感信息查看'));
        return;
      }

      if (mode === 'apply') {
        // 申请成功后仍保持遮罩，等待审批状态刷新后再决定是否允许开始查看。
        const response = await applyContractDesensitization(normalizedContractNo);
        if (!response.success) {
          throw new Error(response.message || t('脱敏申请失败'));
        }
        message.success(t('脱敏申请已提交，等待审批'));
        await refreshApprovalStatus(normalizedContractNo);
      }
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('脱敏申请失败'));
    } finally {
      setActionLoading(false);
    }
  };

  return {
    contractNo: normalizedContractNo,
    loading,
    actionLoading,
    revealSensitive,
    mode,
    remainingSeconds,
    approvalStatus,
    refresh,
    runPrimaryAction,
  } satisfies ContractDesensitizationState;
};
