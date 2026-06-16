import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface ApproveTrackingItem {
  borrower: string;
  accountId: string | null;
  title: string;
  applyMan: string;
  nodeName: string;
  createDate: string;
  status: string;
  statusText: string;
  currentUser: string;
  lastApproveDate: string;
  memo: string;
}

export interface ApproveTrackingResponse {
  taskList: {
    items: any[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  };
  borrow: string;
  state: string;
}

@Injectable({
  providedIn: 'root'
})
export class ApproveTrackingService {
  private http = inject(BaseHttpService);

  /**
   * 获取审批进度列表
   */
  getApproveTracking(caseId: string, params: { pageNo?: number; pageSize?: number }): Observable<ApproveTrackingResponse> {
    return this.http.get<ApproveTrackingResponse>('/approve/inquery/viewApproveInfo', {
      caseId,
      pageNo: params.pageNo || 1,
      pageSize: params.pageSize || 10
    });
  }

  /**
   * 转换状态文本
   */
  getStatusText(status: string): string {
    const statusMap: Record<string, string> = {
      '0': '审核中',
      '1': '已通过',
      '2': '已拒绝',
      '3': '已撤销'
    };
    return statusMap[status] || status;
  }

  /**
   * 映射数据
   */
  mapApproveTrackingData(items: any[], borrower: string): ApproveTrackingItem[] {
    return items.map(item => ({
      borrower: borrower,
      accountId: item.account_id,
      title: item.title,
      applyMan: item.apply_man,
      nodeName: item.node_def_name_cn,
      createDate: item.create_date,
      status: item.status,
      statusText: this.getStatusText(item.status),
      currentUser: item.current_user_id,
      lastApproveDate: item.last_approve_date,
      memo: item.memo
    }));
  }
}
