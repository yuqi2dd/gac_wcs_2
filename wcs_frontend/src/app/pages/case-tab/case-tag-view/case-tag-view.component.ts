import { Component, input, signal, effect, inject, ChangeDetectionStrategy } from '@angular/core';
import { finalize } from 'rxjs/operators';

import { FormModalComponent } from '@shared/components/form-modal/form-modal.component';
import { FormModalConfig, FormRadioOption } from '@shared/components/form-modal/form-modal.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSpinModule } from 'ng-zorro-antd/spin';

import { CaseTagViewService, CaseTagViewData, CaseTagViewOptions } from './case-tag-view.service';
import { getCaseTagReadOnlyFormConfig } from '../../common/operate-drawer/case-tag/case-tag-form.config';

@Component({
  selector: 'app-case-tag-view',
  templateUrl: './case-tag-view.component.html',
  styleUrls: ['./case-tag-view.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, NzSpinModule, FormModalComponent, TranslatePipe]
})
export class CaseTagViewComponent {
  private caseTagViewService = inject(CaseTagViewService);

  caseId = input<string>('');
  taskId = input<string>('');

  // 表单配置（只读）
  formConfig = signal<FormModalConfig>(getCaseTagReadOnlyFormConfig());

  // 案件标识数据
  caseTagData = signal<CaseTagViewData>({});

  // 数据是否已就绪（控制子组件创建时机）
  dataReady = signal(false);

  // 加载状态
  loading = signal(false);

  constructor() {
    // 监听输入参数变化，自动加载数据
    effect(() => {
      const caseId = this.caseId();
      const taskId = this.taskId();
      if (caseId && taskId) {
        this.loadCaseTagData(caseId, taskId);
      }
    });
  }

  /**
   * 加载案件标识数据
   */
  private loadCaseTagData(caseId: string, taskId: string): void {
    this.dataReady.set(false);
    this.loading.set(true);
    this.caseTagViewService
      .getCaseTagData(caseId, taskId)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(result => {
        this.formConfig.set(this.buildReadOnlyConfig(result.options));
        this.caseTagData.set(result.formData);
        this.dataReady.set(true);
      });
  }

  private buildReadOnlyConfig(options: CaseTagViewOptions): FormModalConfig {
    const config = getCaseTagReadOnlyFormConfig();

    return {
      ...config,
      fields: config.fields.map(field => {
        switch (field.field) {
          case 'homeAddressStatus':
          case 'unitAddressStatus':
          case 'permanentAddressStatus':
            return {
              ...field,
              radioOptions: this.toFormOptions(options.addressOptions, field.radioOptions)
            };
          case 'fraudCodes':
            return {
              ...field,
              checkboxOptions: this.toFormOptions(options.fraudOptions, field.checkboxOptions)
            };
          case 'sensitiveClient':
            return {
              ...field,
              radioOptions: this.toFormOptions(options.sensitiveOptions, field.radioOptions)
            };
          case 'multiLoadCodes':
            return {
              ...field,
              checkboxOptions: this.toFormOptions(options.multiLoadOptions, field.checkboxOptions)
            };
          case 'overdueReason':
            return {
              ...field,
              radioOptions: this.toFormOptions(options.overdueOptions, field.radioOptions)
            };
          case 'whiteList':
            return {
              ...field,
              radioOptions: this.toFormOptions(options.whiteListOptions, field.radioOptions)
            };
          default:
            return field;
        }
      })
    };
  }

  private toFormOptions(dynamicOptions: FormRadioOption[] | undefined, fallbackOptions: FormRadioOption[] | undefined): FormRadioOption[] {
    return dynamicOptions && dynamicOptions.length > 0 ? dynamicOptions : (fallbackOptions ?? []);
  }
}
