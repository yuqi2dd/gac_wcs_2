import { getApi, postApi } from '@/shared/http';
import type {
  CaseInfoDetail,
  CaseInfoRuntimeParams,
  CaseInfoVirtualAccount,
} from './types';

export const getCaseInfoDetail = (params: CaseInfoRuntimeParams) =>
  getApi<CaseInfoDetail>('/wcs/tab-page/case-info/detail', {
    params: {
      caseId: params.caseId,
      ...(params.taskId ? { taskId: params.taskId } : {}),
      ...(params.taskCategoryId ? { taskCategoryId: params.taskCategoryId } : {}),
      ...(params.contractNo ? { contractNo: params.contractNo } : {}),
      ...(params.isCaseView ? { isCaseView: params.isCaseView } : {}),
    },
  });

export const saveCaseInfoTelMemo = (payload: {
  contractId: string;
  telNbr: string;
  memo?: string;
}) => postApi<void>('/wcs/tab-page/case-info/tel-memo', payload);

export const getCaseInfoVirtualAccount = (caseId: string) =>
  getApi<CaseInfoVirtualAccount>('/wcs/tab-page/case-info/virtual-account', {
    params: { caseId },
  });
