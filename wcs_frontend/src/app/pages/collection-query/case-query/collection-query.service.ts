import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';

export interface SearchCommonVO<T> {
  pageSize: number;
  pageIndex: number;
  filters: T;
}

export interface PageResult<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface CaseQueryData {
  id: string;
  caseId: string;
  customerName: string;
  accountId: string;
  overdueDD: number;
  totalOdAmt: number;
  clientGroupCode: string | null;
  riskScore: string;
  riskLevel: string;
  caseDuePhase: string;
}

export type PageControl<T> = {
  size: number;
  page: number;
  filters: T
}

// F6: PTP 日期搜索请求
export interface PtpDateSearchRequest {
  ptpDateFrom: string;
  ptpDateTo: string;
  page: number;
  size: number;
}

// F7: 案件排序搜索请求
export interface CaseSortRequest {
  sortField: string;
  sortDirection: string;
  collectorId?: string;
  page: number;
  size: number;
}

// F8/F10: 操作历史响应
export interface OperationHistoryRsp {
  trackId: number;
  caseId: string;
  channel: string;
  actionType: string;
  actionResult: string;
  actionDate: string;
  operatorId: string;
  memo: string;
  phoneNumber: string;
}

@Injectable({
  providedIn: 'root'
})
export class CollectionQueryService {
  http = inject(BaseHttpService);

  /**
   * 获取案件查询列表
   */
  public getCaseQueryList(params: PageControl<any>): Observable<PageResult<CaseQueryData>> {
    return this.http.post<PageResult<CaseQueryData>>('/telecasequery/doquery', params);
  }

  public exportCases(params: PageControl<any>): Observable<Blob> {
    return this.http.downLoadWithBlob('/telecasequery/csv', params, { needSuccessInfo: false });
  }
    // export(req: ReportDataQueryRequest): Observable<Blob> {
    //   return this.http.downLoadWithBlob('/reportdataview/export', req, { needSuccessInfo: false });
    // }

  /**
   * 导出案件查询结果
   * @param params - 查询参数（与列表查询相同）
   * @returns Blob 对象
   */
  public exportCaseQueryList(params: PageControl<any>): Observable<Blob> {
    return this.http.downLoadWithBlob('/collection-query/case-query/export', params, {
      needSuccessInfo: false
    });
  }

  /**
   * F6: PTP 日期搜索
   */
  public searchByPtpDate(req: PtpDateSearchRequest): Observable<PageResult<CaseQueryData>> {
    return this.http.post<PageResult<CaseQueryData>>('/api/collection-query/search-by-ptp-date', req);
  }

  /**
   * F7: 案件排序搜索（20 字段排序）
   */
  public searchCases(req: CaseSortRequest): Observable<PageResult<CaseQueryData>> {
    return this.http.post<PageResult<CaseQueryData>>('/api/collection-query/cases', req);
  }

  /**
   * F8: 最后操作日期搜索
   */
  public searchByLastAction(startDate: string, endDate: string): Observable<OperationHistoryRsp[]> {
    return this.http.get<OperationHistoryRsp[]>('/api/collection-query/search-by-last-action', { startDate, endDate });
  }
}
