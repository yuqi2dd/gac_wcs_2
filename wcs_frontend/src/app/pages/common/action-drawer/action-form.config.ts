import { FormModalConfig, FormFieldType, CustomButton } from '@shared/components/form-modal/form-modal.types';

export interface ActionFormSelectOption {
  label: string;
  value: string;
}

export interface ActionFormOptions {
  collectionCode1Options?: ActionFormSelectOption[];
  collectionCode2Options?: ActionFormSelectOption[];
  linkManOptions?: ActionFormSelectOption[];
  linkMethodOptions?: ActionFormSelectOption[];
}

/**
 * Action 表单配置
 * @param onSkip 跳过按钮回调
 * @param onSubmitAndNext 提交并继续按钮回调
 * @param onSubmit 提交按钮回调
 * @param manualTaskFlag 手动任务标识，如果为 'M' 则显示关闭任务按钮
 * @param onCloseMenuTask 关闭任务按钮回调
 */
export function getActionFormConfig(
  onSkip?: () => void,
  onSubmitAndNext?: () => void,
  onSubmit?: () => void,
  manualTaskFlag?: string,
  onCloseMenuTask?: () => void,
  options?: ActionFormOptions
): FormModalConfig {
  // 自定义按钮配置
  const customButtons: CustomButton[] = [
    {
      text: '跳过&处理下一任务',
      type: 'default',
      onClick: () => {
        if (onSkip) {
          onSkip();
        }
      }
    },
    {
      text: '确认&处理下一任务',
      type: 'primary',
      onClick: () => {
        if (onSubmitAndNext) {
          onSubmitAndNext();
        }
      }
    },
    {
      text: '确认',
      type: 'primary',
      onClick: () => {
        if (onSubmit) {
          onSubmit();
        }
      }
    }
  ];

  // 如果是手动任务，添加关闭任务按钮
  if (manualTaskFlag === 'M' && onCloseMenuTask) {
    customButtons.push({
      text: '关闭手动任务',
      type: 'default',
      onClick: () => {
        if (onCloseMenuTask) {
          onCloseMenuTask();
        }
      }
    });
  }

  return {
    title: '', // 标题在 drawer 的 HTML 中设置，此处不使用
    layout: 'horizontal',
    hideDefaultButtons: true, // 隐藏默认的 submit 和 cancel 按钮
    customButtons, // 使用自定义按钮
    fields: [
      {
        field: 'collectionCode1',
        label: '行动代码',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        selectOptions: options?.collectionCode1Options || []
      },
      {
        field: 'collectionCode2',
        label: '结果代码',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        selectOptions: options?.collectionCode2Options || []
      },
      {
        field: 'ptpAmount',
        label: '承诺金额',
        type: FormFieldType.NUMBER,
        required: false,
        placeholder: '请输入',
        numberConfig: {
          min: 0,
          step: 0.01,
          precision: 2
        }
      },
      {
        field: 'ptpDate',
        label: '承诺时间',
        type: FormFieldType.DATE,
        required: false,
        placeholder: '请选择'
      },
      {
        field: 'notifyDate',
        label: '跟进时间',
        type: FormFieldType.DATE,
        required: true,
        placeholder: '请选择',
        initialValue: new Date()
      },
      {
        field: 'linkMan',
        label: '联系人',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        selectOptions: options?.linkManOptions || []
      },
      {
        field: 'linkMethod',
        label: '联系方式',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        selectOptions: options?.linkMethodOptions || []
      },
      {
        field: 'memo',
        label: '备注',
        type: FormFieldType.TEXTAREA,
        required: false,
        placeholder: '请输入',
        textareaRows: { minRows: 4, maxRows: 8 }
      }
    ]
  };
}
