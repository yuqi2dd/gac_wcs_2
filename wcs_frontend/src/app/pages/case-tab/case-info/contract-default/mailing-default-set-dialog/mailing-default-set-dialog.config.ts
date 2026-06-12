import { FormModalConfig, FormFieldType, FormRadioOption } from '@shared/components/form-modal/form-modal.types';

export interface MailingDefaultSetDialogConfigParams {
  borName: string;
  selectedAddress?: string;
  addressOptions: FormRadioOption[];
  onValidateFailed: () => void;
  onConfirm: (selectedAddress: string) => Promise<void> | void;
  onCancel: () => void;
}

export function getMailingDefaultSetDialogConfig(params: MailingDefaultSetDialogConfigParams): FormModalConfig {
  return {
    title: '设置默认邮寄地址',
    width: 720,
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
        field: 'selectedAddress',
        label: '默认邮寄地址',
        type: FormFieldType.RADIO,
        initialValue: params.selectedAddress ?? '',
        radioOptions: params.addressOptions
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
          const selectedAddress = (formValue?.['selectedAddress'] as string | undefined)?.trim();
          if (!selectedAddress) {
            params.onValidateFailed();
            return;
          }
          await params.onConfirm(selectedAddress);
        }
      }
    ]
  };
}
