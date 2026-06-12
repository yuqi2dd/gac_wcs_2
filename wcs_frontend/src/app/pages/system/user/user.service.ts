import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '../../../core/services/types';

export interface LegacyUser {
  userId: string;
  employeeNum?: string | null;
  employeeIdNum?: string | null;
  userNameCn?: string | null;
  userNameEn?: string | null;
  phoneNum?: string | null;
  phoneExtNum?: string | null;
  joinDate?: string | Date | null;
  dimissionDate?: string | Date | null;
  /** 允许登录的起止小时，取值范围为 0-24。 */
  loginS?: number | null;
  loginE?: number | null;
  pwdDteS?: string | Date | null;
  pwdDteE?: string | Date | null;
  haltCode?: 'Y' | 'N' | null;
  memo?: string | null;
}

export interface UserPositionDto {
  positionId: string;
  positionName?: string | null;
  positionNameEn?: string | null;
}

export interface UserRoleDto {
  roleId: string;
  roleName?: string | null;
  roleNameEn?: string | null;
}

export interface UserCreateRequest extends LegacyUser {
  password?: string | null;
}

export type UserUpdateRequest = Omit<UserCreateRequest, 'userId'>;

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private http = inject(BaseHttpService);

  query(param: SearchCommonVO<Partial<LegacyUser>>): Observable<PageInfo<LegacyUser>> {
    return this.http.post('/user/query', param);
  }

  getDetail(userId: string): Observable<LegacyUser> {
    return this.http.get(`/user/detail/${encodeURIComponent(userId)}`);
  }

  create(req: UserCreateRequest): Observable<void> {
    return this.http.post('/user/create', req, { needSuccessInfo: true });
  }

  update(userId: string, req: UserUpdateRequest): Observable<void> {
    return this.http.put(`/user/update/${encodeURIComponent(userId)}`, req, { needSuccessInfo: true });
  }

  delete(userId: string): Observable<void> {
    return this.http.delete(`/user/delete/${encodeURIComponent(userId)}`, undefined, { needSuccessInfo: true });
  }

  getPositions(userId: string): Observable<UserPositionDto[]> {
    return this.http.get(`/user/positions/${encodeURIComponent(userId)}`);
  }

  getRoles(userId: string): Observable<UserRoleDto[]> {
    return this.http.get(`/user/roles/${encodeURIComponent(userId)}`);
  }
}
