export type DdPaymentFilter = 'success' | 'failure';

export type DdPaymentRow = {
  valueDate?: string | null;
  paymentAmount?: string | null;
  payerName?: string | null;
  bankCode?: string | null;
  payerAccountNo?: string | null;
  deductionResult?: string | null;
  bankMemo?: string | null;
  receiptStatus?: string | null;
};

export type DdPaymentTabDto = {
  deductionResult: DdPaymentFilter;
  exportable: boolean;
  rows: DdPaymentRow[];
};

export type DdPaymentExportResponse = {
  blob: Blob;
  fileName: string;
};
