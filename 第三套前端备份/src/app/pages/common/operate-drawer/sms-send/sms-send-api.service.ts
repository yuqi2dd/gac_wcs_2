import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

/**
 * SMS 发送接口响应数据
 */
export interface SmsSendPreviewData {
  totalOdAmt: number;
  templatelist: Array<{
    contentTemplateId: string;
    contentTemplateName: string;
  }>;
  receiverListSMS: Array<{
    cust_sex: string;
    phoneNbr: string;
    account_id: string;
    bpName: string;
    cust_id_nbr: string;
    case_id: string;
  }>;
  selectedPhoneNbr: string;
  hourlist: Array<{
    id: string;
    desc_en: string;
    value: string;
    desc_local: string;
  }>;
  selectedbpName: string;
  customerName: string;
  content: string;
}

/**
 * 模板切换响应数据
 */
export interface TemplateChangeData {
  ajaxString: string;
}

/**
 * 短信发送响应数据
 */
export interface SmsSendResponse {
  success: boolean;
  sendTime: string;
  messageId: string;
}

@Injectable({
  providedIn: 'root'
})
export class SmsSendApiService extends BaseHttpService {
  /**
   * 获取短信发送预览数据
   */
  getSmsSendPreview(caseId: string, taskTypeId: string): Observable<SmsSendPreviewData> {
    return this.get<SmsSendPreviewData>('/sms/pre/send', { caseId, taskTypeId });
  }

  /**
   * 切换短信模板
   */
  changeTemplate(caseId: string, contentTemplateId: string): Observable<TemplateChangeData> {
    return this.post<TemplateChangeData>('/sms/change/template', {
      caseId,
      contentTemplateId
    });
  }

  /**
   * 发送短信
   */
  sendSms(params: { caseId: string; accountId: string; phoneNumber: string; template: string; content: string; sendType: string; sendTime?: string; stage?: string }): Observable<SmsSendResponse> {
    return this.post<SmsSendResponse>('/sms/send', params, { needSuccessInfo: true });
  }
}
