export type OptionItem = {
  value: string;
  label: string;
  extra?: Record<string, string> | null;
};

export type ChannelTemplateAuthRecord = {
  id: string;
  taskCategoryId: string;
  taskCategoryName: string;
  contentTypeId: string;
  contentTypeName: string;
  contentTemplateId: string;
  contentTemplateName: string;
};

export type ChannelTemplateAuthDetailResponse = ChannelTemplateAuthRecord;

export type ChannelTemplateAuthQueryResponse = {
  items: ChannelTemplateAuthRecord[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type ChannelTemplateAuthPreAddResponse = {
  taskCategoryOptions: OptionItem[];
  contentTypeOptions: OptionItem[];
  contentTemplateOptions: OptionItem[];
  record?: null;
};

export type ChannelTemplateAuthPreUpdateResponse = {
  taskCategoryOptions: OptionItem[];
  contentTypeOptions: OptionItem[];
  contentTemplateOptions: OptionItem[];
  record: ChannelTemplateAuthRecord;
};

export type ChannelTemplateAuthSaveRequest = {
  id?: string;
  taskCategoryId: string;
  contentTypeId: string;
  contentTemplateId: string;
};
