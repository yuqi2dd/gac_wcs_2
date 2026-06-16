export type PortfolioFreqDto = {
  caseTypeId: string;
  caseTypeNameCn?: string;
  caseTypeNameEn?: string;
  caseTypeNameI18N?: string;
  pflFreq: number;
  updateBy?: string;
  updateUserNameCn?: string;
  updateUserNameEn?: string;
  updateUserNameI18N?: string;
  updateTime?: string;
};

export type PortfolioFreqQueryResponse = {
  items: PortfolioFreqDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type PortfolioFreqUpdateRequest = {
  caseTypeId: string;
  pflFreq: number;
};
