import { Validators, ValidatorFn, AbstractControl } from '@angular/forms';
import { Observable, of } from 'rxjs';

import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 文件大小验证器
 * @param maxSizeInMB 最大文件大小（MB）
 */
export function fileSizeValidator(maxSizeInMB: number): ValidatorFn {
  return (control: AbstractControl): { [key: string]: NzSafeAny } | null => {
    const file = control.value as File;
    if (!file) {
      return null;
    }
    const fileSizeInMB = file.size / (1024 * 1024);
    if (fileSizeInMB > maxSizeInMB) {
      return {
        fileSizeExceeded: {
          requiredSize: maxSizeInMB,
          actualSize: fileSizeInMB.toFixed(2)
        }
      };
    }
    return null;
  };
}

/**
 * 获取减免申请表单配置
 */
export function getWaiveOffApplyFormConfig(approverOptions: Observable<Array<{ label: string; value: string }>>, approverAvailable: boolean): Partial<FormModalConfig> {
  return {
    title: '减免申请',
    layout: 'horizontal',
    hideDefaultButtons: true,
    fields: [
      {
        field: 'chargeTypeName',
        label: '减免类型',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择减免类型',
        errorTip: '请选择减免类型',
        selectOptions: of([
          { label: '客户原因', value: 'CustFault' },
          { label: '银行原因', value: 'BankFault' }
        ])
      },
      {
        field: 'approver',
        label: '审批人',
        type: FormFieldType.SELECT,
        required: approverAvailable,
        disabled: !approverAvailable,
        placeholder: '请选择下一审批人',
        errorTip: '请选择下一审批人',
        selectOptions: approverOptions
      },
      {
        field: 'waiveReason',
        label: '减免原因',
        type: FormFieldType.TEXTAREA,
        required: true,
        placeholder: '请输入减免原因',
        errorTip: '请输入减免原因',
        textareaRows: { minRows: 4, maxRows: 6 }
      }
    ]
  };
}

/**
 * 获取账户表单验证器
 * @param accountData 账户数据
 */
export function getAccountFormValidators(accountData: { principle_overdue_amt?: number | string | null; interest_overdue_amt?: number | string | null; column19?: number | string | null }): {
  waiveOffPrinciple: [null, ValidatorFn[]];
  waiveOffLx: [null, ValidatorFn[]];
  waiveOffFx: [null, ValidatorFn[]];
} {
  const principleMax = Number(accountData.principle_overdue_amt || 0);
  const interestMax = Number(accountData.interest_overdue_amt || 0);
  const penaltyMax = Number(accountData.column19 || 0);

  return {
    waiveOffPrinciple: [null, [Validators.min(0), Validators.max(principleMax)]],
    waiveOffLx: [null, [Validators.min(0), Validators.max(interestMax)]],
    waiveOffFx: [null, [Validators.required, Validators.min(0.01), Validators.max(penaltyMax)]]
  };
}
