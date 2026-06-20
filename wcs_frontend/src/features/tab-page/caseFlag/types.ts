export type CaseFlagAddressSection = {
  borrower?: string | null;
  coborrower?: string | null;
  guarantor?: string | null;
};

export type CaseFlagItem = {
  label: string;
  value?: string | null;
  blankWhenEmpty?: boolean;
  highlight?: boolean;
};

export type CaseFlagTabDto = {
  homeAddress?: CaseFlagAddressSection | null;
  unitAddress?: CaseFlagAddressSection | null;
  fraudCode?: string | null;
  clientGroupCode?: string | null;
  strawBuyer?: string | null;
  fieldFlag?: string | null;
  vehicleFlag?: string | null;
  gpsFlag?: string | null;
  collectionPauseFlag?: string | null;
  signJurisdictionFlag?: string | null;
  ncaWriteoffFlag?: string | null;
  manualRiskFlag?: string | null;
  lostContactFlag?: string | null;
  litigaFlag?: string | null;
  mortageFlag?: string | null;
};
