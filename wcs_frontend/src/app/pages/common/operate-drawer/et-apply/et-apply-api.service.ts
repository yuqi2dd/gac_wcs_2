import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

/**
 * 提前结清试算数据
 */
export interface EtApplyTrialData {
  accountId: string;
  caseId: string;
  waiveAmt: number;
  settlementAmount?: number;
  etChargePercent?: number;
  validList: Array<{
    id: string;
    value: string;
    selected: string;
  }>;
  taskId: string;
  customerName: string;
}

/**
 * 提前结清试算请求
 */
export interface EtApplyTrialRequest {
  taskId: string;
  caseId: string;
  accountId: string;
  loanAccountNumber?: string | null;
  clientDate?: string;
  etChargePct?: string;
  waive: string;
  waiveAmt?: string;
}

/**
 * 提前结清试算响应
 */
export interface EtApplyTrialResponse {
  accountId: string;
  loanAccountNumber?: string | null;
  caseId: string;
  clientDate?: string;
  waiveAmt: string;
  etChargePct: string;
  validList: Array<{
    id: string;
    value: string;
    selected?: boolean;
  }>;
  settlementAmount: number;
  taskId: string;
  customerName: string;
}

@Injectable({
  providedIn: 'root'
})
export class EtApplyApiService extends BaseHttpService {
  /**
   * 获取提前结清试算数据
   */
  getEtApplyTrial(taskId: string, caseId: string, accountId: string): Observable<EtApplyTrialData> {
    return this.get<EtApplyTrialData>('/prepayment/trial', { taskId, caseId, accountId });
  }

  /**
   * 执行提前结清试算
   */
  calculateTrial(request: EtApplyTrialRequest): Observable<EtApplyTrialResponse> {
    return this.post<EtApplyTrialResponse>('/prepayment/trial/result', request, {
      needSuccessInfo: true,
      successMsg: '试算成功'
    });
  }
}
