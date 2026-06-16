export type CaseTypeDto = {
  caseTypeId: string;
  caseTypeNameCn: string;
  caseTypeNameEn?: string | null;
};

export type CaseTypeRecord = CaseTypeDto;

export type CaseTypeQueryFilters = Partial<CaseTypeDto>;

export type CaseTypeQueryResponse = {
  items: CaseTypeDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type CaseTypeSaveRequest = {
  caseTypeId: string;
  caseTypeNameCn: string;
  caseTypeNameEn?: string | null;
};

export type CaseTypePreUpdateResponse = {
  caseType: CaseTypeDto;
};
