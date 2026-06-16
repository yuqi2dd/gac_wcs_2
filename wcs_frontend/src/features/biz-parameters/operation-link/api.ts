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
  getApi<OperationLinkQueryResponse>('/wcs/operatetab/operatelink/query', {
    params: {
      page: payload.page,
      size: payload.size,
      ...(payload.filters ?? {}),
    },
  });

export const getOperationLinkPreAdd = () =>
  getApi<OperationLinkPreAddResponse>('/wcs/operatetab/operatelink/preadd');

export const createOperationLink = (payload: OperationLinkCreatePayload) =>
  postApi<void>('/wcs/operatetab/operatelink/add', payload);

export const deleteOperationLink = (id: string) =>
  postApi<void>('/wcs/operatetab/operatelink/delete', { id });

