export type OptionItem = {
  value: string;
  label: string;
};

export type ManagedTemplateRecord = {
  contentTemplateId: string;
  contentTemplateName: string;
  contentTypeId: string;
  contentTypeName: string;
  contentTemplateDocument: string;
  disableFlag: string | null;
};

export type ManagedTemplateListItem = Pick<
  ManagedTemplateRecord,
  | 'contentTemplateId'
  | 'contentTemplateName'
  | 'contentTypeId'
  | 'contentTypeName'
  | 'disableFlag'
>;

export type ManagedTemplateQueryResponse = {
  items: ManagedTemplateListItem[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type ManagedTemplatePreloadResponse = {
  contentTypeId: string;
  contentTypeName: string;
  defaultDisableFlag: string;
  disableFlagOptions: OptionItem[];
  placeholderOptions: OptionItem[];
  record?: ManagedTemplateRecord | null;
};

export type ManagedTemplateSaveRequest = {
  id?: string;
  contentTemplateId?: string;
  contentTemplateName: string;
  contentTemplateDocument: string;
  disableFlag: string;
};

export type ManagedTemplateFormValues = {
  contentTemplateId?: string;
  contentTemplateName: string;
  contentTypeName: string;
  contentTemplateDocument: string;
  disableFlag: string;
};

export type ManagedTemplateFeatureConfig = {
  apiBasePath: string;
  pageTitle: string;
  pageSubtitle: string;
  createTitle: string;
  editTitle: string;
  detailTitle: string;
  deleteConfirmTitle: string;
  showDisableFlag: boolean;
};
