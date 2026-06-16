import { getApi, postApi } from '@/shared/http';
import type {
  PortfolioFreqDto,
  PortfolioFreqQueryResponse,
  PortfolioFreqUpdateRequest,
} from './types';

export const queryPortfolioFreqs = (payload: { page: number; size: number }) =>
  getApi<PortfolioFreqQueryResponse>('/wcs/portfolio/freq/query', {
    params: payload,
  });

export const getPortfolioFreqDetail = (caseTypeId: string) =>
  getApi<PortfolioFreqDto>('/wcs/portfolio/freq/detail', {
    params: { caseTypeId },
  });

export const updatePortfolioFreq = (payload: PortfolioFreqUpdateRequest) =>
  postApi<void>('/wcs/portfolio/freq/update', payload);
