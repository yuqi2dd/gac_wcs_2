import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

// ─── Request DTO ────────────────────────────────────────────
export interface DashboardQueryRequest {
  viewMode: 'DAILY' | 'MTD' | 'CUSTOM';
  startDate?: string;   // yyyy-MM-dd, required when CUSTOM
  endDate?: string;     // yyyy-MM-dd, required when CUSTOM
  month?: string;       // yyyy-MM, optional for MTD
  collectorId?: string;
  teamId?: string;
}

// ─── F1: Productivity Dashboard (FSD 2.2.1) ────────────────
export interface ProductivityKpiRsp {
  assigned: number;
  totalCalls: number;
  dailyCalls: number;
  contacted: number;
  ptpCount: number;
  ptpKept: number;
  collectedAmount: number;
  collectedAccounts: number;
  noActionToday: number;
  contactRate: number;
  ptpContactRate: number;
  ptpKeptRate: number;
  productivity: number;
}

export interface ProductivityCollectorRowRsp {
  collectorId: string;
  collectorName: string;
  calls: number;
  contacted: number;
  ptpCount: number;
  ptpKept: number;
  collectedAmount: number;
  contactRate: number;
  noActionToday: number;
}

export interface ProductivityDashboardRsp {
  kpi: ProductivityKpiRsp;
  collectors: ProductivityCollectorRowRsp[];
  asOfDate: string;
}

// ─── F2: Collected Amount (FSD 2.2.2) ──────────────────────
export interface CollectedAmountCollectorRowRsp {
  collectorId: string;
  collectorName: string;
  paymentDate: string;
  mtdCollectedAmount: number;
  dailyAvgCollectedAmount: number;
  mtdCollectedAccounts: number;
  dailyAvgCollectedAccounts: number;
  accountId: string;
}

export interface CollectedAmountRsp {
  totalMtdAmount: number;
  totalDailyAvgAmount: number;
  totalMtdAccounts: number;
  totalDailyAvgAccounts: number;
  collectors: CollectedAmountCollectorRowRsp[];
  asOfDate: string;
  month: string;
}

// ─── F3: Collector Assignment (FSD 2.2.3) ──────────────────
export interface CollectorAssignmentRowRsp {
  collectorId: string;
  collectorName: string;
  customerCount: number;
  customerPercentage: number;
  accountCount: number;
  accountPercentage: number;
  assignedAmount: number;
  amountPercentage: number;
}

export interface CollectorAssignmentRsp {
  totalCustomers: number;
  totalAccounts: number;
  totalAmount: number;
  collectors: CollectorAssignmentRowRsp[];
  asOfDate: string;
  viewMode: string;
}

// ─── F4: Daily Performance (FSD 2.2.4) ─────────────────────
export interface DailyPerformanceCollectorRowRsp {
  collectorId: string;
  collectorName: string;
  totalCalls: number;
  dailyCalls: number;
  contacted: number;
  contactRate: number;
}

export interface DailyPerformanceRsp {
  totalCalls: number;
  dailyCalls: number;
  contacted: number;
  contactRate: number;
  workingDays: number;
  collectors: DailyPerformanceCollectorRowRsp[];
  asOfDate: string;
  viewMode: string;
}

// ─── F5: Account Status (FSD 2.2.5) ────────────────────────
export interface AccountStatusCollectorRowRsp {
  collectorId: string;
  collectorName: string;
  contacted: number;
  uncontacted: number;
  ptpCount: number;
  noAction: number;
  ptpAmount: number;
}

export interface AccountStatusDashboardRsp {
  totalContacted: number;
  totalUncontacted: number;
  totalPtp: number;
  totalNoAction: number;
  totalPtpAmount: number;
  collectors: AccountStatusCollectorRowRsp[];
  asOfDate: string;
}

// ─── Service ────────────────────────────────────────────────
@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private http = inject(BaseHttpService);
  private baseUrl = '/api/dashboard';

  getProductivity(req: DashboardQueryRequest): Observable<ProductivityDashboardRsp> {
    return this.http.post<ProductivityDashboardRsp>(`${this.baseUrl}/productivity`, req);
  }

  exportProductivity(req: DashboardQueryRequest): Observable<Blob> {
    return this.http.downLoadWithBlob(`${this.baseUrl}/productivity/export`, req);
  }

  getCollectedAmount(req: DashboardQueryRequest): Observable<CollectedAmountRsp> {
    return this.http.post<CollectedAmountRsp>(`${this.baseUrl}/collected-amount`, req);
  }

  getCollectorAssignment(req: DashboardQueryRequest): Observable<CollectorAssignmentRsp> {
    return this.http.post<CollectorAssignmentRsp>(`${this.baseUrl}/collector-assignment`, req);
  }

  getDailyPerformance(req: DashboardQueryRequest): Observable<DailyPerformanceRsp> {
    return this.http.post<DailyPerformanceRsp>(`${this.baseUrl}/daily-performance`, req);
  }

  getAccountStatus(req: DashboardQueryRequest): Observable<AccountStatusDashboardRsp> {
    return this.http.post<AccountStatusDashboardRsp>(`${this.baseUrl}/account-status`, req);
  }
}
