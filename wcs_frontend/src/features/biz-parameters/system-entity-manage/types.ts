import type {
  CrudFieldConfig,
  CrudItemsPage,
  CrudOption,
  CrudPageConfig,
  CrudRecord,
  CrudRemovePayload,
  CrudSavePayload,
} from '@/shared/crud';

/** @deprecated 使用 CrudRecord */
export type EntityRecord = CrudRecord;

/** @deprecated 使用 CrudItemsPage */
export type EntityQueryResponse<TRecord extends EntityRecord> =
  CrudItemsPage<TRecord>;

/** @deprecated 使用 CrudOption */
export type EntityOption = CrudOption;

/** @deprecated 使用 CrudFieldConfig */
export type EntityFieldConfig<TRecord extends EntityRecord> =
  CrudFieldConfig<TRecord>;

/** @deprecated 使用 CrudSavePayload */
export type EntitySavePayload = CrudSavePayload;

/** @deprecated 使用 CrudRemovePayload */
export type EntityRemovePayload = CrudRemovePayload;

/** @deprecated 使用 CrudPageConfig */
export type EntityPageConfig<
  TRecord extends EntityRecord,
  TSavePayload extends EntitySavePayload,
  TRemovePayload extends EntityRemovePayload,
> = CrudPageConfig<TRecord, TSavePayload, TRemovePayload>;

export type AttachmentTypeRecord = {
  typId: string;
  typName: string;
  typDesc?: string | null;
  isvalid?: string | null;
};

export type AttachmentTypeSavePayload = {
  typId: string;
  typName: string;
  typDesc?: string | null;
  isvalid?: string | null;
};

export type AttachmentTypeRemovePayload = {
  typId: string[];
};

export type CityRegionRecord = {
  regionCode: string;
  regionName: string;
  regionDescription?: string | null;
  regionNameEn?: string | null;
  regionDescriptionEn?: string | null;
  isvalid?: string | null;
};

export type CityRegionSavePayload = {
  regionCode: string;
  regionName: string;
  regionDescription?: string | null;
  regionNameEn?: string | null;
  regionDescriptionEn?: string | null;
  isvalid?: string | null;
};

export type CityRegionRemovePayload = {
  regionCode: string[];
};

export type FraudFlagRecord = {
  fraudId: string;
  fraudName: string;
  description?: string | null;
  updateUserId?: string | null;
  updateDt?: string | null;
};

export type FraudFlagSavePayload = {
  fraudId: string;
  fraudName: string;
  description?: string | null;
};

export type FraudFlagRemovePayload = {
  fraudId: string[];
};

export type ClientGroupCodeRecord = {
  clientGroupId: string;
  clientGroupName: string;
  description?: string | null;
  updateUserId?: string | null;
  updateDt?: string | null;
};

export type ClientGroupCodeSavePayload = {
  clientGroupId: string;
  clientGroupName: string;
  description?: string | null;
};

export type ClientGroupCodeRemovePayload = {
  clientGroupId: string[];
};
