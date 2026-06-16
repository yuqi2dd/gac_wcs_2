import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface PortfolioFreqDetail {
  caseTypeId: string;
  caseTypeNameCn?: string | null;
  caseTypeNameEn?: string | null;
  caseTypeNameI18N?: string | null;
  pflFreq: number;
  updateBy?: string | null;
  updateUserNameCn?: string | null;
  updateUserNameEn?: string | null;
  updateUserNameI18N?: string | null;
  updateTime?: string | null;
}

export interface PortfolioFreqQueryResponse {
  items: PortfolioFreqDetail[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface PortfolioFreqUpdateRequest {
  caseTypeId: string;
  pflFreq: number;
}

@Injectable({
  providedIn: 'root'
})
export class PortfolioRateService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/portfolio/freq';

  query(page: number, size: number): Observable<PortfolioFreqQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, { page, size });
  }

  detail(caseTypeId: string): Observable<PortfolioFreqDetail> {
    return this.http.get(`${this.baseUrl}/detail`, { caseTypeId });
  }

  update(req: PortfolioFreqUpdateRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }
}
