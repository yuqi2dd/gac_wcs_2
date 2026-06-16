import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface outsourceHis {
  company: string;
  commitment: string;
  hand: string;
  placDate: string;
  dueDate: string;
  placAmount: string;
  AssignOverdueDD: string;
  AssignPerson: string;
}
export interface outsource {
  currentOutsourcingCompany: string;
  commitment: string;
  currentHand: string;
  placDate: string;
  dueDate: string;
  placAmount: string;
  ContactPhone: string;
  AssignOverdueDD: string;
  AssignPerson: string;
}

export interface WriteoffInfoResponse {
  outsource: outsource;
  outsourceHis: outsourceHis[];
  Power: string;
}

@Injectable({
  providedIn: 'root'
})
export class OutsourceInfoService {
  http = inject(BaseHttpService);

  getOutsourceInfo(caseId: string): Observable<WriteoffInfoResponse> {
    return this.http.get<WriteoffInfoResponse>(`/outsourcing/info`, { caseId });
  }
}
