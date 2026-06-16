import { Injectable, inject } from '@angular/core';
import { Validators } from '@angular/forms';
import { Observable, map, switchMap, of } from 'rxjs';

import { FormModalService } from '@shared/components/form-modal/form-modal.service';

import { SmsSendApiService } from './sms-send-api.service';
import { getSmsSendFormConfig } from './sms-send-form.config';

export interface SmsSendData {
  caseId: string;
  accountId: string;
  customerName?: string;
  overdueAmount?: number;
  taskTypeId: string;
}

@Injectable({
  providedIn: 'root'
})
export class SmsSendService {
  private formModalService = inject(FormModalService);
  private apiService = inject(SmsSendApiService);

  /**
   * 打开 SMS 发送模态框
   */
  open(data: SmsSendData, title: string = 'SMS Send'): Observable<any> {
    // 先获取预览数据
    return this.apiService.getSmsSendPreview(data.caseId, data.taskTypeId).pipe(
      switchMap(previewData => {
        // 获取表单配置并更新动态选项
        const config = getSmsSendFormConfig();

        // 更新模板选项
        const templateField = config.fields.find(f => f.field === 'template');
        if (templateField && previewData.templatelist) {
          templateField.selectOptions = previewData.templatelist.map(t => ({
            label: t.contentTemplateName,
            value: t.contentTemplateId
          }));
        }

        // 更新电话号码选项
        const phoneField = config.fields.find(f => f.field === 'phoneNumber');
        if (phoneField && previewData.receiverListSMS) {
          phoneField.selectOptions = previewData.receiverListSMS.map(r => ({
            label: `(${r.bpName}) ${r.phoneNbr}`,
            value: r.phoneNbr
          }));
        }

        // 更新发送时间选项（如果需要小时列表）
        const sendTimeField = config.fields.find(f => f.field === 'sendTime');
        if (sendTimeField && previewData.hourlist) {
          // 可以在这里设置时间选择器的默认时间
        }

        const initialData = {
          caseId: data?.caseId || '',
          customerName: previewData.customerName || data?.customerName || '',
          overdueAmount: previewData.totalOdAmt?.toString() || data?.overdueAmount?.toString() || '',
          content: previewData.content || ''
        };

        // 如果有默认电话号码，设置它
        if (previewData.selectedPhoneNbr) {
          (initialData as any).phoneNumber = previewData.selectedPhoneNbr;
        }

        // 将初始数据设置到 config 中
        config.initialData = initialData;

        // 打开表单模态框（第二个参数传递业务数据）
        const result$ = this.formModalService
          .open(config, {
            accountId: data.accountId,
            caseId: data.caseId
          })
          .pipe(
            switchMap(result => {
              if (result) {
                // 发送短信
                return this.apiService
                  .sendSms({
                    caseId: data.caseId,
                    accountId: data.accountId,
                    phoneNumber: result.phoneNumber,
                    template: result.template,
                    content: result.content,
                    sendType: result.sendType,
                    sendTime: result.sendTime,
                    stage: result.stage
                  })
                  .pipe(
                    map(sendResult => ({
                      ...result,
                      ...sendResult,
                      accountId: data?.accountId
                    }))
                  );
              }
              return of(null);
            })
          );

        setTimeout(() => {
          this.setupFormListeners(data, previewData);
        }, 200);

        return result$;
      })
    );
  }

  /**
   * 设置表单监听器
   */
  private setupFormListeners(data: SmsSendData, previewData: any): void {
    const modalInstance = this.formModalService.getLastModalInstance();
    if (!modalInstance) return;

    const formComponent = modalInstance.componentInstance;
    if (!formComponent || !formComponent.form) return;

    // 监听模板选择变化 - 从服务器获取模板内容
    formComponent.form.get('template')?.valueChanges.subscribe((templateId: string) => {
      if (templateId) {
        this.apiService.changeTemplate(data.caseId, templateId).subscribe(result => {
          if (result && result.ajaxString) {
            formComponent.form.get('content')?.setValue(result.ajaxString);
          }
        });
      }
    });

    // 监听发送类型变化 - 显示/隐藏发送时间
    formComponent.form.get('sendType')?.valueChanges.subscribe((type: string) => {
      const sendTimeControl = formComponent.form.get('sendTime');
      const sendTimeField = formComponent.config.fields.find((f: any) => f.field === 'sendTime');

      if (type === 'scheduled') {
        sendTimeControl?.setValidators([Validators.required]);
        if (sendTimeField) {
          sendTimeField.hidden = false;
          sendTimeField.required = true;
        }
      } else {
        sendTimeControl?.clearValidators();
        sendTimeControl?.setValue(null);
        if (sendTimeField) {
          sendTimeField.hidden = true;
          sendTimeField.required = false;
        }
      }
      sendTimeControl?.updateValueAndValidity();
    });
  }
}
