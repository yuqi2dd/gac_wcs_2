export type CollectionCodeDto = {
  collectionCodeId: string;
  collectionCodeName: string;
  collectionCodeNameI18N?: string | null;
  collectionCodeComment: string;
  collectionCodeCommentI18N?: string | null;
  isEffectable: string;
  isPtpAmount: string;
  appointmentDay: number;
  blPhoneColl: string;
  blFieldColl: string;
  blOutsrColl: string;
  blLitigColl: string;
  blPreWrtoff: string;
  blOtherBowl: string;
  blRepossCol: string;
  blInfRepair: string;
  modifyUser?: string | null;
  modifyDatetime?: string | null;
};

export type CollectionCodeQueryResponse = {
  items: CollectionCodeDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type CollectionCodePreUpdateResponse = {
  record: CollectionCodeDto;
};

export type CollectionCodeSaveRequest = {
  collectionCodeId: string;
  collectionCodeName: string;
  collectionCodeComment: string;
  isEffectable: string;
  isPtpAmount: string;
  appointmentDay: number;
  blPhoneColl: string;
  blFieldColl: string;
  blOutsrColl: string;
  blLitigColl: string;
  blPreWrtoff: string;
  blOtherBowl: string;
  blRepossCol: string;
  blInfRepair: string;
};

export type CollectionCodeFormValues = Omit<
  CollectionCodeSaveRequest,
  | 'blPhoneColl'
  | 'blFieldColl'
  | 'blOutsrColl'
  | 'blLitigColl'
  | 'blPreWrtoff'
  | 'blOtherBowl'
  | 'blRepossCol'
  | 'blInfRepair'
> & {
  caseTypeFlags?: string[];
};

