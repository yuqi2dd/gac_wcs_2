import { Injectable, inject } from '@angular/core';
import { Observable, map, switchMap, of } from 'rxjs';

import { FormModalService } from '@shared/components/form-modal/form-modal.service';

import { NzMessageService } from 'ng-zorro-antd/message';

import { FieldVisitApiService } from './field-visit-api.service';
import { getFieldVisitFormConfig } from './field-visit-form.config';

export interface FieldVisitData {
  caseId: string;
  taskId?: string;
  customerName?: string;
  overdueDD?: number;
  totalOdAmt?: number;
}

@Injectable({
  providedIn: 'root'
})
export class FieldVisitService {
  private formModalService = inject(FormModalService);
  private apiService = inject(FieldVisitApiService);
  private message = inject(NzMessageService);

  /**
   * 打开外访记录模态框
   */
  open(data: FieldVisitData, title: string = 'Field Visit'): Observable<any> {
    // 先获取预览数据
    return this.apiService.getFieldVisitPreview(data.caseId, data.taskId).pipe(
      switchMap(previewData => {
        // 获取表单配置
        const config = getFieldVisitFormConfig();

        const initialData = {
          borrower: previewData.customerName || data?.customerName || '',
          caseDuePhase: previewData.caseDuePhase || '',
          overdueDD: previewData.overdueDD?.toString() || data?.overdueDD?.toString() || '',
          totalOdAmt: previewData.totalOdAmt?.toString() || data?.totalOdAmt?.toString() || '',
          collector: previewData.collector || ''
        };

        // 将初始数据设置到 config 中
        config.initialData = initialData;

        // 打开表单模态框
        const result$ = this.formModalService
          .open(config, {
            caseId: data.caseId,
            taskId: data.taskId
          })
          .pipe(
            switchMap(result => {
              if (result) {
                // 保存外访记录
                return this.apiService
                  .saveFieldVisit({
                    caseId: data.caseId,
                    taskId: data.taskId,
                    addressType: result.addressType,
                    visitAddress: result.visitAddress,
                    visitObj: result.visitObj,
                    visitorOne: result.visitorOne,
                    visitorTwo: result.visitorTwo,
                    visitStartTime: result.visitStartTime,
                    visitEndTime: result.visitEndTime,
                    visitorResult: result.visitorResult,
                    visitorContent: result.visitorContent
                  })
                  .pipe(
                    map(saveResult => ({
                      ...result,
                      ...saveResult
                    }))
                  );
              }
              return of(null);
            })
          );

        setTimeout(() => {
          this.setupFormListeners();
        }, 200);

        return result$;
      })
    );
  }

  /**
   * 设置表单监听器
   */
  private setupFormListeners(): void {
    const modalInstance = this.formModalService.getLastModalInstance();
    if (!modalInstance) return;

    const formComponent = modalInstance.componentInstance;
    if (!formComponent || !formComponent.form) return;

    // 监听开始时间和结束时间的变化，确保开始时间不晚于结束时间
    formComponent.form.get('visitStartTime')?.valueChanges.subscribe((startTime: string) => {
      const endTimeControl = formComponent.form.get('visitEndTime');
      const endTime = endTimeControl?.value;

      if (startTime && endTime) {
        const start = new Date(startTime).getTime();
        const end = new Date(endTime).getTime();

        if (start > end) {
          endTimeControl?.setErrors({ timeRange: true });
        } else {
          // 清除自定义错误
          if (endTimeControl?.hasError('timeRange')) {
            endTimeControl.setErrors(null);
          }
        }
      }
    });

    formComponent.form.get('visitEndTime')?.valueChanges.subscribe((endTime: string) => {
      const startTimeControl = formComponent.form.get('visitStartTime');
      const startTime = startTimeControl?.value;

      if (startTime && endTime) {
        const start = new Date(startTime).getTime();
        const end = new Date(endTime).getTime();

        const endTimeControl = formComponent.form.get('visitEndTime');
        if (start > end) {
          endTimeControl?.setErrors({ timeRange: true });
        } else {
          // 清除自定义错误
          if (endTimeControl?.hasError('timeRange')) {
            endTimeControl.setErrors(null);
          }
        }
      }
    });
  }
}
