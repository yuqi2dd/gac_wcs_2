export type TaskReassignFilters = {
  caseType?: string;
  bpName?: string;
  province?: string;
  city?: string;
  region?: string;
  taskUser?: string;
  psName?: string;
  overdueDaysStart?: string;
  overdueDaysEnd?: string;
  overdueAmountStart?: string;
  overdueAmountEnd?: string;
  lastActionCode?: string;
  contractNo?: string;
};

export type TaskReassignRecord = {
  taskId: string;
  businessPartnerName?: string | null;
  overdueDays?: number | null;
  totalOverdueAmount?: string | null;
  contractNo?: string | null;
  taskCategoryName?: string | null;
  stateName?: string | null;
  cityName?: string | null;
  regionName?: string | null;
  taskUserOrPositionName?: string | null;
  lastCollectionCode?: string | null;
  followUpPsName?: string | null;
};

export type TaskReassignAssigneeOption = {
  value: string;
  label: string;
};

export type TaskReassignBatchRequest = {
  taskIds?: string[];
  selectScope: 'PAGE' | 'ALL';
  filters?: TaskReassignFilters;
  targetPsUserId: string;
};

export type TaskReassignCancelRequest = {
  taskIds?: string[];
  selectScope: 'PAGE' | 'ALL';
  filters?: TaskReassignFilters;
};

export type TaskReassignBatchResult = {
  updatedCount: number;
};
