export type OptionItem = {
  value: string;
  label: string;
};

export type SmsTemplateRecord = {
  contentTemplateId: string;
  contentTemplateName: string;
  contentTypeId: string;
  contentTypeName: string;
  contentTemplateDocument: string;
  disableFlag: string;
};

export type SmsTemplateListItem = Pick<
  SmsTemplateRecord,
  'contentTemplateId' | 'contentTemplateName' | 'contentTypeId' | 'contentTypeName' | 'disableFlag'
>;

export type SmsTemplateQueryResponse = {
  items: SmsTemplateListItem[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type SmsTemplatePreloadResponse = {
  contentTypeId: string;
  contentTypeName: string;
  defaultDisableFlag: string;
  disableFlagOptions: OptionItem[];
  placeholderOptions: OptionItem[];
  record?: SmsTemplateRecord | null;
};

export type SmsTemplateSaveRequest = {
  id?: string;
  contentTemplateId?: string;
  contentTemplateName: string;
  contentTemplateDocument: string;
  disableFlag: string;
};

export type SmsTemplateFormValues = {
  contentTemplateId?: string;
  contentTemplateName: string;
  contentTypeName: string;
  contentTemplateDocument: string;
  disableFlag: string;
};
