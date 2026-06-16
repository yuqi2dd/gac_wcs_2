import type { ProColumns } from '@ant-design/pro-components';

export type EntityRecord = Record<
  string,
  string | number | null | undefined
>;

export type EntityQueryResponse<TRecord extends EntityRecord> = {
  items: TRecord[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type EntityOption = {
  label: string;
  value: string;
};

export type EntityFieldConfig<TRecord extends EntityRecord> = {
  dataIndex: keyof TRecord & string;
  title: string;
  component?: 'text' | 'textarea' | 'select';
  required?: boolean;
  disabledInEdit?: boolean;
  hideInTable?: boolean;
  hideInForm?: boolean;
  hideInDetail?: boolean;
  options?: EntityOption[];
};

export type EntitySavePayload = Record<string, unknown>;

export type EntityRemovePayload = Record<string, unknown>;

export type EntityPageConfig<
  TRecord extends EntityRecord,
  TSavePayload extends EntitySavePayload,
  TRemovePayload extends EntityRemovePayload,
> = {
  key: string;
  menuName: string;
  entityName: string;
  idKey: keyof TRecord & string;
  fields: EntityFieldConfig<TRecord>[];
  columns: ProColumns<TRecord>[];
  defaultValues?: Partial<TRecord>;
  query: (payload: { page: number; size: number }) => Promise<EntityQueryResponse<TRecord>>;
  detail: (id: string) => Promise<TRecord>;
  create: (payload: TSavePayload) => Promise<void>;
  update: (payload: TSavePayload) => Promise<void>;
  remove: (payload: TRemovePayload) => Promise<void>;
  toSavePayload: (values: Partial<TRecord>) => TSavePayload;
  toRemovePayload: (record: TRecord) => TRemovePayload;
  getDeleteConfirmText: (record: TRecord) => string;
  createSuccessText?: string;
  updateSuccessText?: string;
};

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
