import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface TerminalUserOption {
  value: string;
  labelKey: string;
}

export interface TerminalUserRow {
  id: string;
  userId: string;
  terminalId: string;
  positionId: string;
  isValid: string;
  isValidLabel?: string | null;
  isMonitor: string;
  isMonitorLabel?: string | null;
  isLeader: string;
  isLeaderLabel?: string | null;
  createUser?: string | null;
  createDatetime?: string | null;
  updateUser?: string | null;
  updateDatetime?: string | null;
}

export interface TerminalUserDetail {
  id: string;
  userId: string;
  terminalId: string;
  positionId: string;
  isValid: string;
  isMonitor: string;
  isLeader: string;
  createUser?: string | null;
  createDatetime?: string | null;
  updateUser?: string | null;
  updateDatetime?: string | null;
}

export interface TerminalUserQueryResponse {
  items: TerminalUserRow[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface TerminalUserPreAddResponse {
  validOptions: TerminalUserOption[];
  monitorOptions: TerminalUserOption[];
  leaderOptions: TerminalUserOption[];
}

export interface TerminalUserCheckAddResponse {
  ajaxString?: string | null;
}

export interface TerminalUserQueryFilters {
  userId?: string | null;
  terminalId?: string | null;
  positionId?: string | null;
  isValid?: string | null;
}

export interface TerminalUserQueryParams {
  page: number;
  size: number;
  filters?: TerminalUserQueryFilters;
}

export interface TerminalUserCreateRequest {
  userId: string | null;
  terminalId: string | null;
  positionId: string | null;
  isValid: string | null;
  isMonitor: string | null;
  isLeader: string | null;
}

export interface TerminalUserUpdateRequest extends TerminalUserCreateRequest {
  id: string | null;
}

@Injectable({ providedIn: 'root' })
export class TerminalUserService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/terminal-user';

  query(params: TerminalUserQueryParams): Observable<TerminalUserQueryResponse> {
    const { filters, ...pageParams } = params;
    return this.http.get(`${this.baseUrl}/query`, { ...pageParams, ...(filters || {}) });
  }

  preAdd(): Observable<TerminalUserPreAddResponse> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  preUpdate(id: string): Observable<TerminalUserDetail> {
    return this.http.get(`${this.baseUrl}/preupdate`, { id });
  }

  checkAdd(userId: string, terminalId: string): Observable<TerminalUserCheckAddResponse> {
    return this.http.get(`${this.baseUrl}/checkadd`, { userId, terminalId });
  }

  create(req: TerminalUserCreateRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  update(req: TerminalUserUpdateRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  delete(id: string): Observable<void> {
    return this.http.post(`${this.baseUrl}/delete`, { id }, { needSuccessInfo: true });
  }
}
