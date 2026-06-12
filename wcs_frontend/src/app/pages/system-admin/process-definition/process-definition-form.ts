import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

export function getProcessNodeAddFormConfig(procDefKey: string): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增审批节点',
    width: 640,
    fields: [
      { field: 'procDefKey', label: '流程定义KEY', type: FormFieldType.INPUT, required: true, initialValue: procDefKey, hidden: true },
      { field: 'nodeDefKey', label: '节点KEY', type: FormFieldType.INPUT, required: true },
      { field: 'nodeDefNameCn', label: '节点名称', type: FormFieldType.INPUT, required: true },
      { field: 'nodeDefNameEn', label: '节点名称(英)', type: FormFieldType.INPUT, required: true },
      { field: 'nodeDefDesc', label: '节点描述', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 4 } }
    ],
    beforeSubmit: formValue => ({
      ...formValue,
      procDefKey: String(formValue['procDefKey'] || '').trim(),
      nodeDefKey: String(formValue['nodeDefKey'] || '').trim(),
      nodeDefNameCn: formValue['nodeDefNameCn'] ? String(formValue['nodeDefNameCn']).trim() : null,
      nodeDefNameEn: formValue['nodeDefNameEn'] ? String(formValue['nodeDefNameEn']).trim() : null,
      nodeDefDesc: formValue['nodeDefDesc'] ? String(formValue['nodeDefDesc']).trim() : null
    })
  };
}
