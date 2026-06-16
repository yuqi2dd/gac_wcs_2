import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../core/services/http/base-http.service';

// 原始 API 返回的数据结构
export interface StatDetail {
  count: number;
  detailMap: Record<string, number>;
}

export interface TaskStatResponse {
  categoryMap: Record<string, string>;
  positionMap: Record<string, string>;
  userMap: Record<string, string>;
  positionStat: Record<string, StatDetail>;
  userStat: Record<string, StatDetail>;
}

// 树状展示用的数据结构
export interface TaskStatTreeNode {
  id: string;
  name: string;
  count: number;
  type: 'position' | 'user';
  children?: TaskStatTreeNode[];
}

// 任务统计数据节点
export interface TaskStatisticsNode {
  id: string | null;
  pid: string | null;
  name: string | null;
  field1: number;
  field2: number;
  field3: number;
  field4: number;
  children?: TaskStatisticsNode[];
}

export interface ProgressTrendMetric {
  current: number[];
  previous: number[];
}

export interface ProgressTrendResponse {
  bizDate: string;
  previousBizDate: string;
  timeAxis: string[];
  ptpAmountTrend: ProgressTrendMetric;
  paymentAmountTrend: ProgressTrendMetric;
}

export interface UserTaskMonitorOption {
  id: string;
  name: string;
}

export interface UserTaskMonitorQueryRequest {
  positionId?: string;
  userId?: string;
}

export interface UserTaskMonitorRow {
  id: string;
  taskCategoryName: string;
  positionId: string;
  positionName: string;
  userId?: string | null;
  userName?: string | null;
  totalOdAmt: number;
  residueTotalAmt: number;
  processed: number;
  untreated: number;
}

@Injectable({
  providedIn: 'root'
})
export class CollectionMonitorService {
  http = inject(BaseHttpService);

  /**
   * 获取催收任务分布统计
   */
  public getTaskStatList(): Observable<TaskStatResponse> {
    return this.http.get<TaskStatResponse>('/task/monitor/statlist', {});
  }

  /**
   * 获取催收任务统计数据
   */
  public getTaskStatistics(): Observable<TaskStatisticsNode[]> {
    return this.http.get<TaskStatisticsNode[]>('/task/monitor/pretaskmonitor', {});
  }

  /**
   * 获取实时催收趋势数据
   */
  public getProgressTrend(): Observable<ProgressTrendResponse> {
    return this.http.get<ProgressTrendResponse>('/task/monitor/progress-trend', {});
  }

  public getUserTaskMonitorPositions(): Observable<UserTaskMonitorOption[]> {
    return this.http.get<UserTaskMonitorOption[]>('/task/monitor/user-task-monitor/positions', {});
  }

  public getUserTaskMonitorUsers(positionId: string): Observable<UserTaskMonitorOption[]> {
    return this.http.get<UserTaskMonitorOption[]>('/task/monitor/user-task-monitor/users', { positionId });
  }

  public queryUserTaskMonitor(req: UserTaskMonitorQueryRequest): Observable<UserTaskMonitorRow[]> {
    return this.http.post<UserTaskMonitorRow[]>('/task/monitor/user-task-monitor/query', req);
  }
}
