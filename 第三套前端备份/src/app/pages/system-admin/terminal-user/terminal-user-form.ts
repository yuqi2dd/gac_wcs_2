import { FormFieldType, FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

const buildFields = (
  validOptions: FormSelectOption[],
  monitorOptions: FormSelectOption[],
  leaderOptions: FormSelectOption[],
  isEditMode: boolean
) => [
  {
    field: 'userId',
    label: '用户号',
    type: FormFieldType.INPUT,
    required: true,
    placeholder: '请输入'
  },
  {
    field: 'terminalId',
    label: '终端号',
    type: FormFieldType.INPUT,
    required: true,
    placeholder: '请输入'
  },
  {
    field: 'positionId',
    label: '岗位ID',
    type: FormFieldType.INPUT,
    required: true,
    placeholder: '请输入'
  },
  {
    field: 'isValid',
    label: '是否有效',
    type: FormFieldType.RADIO,
    required: true,
    radioOptions: validOptions
  },
  {
    field: 'isMonitor',
    label: '是否监控',
    type: FormFieldType.RADIO,
    required: true,
    radioOptions: monitorOptions
  },
  {
    field: 'isLeader',
    label: '是否主管',
    type: FormFieldType.RADIO,
    required: true,
    radioOptions: leaderOptions
  },
  {
    field: 'id',
    label: 'ID',
    type: FormFieldType.INPUT,
    hidden: !isEditMode
  }
];

export function getTerminalUserAddFormConfig(
  validOptions: FormSelectOption[],
  monitorOptions: FormSelectOption[],
  leaderOptions: FormSelectOption[]
): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增终端用户',
    width: 720,
    fields: buildFields(validOptions, monitorOptions, leaderOptions, false).filter(field => field.field !== 'id')
  };
}

export function getTerminalUserEditFormConfig(
  validOptions: FormSelectOption[],
  monitorOptions: FormSelectOption[],
  leaderOptions: FormSelectOption[]
): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑终端用户',
    width: 720,
    fields: buildFields(validOptions, monitorOptions, leaderOptions, true),
    beforeSubmit: formValue => {
      const { createUser: _createUser, createDatetime: _createDatetime, updateUser: _updateUser, updateDatetime: _updateDatetime, ...rest } = formValue as any;
      return rest;
    }
  };
}
