import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface ComplianceCheckRsp {
  allowed: boolean;
  reason: string | null;
}

export interface DialRsp {
  refId: string;
  status: string;
  message: string;
}

export interface DialReq {
  caseId: string;
  destination: string;
}

export interface CallRecordRsp {
  id: number;
  refId: string;
  uniqueId: string | null;
  caseId: string;
  agentId: string;
  agentName: string | null;
  source: string;
  destination: string;
  isManualDial: boolean;
  dialBegin: string | null;
  dialEnd: string | null;
  hangupTime: string | null;
  waitingTime: number | null;
  conversationTime: number | null;
  callStatus: string;
  callResult: string | null;
  cause: string | null;
  recordingUrl: string | null;
  createdAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class CallRecordsService {
  private http = inject(BaseHttpService);

  checkCompliance(caseId: string, destination: string): Observable<ComplianceCheckRsp> {
    return this.http.get<ComplianceCheckRsp>('/wcs/clicktocall/check-compliance', { caseId, destination });
  }

  dial(req: DialReq): Observable<DialRsp> {
    return this.http.post<DialRsp>('/wcs/clicktocall/dial', req);
  }

  manualDial(req: DialReq): Observable<DialRsp> {
    return this.http.post<DialRsp>('/wcs/clicktocall/manual-dial', req);
  }

  getRecords(caseId: string): Observable<CallRecordRsp[]> {
    return this.http.get<CallRecordRsp[]>(`/wcs/clicktocall/records/${caseId}`);
  }
}
