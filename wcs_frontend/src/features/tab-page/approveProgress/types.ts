export type ApproveProgressRow = {
  borrowerName?: string | null;
  contractNo?: string | null;
  nodeName?: string | null;
  applyMan?: string | null;
  createDate?: string | null;
  title?: string | null;
  status?: string | null;
  currentUser?: string | null;
  lastApproveDate?: string | null;
  instResult?: string | null;
};

export type ApproveProgressTabDto = {
  borrowerName?: string | null;
  page: number;
  size: number;
  total: number;
  rows: ApproveProgressRow[];
};
