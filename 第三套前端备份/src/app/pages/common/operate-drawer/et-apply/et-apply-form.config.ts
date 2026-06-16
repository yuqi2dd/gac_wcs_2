import { firstValueFrom } from 'rxjs';

import { FormModalConfig, FormFieldType, CustomButton } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { EtApplyApiService } from './et-apply-api.service';

/**
 * 提前结清试算表单配置
 */
export function getEtApplyFormConfig(apiService: EtApplyApiService): FormModalConfig {
  const customButtons: CustomButton[] = [
    {
      text: '取消',
      type: 'default',
      onClick: () => {
        return false; // 返回false关闭模态框
      }
    },
    {
      text: '结清试算',
      type: 'primary',
      onClick: async (formValue, formInstance, config) => {
        if (!formValue) return true;

        // 调用试算API
        const request = {
          taskId: formValue['taskId'] || '',
          caseId: formValue['caseId'] || '',
          accountId: formValue['银行账号'] || '',
          loanAccountNumber: null,
          clientDate: formValue['clientDate'] || '',
          etChargePct: formValue['etChargePercent']?.toString() || '5',
          waive: formValue['waive'] || 'N',
          waiveAmt: formValue['waiveAmt']?.toString() || '0'
        };

        try {
          const result = await firstValueFrom(apiService.calculateTrial(request));

          // 更新表单字段
          if (formInstance && result) {
            formInstance.patchValue({
              waiveAmt: result.waiveAmt,
              settlementAmt: result.settlementAmount
            });

            // 显示结清金额字段
            const settlementField = config?.fields.find(f => f.field === 'settlementAmt');
            if (settlementField) {
              settlementField.hidden = false;
            }

            // 触发变更检测
            formInstance.updateValueAndValidity();
          }

          return true; // 返回true不关闭模态框
        } catch (error) {
          console.error('试算失败', error);
          return true; // 即使失败也不关闭模态框
        }
      }
    }
  ];

  return {
    title: '提前结清试算',
    hideDefaultButtons: true,
    customButtons,
    fields: [
      {
        field: '银行账号',
        label: '贷款账号',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'customerName',
        label: '客户姓名',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'clientDate',
        label: '申请结清日期',
        type: FormFieldType.DATE,
        required: false,
        placeholder: '请选择'
      },
      {
        field: 'etChargePercent',
        label: 'ET费用占比 %',
        type: FormFieldType.NUMBER,
        required: true,
        numberConfig: {
          min: 0,
          max: 100,
          step: 0.01,
          precision: 2
        }
      },
      {
        field: 'waive',
        label: '是否减免',
        type: FormFieldType.RADIO,
        required: true,
        radioOptions: [
          { label: '是', value: 'Y' },
          { label: '否', value: 'N' }
        ]
      },
      {
        field: 'waiveAmt',
        label: '减免金额',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'settlementAmt',
        label: '结清金额',
        type: FormFieldType.INPUT,
        hidden: true,
        required: false,
        disabled: true
      }
    ],
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      // 提交前返回表单值
      return formValue;
    }
  };
}
