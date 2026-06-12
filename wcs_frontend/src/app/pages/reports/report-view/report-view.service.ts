import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface ReportDataOption {
  value: string;
  label: string;
}

export interface ReportDataTreeNode {
  id: string;
  name: string;
  type: 'CATEGORY' | 'TYPE';
  children?: ReportDataTreeNode[];
}

export interface ReportDataViewInitResponse {
  tree: ReportDataTreeNode[];
  collectionOrgList: ReportDataOption[];
}

export interface ReportDataReportOption {
  reportNumber: string;
  reportName: string;
  reportTypeId: string;
  reportCategoryId: string;
  params: string[];
}

export interface ReportDataReportListResponse {
  reports: ReportDataReportOption[];
}

export interface ReportDataQueryRequest {
  reportNumber: string;
  beginDate?: string;
  endDate?: string;
  collectionOrg?: string;
  pageIndex?: number;
  pageSize?: number;
}

export interface ReportDataQueryResponse {
  reportNumber: string;
  reportName: string;
  pageIndex: number;
  pageSize: number;
  total: number;
  columns: string[];
  rows: Array<Record<string, string>>;
}

@Injectable({
  providedIn: 'root'
})
export class ReportViewService {
  private http = inject(BaseHttpService);

  init(): Observable<ReportDataViewInitResponse> {
    return this.http.get('/reportdataview/init');
  }

  getReportsByType(reportTypeId: string): Observable<ReportDataReportListResponse> {
    return this.http.get('/reportdataview/reports', { reportTypeId });
  }

  query(req: ReportDataQueryRequest): Observable<ReportDataQueryResponse> {
    return this.http.post('/reportdataview/query', req);
  }

  export(req: ReportDataQueryRequest): Observable<Blob> {
    return this.http.downLoadWithBlob('/reportdataview/export', req, { needSuccessInfo: false });
  }
}
