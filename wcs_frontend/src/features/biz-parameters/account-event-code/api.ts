import { deleteApi, getApi, postApi } from '@/shared/http';
import type {
  AccountEventCodeDto,
  AccountEventCodePreUpdateResponse,
  AccountEventCodeQueryFilters,
  AccountEventCodeQueryResponse,
  AccountEventCodeSaveRequest,
} from './types';

export const normalizeAccountEventCodePayload = (
  payload: AccountEventCodeSaveRequest,
): AccountEventCodeSaveRequest => ({
  eventKey: payload.eventKey.trim().toUpperCase(),
  mainEventType: payload.mainEventType.trim(),
  mainEventDec: payload.mainEventDec?.trim() || '',
  subEventType: payload.subEventType.trim(),
  subEventDec: payload.subEventDec?.trim() || '',
  amountCode: payload.amountCode.trim(),
  amountDec: payload.amountDec?.trim() || '',
});

export const queryAccountEventCodes = (payload: {
  page: number;
  size: number;
  filters?: AccountEventCodeQueryFilters;
}) =>
  getApi<AccountEventCodeQueryResponse>('/wcs/account/event/code/query', {
    params: {
      page: payload.page,
      size: payload.size,
      ...(payload.filters ?? {}),
    },
  });

export const getAccountEventCodePreAdd = () =>
  getApi<void>('/wcs/account/event/code/preadd');

export const createAccountEventCode = (payload: AccountEventCodeSaveRequest) =>
  postApi<void>(
    '/wcs/account/event/code/add',
    normalizeAccountEventCodePayload(payload),
  );

export const getAccountEventCodePreUpdate = (eventKey: string) =>
  getApi<AccountEventCodePreUpdateResponse>(
    '/wcs/account/event/code/preupdate',
    {
      params: { eventKey },
    },
  );

export const updateAccountEventCode = (payload: AccountEventCodeSaveRequest) =>
  postApi<void>(
    '/wcs/account/event/code/update',
    normalizeAccountEventCodePayload(payload),
  );

export const getAccountEventCodeDetail = (eventKey: string) =>
  getApi<AccountEventCodeDto>('/wcs/account/event/code/viewdetail', {
    params: { eventKey },
  });

export const deleteAccountEventCode = (eventKey: string) =>
  deleteApi<void>(
    `/wcs/account/event/code/remove/${encodeURIComponent(eventKey)}`,
  );

