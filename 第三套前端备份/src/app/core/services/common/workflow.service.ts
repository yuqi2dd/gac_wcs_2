import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

@Injectable({
  providedIn: 'root'
})
export class WorkflowService {
  private http = inject(BaseHttpService);

  private normalizeObjectName(objectName: string): string {
    return objectName.replace(/[\s_-]/g, '').toLowerCase();
  }

  /**
   * @param procInstId 流程实例ID
   * @param objectName 业务对象名称 (例如 'AgentRate', 'FeeWaiveoff' 等)
   * @returns 返回一个包含 'Y' 或 'N' 的字符串 Observable
   */
  public checkIsCanceled(procInstId: string, objectName: string): Observable<string> {
    const normalizedObjectName = this.normalizeObjectName(objectName);

    switch (normalizedObjectName) {
      case 'agentrate':
        return this.http.get<string>(`/agent/pre/approve/checkIsCancel`, { procInstId });
      case 'delaycase':
        return this.http.get<string>(`/outsorc/defer/checkIsCancel`, { procInstId });
      case 'transmitcase':
        return this.http.get<string>(`/transmit-case/checkIsCancel`, { procInstId });
      case 'stagetransfer':
        return this.http.get<string>(`/stage-transfer/check`, { procInstId });
      default:
        return this.http.get<string>(`/waiveoff/checkIsCancel`, { procInstId });
    }
  }
}
