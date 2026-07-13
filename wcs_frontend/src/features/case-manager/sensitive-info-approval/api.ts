import { type PageInfo, postApi, type SearchPayload } from '@/shared/http';
import type {
  SensitiveInfoApprovalDecisionRequest,
  SensitiveInfoApprovalDecisionResult,
  SensitiveInfoApprovalHistoryFilters,
  SensitiveInfoApprovalPendingFilters,
  SensitiveInfoApprovalRecord,
} from './types';

/**
 * 查询待审批的敏感信息申请列表。
 */
export const queryPendingSensitiveInfoApprovals = (
  payload: SearchPayload<SensitiveInfoApprovalPendingFilters>,
) =>
  postApi<PageInfo<SensitiveInfoApprovalRecord>>(
    '/case-manager/sensitive-info-approval/pending/query',
    payload,
  );

/**
 * 查询已经完成处理的敏感信息审批历史。
 */
export const querySensitiveInfoApprovalHistory = (
  payload: SearchPayload<SensitiveInfoApprovalHistoryFilters>,
) =>
  postApi<PageInfo<SensitiveInfoApprovalRecord>>(
    '/case-manager/sensitive-info-approval/history/query',
    payload,
  );

/**
 * 提交通过或拒绝动作，单笔和批量审批共用。
 */
export const submitSensitiveInfoApproval = (
  payload: SensitiveInfoApprovalDecisionRequest,
) =>
  postApi<SensitiveInfoApprovalDecisionResult>(
    '/case-manager/sensitive-info-approval/approve',
    payload,
  );
