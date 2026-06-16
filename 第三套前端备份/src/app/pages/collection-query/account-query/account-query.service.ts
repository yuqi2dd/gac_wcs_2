import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';

export interface SearchCommonVO<T> {
  pageSize: number;
  pageIndex: number;
  filters: T;
  orderBy?: string;
  orderDir?: 'ASC' | 'DESC';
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

export interface AccountQueryData {
  caseId: string | null;
  accountId: string;
  customerName: string | null;
  idNo: string | null;
  overdueDate: string | null;
  overdueDays: number | null;
  accountStatus: string | null;
  inCollectionReason: string | null;
  inCollectionDate: string | null;
  borrowedAmount: number | null;
  accountStatementCycleDate: string | null;
  odPrincipleAmount: number | null;
  overdueInterest: number | null;
  totalOdAmt: number | null;
  paymentDD: string | null;
  financialProductNme: string | null;
}

export interface EnumItem {
  id: string;
  value: string;
}

@Injectable({
  providedIn: 'root'
})
export class AccountQueryService {
  http = inject(BaseHttpService);

  public getAccountQueryList(params: SearchCommonVO<any>): Observable<PageResult<AccountQueryData>> {
    return this.http.post<PageResult<AccountQueryData>>('/accountquery/doquery', params);
  }

  public exportAccountQueryList(params: SearchCommonVO<any>): Observable<Blob> {
    return this.http.downLoadWithBlob('/accountquery/csv', params, {
      needSuccessInfo: false
    });
  }

  public getEnumByType(type: string): Observable<EnumItem[]> {
    return this.http.get<EnumItem[]>('/accountquery/enums', { type });
  }
}
