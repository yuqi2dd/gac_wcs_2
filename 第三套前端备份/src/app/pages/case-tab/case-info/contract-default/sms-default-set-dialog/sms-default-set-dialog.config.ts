import { FormModalConfig, FormFieldType, FormRadioOption } from '@shared/components/form-modal/form-modal.types';

export interface SmsDefaultSetDialogConfigParams {
  borName: string;
  selectedPhone?: string;
  phoneOptions: FormRadioOption[];
  onValidateFailed: () => void;
  onConfirm: (selectedPhone: string) => Promise<void> | void;
  onCancel: () => void;
}

export function getSmsDefaultSetDialogConfig(params: SmsDefaultSetDialogConfigParams): FormModalConfig {
  return {
    title: '设置默认短信号码',
    width: 640,
    layout: 'horizontal',
    hideDefaultButtons: true,
    fields: [
      {
        field: 'borName',
        label: '姓名',
        type: FormFieldType.INPUT,
        initialValue: params.borName,
        disabled: true
      },
      {
        field: 'selectedPhone',
        label: '默认短信号码',
        type: FormFieldType.RADIO,
        initialValue: params.selectedPhone ?? '',
        radioOptions: params.phoneOptions?.length > 0 ? params.phoneOptions
        : [{ label: 'no options', value: '', disabled: true }] // ✅ 避免空白
      }
    ],
    customButtons: [
      {
        text: '取消',
        type: 'default',
        onClick: () => {
          params.onCancel();
        }
      },
      {
        text: '确认',
        type: 'primary',
        onClick: async formValue => {
          const selectedPhone = (formValue?.['selectedPhone'] as string | undefined)?.trim();
          if (!selectedPhone) {
            params.onValidateFailed();
            return;
          }
          await params.onConfirm(selectedPhone);
        }
      }
    ]
  };
}
