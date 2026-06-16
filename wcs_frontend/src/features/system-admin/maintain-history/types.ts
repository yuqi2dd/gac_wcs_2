export type MaintainHistoryRecord = {
  logId: string;
  modleType?: string | null;
  operateType?: string | null;
  operator?: string | null;
  operateTime?: string | null;
  content?: string | null;
};

export type MaintainHistoryFilters = Partial<
  Pick<MaintainHistoryRecord, 'modleType' | 'operateType' | 'operator'>
>;

