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
  /** 标签旁问号提示；适合完整业务说明过长时缩短 title */
  tooltip?: string;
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

/** 列表查询入参：分页 + 可选筛选字段（enableSearch 时由 ProTable 透传） */
export type CrudQueryPayload = {
  page: number;
  size: number;
} & Record<string, unknown>;

/** ModalForm 栅格列配置（对齐 antd ColProps 常用字段） */
export type CrudFormCol = {
  span?: number;
  offset?: number;
  flex?: string | number;
};

/**
 * 编辑弹窗表单布局。未传时使用默认水平布局：
 * layout=horizontal, labelCol.span=6, wrapperCol.span=18
 */
export type CrudFormLayout = {
  layout?: 'horizontal' | 'vertical' | 'inline';
  labelCol?: CrudFormCol;
  wrapperCol?: CrudFormCol;
};

/** CrudModal / CrudPage 默认表单布局 */
export const DEFAULT_CRUD_FORM_LAYOUT: Required<
  Pick<CrudFormLayout, 'layout' | 'labelCol' | 'wrapperCol'>
> = {
  layout: 'horizontal',
  labelCol: { span: 6 },
  wrapperCol: { span: 18 },
};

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
  /** 默认 true；设为 false 时隐藏新增按钮且不渲染创建路径 */
  enableCreate?: boolean;
  /** 默认 true；设为 false 时隐藏删除按钮 */
  enableDelete?: boolean;
  /** 默认 false；设为 true 时开启 ProTable 搜索区并把筛选参数传入 query */
  enableSearch?: boolean;
  /** 编辑弹窗表单布局；未传时使用 DEFAULT_CRUD_FORM_LAYOUT */
  formLayout?: CrudFormLayout;
  query: (payload: CrudQueryPayload) => Promise<CrudItemsPage<TRecord>>;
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
