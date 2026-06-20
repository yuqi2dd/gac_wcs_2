export type ModelRecord = {
  modelId: string;
  modelTypeId?: string | null;
  modelTypeName?: string | null;
  modelTypeNameEn?: string | null;
  modelTypeNameI18N?: string | null;
  modelName?: string | null;
  modelNameEng?: string | null;
  modelUrl?: string | null;
  modelKey?: string | null;
  icon?: string | null;
};

export type ModelFilters = Partial<
  Pick<ModelRecord, 'modelId' | 'modelName' | 'modelTypeName'>
>;

export type ModelTypeOption = {
  label: string;
  value: string;
};

export type ModelCreatePayload = {
  modelId: string;
  modelTypeId: string;
  modelName: string;
  modelNameEng?: string;
  modelUrl?: string;
  modelKey?: string;
  icon?: string;
};

export type ModelUpdatePayload = Omit<ModelCreatePayload, 'modelId' | 'modelKey'>;
