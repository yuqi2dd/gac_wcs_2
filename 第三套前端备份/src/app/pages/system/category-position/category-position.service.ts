import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface TaskCategoryOption {
  taskCategoryId: string;
  taskCategoryNameCn?: string;
  taskCategoryNameEn?: string;
}

export interface CategoryPositionItem {
  taskCategoryId: string;
  taskCategoryName?: string;
  positionId: string;
  positionName?: string;
  power: number;
}

export interface CategoryPositionCandidate {
  positionId: string;
  positionName?: string;
}

export interface CategoryPositionPreAdd {
  taskCategoryId: string;
  taskCategoryName?: string;
  candidates: CategoryPositionCandidate[];
}

export interface CategoryPositionDetail {
  taskCategoryId: string;
  taskCategoryName?: string;
  positionId: string;
  positionName?: string;
  power: number;
}

@Injectable({
  providedIn: 'root'
})
export class CategoryPositionService {
  private http = inject(BaseHttpService);

  queryCategories(): Observable<TaskCategoryOption[]> {
    return this.http.get('/category-position/categories');
  }

  queryByCategory(taskCategoryId: string): Observable<CategoryPositionItem[]> {
    return this.http.get('/category-position/list', { taskCategoryId });
  }

  preAdd(taskCategoryId: string): Observable<CategoryPositionPreAdd> {
    return this.http.get('/category-position/pre-add', { taskCategoryId });
  }

  create(req: { taskCategoryId: string; positionId: string; power: number }): Observable<void> {
    return this.http.post('/category-position/create', req, { needSuccessInfo: true });
  }

  detail(taskCategoryId: string, positionId: string): Observable<CategoryPositionDetail> {
    return this.http.get(`/category-position/detail/${encodeURIComponent(taskCategoryId)}/${encodeURIComponent(positionId)}`);
  }

  update(taskCategoryId: string, positionId: string, req: { power: number }): Observable<void> {
    return this.http.put(`/category-position/update/${encodeURIComponent(taskCategoryId)}/${encodeURIComponent(positionId)}`, req, {
      needSuccessInfo: true
    });
  }

  delete(taskCategoryId: string, positionId: string): Observable<void> {
    return this.http.delete(`/category-position/delete/${encodeURIComponent(taskCategoryId)}/${encodeURIComponent(positionId)}`, undefined, {
      needSuccessInfo: true
    });
  }
}
