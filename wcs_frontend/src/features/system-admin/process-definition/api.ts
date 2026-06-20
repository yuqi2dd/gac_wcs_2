import { getApi, putApi } from '@/shared/http';
import type {
  ProcessDefinitionRecord,
  UpdateNodePrivilegePayload,
} from './types';

export const getProcessDefinitions = () =>
  getApi<ProcessDefinitionRecord[]>('/process-definition/list');

export const updateNodePrivilege = (
  nodeDefKey: string,
  payload: UpdateNodePrivilegePayload,
) =>
  putApi<void>(
    `/process-definition/nodes/${encodeURIComponent(nodeDefKey)}/privilege`,
    payload,
  );
