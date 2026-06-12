import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getReportEntityAddFormConfig(reportTypes: any, reportPeriods: any): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增实体',
    width: 720,
    fields: [
      { field: 'reportNumber', label: '报表代码', type: FormFieldType.INPUT, required: true },
      { field: 'reportTypeId', label: '报表类型ID', type: FormFieldType.SELECT,
        initialValue: "1001",
        selectOptions: reportTypes
      },
      { field: 'reportName', label: '报表名称', type: FormFieldType.INPUT },
      { field: 'reportPeriod', label: '报表频率', type: FormFieldType.SELECT,
        initialValue: "0",
        selectOptions: reportPeriods
      },
      { field: 'rpTemplateName', label: '模板名称', type: FormFieldType.INPUT},
      { field: 'isSuccess', label: '是否导出成功', type: FormFieldType.SELECT,
        initialValue: 0,
        selectOptions: [
          { label: 'Y', value: 0 },
          { label: 'N', value: 1 }
        ]
      }
    ]
  };
}

export function getReportEntityEditFormConfig(reportTypes: any, reportPeriods: any): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑报表实体',
    width: 720,
    fields: [
      { field: 'reportNumber', label: '报表代码', type: FormFieldType.INPUT, required: true, disabled: true },
      { field: 'reportTypeId', label: '报表类型ID', type: FormFieldType.SELECT,
        initialValue: "1001",
        selectOptions: reportTypes
      },
      { field: 'reportName', label: '报表名称', type: FormFieldType.INPUT },
      { field: 'reportPeriod', label: '报表频率', type: FormFieldType.SELECT,
        initialValue: "0",
        selectOptions: reportPeriods
      },
      { field: 'rpTemplateName', label: '模板名称', type: FormFieldType.INPUT },
      { field: 'isSuccess', label: '是否导出成功', type: FormFieldType.SELECT,
        initialValue: 0,
        selectOptions: [
          { label: 'Y', value: 0 },
          { label: 'N', value: 1 }
        ]
      }
    ],
    // 编辑提交时只需要可编辑字段
    beforeSubmit: formValue => {
      const { roleId: _ignore, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getReportEntityViewFormConfig(): FormModalConfig {
  return {
    title: '查看报表实体',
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
      { field: 'reportNumber', label: '报表代码', type: FormFieldType.INPUT, required: true, disabled: true},
      { field: 'reportTypeId', label: '报表类型ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'reportName', label: '报表名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'reportPeriod', label: '报表频率', type: FormFieldType.INPUT, disabled: true },
      { field: 'rpTemplateName', label: '模板名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'isSuccess', label: '是否导出成功', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
