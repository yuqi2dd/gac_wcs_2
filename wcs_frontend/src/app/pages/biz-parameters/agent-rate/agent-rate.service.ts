import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface AgentRateDetail {
  agentId: string;
  agentName: string;
  rateFirst: number;
  rateSecond: number;
  rateThird: number;
  rateFour: number;
  rateFive: number;
  rateSix: number;
  rateSeven: number;
  rateEight: number;
}

export interface AgentRateOption {
  value: string;
  label: string;
}

export interface AgentRateQueryResponse {
  items: AgentRateDetail[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface AgentRateViewResponse {
  record: AgentRateDetail;
}

export interface AgentRatePreAddResponse {
  agents: AgentRateOption[];
}

export interface AgentRateSaveRequest {
  agentId: string;
  rateFirst: number;
  rateSecond: number;
  rateThird: number;
  rateFour: number;
  rateFive: number;
  rateSix: number;
  rateSeven: number;
  rateEight: number;
}

@Injectable({
  providedIn: 'root'
})
export class AgentRateService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/agentrate';

  query(page: number, size: number): Observable<AgentRateQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, { page, size });
  }

  view(agentId: string): Observable<AgentRateViewResponse> {
    return this.http.get(`${this.baseUrl}/view`, { agentId });
  }

  preAdd(): Observable<AgentRatePreAddResponse> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  add(request: AgentRateSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, request, { needSuccessInfo: true });
  }

  update(request: AgentRateSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, request, { needSuccessInfo: true });
  }

  delete(agentId: string): Observable<void> {
    return this.http.post(`${this.baseUrl}/delete`, { agentId }, { needSuccessInfo: true });
  }
}
