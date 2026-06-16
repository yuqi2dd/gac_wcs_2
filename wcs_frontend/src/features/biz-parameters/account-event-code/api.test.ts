import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  createAccountEventCode,
  normalizeAccountEventCodePayload,
} from './api';

const { deleteApi, getApi, postApi } = vi.hoisted(() => ({
  deleteApi: vi.fn(),
  getApi: vi.fn(),
  postApi: vi.fn(),
}));

vi.mock('@/shared/http', () => ({
  deleteApi,
  getApi,
  postApi,
}));

describe('account-event-code api', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('should normalize account event payload before submit', () => {
    expect(
      normalizeAccountEventCodePayload({
        eventKey: ' evt_key ',
        mainEventType: ' 1001 ',
        mainEventDec: ' main ',
        subEventType: ' 2002 ',
        subEventDec: ' sub ',
        amountCode: ' 3003 ',
        amountDec: ' amount ',
      }),
    ).toEqual({
      eventKey: 'EVT_KEY',
      mainEventType: '1001',
      mainEventDec: 'main',
      subEventType: '2002',
      subEventDec: 'sub',
      amountCode: '3003',
      amountDec: 'amount',
    });
  });

  it('should post normalized create payload', async () => {
    postApi.mockResolvedValueOnce(undefined);

    await createAccountEventCode({
      eventKey: ' evt_key ',
      mainEventType: ' 1001 ',
      mainEventDec: ' main ',
      subEventType: ' 2002 ',
      subEventDec: ' sub ',
      amountCode: ' 3003 ',
      amountDec: ' amount ',
    });

    expect(postApi).toHaveBeenCalledWith('/wcs/account/event/code/add', {
      eventKey: 'EVT_KEY',
      mainEventType: '1001',
      mainEventDec: 'main',
      subEventType: '2002',
      subEventDec: 'sub',
      amountCode: '3003',
      amountDec: 'amount',
    });
  });
});
