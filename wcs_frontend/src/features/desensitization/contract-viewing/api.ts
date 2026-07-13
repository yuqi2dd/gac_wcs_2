import { getApi, postApi } from '@/shared/http';
import type {
  ApplyResponse,
  ApprovalStatusResponse,
  BatchDesensitizationResponse,
  EnabledResponse,
  StartViewingResponse,
  WhiteListResponse,
} from './types';

/** 查询当前用户是否位于脱敏白名单。 */
export const getDesensitizationWhiteList = () =>
  getApi<WhiteListResponse>('/desensitization/auth/whitelist');

/** 查询脱敏审批总开关。 */
export const getDesensitizationEnabled = () =>
  getApi<EnabledResponse>('/desensitization/auth/enabled');

/** 查询指定合同的脱敏审批状态。 */
export const getContractApprovalStatus = (contractNo: string) =>
  getApi<ApprovalStatusResponse>('/desensitization/auth/approval-status', {
    params: { contractNo },
  });

/** 提交单合同脱敏申请。 */
export const applyContractDesensitization = (contractNo: string) =>
  postApi<ApplyResponse>('/desensitization/auth/apply', { contractNo });

/** 开始一次合同敏感信息查看。 */
export const startContractViewing = (contractNo: string) =>
  postApi<StartViewingResponse>('/desensitization/auth/start-viewing', {
    contractNo,
  });

/** 批量提交脱敏申请。 */
export const batchApplyDesensitization = (contractNos: string[]) =>
  postApi<BatchDesensitizationResponse>('/desensitization/auth/batch-apply', {
    contractNos,
  });
