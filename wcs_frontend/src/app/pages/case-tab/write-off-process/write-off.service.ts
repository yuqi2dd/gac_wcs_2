import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface WriteoffHisMap {
  entryId: string;
}
export interface writeoffs {
  writeoffId: string;
  caseId: string;
  accountId: string;
  accountNo: string;
  customername: string;
  writeOffFlag: 'Y' | 'N';
  cmswriteoffdate: string | null;
  ncaWriteoffFlag: 'Y' | 'N';
  remark: string;
  cmsremark: string | null;
  updatetime: string | null;
  userid: string | null;
  cmsPackagePrincipal: number | null;
  cmsPackageInterest: number | null;
  cmsPackageCharge: number | null;
  packagePrincipal: number | null;
  packageInterest: number | null;
  packageCharge: number | null;
  wcsInterest: number | null;
  wcsCharge: number | null;
  status: string;
  applyDate: string;
  checkTime: string | null;
  checkMan: string | null;
  applyPricipal: number | null;
  applyInterest: number | null;
  applyPenalty: number | null;
  applyCharge: number | null;
  approvedDate: string | null;
  parkingFee: number | null;
  rejectReason: string | null;
  ncaWriteoffDate: string;
}

export interface repayList {
  entryId: string;
  repaymentAmt: string;
  repaymentPerson: string;
  entryTime: string;
  entryPerson: string;
  postedFlag: string;
}

export interface WriteoffsHistoryItem {
  gobackUser: string;
  gobackTime: string;
  status: string;
}

export interface WriteoffInfoResponse {
  caseId: string;
  writeoffsHisMap: Record<string, WriteoffsHistoryItem | 'N'>;
  writeoffs: writeoffs;
  repayList: repayList[];
}

@Injectable({
  providedIn: 'root'
})
export class WriteoffInfoService {
  http = inject(BaseHttpService);

  getWriteoffInfo(caseId: string): Observable<WriteoffInfoResponse> {
    const params = {
      caseId
    };
    return this.http.get<WriteoffInfoResponse>(`/case/query/writeoff/view/${caseId}`, { params });
  }
}
