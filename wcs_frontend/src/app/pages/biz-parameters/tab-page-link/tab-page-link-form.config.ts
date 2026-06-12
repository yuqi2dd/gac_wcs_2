import { FormFieldConfig, FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

export function getTabPageLinkAddFormConfig(
  typeList: NzSafeAny[],
  tabPageList: NzSafeAny[],
  caseTypeList: NzSafeAny[],
  taskCategoryList: NzSafeAny[],
  positionList: NzSafeAny[]
): Omit<FormModalConfig, 'isEditMode'> {
  // ✅ 預先宣告需要被動態控制的欄位物件
  const caseTypeIdField: FormFieldConfig = {
    field: 'caseTypeId',
    label: '阶段',
    type: FormFieldType.SELECT,
    selectOptions: caseTypeList,
    disabled: false // 初始狀態
  };

  const taskCategoryIdField: FormFieldConfig = {
    field: 'taskCategoryId',
    label: '任务队列',
    type: FormFieldType.SELECT,
    selectOptions: taskCategoryList,
    disabled: false // 初始狀態
  };

  return {
    title: '新增功能按钮配置',
    width: 720,
    fields: [
      {
        field: 'type',
        label: '类型',
        type: FormFieldType.SELECT,
        initialValue: 'T',
        required: true,
        selectOptions: typeList,
        // ✅ 監聽 type 的值變化
        onChange: (value, form) => {
          if (!form) return;
          const caseControl = form.get('caseTypeId');
          const taskControl = form.get('taskCategoryId');
          const shouldDisable = value === 'C';
          // 1. 更新 field 物件的 disabled 屬性（控制 nzDisabled 視覺狀態）
          caseTypeIdField.disabled = shouldDisable;
          taskCategoryIdField.disabled = shouldDisable;

          // 2. 操作 Reactive Form 控制項（控制表單值與驗證）
          if (shouldDisable) {
            caseControl?.disable();
            taskControl?.disable();
            // 可選：禁用時清空值，避免送出殘留資料
            caseControl?.setValue('');
            taskControl?.setValue('');
          } else {
            caseControl?.enable();
            taskControl?.enable();
            caseControl?.setValue(caseTypeList[0]?.value ?? '');
            taskControl?.setValue(taskCategoryList[0]?.value ?? '');
          }
        }
      },
      {
        field: 'tabPageCode',
        label: '案件Tab页',
        type: FormFieldType.SELECT,
        selectOptions: tabPageList,
        required: true
      },
      caseTypeIdField, // ✅ 使用已宣告的變數
      taskCategoryIdField, // ✅ 使用已宣告的變數
      {
        field: 'position',
        label: '岗位',
        type: FormFieldType.SELECT,
        selectOptions: positionList
      },
      {
        field: 'pageOrder',
        label: '排序',
        type: FormFieldType.NUMBER
      }
    ]
  };
}
