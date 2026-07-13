import { describe, expect, it, vi } from 'vitest';

const requestMock = vi.fn();
const saveBlobMock = vi.fn();

vi.mock('@umijs/max', () => ({
  request: requestMock,
}));

vi.mock('@/utils/file', () => ({
  saveBlob: saveBlobMock,
}));

describe('contract-query api', () => {
  it('exports contracts to the fixed csv filename', async () => {
    const blob = new Blob(['id,name'], { type: 'text/csv' });
    requestMock.mockResolvedValue({
      status: 200,
      data: blob,
    });

    const { exportContracts } = await import('./api');

    await exportContracts({ contractNo: 'CN001' });

    expect(requestMock).toHaveBeenCalledWith(
      '/collection-query/contracts/export',
      expect.objectContaining({
        method: 'POST',
        data: { contractNo: 'CN001' },
        responseType: 'blob',
      }),
    );
    expect(saveBlobMock).toHaveBeenCalledWith(blob, 'contract-query.csv');
  });
});
