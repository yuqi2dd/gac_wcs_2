export type CarInfoOption = {
  value: string;
  label: string;
};

export type CarInfoRow = {
  carInfoId?: string | null;
  caseId?: string | null;
  contractNo?: string | null;
  vehicleNo?: string | null;
  carColor?: string | null;
  isStrawbuyer?: string | null;
  isGps?: string | null;
  vinNbr?: string | null;
  engineNo?: string | null;
  assetModelDsc?: string | null;
  carYear?: string | null;
  isReposs?: string | null;
  repossPerson?: string | null;
  isSell?: string | null;
  beforeRepossStatus?: string | null;
  carLocation?: string | null;
  carAppearance?: string | null;
  carStatus?: string | null;
  carStatusInfo?: string | null;
  carControlman?: string | null;
  carControlmanRel?: string | null;
  carControlmanPhone?: string | null;
  carControlmanName?: string | null;
  carControlmanAddr?: string | null;
  drivingDistance?: string | null;
  createTime?: string | null;
};

export type CarInfoForm = {
  carInfoId?: string | null;
  caseId: string;
  contractNo?: string | null;
  vehicleNo?: string | null;
  carColor?: string | null;
  isStrawbuyer?: string | null;
  isGps?: string | null;
  vinNbr?: string | null;
  engineNo?: string | null;
  assetModelDsc?: string | null;
  carYear?: string | null;
  isReposs?: string | null;
  repossPerson?: string | null;
  isSell?: string | null;
  beforeRepossStatus?: string | null;
  carLocation?: string | null;
  carAppearance?: string | null;
  carStatus?: string | null;
  carStatusInfo?: string | null;
  carControlman?: string | null;
  carControlmanRel?: string | null;
  carControlmanPhone?: string | null;
  carControlmanName?: string | null;
  carControlmanAddr?: string | null;
  drivingDistance?: string | null;
};

export type CarInfoOptions = {
  yesNoOptions: CarInfoOption[];
  beforeRepossStatusOptions: CarInfoOption[];
  carAppearanceOptions: CarInfoOption[];
  carStatusOptions: CarInfoOption[];
  carControlmanOptions: CarInfoOption[];
  carControlmanRelOptions: CarInfoOption[];
};

export type CarInfoTabDto = {
  rows: CarInfoRow[];
  form: CarInfoForm;
  editable: boolean;
  options: CarInfoOptions;
};
