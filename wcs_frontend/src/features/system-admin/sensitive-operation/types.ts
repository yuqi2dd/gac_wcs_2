export type SensitiveOperationRecord = {
  id: string;
  modelType?: string | null;
  operateType?: string | null;
  operator?: string | null;
  operateTime?: string | null;
  content?: string | null;
};

export type SensitiveOperationFilters = {
  modelType?: string;
  operateType?: string;
  operator?: string;
  operateTimeFrom?: string;
  operateTimeTo?: string;
};
