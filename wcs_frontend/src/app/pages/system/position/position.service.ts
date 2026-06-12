import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';

export interface PositionTreeNode {
  id: string;
  parentId: string | null;
  name: string;
  nameEn?: string | null;
  desc?: string | null;
  isOutsource?: 'Y' | 'N' | null;
}

export interface PositionDetail {
  positionId: string;
  positionName: string;
  positionNameEn?: string | null;
  positionDesc?: string | null;
  parentPositionId: string;
  isOutsource?: 'Y' | 'N' | null;
}

export type PositionCreateRequest = PositionDetail;
export type PositionUpdateRequest = Omit<PositionDetail, 'positionId'>;

export interface PositionAssignedUser {
  userId: string;
  employeeNum?: string | null;
  userNameCn?: string | null;
  userNameEn?: string | null;
  phoneNum?: string | null;
  power?: number | null;
}

export interface PositionUserAssignment {
  userId: string;
  power?: number | null;
  capacity?: number | null;
}

export interface PositionAssignedRole {
  roleId: string;
  roleName?: string | null;
  roleNameEn?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class PositionService {
  private http = inject(BaseHttpService);

  getTree(): Observable<PositionTreeNode[]> {
    return this.http.get('/position/tree');
  }

  getDetail(positionId: string): Observable<PositionDetail> {
    return this.http.get(`/position/detail/${encodeURIComponent(positionId)}`);
  }

  create(req: PositionCreateRequest): Observable<void> {
    return this.http.post('/position/create', req, { needSuccessInfo: true });
  }

  update(positionId: string, req: PositionUpdateRequest): Observable<void> {
    return this.http.put(`/position/update/${encodeURIComponent(positionId)}`, req, { needSuccessInfo: true });
  }

  delete(positionId: string): Observable<void> {
    return this.http.delete(`/position/delete/${encodeURIComponent(positionId)}`, undefined, { needSuccessInfo: true });
  }

  getUsers(positionId: string): Observable<PositionAssignedUser[]> {
    return this.http.get(`/position/${encodeURIComponent(positionId)}/users`);
  }

  updateUsers(positionId: string, users: PositionUserAssignment[]): Observable<void> {
    return this.http.put(`/position/${encodeURIComponent(positionId)}/users`, { users }, { needSuccessInfo: true });
  }

  addUsers(positionId: string, userIds: string[]): Observable<void> {
    return this.http.post(`/position/${encodeURIComponent(positionId)}/users/add`, { userIds }, { needSuccessInfo: true });
  }

  deleteUser(positionId: string, userId: string): Observable<void> {
    return this.http.delete(`/position/${encodeURIComponent(positionId)}/users/delete/${encodeURIComponent(userId)}`, undefined, { needSuccessInfo: true });
  }

  updateUserPower(positionId: string, userId: string, power: number): Observable<void> {
    return this.http.put(`/position/${encodeURIComponent(positionId)}/users/update-power/${encodeURIComponent(userId)}`, { power }, { needSuccessInfo: true });
  }

  getRoles(positionId: string): Observable<PositionAssignedRole[]> {
    return this.http.get(`/position/${encodeURIComponent(positionId)}/roles`);
  }

  updateRoles(positionId: string, roleIds: string[]): Observable<void> {
    return this.http.put(`/position/${encodeURIComponent(positionId)}/roles`, { roleIds }, { needSuccessInfo: true });
  }
}
