export type TabPageLinkRecord = {
  id: string;
  type: string;
  typeNameCn?: string | null;
  typeNameEn?: string | null;
  caseTypeId?: string | null;
  caseTypeNameCn?: string | null;
  caseTypeNameEn?: string | null;
  taskCategoryId?: string | null;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
  tabPageCode: string;
  tabPageName?: string | null;
  tabPageNameEn?: string | null;
  positionId?: string | null;
  positionName?: string | null;
  positionNameEn?: string | null;
  isSme?: string | null;
  isSmeNameCn?: string | null;
  isSmeNameEn?: string | null;
  pageOrder?: number | null;
};

export type TabPageLinkFilters = Partial<
  Pick<
    TabPageLinkRecord,
    'type' | 'caseTypeId' | 'taskCategoryId' | 'tabPageCode' | 'positionId' | 'isSme'
  >
>;

export type TabPageLinkSelectOption = {
  id: string;
  nameCn: string;
  nameEn?: string | null;
};

export type TabPageOption = {
  tabPageCode: string;
  tabPageName: string;
  tabPageNameEn?: string | null;
  tabPageScript?: string | null;
  tabPageUrl?: string | null;
  tabPageOrder?: number | null;
};

export type TabPageLinkQueryResponse = {
  items: TabPageLinkRecord[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
  caseTypeList?: TabPageLinkSelectOption[];
  tabPageList?: TabPageOption[];
  taskCategoryList?: TabPageLinkSelectOption[];
  positionList?: TabPageLinkSelectOption[];
};

export type TabPageLinkPreAddResponse = Pick<
  TabPageLinkQueryResponse,
  'caseTypeList' | 'tabPageList' | 'taskCategoryList' | 'positionList'
>;

export type TabPageLinkCreatePayload = {
  id?: string | null;
  type: string;
  tabPageCode: string;
  caseTypeId?: string | null;
  taskCategoryId?: string | null;
  position?: string | null;
  isSme?: string | null;
  pageOrder?: number | null;
};

export type TabPageLinkCheckAddResponse = {
  ajaxString?: string | null;
};

