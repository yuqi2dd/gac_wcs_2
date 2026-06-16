import { CommonModule, NgClass } from '@angular/common';
import { Component, Input, ChangeDetectionStrategy, OnInit, inject, signal, ChangeDetectorRef } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { isObservable, Observable } from 'rxjs';

import { I18nService } from '@core/services/common/i18n.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCheckboxModule } from 'ng-zorro-antd/checkbox';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzInputNumberModule } from 'ng-zorro-antd/input-number';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NZ_MODAL_DATA, NzModalRef } from 'ng-zorro-antd/modal';
import { NzRadioModule } from 'ng-zorro-antd/radio';
import { NzSelectModule } from 'ng-zorro-antd/select';

import { FormModalData, FormModalConfig, FormFieldConfig, FormFieldType, CustomButton } from './form-modal.types';

/**
 * 通用表单模态框组件
 * 支持添加和编辑模式，通过配置可以生成不同的表单
 */
@Component({
  selector: 'app-form-modal',
  standalone: true,
  templateUrl: './form-modal.component.html',
  styleUrls: ['./form-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    NzFormModule,
    NzGridModule,
    NzButtonModule,
    NzInputModule,
    NzSelectModule,
    NzRadioModule,
    NzCheckboxModule,
    NzDatePickerModule,
    NzInputNumberModule,
    NzIconModule,
    CommonModule,
    TranslatePipe,
    NgClass
  ]
})
export class FormModalComponent implements OnInit {
  private fb = inject(FormBuilder);
  private modalRef = inject(NzModalRef, { optional: true });
  private cdr = inject(ChangeDetectorRef);
  private i18nService = inject(I18nService);
  private message = inject(NzMessageService);
  private sanitizer = inject(DomSanitizer);
  modalData: FormModalData | null = inject<FormModalData>(NZ_MODAL_DATA, { optional: true });

  @Input() form!: FormGroup;
  @Input() config!: FormModalConfig;
  @Input() initialData?: Record<string, NzSafeAny>; // 支持独立使用时传入初始数据
  submitting = signal(false);

  /** 字段类型枚举（模板中使用） */
  public readonly FormFieldType = FormFieldType;

  // 辅助方法，用于在模板中判断一个值是否是 Observable
  isObservable(value: unknown): value is Observable<unknown> {
    return isObservable(value);
  }

  /** 安全地渲染 HTML 内容 */
  sanitizeHtml(html: string): SafeHtml {
    return this.sanitizer.bypassSecurityTrustHtml(html);
  }

  ngOnInit(): void {
    // 优先使用 modalData 中的配置（模态框模式）
    if (this.modalData?.config) {
      this.config = this.modalData.config;
    }

    // 如果有配置，初始化表单
    if (this.config) {
      this.initForm();

      // 填充初始数据：优先使用 initialData Input，其次使用 config 中的 initialData
      const dataToFill = this.initialData || this.config.initialData;
      if (dataToFill) {
        this.form.patchValue(dataToFill);
      }
    }
  }

  /** 设置配置（用于外部直接设置） */
  setConfig(config: FormModalConfig, modalData?: Partial<FormModalData>): void {
    this.config = config;
    if (modalData) {
      if (!this.modalData) {
        // 创建一个新的 modalData 对象
        const newModalData: FormModalData = {
          config,
          ...modalData
        };
        this.modalData = newModalData;
      } else {
        Object.assign(this.modalData, modalData);
      }
    }
    this.initForm();

    // 如果是编辑模式，填充表单数据
    if (this.config.isEditMode && this.config.initialData) {
      this.form.patchValue(this.config.initialData);
    }

    // 手动触发变更检测
    this.cdr.markForCheck();
  }

