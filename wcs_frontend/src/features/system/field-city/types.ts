export type FieldCityMappingType = 'FIELD' | 'CONTROLLER';

export type FieldCityState = {
  stateCode: string;
  stateName: string;
};

export type FieldCityCity = {
  stateCode: string;
  cityCode: string;
  cityName: string;
};

export type FieldCityPositionOption = {
  positionId: string;
  positionName: string;
};

export type FieldCityInitResponse = {
  mappingType: FieldCityMappingType;
  title: string;
  titleEn?: string | null;
  stateList: FieldCityState[];
  cityList: FieldCityCity[];
};

export type FieldCityItem = {
  cityCode: string;
  cityName: string;
  positionId: string;
  positionName: string;
  power: number;
};

export type FieldCityPageInfo = {
  pageIndex: number;
  pageSize: number;
  total: number;
  list: FieldCityItem[];
};

export type FieldCityQueryResponse = {
  mappingType: FieldCityMappingType;
  allCityMode: boolean;
  selectedCity?: FieldCityCity | null;
  page?: FieldCityPageInfo | null;
  list: FieldCityItem[];
};

export type FieldCityPreAddResponse = {
  mappingType: FieldCityMappingType;
  city?: FieldCityCity | null;
  candidates: FieldCityPositionOption[];
};

export type FieldCityDetail = {
  mappingType: FieldCityMappingType;
  cityCode: string;
  cityName: string;
  positionId: string;
  positionName: string;
  power: number;
};

export type FieldCityCreatePayload = {
  mappingType: FieldCityMappingType;
  cityCode: string;
  positionId: string;
  power: number;
};

export type FieldCityUpdatePayload = {
  mappingType: FieldCityMappingType;
  power: number;
};

export type FieldCityTableRecord = FieldCityItem & {
  stateCode: string;
  stateName: string;
};
