export type TaskCaseTypeDto = {
  caseTypeId: string;
  caseTypeNameCn?: string | null;
  caseTypeNameEn?: string | null;
};

export type TaskCategoryDto = {
  taskCategoryId: string;
  caseTypeId: string;
  taskCategoryNameCn: string;
  taskCategoryNameEn?: string | null;
  hangupFlag?: string | null;
  assignMethod?: string | null;
  assignStrategy?: string | null;
  hand?: string | null;
  isSysCategory?: string | null;
};

export type TaskCategoryQueryFilters = Partial<
  Pick<
    TaskCategoryDto,
    | 'taskCategoryId'
    | 'caseTypeId'
    | 'taskCategoryNameCn'
    | 'taskCategoryNameEn'
    | 'hangupFlag'
    | 'isSysCategory'
  >
>;

export type TaskCategoryQueryResponse = {
  items: TaskCategoryDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type TaskCategorySaveRequest = {
  taskCategoryId: string;
  caseTypeId: string;
  taskCategoryNameCn: string;
  taskCategoryNameEn?: string | null;
  hangupFlag?: string | null;
  assignMethod?: string | null;
  assignStrategy?: string | null;
  hand?: string | null;
  isSysCategory?: string | null;
};

export type TaskCategoryPreAddResponse = {
  caseTypeList: TaskCaseTypeDto[];
};

export type TaskCategoryPreUpdateResponse = {
  caseTypeList: TaskCaseTypeDto[];
  taskCategory: TaskCategoryDto;
};

export type TaskCategoryDetailResponse = {
  taskCategory: TaskCategoryDto;
  caseType?: TaskCaseTypeDto | null;
};
