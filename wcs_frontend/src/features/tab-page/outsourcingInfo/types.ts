export type OutsourcingInfoCurrent = {
  currentOutsourcingCompany?: string | null;
  commitment?: string | null;
  currentHand?: string | null;
  placDate?: string | null;
  dueDate?: string | null;
  placAmount?: string | null;
  outsourcingRepresentative?: string | null;
  contactPhone?: string | null;
  assignOverdueDd?: string | null;
  assignPerson?: string | null;
};

export type OutsourcingInfoHistoryRow = {
  company?: string | null;
  commitment?: string | null;
  hand?: string | null;
  placDate?: string | null;
  dueDate?: string | null;
  placAmount?: string | null;
  assignOverdueDd?: string | null;
  assignPerson?: string | null;
};

export type OutsourcingInfoTabDto = {
  currentOutsourcing: OutsourcingInfoCurrent;
  historyVisible: boolean;
  historyRecords: OutsourcingInfoHistoryRow[];
};
