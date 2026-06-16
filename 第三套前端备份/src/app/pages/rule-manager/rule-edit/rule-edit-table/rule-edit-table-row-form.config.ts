import { FormModalConfig, FormFieldType, CustomButton } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { RuleEditTableRowData } from './rule-edit-table-row.service';

function collectFormValues(): Record<string, string[]> {
  const paramMap: Record<string, string[]> = {};

  const selectElements = document.querySelectorAll<HTMLSelectElement>('select[name]');
  selectElements.forEach(select => {
    const name = select.name;
    const value = select.value || '';
    paramMap[name] = [value];
  });

  const inputElements = document.querySelectorAll<HTMLInputElement>('input[name]');
  inputElements.forEach(input => {
    const name = input.name;
    if (name) {
      const value = input.value || '';
      if (!paramMap[name]) {
        paramMap[name] = [];
      }
      if (paramMap[name].length === 0 || input.type !== 'hidden') {
        paramMap[name] = [value];
      }
    }
  });

  return paramMap;
}

/**
 * 规则编辑表格行表单配置
 */
export function getRuleEditTableRowFormConfig(data: RuleEditTableRowData): FormModalConfig {
  const customButtons: CustomButton[] = [
    {
      text: '取消',
      type: 'default',
      onClick: () => {
        return false;
      }
    },
    {
      text: '新增',
      type: 'primary',
      onClick: (formValue: NzSafeAny, formInstance: NzSafeAny, config: NzSafeAny) => {
        const paramMap = collectFormValues();

        const requestData = {
          ruleKey: data.ruleKey,
          ruleType: data.ruleType,
          tableName: data.tableName,
          rowKey: '',
          scrolltop: '',
          paramMap
        };

        const extraData = config.extraData as NzSafeAny;
        const ruleEditTableService = extraData?.ruleEditTableService;
        const refreshCallback = extraData?.refreshCallback;
        if (ruleEditTableService) {
          ruleEditTableService.addRow(requestData).subscribe({
            next: (response: NzSafeAny) => {
              if (refreshCallback) {
                refreshCallback();
              }
            },
            error: (error: NzSafeAny) => {
              console.error('Add row error:', error);
            }
          });
        }

        return false;
      }
    }
  ];

  const fields: NzSafeAny[] = [];

  data.condInputs?.forEach((condInput, index) => {
    const selectBoxHtml = condInput.selectBox?.htmlForm || '';
    const inputBoxHtml = condInput.inputBox?.htmlForm || '';

    fields.push({
      field: `condition_${index}`,
      label: condInput.conditionDef.attribute.note,
      type: FormFieldType.CUSTOM,
      required: false,
      templateData: {
        attributeName: condInput.conditionDef.attribute.note,
        htmlForm: selectBoxHtml + inputBoxHtml
      }
    });
  });

  data.resultInputs?.forEach((resultInput, index) => {
    const inputBoxHtml = resultInput.inputBox?.htmlForm || '';

    fields.push({
      field: `result_${index}`,
      label: resultInput.resultDef.note,
      type: FormFieldType.CUSTOM,
      required: true,
      customClass: 'result-field-highlight',
      templateData: {
        attributeName: resultInput.resultDef.note,
        htmlForm: inputBoxHtml
      }
    });
  });

  return {
    title: '',
    width: '800px',
    fields,
    customButtons,
    hideDefaultButtons: true,
    extraData: {}
  };
}
