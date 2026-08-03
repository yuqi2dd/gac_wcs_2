import { getApi, postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type {
  CaseQuitFilters,
  CaseQuitInitResponse,
  CaseQuitQuitRequest,
  CaseQuitQuitResult,
  CaseQuitRecord,
} from './types';

/** 加载手工退案页初始化选项与当前用户岗位 */
export const getCaseQuitInit = () =>
  getApi<CaseQuitInitResponse>('/outsource/case-quit/init');

/** 分页查询可退案外包案件 */
export const queryCaseQuitList = (payload: SearchPayload<CaseQuitFilters>) =>
  postApi<PageInfo<CaseQuitRecord>>('/outsource/case-quit/query', payload);

/** 对本页勾选或全部筛选结果执行退案 */
export const submitCaseQuit = (payload: CaseQuitQuitRequest) =>
  postApi<CaseQuitQuitResult>('/outsource/case-quit/quit', payload);
