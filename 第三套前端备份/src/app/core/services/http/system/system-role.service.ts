import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../base-http.service';
import { PageInfo, SearchCommonVO } from '../../types';

export interface SystemRole {
  roleId: string;
  roleName?: string | null;
  roleNameEn?: string | null;
  roleDesc?: string | null;
  roleDescEn?: string | null;
}

export type RoleCreateRequest = SystemRole;
export type RoleUpdateRequest = Omit<SystemRole, 'roleId'>;

@Injectable({
  providedIn: 'root'
})
export class SystemRoleService {
  private http = inject(BaseHttpService);

  query(param: SearchCommonVO<Partial<SystemRole>>): Observable<PageInfo<SystemRole>> {
    return this.http.post('/role/query', param);
  }

  getDetail(roleId: string): Observable<SystemRole> {
    return this.http.get(`/role/detail/${encodeURIComponent(roleId)}`);
  }

  create(req: RoleCreateRequest): Observable<void> {
    return this.http.post('/role/create', req, { needSuccessInfo: true });
  }

  update(roleId: string, req: RoleUpdateRequest): Observable<void> {
    return this.http.put(`/role/update/${encodeURIComponent(roleId)}`, req, { needSuccessInfo: true });
  }

  delete(roleId: string): Observable<void> {
    return this.http.delete(`/role/delete/${encodeURIComponent(roleId)}`, undefined, { needSuccessInfo: true });
  }
}
