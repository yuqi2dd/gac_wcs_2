import { deleteApi, postApi, putApi } from '@/shared/http';
import type {
  EtChargeRuleCreateRequest,
  EtChargeRuleDto,
  EtChargeRuleUpdateRequest,
} from './types';

export const queryEtChargeRules = () =>
  postApi<EtChargeRuleDto[]>('/wcs/bizparameters/et-charge-rule/query');

export const createEtChargeRule = (payload: EtChargeRuleCreateRequest) =>
  postApi<void>('/wcs/bizparameters/et-charge-rule/create', payload);

export const updateEtChargeRule = (
  id: string,
  payload: EtChargeRuleUpdateRequest,
) => putApi<void>(`/wcs/bizparameters/et-charge-rule/update/${id}`, payload);

export const deleteEtChargeRule = (id: string) =>
  deleteApi<void>(`/wcs/bizparameters/et-charge-rule/delete/${id}`);
