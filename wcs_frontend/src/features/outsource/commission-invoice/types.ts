/** 外包佣金发票列表行 */
export type CommissionInvoiceDto = {
  seq: string;
  companyId: string;
  companyName: string;
  settlementAmt?: number;
  settlementMonth?: string;
  createDt?: string;
  createUser?: string;
  atmtName?: string;
  /** 当前登录用户是否为创建人，决定是否展示删除 */
  canDelete: boolean;
};

export type CommissionInvoiceOption = {
  value: string;
  label: string;
};

export type CommissionInvoiceQueryResponse = {
  items: CommissionInvoiceDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type CommissionInvoicePreAddResponse = {
  agents: CommissionInvoiceOption[];
};

export type CommissionInvoiceQueryParams = {
  companyId?: string;
  companyName?: string;
  settlementMonth?: string;
  page: number;
  size: number;
};
