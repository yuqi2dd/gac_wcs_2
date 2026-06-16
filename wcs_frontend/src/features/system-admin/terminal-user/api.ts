import { getApi, postApi } from '@/shared/http';
import type {
  TerminalUserCheckAddResponse,
  TerminalUserCreatePayload,
  TerminalUserDeletePayload,
  TerminalUserDetail,
  TerminalUserPreAddResponse,
  TerminalUserQueryResponse,
  TerminalUserUpdatePayload,
} from './types';

export const queryTerminalUsers = (payload: {
  page?: number;
  size?: number;
  userId?: string;
  terminalId?: string;
  positionId?: string;
  isValid?: string;
}) =>
  getApi<TerminalUserQueryResponse>('/terminal-user/query', {
    params: payload,
  });

export const getTerminalUserPreAdd = () =>
  getApi<TerminalUserPreAddResponse>('/terminal-user/preadd');

export const getTerminalUserDetail = (id: string) =>
  getApi<TerminalUserDetail>('/terminal-user/preupdate', {
    params: { id },
  });

export const createTerminalUser = (payload: TerminalUserCreatePayload) =>
  postApi<void>('/terminal-user/add', payload);

export const updateTerminalUser = (payload: TerminalUserUpdatePayload) =>
  postApi<void>('/terminal-user/update', payload);

export const deleteTerminalUser = (payload: TerminalUserDeletePayload) =>
  postApi<void>('/terminal-user/delete', payload);

export const checkTerminalUserAdd = (payload: {
  userId: string;
  terminalId: string;
  excludeId?: string;
}) =>
  getApi<TerminalUserCheckAddResponse>('/terminal-user/checkadd', {
    params: payload,
  });
