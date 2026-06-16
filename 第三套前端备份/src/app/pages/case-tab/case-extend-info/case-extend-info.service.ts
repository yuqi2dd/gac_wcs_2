import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface CaseInfoExtendRsp {
  tdrInstallmentPlan: string;
  riskLevel: string;
  writeOffFlag: string;
  writeOffDate: string | null;
  chargeOffFlag: string;
  blockCode: string;
  tdrFlag: string;
  firstPaymentDefault: string;
  applicationScore: number;
  behaviourScore: number;
  memo: string;
  ptpBrokenCount: number;
}

@Injectable({
  providedIn: 'root'
})
export class CaseExtendInfoService {
  http = inject(BaseHttpService);

  getCaseExtendInfo(caseId: string): Observable<CaseInfoExtendRsp> {
    return this.http.get<CaseInfoExtendRsp>(`/api/collection-query/case-extend/${caseId}`);
  }
}
