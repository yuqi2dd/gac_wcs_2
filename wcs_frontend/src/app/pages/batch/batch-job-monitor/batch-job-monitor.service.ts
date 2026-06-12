import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface BatchJobMonitorRow {
  jobFullName: string;
  status: string;
  mode: string;
  lastScheduleTime: string;
  nextScheduleTime: string;
  dayStartTime?: string;
  dayEndTime?: string;
  intervalTime?: number;
}

export interface BatchTaskDetailItem {
  seq?: number;
  taskKey: string;
  taskName?: string;
  dependentSeq?: string;
  status: string;
  startTime: string;
  stopTime: string;
  logs?: BatchTaskLogItem[];
}

export interface BatchTaskLogItem {
  logTime: string;
  message: string;
}

export interface BatchTaskDetailResponse {
  jobFullName: string;
  bizDate: string;
  taskList: BatchTaskDetailItem[];
}

@Injectable({
  providedIn: 'root'
})
export class BatchJobMonitorService {
  private http = inject(BaseHttpService);

  queryJobs(bizDate?: string): Observable<BatchJobMonitorRow[]> {
    const params: Record<string, string> = {};
    if (bizDate) {
      params['bizDate'] = bizDate;
    }
    return this.http.get<BatchJobMonitorRow[]>('/batch-monitor/jobs', params);
  }

  queryTaskDetails(jobFullName: string, bizDate?: string): Observable<BatchTaskDetailResponse> {
    const params: Record<string, string> = { jobFullName };
    if (bizDate) {
      params['bizDate'] = bizDate;
    }
    return this.http.get<BatchTaskDetailResponse>('/batch-monitor/tasks', params);
  }
}
