import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { PageInfo, SearchCommonVO } from '../../types';
import { BaseHttpService } from '../base-http.service';

export interface ReportCategory {
    reportCategoryId: string;
    reportCategoryName: string;
}

export type ReportCategoryDetail = {
    reportCategory: ReportCategory
}

@Injectable({
  providedIn: 'root'
})
export class ReportCategoryService {

  http = inject(BaseHttpService);

  public getReportCategory(param: SearchCommonVO<Partial<ReportCategory>>): Observable<PageInfo<ReportCategory>> {
    return this.http.post(`/reportcategory/query`, param);
  }
  public getDetail(reportCategoryId: string): Observable<ReportCategoryDetail> {
        return this.http.get(`/reportcategory/detail/${encodeURIComponent(reportCategoryId)}`);
      }

  public preAdd(): Observable<ReportCategory>{
        return this.http.post('/reportcategory/preAdd', { needSuccessInfo: true });
      }

  public create(req: ReportCategory): Observable<void> {
        return this.http.post('/reportcategory/add', req, { needSuccessInfo: true });
      }

  public update(req: ReportCategory): Observable<void> {
        return this.http.post(`/reportcategory/update`, req, { needSuccessInfo: true });
      }

  public delete(reportCategoryId: string): Observable<void> {
        return this.http.delete(`/reportcategory/delete/${encodeURIComponent(reportCategoryId)}`, undefined, { needSuccessInfo: true });
      }


}
