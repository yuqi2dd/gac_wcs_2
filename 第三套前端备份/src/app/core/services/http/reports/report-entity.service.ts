import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { PageInfo, SearchCommonVO } from '../../types';
import { BaseHttpService } from '../base-http.service';

export interface ReportEntity {
    reportNumber: string;
    reportTypeId: string;
    reportName: string,
    reportPeriod: string;
    rpTemplateName: string;
    isSuccess: number;
}

export interface ReportEntityQuery {
    report: ReportEntity;
    reportTypeList: [{
      reportTypeId: string;
      reportTypeName: string;
    }];
    reportPeriodList: [
      {
        reportTypeId: string;
        reportTypeName: string;
      }
    ]
}

export interface ReportEntityPreAdd {
  report: {} | null;
  reportTypeList: [{
    reportTypeId: string;
    reportTypeName: string;
  }];
  reportPeriodList: [
    {
      reportTypeId: string;
      reportTypeName: string;
    }
  ]
}

export interface reportEntityDetail {
  report: ReportEntity | null;
  reportTypeList: [{
    reportTypeId: string;
    reportTypeName: string;
  }];
  reportPeriodList: [
    {
      reportTypeId: string;
      reportTypeName: string;
    }
  ]
}

export type ReportEntityCreateRequest = ReportEntity;
export type ReportEntityUpdateRequest = Omit<ReportEntity, 'ReportNumber'>;

@Injectable({
  providedIn: 'root'
})
export class ReportEntityService {

  http = inject(BaseHttpService);

  public getReportEntity(param: SearchCommonVO<Partial<ReportEntity>>): Observable<PageInfo<ReportEntityQuery>> {
    return this.http.post(`/report/query`, param);
  }

    getDetail(reportNumber: string): Observable<reportEntityDetail> {
      return this.http.get(`/report/detail/${encodeURIComponent(reportNumber)}`);
    }

    preAdd(): Observable<ReportEntityPreAdd>{
      return this.http.post('/report/preAdd', { needSuccessInfo: true });
    }

    create(req: ReportEntityCreateRequest): Observable<void> {
      return this.http.post('/report/add', req, { needSuccessInfo: true });
    }

    update(req: ReportEntityUpdateRequest): Observable<void> {
      return this.http.post(`/report/update`, req, { needSuccessInfo: true });
    }

    delete(ReportNumber: string): Observable<void> {
      return this.http.delete(`/report/delete/${encodeURIComponent(ReportNumber)}`, undefined, { needSuccessInfo: true });
    }

}
