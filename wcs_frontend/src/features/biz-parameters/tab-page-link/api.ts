import { getApi, postApi } from '@/shared/http';
import type {
  TabPageLinkCheckAddResponse,
  TabPageLinkCreatePayload,
  TabPageLinkFilters,
  TabPageLinkPreAddResponse,
  TabPageLinkQueryResponse,
} from './types';

export const queryTabPageLinks = (payload: {
  page: number;
  size: number;
  filters?: TabPageLinkFilters;
}) =>
  getApi<TabPageLinkQueryResponse>('/wcs/operatetab/tabpagelink/query', {
    params: (() => {
      const { positionId, ...restFilters } = payload.filters ?? {};
      return {
        page: payload.page,
        size: payload.size,
        ...restFilters,
        position: positionId,
      };
    })(),
  });

export const getTabPageLinkPreAdd = () =>
  getApi<TabPageLinkPreAddResponse>('/wcs/operatetab/tabpagelink/preadd');

export const checkTabPageLinkAdd = (payload: TabPageLinkCreatePayload) =>
  getApi<TabPageLinkCheckAddResponse>('/wcs/operatetab/tabpagelink/checkadd', {
    params: payload,
  });

export const createTabPageLink = (payload: TabPageLinkCreatePayload) =>
  postApi<void>('/wcs/operatetab/tabpagelink/add', payload);

export const updateTabPageLink = (payload: TabPageLinkCreatePayload) =>
  postApi<void>('/wcs/operatetab/tabpagelink/update', payload);

export const deleteTabPageLink = (id: string) =>
  postApi<void>('/wcs/operatetab/tabpagelink/delete', { id });
