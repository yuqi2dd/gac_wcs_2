import { Injectable, inject } from '@angular/core';
import { Observable, switchMap } from 'rxjs';

import { FormModalService } from '@shared/components/form-modal/form-modal.service';

import { EtApplyApiService, EtApplyTrialData } from './et-apply-api.service';
import { getEtApplyFormConfig } from './et-apply-form.config';

export interface EtApplyData {
  caseId: string;
  accountId?: string;
  taskId?: string;
}

@Injectable({
  providedIn: 'root'
})
export class EtApplyService {
  private formModalService = inject(FormModalService);
  private apiService = inject(EtApplyApiService);

  /**
   * 打开提前结清试算模态框
   */
  open(data: EtApplyData, title: string): Observable<any> {
    const taskId = data.taskId || '';
    const accountId = data.accountId || '';

    return this.apiService.getEtApplyTrial(taskId, data.caseId, accountId).pipe(
      switchMap(trialData => {
        const config = this.buildFormConfig(trialData);
        const contextData = this.buildContextData(data, trialData);
        config.title = title;
        return this.formModalService.open(config, contextData);
      })
    );
  }

  /**
   * 构建表单配置
   */
  private buildFormConfig(trialData: EtApplyTrialData) {
    const config = getEtApplyFormConfig(this.apiService);

    config.initialData = {
      accountId: trialData.accountId || '',
      customerName: trialData.customerName || '',
      clientDate: '',
      etChargePercent: trialData.etChargePercent || 5, // 默认5%
      waive: trialData.validList?.find((item: any) => item.selected)?.value || 'N',
      waiveAmt: trialData.waiveAmt || 0,
      settlementAmt: 0 // 初始不显示
    };

    return config;
  }

  /**
   * 构建上下文数据
   */
  private buildContextData(data: EtApplyData, trialData: EtApplyTrialData) {
    return {
      taskId: data.taskId || trialData.taskId,
      caseId: data.caseId,
      accountId: data.accountId || trialData.accountId,
      customerName: trialData.customerName
    };
  }
}
