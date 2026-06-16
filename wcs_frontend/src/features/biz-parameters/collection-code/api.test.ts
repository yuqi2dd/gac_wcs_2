import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  deleteCollectionCode,
  queryCollectionCodes,
} from './api';

const { getApi, postApi } = vi.hoisted(() => ({
  getApi: vi.fn(),
  postApi: vi.fn(),
}));

vi.mock('@/shared/http', () => ({
  getApi,
  postApi,
}));

describe('collection-code api', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('should query collection codes with page params', async () => {
    getApi.mockResolvedValueOnce(undefined);

    await queryCollectionCodes({ page: 2, size: 20 });

    expect(getApi).toHaveBeenCalledWith('/wcs/collectioncode/query', {
      params: {
        page: 2,
        size: 20,
      },
    });
  });

  it('should remove collection code with wrapped id list', async () => {
    postApi.mockResolvedValueOnce(undefined);

    await deleteCollectionCode('COLL0001');

    expect(postApi).toHaveBeenCalledWith('/wcs/collectioncode/remove', {
      collectionCodeId: ['COLL0001'],
    });
  });
});
