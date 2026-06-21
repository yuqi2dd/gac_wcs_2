import { getApi, putApi } from '@/shared/http';
import type { CarInfoForm, CarInfoTabDto } from './types';

const BASE_URL = '/case-manager/tabs/car-info';

export const getCarInfoTab = (caseId: string, contractNo?: string) =>
  getApi<CarInfoTabDto>(BASE_URL, {
    params: {
      caseId,
      ...(contractNo ? { contractNo } : {}),
    },
  });

export const saveCarInfoTab = (payload: CarInfoForm) =>
  putApi<CarInfoTabDto>(BASE_URL, payload);
