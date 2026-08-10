/** 经销商列表/详情记录 */
export type DealerDto = {
  id: string;
  dealerName?: string | null;
  dealerPhone?: string | null;
  dealerAddr?: string | null;
  dealerContactName?: string | null;
  dealerContactPhone?: string | null;
  dealerEmail?: string | null;
  dealerFaName?: string | null;
  dealerFcName?: string | null;
  dealerDmName?: string | null;
  dealerFaPhone?: string | null;
  dealerFcPhone?: string | null;
  dealerDmPhone?: string | null;
  isMaintenance?: string | null;
  isHelpFind?: string | null;
  isHelpGps?: string | null;
  isHelpCollection?: string | null;
  isHelpReturn?: string | null;
  isHelpPhone?: string | null;
  isHelpFv?: string | null;
  isHelpFile?: string | null;
  isHelpCollectionInfo?: string | null;
  isModify?: string | null;
  createTime?: string | null;
};

export type DealerQueryResponse = {
  items: DealerDto[];
  total: number;
  page: number;
  size: number;
  pages?: number;
  first?: boolean;
  last?: boolean;
};

export type DealerOptionItem = {
  value: string;
  label: string;
};

export type DealerPreUpdateResponse = {
  record: DealerDto;
  yesOrNo: DealerOptionItem[];
  blankOrYesOrNo: DealerOptionItem[];
};

/** 更新请求：不含只读字段 isModify / createTime */
export type DealerSaveRequest = {
  id: string;
  dealerName: string;
  dealerPhone?: string | null;
  dealerAddr?: string | null;
  dealerContactName?: string | null;
  dealerContactPhone?: string | null;
  dealerEmail?: string | null;
  dealerFaName?: string | null;
  dealerFcName?: string | null;
  dealerDmName?: string | null;
  dealerFaPhone?: string | null;
  dealerFcPhone?: string | null;
  dealerDmPhone?: string | null;
  isMaintenance?: string | null;
  isHelpFind?: string | null;
  isHelpGps?: string | null;
  isHelpCollection?: string | null;
  isHelpReturn?: string | null;
  isHelpPhone?: string | null;
  isHelpFv?: string | null;
  isHelpFile?: string | null;
  isHelpCollectionInfo?: string | null;
};

export type DealerRemovePayload = {
  id: string;
};
