import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

/**
 * 账户减免项接口
 */
export interface accountIdsMapItem {
  account_id?: string | null;
  principle_overdue_amt?: number | string | null;
  interest_overdue_amt?: number | string | null;
  column19?: number | string | null;
}

export interface UserPositionItem {
  positionId?: string | null;
  position_id?: string | null;
}

export interface PreWaiveOffUserItem {
  userId: string;
  userNameCn?: string | null;
  userNameEn?: string | null;
  positions?: UserPositionItem[] | null;
}

/**
 * 预减免响应接口
 */
export interface ReWaiveOffResponse {
  userList: PreWaiveOffUserItem[];
  accountIdsMap: accountIdsMapItem[];
  caseId: string;
  taskId: string;
  parentPositionId?: string | null;
  totalInt?: number | null;
}

export interface FeeWaiveRequestDto {
  userId: string;
  positionId: string;
  caseId: string;
  realName: string;
  taskId: string;
  contractEtc: string;
  waiveAmt: string;
  waiveType: string;
  waivePercent: string;
  chargeTypeName: string;
  approver: string;
  waiveReason: string;
  parentPositionId: string;
  odiFromdte: string;
  odiTodte: string;
}

/**
 * 减免审批请求体
 */
export interface FeeWaiveOffApproveRequest {
  /** 格式: userId:positionId；为空则后端用当前登录用户 */
  approver?: string | null;
  procInstId?: string | null;
  comments?: string | null;
  overMaxWaiveAmt?: string | null;
}

/**
 * 减免申请服务
 */
@Injectable({
  providedIn: 'root'
})
export class WaiveOffApplyService {
  private http = inject(BaseHttpService);

  /**
   * 获取预减免信息
   * @param accountId 账户ID（后端接收 String）
   * @param caseId 案件ID
   * @param taskId 任务ID
   */
  getPreFeeWaiveOff(accountId: string, caseId: string, taskId: string): Observable<ReWaiveOffResponse> {
    return this.http.get<ReWaiveOffResponse>('/waiveoff/apply', { accountId, caseId, taskId });
  }

  /**
   * 提交减免申请
   * @param feeWaiveRequestDto 费用减免申请请求体
   * @param fileUp 上传附件（可选）
   */
  submitWaiveOff(feeWaiveRequestDto: FeeWaiveRequestDto, fileUp?: File): Observable<unknown> {
    const formData = new FormData();
    formData.append('feeWaiveRequestDto', new Blob([JSON.stringify(feeWaiveRequestDto)], { type: 'application/json' }));
    if (fileUp) {
      formData.append('fileUp', fileUp, fileUp.name);
    }
    return this.http.post('/waiveoff/apply', formData);
  }
}
