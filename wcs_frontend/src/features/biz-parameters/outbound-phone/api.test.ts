import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  checkOutboundPhoneNo,
  deleteOutboundPhone,
  queryOutboundPhones,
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

describe('outbound-phone api', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('should query outbound phones with filters', async () => {
    getApi.mockResolvedValueOnce(undefined);

    await queryOutboundPhones({
      page: 1,
      size: 10,
      filters: {
        phoneNo: '123',
        isValid: 'Y',
        updateUserId: 'admin',
      },
    });

    expect(getApi).toHaveBeenCalledWith(
      '/wcs/bizparameters/outbound-phone/query',
      {
        params: {
          page: 1,
          size: 10,
          phoneNo: '123',
          isValid: 'Y',
          updateUserId: 'admin',
        },
      },
    );
  });

  it('should call unique phone number check with exclude id', async () => {
    getApi.mockResolvedValueOnce(undefined);

    await checkOutboundPhoneNo('123456', 'SAP001');

    expect(getApi).toHaveBeenCalledWith(
      '/wcs/bizparameters/outbound-phone/check-phone-no',
      {
        params: {
          phoneNo: '123456',
          excludeSapId: 'SAP001',
        },
      },
    );
  });

  it('should delete outbound phone by encoded sap id path', async () => {
    deleteApi.mockResolvedValueOnce(undefined);

    await deleteOutboundPhone('SAP001');

    expect(deleteApi).toHaveBeenCalledWith(
      '/wcs/bizparameters/outbound-phone/remove/SAP001',
    );
  });
});
