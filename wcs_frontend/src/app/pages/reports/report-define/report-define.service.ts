import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '../../../core/services/types';

export interface ReportDefine {
  reportNumber: string;
  reportTypeId: string;
  reportTypeName?: string;
  reportCategoryId?: string;
  reportCategoryName?: string;
  reportName: string;
  reportPeriod?: string;
  rpSqlContent: string;
  sqlKey?: string;
  isSuccess: number;
}

export interface ReportTypeOption {
  reportTypeId: string;
  reportTypeName: string;
  reportCategoryId?: string;
}

export interface ReportDefineDetail {
  reportDefine: ReportDefine | null;
  reportCategoryList: ReportTypeOption[];
  reportTypeList: ReportTypeOption[];
}

@Injectable({
  providedIn: 'root'
})
export class ReportDefineService {
  http = inject(BaseHttpService);

  public query(param: SearchCommonVO<Partial<ReportDefine>>): Observable<PageInfo<ReportDefine>> {
    return this.http.post<PageInfo<ReportDefine>>(`/reportdefine/query`, param);
  }

  public getDetail(reportNumber: string): Observable<ReportDefineDetail> {
    return this.http.get(`/reportdefine/detail/${encodeURIComponent(reportNumber)}`);
  }

  public preAdd(): Observable<ReportDefineDetail> {
    return this.http.post('/reportdefine/preAdd');
  }

  public create(req: ReportDefine): Observable<void> {
    return this.http.post('/reportdefine/add', req, { needSuccessInfo: true });
  }

  public update(req: ReportDefine): Observable<void> {
    return this.http.post('/reportdefine/update', req, { needSuccessInfo: true });
  }

  public delete(reportNumber: string): Observable<void> {
    return this.http.delete(`/reportdefine/delete/${encodeURIComponent(reportNumber)}`, undefined, { needSuccessInfo: true });
  }
}
