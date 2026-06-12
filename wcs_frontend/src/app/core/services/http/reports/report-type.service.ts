import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { PageInfo, SearchCommonVO } from '../../types';
import { BaseHttpService } from '../base-http.service';

export interface ReportType {
    reportTypeId:string;
    reportTypeName: string;
    reportCategoryId: string;
    reportTypeDesc: string,
    isExport: number;
}

export interface ReportTypeQuery {
    reportType: ReportType;
    reportCategoryList: [{
    reportTypeId: string;
    reportTypeName: string;
  }];
}

export interface ReportTypePreAdd {
  reportType: {} | null;
  reportCategoryList: [{
    reportTypeId: string;
    reportTypeName: string;
  }];
}

export interface reportTypeDetail {
  reportType: ReportType | null;
  reportCategoryList: [{
    reportTypeId: string;
    reportTypeName: string;
  }];
}

export type ReportEntityCreateRequest = ReportType;
export type ReportEntityUpdateRequest = Omit<ReportType, 'reportTypeId'>;

@Injectable({
  providedIn: 'root'
})
export class ReportTypeService {

  http = inject(BaseHttpService);

  public getReportType(param: SearchCommonVO<Partial<ReportType>>): Observable<PageInfo<ReportTypeQuery>> {
    return this.http.post(`/reporttype/query`, param);
  }

  public getDetail(reportTypeId: string): Observable<reportTypeDetail> {
        return this.http.get(`/reporttype/detail/${encodeURIComponent(reportTypeId)}`);
      }

  public preAdd(): Observable<ReportTypePreAdd>{
        return this.http.post('/reporttype/preAdd', { needSuccessInfo: true });
      }

  public create(req: ReportEntityCreateRequest): Observable<void> {
        return this.http.post('/reporttype/add', req, { needSuccessInfo: true });
      }

  public update(req: ReportEntityUpdateRequest): Observable<void> {
        return this.http.post(`/reporttype/update`, req, { needSuccessInfo: true });
      }

  public delete(reportTypeId: string): Observable<void> {
        return this.http.delete(`/reporttype/delete/${encodeURIComponent(reportTypeId)}`, undefined, { needSuccessInfo: true });
      }

}
