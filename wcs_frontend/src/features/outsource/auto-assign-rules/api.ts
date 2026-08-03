import { deleteApi, getApi, postApi, putApi } from '@/shared/http';
import type {
  AutoAssignOcaCreateRequest,
  AutoAssignOcaDto,
  AutoAssignOcaPreAddResponse,
  AutoAssignOcaUpdateRequest,
  AutoAssignRuleDto,
  AutoAssignRuleOptionsResponse,
  AutoAssignRuleSaveRequest,
  OverlapCheckResponse,
} from './types';

const BASE = '/outsource/auto-assign-rules';

/** 查询全部自动派案规则。 */
export const queryAutoAssignRules = () =>
  postApi<AutoAssignRuleDto[]>(`${BASE}/query`);

/** 加载规则表单下拉选项。 */
export const getAutoAssignRuleOptions = () =>
  getApi<AutoAssignRuleOptionsResponse>(`${BASE}/options`);

/** 检查逾期区间是否与已启用规则重叠。 */
export const checkOverdueOverlap = (payload: {
  overdueDdStart: number;
  overdueDdEnd: number;
  id?: string;
}) => postApi<OverlapCheckResponse>(`${BASE}/check-overdue-overlap`, payload);

/** 新增规则。 */
export const createAutoAssignRule = (payload: AutoAssignRuleSaveRequest) =>
  postApi<void>(`${BASE}/create`, payload);

/** 更新规则。 */
export const updateAutoAssignRule = (
  id: string,
  payload: AutoAssignRuleSaveRequest,
) => putApi<void>(`${BASE}/update/${encodeURIComponent(id)}`, payload);

/** 删除规则及其 OCA 明细。 */
export const deleteAutoAssignRule = (id: string) =>
  deleteApi<void>(`${BASE}/delete/${encodeURIComponent(id)}`);

/** 查询规则下 OCA 明细。 */
export const queryAutoAssignOcas = (ruleId: string) =>
  getApi<AutoAssignOcaDto[]>(
    `${BASE}/${encodeURIComponent(ruleId)}/oca/query`,
  );

/** OCA 新增预处理：可配置的外包公司岗位。 */
export const getAutoAssignOcaPreAdd = (ruleId: string) =>
  getApi<AutoAssignOcaPreAddResponse>(
    `${BASE}/${encodeURIComponent(ruleId)}/oca/preadd`,
  );

/** 新增 OCA 明细。 */
export const createAutoAssignOca = (
  ruleId: string,
  payload: AutoAssignOcaCreateRequest,
) =>
  postApi<void>(
    `${BASE}/${encodeURIComponent(ruleId)}/oca/create`,
    payload,
  );

/** 更新 OCA 权重。 */
export const updateAutoAssignOca = (
  ruleId: string,
  payload: AutoAssignOcaUpdateRequest,
) =>
  putApi<void>(`${BASE}/${encodeURIComponent(ruleId)}/oca/update`, payload);

/** 删除 OCA 明细。 */
export const deleteAutoAssignOca = (
  ruleId: string,
  agentId: string,
  positionId: string,
) =>
  deleteApi<void>(`${BASE}/${encodeURIComponent(ruleId)}/oca/delete`, {
    params: { agentId, positionId },
  });
