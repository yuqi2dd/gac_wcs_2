import type { ProColumns } from '@ant-design/pro-components';

/** 通用 CRUD 记录基类型 */
export type CrudRecord = Record<string, string | number | null | undefined>;

/** items 分页响应（biz-parameters 常见） */
export type CrudItemsPage<TRecord extends CrudRecord> = {
  items: TRecord[];
  total: number;
  page: number;
  size: number;
  pages?: number;
  first?: boolean;
  last?: boolean;
};

export type CrudOption = {
  label: string;
  value: string;
};

export type CrudFieldConfig<TRecord extends CrudRecord> = {
  dataIndex: keyof TRecord & string;
  title: string;
  component?: 'text' | 'textarea' | 'select';
  required?: boolean;
  disabledInEdit?: boolean;
  hideInTable?: boolean;
  hideInForm?: boolean;
  hideInDetail?: boolean;
  options?: CrudOption[];
};

export type CrudSavePayload = Record<string, unknown>;
export type CrudRemovePayload = Record<string, unknown>;

/**
 * L1 纯 CRUD 页配置。新 CRUD 菜单应优先使用 CrudPage + 本配置，禁止再复制状态机。
 */
export type CrudPageConfig<
  TRecord extends CrudRecord,
  TSavePayload extends CrudSavePayload,
  TRemovePayload extends CrudRemovePayload,
> = {
  key: string;
  menuName: string;
  entityName: string;
  idKey: keyof TRecord & string;
  fields: CrudFieldConfig<TRecord>[];
  columns: ProColumns<TRecord>[];
  defaultValues?: Partial<TRecord>;
  query: (payload: {
    page: number;
    size: number;
  }) => Promise<CrudItemsPage<TRecord>>;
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
