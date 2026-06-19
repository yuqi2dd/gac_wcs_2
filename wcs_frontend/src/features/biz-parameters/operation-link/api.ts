import { getApi, postApi } from '@/shared/http';
import type {
  OperationLinkCreatePayload,
  OperationLinkFilters,
  OperationLinkPreAddResponse,
  OperationLinkQueryResponse,
} from './types';

export const queryOperationLinks = (payload: {
  page: number;
  size: number;
  filters?: OperationLinkFilters;
}) =>
  getApi<OperationLinkQueryResponse>('/operatetab/operatelink/query', {
    params: {
      page: payload.page,
      size: payload.size,
      ...(payload.filters ?? {}),
    },
  });

export const getOperationLinkPreAdd = () =>
  getApi<OperationLinkPreAddResponse>('/operatetab/operatelink/preadd');

export const createOperationLink = (payload: OperationLinkCreatePayload) =>
  postApi<void>('/operatetab/operatelink/add', payload);

export const deleteOperationLink = (id: string) =>
  postApi<void>('/operatetab/operatelink/delete', { id });

