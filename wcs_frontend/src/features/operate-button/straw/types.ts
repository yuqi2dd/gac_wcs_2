export type CollectionTaskStrawOptionsResponse = {
  taskId: string;
  caseId: string;
  contractNo?: string | null;
  hasStrawbuyer: 'T' | 'F';
  strawbuyerName?: string | null;
  strawbuyerIdNumber?: string | null;
  strawbuyerContactPhone?: string | null;
  strawbuyerResidentialAddress?: string | null;
  strawbuyerWorkAddress?: string | null;
  strawbuyerUnitAddress?: string | null;
};

export type CollectionTaskStrawRequest = {
  hasStrawbuyer: 'T' | 'F';
  strawbuyerName?: string;
  strawbuyerIdNumber?: string;
  strawbuyerContactPhone?: string;
  strawbuyerResidentialAddress?: string;
  strawbuyerWorkAddress?: string;
  strawbuyerUnitAddress?: string;
};

export type CollectionTaskStrawSubmitResponse = {
  refreshScope: 'detail' | 'taskList' | 'caseList';
};
