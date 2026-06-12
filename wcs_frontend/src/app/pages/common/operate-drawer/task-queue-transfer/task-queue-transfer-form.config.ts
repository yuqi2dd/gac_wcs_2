import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 转队列表单配置
 */
export function getTaskQueueTransferFormConfig(): FormModalConfig {
  return {
    title: '转队列',
    fields: [
      {
        field: 'taskCategoryId',
        label: '任务队列',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择任务队列',
        errorTip: '请选择任务队列',
        selectOptions: []
      },
      {
        field: 'positionId',
        label: '岗位ID',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择岗位',
        errorTip: '请选择岗位',
        selectOptions: [] // 动态加载
      },
      {
        field: 'userId',
        label: '用户ID',
        type: FormFieldType.SELECT,
        required: false,
        placeholder: '请选择用户',
        selectOptions: [] // 动态加载
      }
    ],
    submitText: '提交',
    cancelText: '取消',
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      return {
        ...formValue,
        createTime: new Date().toISOString()
      };
    }
  };
}
