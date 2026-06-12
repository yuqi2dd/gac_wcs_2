import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface OperationLinkQueryResponse {
  items: OperationLinkRow[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
  operateList?: OperationLinkSelectOption[];
  caseTypeList?: OperationLinkSelectOption[];
  taskCategoryList?: OperationLinkSelectOption[];
  positionList?: OperationLinkSelectOption[];
}

export interface OperationLinkRow {
  id: string;
  type: string;
  typeNameCn: string | null; // 类型
  typeNameEn: string | null; // 类型
  isSme?: string | null; // 零售/SME
  isSmeNameCn?: string | null; // 零售/SME
  isSmeNameEn?: string | null; // 零售/SME
  operateCode: string | null; // 功能按钮
  operateName: string | null; // 功能按钮
  operateNameEn: string | null; // 功能按钮
  caseTypeId?: string | null; // 阶段
  caseTypeNameCn?: string | null; // 阶段
  caseTypeNameEn?: string | null; // 阶段
  taskCategoryId?: string | null; // 任务队列
  taskCategoryNameCn?: string | null; // 任务队列
  taskCategoryNameEn?: string | null; // 任务队列
  position?: string | null; // 岗位
  positionName?: string | null; // 岗位
  positionNameEn?: string | null; // 岗位
  buttonOrder?: number | null; // 排序
}

export interface OperationLinkAdd {
  type: string | null;// 类型
  isSme?: string | null;// 零售/SME
  operateCode: string | null;// 功能按钮
  caseTypeId: string | null;// 阶段
  taskCategoryId: string | null;// 任务队列
  position: string | null;// 岗位
  buttonOrder: number | null; // 排序
}

export interface OperationLinkSelectOption {
  id: string;
  nameCn: string;
  nameEn?: string | null;
}

export type OperationLinkPreAdd = {
  operateList: OperationLinkSelectOption[];
  caseTypeList: OperationLinkSelectOption[];
  taskCategoryList: OperationLinkSelectOption[];
  positionList: OperationLinkSelectOption[];
}

export interface OperationLinkSearchParam {
  type?: string | null;
  isSme?: string | null;
  position?: string | null;
  caseTypeId?: string | null;
  taskCategoryId?: string | null;
  operateCode?: string | null;
}

export type PageControl = {
  size: number;
  page: number;
  filters?: OperationLinkSearchParam;
}

@Injectable({ providedIn: 'root' })
export class OperationLinkService {
  private readonly http = inject(BaseHttpService);
  private readonly fetchUrl = '/wcs/operatetab/operatelink';

  public query(params: PageControl): Observable<OperationLinkQueryResponse> {
    const { filters, ...pageParams } = params;
    return this.http.get<OperationLinkQueryResponse>(`${this.fetchUrl}/query`, { ...pageParams, ...(filters || {}) });
  }

  public preAdd(): Observable<OperationLinkPreAdd> {
    return this.http.get(`${this.fetchUrl}/preadd`);
  }

  public create(req: OperationLinkAdd): Observable<void> {
    return this.http.post(`${this.fetchUrl}/add`, req, { needSuccessInfo: true });
  }

  public delete(id: string): Observable<void> {
    return this.http.post(`${this.fetchUrl}/delete`, { id }, { needSuccessInfo: true });
  }
}
