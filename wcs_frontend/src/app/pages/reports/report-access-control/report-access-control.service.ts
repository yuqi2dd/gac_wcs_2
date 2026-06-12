import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '../../../core/services/types';

export interface ReportAccessControl {
  roleReportId: number;
  roleId: string;
  roleName?: string;
  reportCategoryId: string;
  reportCategoryName?: string;
  reportTypeId: string;
  reportTypeName?: string;
  reportNumber: string;
  reportName?: string;
}

export interface RoleReportOption {
  value: string;
  label: string;
}

export interface ReportAccessControlDetail {
  roleReport?: ReportAccessControl;
  roleList: RoleReportOption[];
  reportCategoryList: RoleReportOption[];
  reportTypeList: RoleReportOption[];
  reportList: RoleReportOption[];
}

@Injectable({
  providedIn: 'root'
})
export class ReportAccessControlService {
  http = inject(BaseHttpService);

  public query(param: SearchCommonVO<Partial<ReportAccessControl>>): Observable<PageInfo<ReportAccessControl>> {
    return this.http.post(`/rolereport/query`, param);
  }

  public getDetail(roleReportId: number): Observable<ReportAccessControlDetail> {
    return this.http.get(`/rolereport/detail/${encodeURIComponent(String(roleReportId))}`);
  }

  public preAdd(): Observable<ReportAccessControlDetail> {
    return this.http.post('/rolereport/preAdd');
  }

  public create(req: Omit<ReportAccessControl, 'roleReportId'>): Observable<void> {
    return this.http.post('/rolereport/add', req, { needSuccessInfo: true });
  }

  public update(req: ReportAccessControl): Observable<void> {
    return this.http.post('/rolereport/update', req, { needSuccessInfo: true });
  }

  public delete(roleReportId: number): Observable<void> {
    return this.http.delete(`/rolereport/delete/${encodeURIComponent(String(roleReportId))}`, undefined, { needSuccessInfo: true });
  }
}
