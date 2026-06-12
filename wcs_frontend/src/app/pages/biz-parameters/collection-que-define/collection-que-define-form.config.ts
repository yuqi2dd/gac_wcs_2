import { FormFieldType, FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

const yesNoOptions: FormSelectOption[] = [
  { label: 'Y', value: 'Y' },
  { label: 'N', value: 'N' }
];

const assignMethodOptions: FormSelectOption[] = [
  { label: 'USER', value: 'USER' },
  { label: 'GROUP', value: 'GROUP' }
];

/**
 * 创建新增任务类型表单配置。
 */
export function getCollectionQueDefineAddFormConfig(
  caseTypeList: FormSelectOption[],
  assignStrategy: FormSelectOption[]
): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增任务类型配置',
    width: 720,
    fields: [
      { field: 'taskCategoryId', label: '任务队列ID', type: FormFieldType.INPUT, required: true },
      { field: 'caseTypeId', label: '任务类型', type: FormFieldType.SELECT, selectOptions: caseTypeList, required: true },
      { field: 'taskCategoryNameCn', label: '任务队列名称', type: FormFieldType.INPUT, required: true },
      { field: 'taskCategoryNameEn', label: '任务队列名称（英）', type: FormFieldType.INPUT },
      { field: 'hangupFlag', label: '暂挂标识', type: FormFieldType.SELECT, selectOptions: yesNoOptions, initialValue: 'N' },
      { field: 'assignMethod', label: '分配方式', type: FormFieldType.SELECT, selectOptions: assignMethodOptions, initialValue: 'USER' },
      { field: 'assignStrategy', label: '分配策略', type: FormFieldType.SELECT, selectOptions: assignStrategy, initialValue: 'ROUNDROBIN' },
      { field: 'isSysCategory', label: '是否系统队列', type: FormFieldType.SELECT, selectOptions: yesNoOptions, initialValue: 'N' }
    ]
  };
}

/**
 * 创建编辑任务类型表单配置。
 */
export function getCollectionQueDefineEditFormConfig(
  caseTypeList: FormSelectOption[],
  assignStrategy: FormSelectOption[]
): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑任务类型配置',
    width: 720,
    fields: [
      { field: 'taskCategoryId', label: '任务队列ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'caseTypeId', label: '任务类型', type: FormFieldType.SELECT, selectOptions: caseTypeList, required: true },
      { field: 'taskCategoryNameCn', label: '任务队列名称', type: FormFieldType.INPUT, required: true },
      { field: 'taskCategoryNameEn', label: '任务队列名称（英）', type: FormFieldType.INPUT },
      { field: 'hangupFlag', label: '暂挂标识', type: FormFieldType.SELECT, selectOptions: yesNoOptions },
      { field: 'assignMethod', label: '分配方式', type: FormFieldType.SELECT, selectOptions: assignMethodOptions, disabled: true },
      { field: 'assignStrategy', label: '分配策略', type: FormFieldType.SELECT, selectOptions: assignStrategy },
      { field: 'isSysCategory', label: '是否系统队列', type: FormFieldType.SELECT, selectOptions: yesNoOptions, disabled: true }
    ]
  };
}

/**
 * 创建查看任务类型表单配置。
 */
export function getCollectionQueDefineViewFormConfig(): FormModalConfig {
  return {
    title: '查看任务类型配置',
    width: 720,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '关闭',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: [
      { field: 'taskCategoryId', label: '任务队列ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'caseTypeId', label: '任务类型', type: FormFieldType.INPUT, disabled: true },
      { field: 'taskCategoryNameCn', label: '任务队列名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'taskCategoryNameEn', label: '任务队列名称（英）', type: FormFieldType.INPUT, disabled: true },
      { field: 'hangupFlag', label: '暂挂标识', type: FormFieldType.SELECT, selectOptions: yesNoOptions, disabled: true },
      { field: 'assignMethod', label: '分配方式', type: FormFieldType.SELECT, selectOptions: assignMethodOptions, disabled: true },
      { field: 'assignStrategy', label: '分配策略', type: FormFieldType.INPUT, disabled: true },
      { field: 'isSysCategory', label: '是否系统队列', type: FormFieldType.SELECT, selectOptions: yesNoOptions, disabled: true }
    ]
  };
}
