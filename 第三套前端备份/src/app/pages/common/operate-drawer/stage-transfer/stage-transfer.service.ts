import { Injectable, inject } from '@angular/core';
import { Observable, switchMap, of } from 'rxjs';

import { FormModalService } from '@shared/components/form-modal/form-modal.service';

import { StageTransferApiService, StageTransferSaveRequest, StageTransferPreviewData } from './stage-transfer-api.service';
import { getStageTransferFormConfig } from './stage-transfer-form.config';

export interface StageTransferData {
  caseId: string;
  taskId: string;
}

@Injectable({
  providedIn: 'root'
})
export class StageTransferService {
  private formModalService = inject(FormModalService);
  private apiService = inject(StageTransferApiService);

  /**
   * 打开转阶段模态框
   */
  open(data: StageTransferData, title: string): Observable<any> {
    return this.apiService.getStageTransferPreview(data.taskId, data.caseId).pipe(
      switchMap(previewData => {
        const config = this.buildFormConfig(previewData);
        const contextData = this.buildContextData(data, previewData);
        config.title = title;
        return this.formModalService.open(config, contextData).pipe(switchMap(formResult => (formResult ? this.saveStageTransfer(data, previewData, formResult) : of(null))));
      })
    );
  }

  /**
   * 构建表单配置
   */
  private buildFormConfig(previewData: StageTransferPreviewData) {
    const config = getStageTransferFormConfig();

    const approverField = config.fields.find(f => f.field === 'approver');
    if (approverField && previewData.userList) {
      approverField.selectOptions = previewData.userList.map((user: any) => ({
        label: `${user.userNameCn} (${user.userId})`,
        value: user.userId
      }));
    }

    config.initialData = {
      currentStage: `${previewData.caseType?.caseTypeId} (${previewData.caseType?.caseTypeNameCn})` || '',
      currentUser: previewData.taskAssignee || ''
    };

    return config;
  }

  /**
   * 构建上下文数据
   */
  private buildContextData(data: StageTransferData, previewData: StageTransferPreviewData) {
    return {
      caseId: data.caseId,
      taskId: data.taskId,
      parentPositionId: previewData.parentPositionId,
      currStage: previewData.caseType?.caseTypeNameCn || ''
    };
  }

  /**
   * 保存转阶段
   */
  private saveStageTransfer(data: StageTransferData, previewData: StageTransferPreviewData, formResult: any) {
    const request: StageTransferSaveRequest = {
      taskId: data.taskId,
      caseId: data.caseId,
      parentPositionId: previewData.parentPositionId,
      approver: formResult.approver,
      currStage: previewData.caseType?.caseTypeNameCn || '',
      expectedTo: formResult.transferTo,
      comment: formResult.comment || ''
    };

    return this.apiService.saveStageTransfer(request);
  }
}
