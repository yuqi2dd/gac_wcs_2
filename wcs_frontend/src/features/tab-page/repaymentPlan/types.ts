export type RepaymentPlanRow = {
  rentalId?: string | null;
  paymentDate?: string | null;
  principalSettledAmt?: string | null;
  interestSettledAmt?: string | null;
  monthlyInterestAmt?: string | null;
  compoundInterestAmt?: string | null;
  rentalAmt?: string | null;
  settleAmt?: string | null;
  principalOutstandingAmt?: string | null;
  actualPaymentDate?: string | null;
  overdueDays?: string | null;
};

export type RepaymentPlanTabDto = {
  rows: RepaymentPlanRow[];
};
