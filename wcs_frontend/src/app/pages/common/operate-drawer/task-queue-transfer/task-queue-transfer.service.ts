import { Injectable, inject, NgZone } from '@angular/core';
import { Observable, switchMap, of } from 'rxjs';

import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormSelectOption, FormFieldConfig } from '@shared/components/form-modal/form-modal.types';

import { TaskQueueTransferApiService, TaskQueueTransferSaveRequest, TaskQueueTransferPreviewData } from './task-queue-transfer-api.service';
import { getTaskQueueTransferFormConfig } from './task-queue-transfer-form.config';

export interface TaskQueueTransferData {
  caseId: string;
  taskId: string;
  taskCategoryId: string;
}

@Injectable({
  providedIn: 'root'
})
export class TaskQueueTransferService {
  private formModalService = inject(FormModalService);
  private apiService = inject(TaskQueueTransferApiService);
  private ngZone = inject(NgZone);

  // 存储表单字段引用，用于动态更新
  private positionField: FormFieldConfig | null = null;
  private userField: FormFieldConfig | null = null;

  /**
   * 解析 ajaxString 格式的数据
   * 格式: ":--,value1:label1,value2:label2"
   */
  private parseAjaxString(ajaxString: string): FormSelectOption[] {
    if (!ajaxString) return [];

    // 移除引号
    const cleanString = ajaxString.replace(/"/g, '');
    // 分割成数组
    const items = cleanString.split(',');

    return items.map(item => {
      if (item === ':--' || item === '--') {
        return { label: '--', value: '' };
      }

      // 分割 value:label 格式
      const parts = item.split(':');
      if (parts.length === 2) {
        return { label: parts[1], value: parts[0] };
      }

      // 如果没有冒号，直接使用作为值和标签
      return { label: item, value: item };
    });
  }

  /**
   * 打开转队列模态框
   */
  open(data: TaskQueueTransferData): Observable<any> {
    return this.apiService.getTaskQueueTransferPreview(data.taskId, data.caseId, data.taskCategoryId).pipe(
      switchMap(previewData => {
        const config = this.buildFormConfig(previewData);
        const contextData = this.buildContextData(data, previewData);

        return this.formModalService.open(config, contextData).pipe(switchMap(formResult => (formResult ? this.saveTaskQueueTransfer(data, formResult) : of(null))));
      })
    );
  }

  /**
   * 构建表单配置
   */
  private buildFormConfig(previewData: TaskQueueTransferPreviewData) {
    const config = getTaskQueueTransferFormConfig();

    // 查找表单字段并保存引用
    const taskQueueField = config.fields.find(f => f.field === 'taskCategoryId');
    this.positionField = config.fields.find(f => f.field === 'positionId') || null;
    this.userField = config.fields.find(f => f.field === 'userId') || null;

    if (taskQueueField && previewData.categoryList) {
      taskQueueField.selectOptions = previewData.categoryList.map(category => ({
        label: `${category.taskCategoryNameCn} (${category.taskCategoryId})`,
        value: category.taskCategoryId
      }));

      // 当任务队列变化时，加载对应的岗位列表
      taskQueueField.onChange = (taskCategoryId: string) => {
        this.ngZone.run(() => {
          if (taskCategoryId) {
            // 清空岗位和用户选择
            if (this.positionField) {
              this.positionField.selectOptions = [];
            }
            if (this.userField) {
              this.userField.selectOptions = [];
            }

            // 加载岗位列表
            this.apiService.getPositionsByCategory(taskCategoryId).subscribe({
              next: response => {
                const positions = this.parseAjaxString(response.ajaxString);
                if (this.positionField) {
                  // 使用 NgZone.run 确保变更检测触发
                  this.ngZone.run(() => {
                    this.positionField!.selectOptions = positions;
                  });
                }
              },
              error: err => console.error('加载岗位列表失败', err)
            });
          }
        });
      };
    }

    // 当岗位变化时，加载对应的用户列表
    if (this.positionField) {
      this.positionField.onChange = (positionId: string) => {
        this.ngZone.run(() => {
          if (positionId) {
            // 清空用户选择
            if (this.userField) {
              this.userField.selectOptions = [];
            }

            // 加载用户列表
            this.apiService.getUsersByPosition(positionId).subscribe({
              next: response => {
                const users = this.parseAjaxString(response.ajaxString);
                if (this.userField) {
                  // 使用 NgZone.run 确保变更检测触发
                  this.ngZone.run(() => {
                    this.userField!.selectOptions = users;
                  });
                }
              },
              error: err => console.error('加载用户列表失败', err)
            });
          }
        });
      };
    }

    return config;
  }

  /**
   * 构建上下文数据
   */
  private buildContextData(data: TaskQueueTransferData, previewData: TaskQueueTransferPreviewData) {
    return {
      caseId: data.caseId,
      taskId: data.taskId,
      taskCategoryId: data.taskCategoryId
    };
  }

  /**
   * 保存转队列
   */
  private saveTaskQueueTransfer(data: TaskQueueTransferData, formResult: any) {
    const request: TaskQueueTransferSaveRequest = {
      taskId: data.taskId,
      caseId: data.caseId,
      taskCategoryId: formResult.taskCategoryId,
      positionId: formResult.positionId || undefined,
      userId: formResult.userId || undefined
    };

    return this.apiService.saveTaskQueueTransfer(request);
  }
}
