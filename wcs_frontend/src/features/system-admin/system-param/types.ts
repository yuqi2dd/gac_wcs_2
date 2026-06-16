export type SystemParamRecord = {
  orgId: string;
  taskTypeId: string;
  paramName: string;
  paramValue?: string | null;
  paramDesc?: string | null;
  paramDescEn?: string | null;
  paramDescI18N?: string | null;
  isvalid?: string | null;
  updateDate?: string | null;
};

export type SystemParamFilters = Partial<
  Pick<SystemParamRecord, 'paramName' | 'paramValue' | 'isvalid'>
>;

export type SystemParamOption = {
  value: string;
  label: string;
};

export type SystemParamOptions = {
  orgForParam: SystemParamOption[];
  taskTypeForParam: SystemParamOption[];
  yesOrNo: SystemParamOption[];
};

export type SystemParamCreatePayload = {
  orgId: string;
  taskTypeId: string;
  paramName: string;
  paramValue: string;
  paramDesc?: string;
  paramDescEn?: string;
  isvalid: string;
};

export type SystemParamUpdatePayload = Pick<
  SystemParamCreatePayload,
  'paramValue' | 'paramDesc' | 'paramDescEn' | 'isvalid'
>;
