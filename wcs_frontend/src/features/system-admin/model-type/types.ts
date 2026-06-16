export type ModelTypeRecord = {
  modelTypeId: string;
  modeltypeName?: string | null;
  modeltypeNameEn?: string | null;
  modeltypeNameI18N?: string | null;
  isvalid?: string | null;
  icon?: string | null;
  sort?: number | null;
};

export type ModelTypeFilters = Partial<
  Pick<ModelTypeRecord, 'modelTypeId' | 'modeltypeName'>
>;

export type ModelTypeCreatePayload = {
  modelTypeId: string;
  modeltypeName: string;
  modeltypeNameEn?: string;
  isvalid: string;
  icon?: string;
  sort?: number;
};

export type ModelTypeUpdatePayload = Omit<
  ModelTypeCreatePayload,
  'modelTypeId'
>;
