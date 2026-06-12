import { Injectable, inject, NgZone } from '@angular/core';
import { Observable, of, switchMap } from 'rxjs';

import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormFieldConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

import { ParallelApplyApiService, ParallelApplyPreviewData, ParallelApplySaveRequest } from './parallel-apply-api.service';
import { getParallelApplyFormConfig } from './parallel-apply-form.config';

export interface ParallelApplyData {
  caseId: string;
  taskId: string;
}

@Injectable({
  providedIn: 'root'
})
export class ParallelApplyService {
  private formModalService = inject(FormModalService);
  private apiService = inject(ParallelApplyApiService);
  private ngZone = inject(NgZone);

  private selCategoryField: FormFieldConfig | null = null;
  private positionField: FormFieldConfig | null = null;
  private userField: FormFieldConfig | null = null;

  open(data: ParallelApplyData, title: string): Observable<any> {
    return this.apiService.getParallelApplyPreview(data.caseId, data.taskId).pipe(
      switchMap(previewData => {
        const config = this.buildFormConfig(title, previewData, data);
        return this.formModalService.open(config, { caseId: data.caseId }).pipe(switchMap(formResult => (formResult ? this.save(data, formResult) : of(null))));
      })
    );
  }

  private parseAjaxString(ajaxString: string, hasAssign: boolean = false): FormSelectOption[] {
    if (!ajaxString) return [];
    const cleanString = ajaxString.replace(/\r\n/g, '').replace(/"/g, '');
    const items = cleanString.split(',');
    return items.map(item => {
      if (item === ':--' || item === '--') {
        return { label: '--', value: '' };
      }
      const parts = item.split(':');
      if (hasAssign && parts.length === 3) {
        return { label: parts[2], value: parts[0], data: { assign: parts[1] } };
      }
      if (!hasAssign && parts.length === 2) {
        return { label: parts[1], value: parts[0] };
      }
      return { label: item, value: item };
    });
  }

  private buildFormConfig(title: string, previewData: ParallelApplyPreviewData, data: ParallelApplyData) {
    const config = getParallelApplyFormConfig();
    config.title = title;

    const parallelField = config.fields.find(f => f.field === 'parallel');
    this.selCategoryField = config.fields.find(f => f.field === 'selCategory') || null;
    this.positionField = config.fields.find(f => f.field === 'selPosition') || null;
    this.userField = config.fields.find(f => f.field === 'selUser') || null;

    if (parallelField) {
      const radioOptions = [];
      if (previewData.phonecoll !== 'Y') {
        radioOptions.push({ label: '电话催收', value: 'Phone_Collection' });
      }
      if (previewData.fieldcoll !== 'Y') {
        radioOptions.push({ label: '实地催收', value: 'FIELD_COLL' });
      }
      if (previewData.litigcoll !== 'Y') {
        radioOptions.push({ label: '诉讼催收', value: 'LITIG_COLL' });
      }
      parallelField.radioOptions = radioOptions;

      parallelField.onChange = (stage: string) => {
        this.ngZone.run(() => {
          if (stage) {
            if (this.selCategoryField) this.selCategoryField.selectOptions = [];
            if (this.positionField) this.positionField.selectOptions = [];
            if (this.userField) this.userField.selectOptions = [];

            this.apiService.refreshCategory(stage).subscribe({
              next: response => {
                const categories = this.parseAjaxString(response.ajaxString, true);
                if (this.selCategoryField) {
                  this.ngZone.run(() => {
                    this.selCategoryField!.selectOptions = categories;
                  });
                }
              },
              error: err => console.error('加载任务队列失败', err)
            });
          }
        });
      };
    }

    if (this.selCategoryField) {
      this.selCategoryField.onChange = (taskCategoryId: string) => {
        this.ngZone.run(() => {
          if (taskCategoryId) {
            if (this.positionField) this.positionField.selectOptions = [];
            if (this.userField) this.userField.selectOptions = [];

            if (taskCategoryId === 'PRE_LITIGA' || taskCategoryId === 'PRE_OUTSOC') {
              if (this.positionField) this.positionField.disabled = true;
              if (this.userField) this.userField.disabled = true;
            } else {
              if (this.positionField) this.positionField.disabled = false;
              if (this.userField) this.userField.disabled = false;
            }

            this.apiService.getPositionsByCategory(taskCategoryId).subscribe({
              next: response => {
                const positions = this.parseAjaxString(response.ajaxString);
                if (this.positionField) {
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

    if (this.positionField) {
      this.positionField.onChange = (positionId: string, form) => {
        this.ngZone.run(() => {
          if (positionId) {
            if (this.userField) this.userField.selectOptions = [];

            const currentCategoryId = String(form?.get('selCategory')?.value ?? '');
            const selectedCategoryOption = (this.selCategoryField?.selectOptions as Array<FormSelectOption & { data?: any }>)?.find(opt => opt.value === currentCategoryId);
            if (selectedCategoryOption?.data?.assign === 'GROUP') {
              return;
            }

            this.apiService.getUsersByPosition(positionId).subscribe({
              next: response => {
                const users = this.parseAjaxString(response.ajaxString);
                if (this.userField) {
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

    config.initialData = {
      caseTypes: previewData.caseTypes ?? '',
      taskAssignee: previewData.taskAssignee ?? '',
      selCategory: previewData.taskCategory?.taskCategoryId ?? ''
    };

    config.extraData = {
      taskId: data.taskId
    };

    return config;
  }

  private save(data: ParallelApplyData, formResult: any) {
    const request: ParallelApplySaveRequest = {
      selCategory: formResult.selCategory,
      selPosition: formResult.selPosition,
      selUser: formResult.selUser,
      parallel: formResult.parallel,
      comment: formResult.comment || '',
      caseId: data.caseId,
      taskId: data.taskId
    };

    return this.apiService.saveParallelApply(request);
  }
}
