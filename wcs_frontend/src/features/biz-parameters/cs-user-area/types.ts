export type CsUserAreaDto = {
  userId: string;
  userNameCn?: string;
  userNameEn?: string;
  userNameI18N?: string;
  areaCode: string;
  areaNameCn?: string;
  areaNameEn?: string;
  areaNameI18N?: string;
  taskCategory: string;
  taskCategoryLabel?: string;
  type: string;
  typeLabel?: string;
  positionId: string;
  positionNameCn?: string;
  positionNameEn?: string;
  positionNameI18N?: string;
  outsourceLitigaFlag: string;
  outsourceLitigaFlagLabel?: string;
  odDaysStart: number;
  odDaysEnd: number;
};

export type CsUserAreaOption = {
  value: string;
  labelCn?: string;
  labelEn?: string;
  labelI18N?: string;
};

export type CsUserAreaQueryResponse = {
  items: CsUserAreaDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
  userOptions: CsUserAreaOption[];
};

export type CsUserAreaPreAddResponse = {
  positions: CsUserAreaOption[];
  areas: CsUserAreaOption[];
  taskCategories: CsUserAreaOption[];
  types: CsUserAreaOption[];
  outsourceLitigaFlags: CsUserAreaOption[];
};

export type CsUserAreaPreUpdateResponse = {
  record: CsUserAreaDto;
};

export type CsUserAreaUsersByPositionResponse = {
  users: CsUserAreaOption[];
};

export type CsUserAreaSaveRequest = {
  userId: string;
  areaCode: string;
  taskCategory: string;
  positionId: string;
  type: string;
  outsourceLitigaFlag: string;
  odDaysStart: number;
  odDaysEnd: number;
};

export type CsUserAreaUpdateRequest = CsUserAreaSaveRequest;

export type CsUserAreaRemoveRequest = CsUserAreaSaveRequest;
