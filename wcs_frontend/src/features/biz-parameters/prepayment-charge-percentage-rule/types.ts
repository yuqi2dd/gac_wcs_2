export type EtChargeRuleDto = {
  id: string;
  etConfigType: string;
  etConfigTypeLabel: string;
  priorityId: number;
  rentalIdStart?: number;
  rentalIdEnd?: number;
  customerRteStart?: number;
  customerRteEnd?: number;
  overdueDdStart?: number;
  overdueDdEnd?: number;
  requestStatusDsc?: string;
  financialProductNme?: string;
  etChargePercentage: number;
  remark?: string;
};

export type EtChargeRuleCreateRequest = {
  etConfigType: string;
  priorityId: number;
  rentalIdStart?: number;
  rentalIdEnd?: number;
  customerRteStart?: number;
  customerRteEnd?: number;
  overdueDdStart?: number;
  overdueDdEnd?: number;
  requestStatusDsc?: string;
  financialProductNme?: string;
  etChargePercentage: number;
  remark?: string;
};

export type EtChargeRuleUpdateRequest = EtChargeRuleCreateRequest & {
  id: string;
};