  /** 初始化表单 */
  private initForm(): void {
    const formControls: Record<string, NzSafeAny> = {};

    this.config.fields.forEach(field => {
      // 如果字段使用 htmlForm（后端渲染），跳过表单控件创建
      if (field.templateData?.['htmlForm']) {
        return;
      }

      // 构建验证器数组
      const validators = [];
      if (field.required) {
        validators.push(Validators.required);
      }
      if (field.validators) {
        validators.push(...field.validators);
      }

      // 添加默认验证器
      if (field.type === FormFieldType.INPUT && field.field.toLowerCase().includes('email')) {
        validators.push(Validators.email);
      }

      let initialValue: NzSafeAny;
      if (field.type === FormFieldType.CHECKBOX && field.checkboxOptions) {
        // 多选框组默认值为空数组
        initialValue = this.config.isEditMode ? (this.config.initialData?.[field.field] ?? field.initialValue ?? []) : (field.initialValue ?? []);
      } else if (field.type === FormFieldType.NUMBER) {
        // number 类型默认值用 null（避免 nz-input-number 对 '' 调用 toFixed）
        const raw = this.config.isEditMode ? (this.config.initialData?.[field.field] ?? field.initialValue ?? null) : (field.initialValue ?? null);

        if (raw === '' || raw === undefined) {
          initialValue = null;
        } else if (typeof raw === 'string') {
          const parsed = Number(raw);
          initialValue = Number.isFinite(parsed) ? parsed : null;
        } else {
          initialValue = raw;
        }
      } else if (field.type === FormFieldType.SELECT) {
        // SELECT类型如果有选项且有初始值设置需求，可以默认选择第一个
        if (this.config.isEditMode) {
          initialValue = this.config.initialData?.[field.field] ?? field.initialValue ?? '';
        } else {
          // 在非编辑模式下，如果没有设置初始值且有选项，默认选择第一个
          if (!field.initialValue && field.selectOptions && !isObservable(field.selectOptions)) {
            const options = field.selectOptions as Array<{ value?: NzSafeAny }>;
            if (options && options.length > 0) {
              initialValue = options[0]?.value ?? '';
            } else {
              initialValue = '';
            }
          } else {
            initialValue = field.initialValue ?? '';
          }
        }
      } else {
        // 其他类型默认值为空字符串
        initialValue = this.config.isEditMode ? (this.config.initialData?.[field.field] ?? field.initialValue ?? '') : (field.initialValue ?? '');
      }

      formControls[field.field] = [{ value: initialValue, disabled: field.disabled || false }, validators];

      // 如果是条件字段，需要添加额外的子字段（操作符和值）
      if (field.templateData?.['attributeName']) {
        // 添加操作符字段 - 默认使用第一个选项
        let operatorDefault = '=';
        if (field.templateData?.['operatorList'] && field.templateData['operatorList'].length > 0) {
          operatorDefault = field.templateData['operatorList'][0]?.value || '=';
        }
        const operatorValue = this.config.isEditMode ? (this.config.initialData?.[`${field.field}_operator`] ?? operatorDefault) : operatorDefault;
        formControls[`${field.field}_operator`] = [{ value: operatorValue, disabled: field.disabled || false }];
        // 添加值字段
        let valueValue: NzSafeAny = '';
        if (this.config.isEditMode) {
          valueValue = this.config.initialData?.[`${field.field}_value`] ?? '';
        } else {
          // 如果有值选项，默认选择第一个选项
          if (field.templateData?.['hasValueOptions'] && field.templateData?.['valueOptions'] && field.templateData['valueOptions'].length > 0) {
            valueValue = field.templateData['valueOptions'][0]?.value ?? '';
          }
        }
        formControls[`${field.field}_value`] = [valueValue, field.disabled ? [] : validators];
      }
    });

    // 如果外部已传入业务表单（且已包含控件），则不要覆盖，避免与业务层 form 脱节
    if (this.form && Object.keys(this.form.controls).length > 0) {
      Object.entries(formControls).forEach(([fieldName, config]) => {
        if (!this.form.contains(fieldName)) {
          const controlConfig = config as [NzSafeAny, NzSafeAny[]];
          this.form.addControl(fieldName, this.fb.control(controlConfig[0], controlConfig[1]));
        }
      });
      this.cdr.markForCheck();
      return;
    }

    this.form = this.fb.group(formControls);

    // 手动触发变更检测，确保表单渲染
    this.cdr.markForCheck();
  }

  /** 获取字段的标签列跨度 */
  getLabelSpan(field: FormFieldConfig): number {
    return field.labelSpan ?? this.config.defaultLabelSpan ?? 6;
  }

  /** 获取字段的控件列跨度 */
  getControlSpan(field: FormFieldConfig): number {
    return field.controlSpan ?? this.config.defaultControlSpan ?? 18;
  }

  /** 获取字段的错误提示 */
  getErrorTip(field: FormFieldConfig): string {
    const control = this.form.get(field.field);
    if (control && control.errors) {
      // 如果有自定义错误信息映射，优先使用
      if (field.validationMessages) {
        const errorKey = Object.keys(control.errors)[0];
        if (field.validationMessages[errorKey]) {
          return this.i18nService.translate(field.validationMessages[errorKey]);
        }
      }

      // 使用字段配置的错误提示
      if (field.errorTip) {
        return this.i18nService.translate(field.errorTip);
      }

      // 默认错误提示（使用翻译键）
      if (control.errors['required']) {
        const action = field.type === FormFieldType.SELECT ? this.i18nService.translate('选择') : this.i18nService.translate('输入');
        const label = this.i18nService.translate(field.label);
        return `${this.i18nService.translate('请')}${action}${label}`;
      }
      if (control.errors['email']) {
        return this.i18nService.translate('邮箱格式不正确');
      }
      if (control.errors['pattern']) {
        const label = this.i18nService.translate(field.label);
        return `${label}${this.i18nService.translate('格式不正确')}`;
      }
    }
    return '';
  }

  /** 判断字段是否显示 */
  isFieldVisible(field: FormFieldConfig): boolean {
    return !field.hidden;
  }

