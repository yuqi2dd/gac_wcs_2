export type OperationLinkRecord = {
  id: string;
  type: string;
  typeNameCn?: string | null;
  typeNameEn?: string | null;
  isSme?: string | null;
  isSmeNameCn?: string | null;
  isSmeNameEn?: string | null;
  operateCode?: string | null;
  operateName?: string | null;
  operateNameEn?: string | null;
  caseTypeId?: string | null;
  caseTypeNameCn?: string | null;
  caseTypeNameEn?: string | null;
  taskCategoryId?: string | null;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
  position?: string | null;
  positionName?: string | null;
  positionNameEn?: string | null;
  buttonOrder?: number | null;
};

export type OperationLinkFilters = Partial<
  Pick<
    OperationLinkRecord,
    'type' | 'isSme' | 'caseTypeId' | 'taskCategoryId' | 'operateCode' | 'position'
  >
>;

export type OperationLinkSelectOption = {
  id: string;
  nameCn: string;
  nameEn?: string | null;
};

export type OperationLinkQueryResponse = {
  items: OperationLinkRecord[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
  operateList?: OperationLinkSelectOption[];
  caseTypeList?: OperationLinkSelectOption[];
  taskCategoryList?: OperationLinkSelectOption[];
  positionList?: OperationLinkSelectOption[];
};

export type OperationLinkPreAddResponse = Pick<
  OperationLinkQueryResponse,
  'operateList' | 'caseTypeList' | 'taskCategoryList' | 'positionList'
>;

export type OperationLinkCreatePayload = {
  type: string;
  isSme: string;
  operateCode: string;
  caseTypeId?: string | null;
  taskCategoryId?: string | null;
  position?: string | null;
  buttonOrder?: number | null;
};

