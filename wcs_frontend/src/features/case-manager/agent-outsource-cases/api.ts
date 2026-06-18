import type { CollectionTaskDetailDto, CollectionTaskNextTaskResponse } from '@/features/case-manager/collection-tasks/types';
import { getApi, postApi } from '@/shared/http';
import type {
  AgentOutsourceCaseInitResponse,
  AgentOutsourceCaseQueryRequest,
  AgentOutsourceCaseQueryResponse,
} from './types';

export const getAgentOutsourceCaseInit = () =>
  getApi<AgentOutsourceCaseInitResponse>('/wcs/case-manager/agent-outsource-cases/init');

export const queryAgentOutsourceCases = (payload: AgentOutsourceCaseQueryRequest) =>
  postApi<AgentOutsourceCaseQueryResponse>('/wcs/case-manager/agent-outsource-cases/query', payload);

export const getAgentOutsourceCaseDetail = (taskId: string, taskCategoryId?: string) =>
  getApi<CollectionTaskDetailDto>(
    `/wcs/case-manager/agent-outsource-cases/detail/${encodeURIComponent(taskId)}`,
    {
      params: {
        ...(taskCategoryId ? { taskCategoryId } : {}),
      },
    },
  );

export const getNextAgentOutsourceCase = (
  currentTaskId: string,
  payload: AgentOutsourceCaseQueryRequest,
) =>
  getApi<CollectionTaskNextTaskResponse>(
    '/wcs/case-manager/agent-outsource-cases/next-task',
    {
      params: {
        currentTaskId,
        ...(payload.taskCategoryId ? { taskCategoryId: payload.taskCategoryId } : {}),
        ...(payload.bpName ? { bpName: payload.bpName } : {}),
        ...(payload.contractNo ? { contractNo: payload.contractNo } : {}),
        ...(payload.createTime ? { createTime: payload.createTime } : {}),
        ...(payload.province ? { province: payload.province } : {}),
        ...(payload.city ? { city: payload.city } : {}),
        ...(payload.actionCode ? { actionCode: payload.actionCode } : {}),
        ...(payload.overdueDD1 ? { overdueDD1: payload.overdueDD1 } : {}),
        ...(payload.overdueDD2 ? { overdueDD2: payload.overdueDD2 } : {}),
        ...(payload.outstandingAmt1 ? { outstandingAmt1: payload.outstandingAmt1 } : {}),
        ...(payload.outstandingAmt2 ? { outstandingAmt2: payload.outstandingAmt2 } : {}),
        ...(payload.writeoffStatus ? { writeoffStatus: payload.writeoffStatus } : {}),
        ...(payload.repossStatus ? { repossStatus: payload.repossStatus } : {}),
        ...(payload.agentId ? { agentId: payload.agentId } : {}),
        ...(payload.absFlag ? { absFlag: payload.absFlag } : {}),
        ...(payload.firstOrderField ? { firstOrderField: payload.firstOrderField } : {}),
        ...(payload.firstSort ? { firstSort: payload.firstSort } : {}),
        ...(payload.secondOrderField ? { secondOrderField: payload.secondOrderField } : {}),
        ...(payload.secondSort ? { secondSort: payload.secondSort } : {}),
      },
    },
  );