  /** 处理字段值变更 */
  handleFieldChange(field: FormFieldConfig, value: NzSafeAny): void {
    if (field.onChange) {
      field.onChange(value, this.form);
    }
  }

  /** 提交表单 */
  handleSubmit(): void {
    if (this.form.valid) {
      this.submitting.set(true);

      let formData = { ...(this.form.getRawValue?.() ?? this.form.value) };

      // 如果是编辑模式，合并原有数据
      if (this.config.isEditMode && this.config.initialData) {
        formData = {
          ...this.config.initialData,
          ...formData
        };
      }

      // 添加额外的业务数据
      if (this.config.extraData) {
        formData = {
          ...formData,
          ...this.config.extraData
        };
      }

      // 添加账户ID和案件ID（如果有）
      if (this.modalData?.accountId) {
        formData.accountId = this.modalData.accountId;
      }
      if (this.modalData?.caseId) {
        formData.caseId = this.modalData.caseId;
      }

      // 提交前的数据转换
      try {
        if (this.config.beforeSubmit) {
          formData = this.config.beforeSubmit(formData);
        }
      } catch (e: unknown) {
        const raw = e instanceof Error ? e.message : String(e ?? '');
        const msg = raw ? this.i18nService.translate(raw) : this.i18nService.translate('操作失败');
        this.message.error(msg);
        this.submitting.set(false);
        return;
      }

      // 关闭模态框并返回数据
      this.modalRef?.close(formData);

      // 重置提交状态（在实际应用中，可能在API调用后设置）
      setTimeout(() => {
        this.submitting.set(false);
      }, 100);
    } else {
      // 标记所有字段为 touched/dirty，以显示错误信息（nz-form-control 会基于 touched/dirty 展示错误）
      this.form.markAllAsTouched();
      Object.values(this.form.controls).forEach(control => {
        control.markAsDirty();
        control.updateValueAndValidity({ onlySelf: true });
      });
      this.cdr.markForCheck();
    }
  }

  /** 取消 */
  handleCancel(): void {
    this.modalRef?.close();
  }

  /** 处理自定义按钮点击 */
  async handleCustomButtonClick(button: CustomButton): Promise<void> {
    // 如果表单没有控件（使用 innerHTML 渲染），则跳过验证检查
    const hasFormControls = this.form && Object.keys(this.form.controls).length > 0;

    // 自定义按钮（尤其 primary 提交类）默认不走 FormModal 的 handleSubmit。
    // primary 按钮若表单无效：先触发必填提示，并阻止继续执行业务 onClick。
    // 但如果表单没有控件（即使用 innerHTML 渲染），则跳过验证
    if (button.type === 'primary' && hasFormControls && this.form?.invalid) {
      this.form.markAllAsTouched();
      Object.values(this.form.controls).forEach(control => {
        control.markAsDirty();
        control.updateValueAndValidity({ onlySelf: true });
      });
      this.cdr.markForCheck();
      return;
    }

    if (button.onClick) {
      const formValue = this.form?.value || {};
      const result = await button.onClick(formValue, this.form, this.config);
      // 如果返回 false，关闭模态框
      if (result === false) {
        this.modalRef?.close();
      }
    }
  }

  /** 检查复选框是否选中 */
  isCheckboxChecked(fieldName: string, value: NzSafeAny): boolean {
    const control = this.form.get(fieldName);
    const values = control?.value || [];
    return Array.isArray(values) && values.includes(value);
  }

  isCheckboxAllChecked(field: FormFieldConfig): boolean {
    const control = this.form.get(field.field);
    const values = control?.value || [];
    const options = field.checkboxOptions || [];
    return Array.isArray(values) && options.length > 0 && options.every(option => values.includes(option.value));
  }

  isCheckboxIndeterminate(field: FormFieldConfig): boolean {
    const control = this.form.get(field.field);
    const values = control?.value || [];
    const options = field.checkboxOptions || [];
    if (!Array.isArray(values) || options.length === 0) {
      return false;
    }
    const selectedCount = options.filter(option => values.includes(option.value)).length;
    return selectedCount > 0 && selectedCount < options.length;
  }

  onCheckboxSelectAll(field: FormFieldConfig, checked: boolean): void {
    const control = this.form.get(field.field);
    if (!control) {
      return;
    }
    const options = field.checkboxOptions || [];
    const nextValues = checked ? options.map(option => option.value) : [];
    control.setValue(nextValues);
  }

  /** 处理复选框状态变化 */
  onCheckboxChange(fieldName: string, value: NzSafeAny, checked: boolean): void {
    const control = this.form.get(fieldName);
    const currentValues = control?.value || [];

    if (checked) {
      control?.setValue([...currentValues, value]);
    } else {
      control?.setValue(currentValues.filter((v: NzSafeAny) => v !== value));
    }
  }
}
