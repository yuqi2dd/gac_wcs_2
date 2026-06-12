import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface RepaymentPlanItem {
  // PK 字段
  accountId: string;
  repaymentPeriod: number;

  // 既有字段
  repaymentDate: string;
  monthlyPayablePrincipal: number;
  monthlyPayableInterest: number;
  monthlyInterest: number;
  monthlyPayableAmount: number;
  settlementAmount: number;
  settlementDate: string;
  overdueDays: number;
  principal: number;
  interest: number;
  penalty: number;

  // 新增扩展字段
  programCode: string;
  productCode: string;
  paymentSchemeCode: string;
  orderAmount: number;
  billingCycle: number;
  totalInstallmentTerm: number;
}

export interface RepaymentPlanResponse {
  caseId: string;
  accountId: string;
  plans: RepaymentPlanItem[];
}

@Injectable({
  providedIn: 'root'
})
export class RepaymentPlanService {
  http = inject(BaseHttpService);

  // V2: 使用 caseId 调用新 API（后端通过 caseId 查 accountId）
  getRepaymentPlan(caseId: string): Observable<RepaymentPlanResponse> {
    return this.http.get<RepaymentPlanResponse>(`/api/task-detail/repayment-plan/${caseId}`);
  }
}
