import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
export function getReportTypeAddFormConfig(ReportCategoryIDs: any): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增报表类型',
    width: 720,
    fields: [
      { field: 'reportTypeId', label: '报表类型ID', type: FormFieldType.INPUT},
      { field: 'reportTypeName', label: '报表类型名称', type: FormFieldType.INPUT },
      { field: 'reportCategoryId', label: '报表分类ID', type: FormFieldType.SELECT,
        initialValue: "RSST",
        selectOptions: ReportCategoryIDs
      },
      { field: 'reportTypeDesc', label: '报表类型描述', type: FormFieldType.TEXTAREA },
      { field: 'isExport', label: '是否导出', type: FormFieldType.SELECT,
        initialValue: 0,
        selectOptions: [
          { label: 'Y', value: 0 },
          { label: 'N', value: 1 }
        ]
      }
    ]
  };
}

export function getReportTypeEditFormConfig(ReportCategoryIDs: any): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑报表类型',
    width: 720,
    fields: [
      { field: 'reportTypeId', label: '报表类型ID', type: FormFieldType.INPUT, disabled: true},
      { field: 'reportTypeName', label: '报表类型名称', type: FormFieldType.INPUT, required: true},
      { field: 'reportCategoryId', label: '报表分类ID', type: FormFieldType.SELECT,
        initialValue: "RSST",
        selectOptions: ReportCategoryIDs
      },
      { field: 'reportTypeDesc', label: '报表类型描述', type: FormFieldType.TEXTAREA },
      { field: 'isExport', label: '是否导出', type: FormFieldType.SELECT,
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

export function getReportTypeViewFormConfig(): FormModalConfig {
  return {
    title: '查看报表类型',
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
      { field: 'reportTypeId', label: '报表类型ID', type: FormFieldType.INPUT, disabled: true},
      { field: 'reportTypeName', label: '报表类型名称', type: FormFieldType.INPUT, disabled: true},
      { field: 'reportCategoryId', label: '报表分类ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'reportTypeDesc', label: '报表类型描述', type: FormFieldType.INPUT, disabled: true },
      { field: 'isExport', label: '是否导出', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
