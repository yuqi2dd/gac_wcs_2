import { getApi, postApi } from '@/shared/http';
import type {
  CaseDeferApplyRequest,
  CaseDeferApplyResponse,
  CaseDeferCheckResponse,
  CaseDeferOptionsResponse,
  CaseDeferPreApplyResponse,
  CaseDeferQueryRequest,
  CaseDeferQueryResponse,
  CaseDeferSelectionRequest,
} from './types';

/** 加载外包延案查询页选项与当前用户上下文。 */
export const getCaseDeferOptions = () =>
  getApi<CaseDeferOptionsResponse>('/outsource/case-defer/options');

/** 分页查询可延案外包案件。 */
export const queryCaseDefer = (payload: CaseDeferQueryRequest) =>
  postApi<CaseDeferQueryResponse>('/outsource/case-defer/query', payload);

/** 延案申请前校验合同有效期与选择完整性。 */
export const checkCaseDefer = (payload: CaseDeferSelectionRequest) =>
  postApi<CaseDeferCheckResponse>('/outsource/case-defer/check', payload);

/** 打开申请弹窗，获取复核人候选。 */
export const preApplyCaseDefer = (payload: CaseDeferSelectionRequest) =>
  postApi<CaseDeferPreApplyResponse>('/outsource/case-defer/pre-apply', payload);

/** 提交延案审批申请。 */
export const applyCaseDefer = (payload: CaseDeferApplyRequest) =>
  postApi<CaseDeferApplyResponse>('/outsource/case-defer/apply', payload);
