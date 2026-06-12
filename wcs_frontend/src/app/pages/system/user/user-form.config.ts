import { Validators } from '@angular/forms';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

function assertPasswordValid(password: unknown, repeat: unknown): void {
  const pwd = String(password ?? '').trim();
  const rep = String(repeat ?? '').trim();

  if (!pwd) {
    throw new Error('请输入密码');
  }
  if (pwd.length < 8) {
    throw new Error('密码长度至少 8 位');
  }
  // 与后端密码强度规则保持一致：至少包含字母和数字。
  if (!/[A-Za-z]/.test(pwd) || !/\d/.test(pwd)) {
    throw new Error('密码至少包含字母和数字');
  }
  if (pwd !== rep) {
    throw new Error('两次输入的密码不一致');
  }
}

function formatDate(value: NzSafeAny): NzSafeAny {
  if (!value) return value;
  if (value instanceof Date) {
    const yyyy = value.getFullYear();
    const mm = String(value.getMonth() + 1).padStart(2, '0');
    const dd = String(value.getDate()).padStart(2, '0');
    return `${yyyy}-${mm}-${dd}`;
  }
  return value;
}

function normalizeUserDates(formValue: Record<string, NzSafeAny>): Record<string, NzSafeAny> {
  return {
    ...formValue,
    joinDate: formatDate(formValue['joinDate']),
    dimissionDate: formatDate(formValue['dimissionDate']),
    pwdDteS: formatDate(formValue['pwdDteS']),
    pwdDteE: formatDate(formValue['pwdDteE'])
  };
}

export function getUserAddFormConfig(): FormModalConfig {
  return {
    title: '新增用户',
    width: 720,
    submitText: '保存',
    fields: [
      {
        field: 'userId',
        label: '用户名',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: undefined
      },
      {
        field: 'employeeNum',
        label: '员工编号',
        type: FormFieldType.INPUT,
        placeholder: undefined
      },
      {
        field: 'employeeIdNum',
        label: '证件号',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: undefined
      },
      {
        field: 'userNameCn',
        label: '中文姓名',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: undefined
      },
      {
        field: 'userNameEn',
        label: '英文姓名',
        type: FormFieldType.INPUT,
        placeholder: undefined
      },
      {
        field: 'phoneNum',
        label: '电话',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: undefined
      },
      {
        field: 'phoneExtNum',
        label: '分机',
        type: FormFieldType.INPUT,
        placeholder: undefined
      },
      {
        field: 'joinDate',
        label: '入职日',
        type: FormFieldType.DATE,
        placeholder: undefined
      },
      {
        field: 'dimissionDate',
        label: '离职日',
        type: FormFieldType.DATE,
        placeholder: undefined
      },
      {
        field: 'loginS',
        label: '起始登陆时间',
        type: FormFieldType.NUMBER,
        required: true,
        placeholder: '请输入 0-24',
        numberConfig: { min: 0, max: 24, step: 1, precision: 0 },
        validators: [Validators.min(0), Validators.max(24)]
      },
      {
        field: 'loginE',
        label: '最终登陆时间',
        type: FormFieldType.NUMBER,
        required: true,
        placeholder: '请输入 0-24',
        numberConfig: { min: 0, max: 24, step: 1, precision: 0 },
        validators: [Validators.min(0), Validators.max(24)]
      },
      {
        field: 'pwdDteS',
        label: '密码有效期开始',
        type: FormFieldType.DATE,
        required: true,
        placeholder: undefined
      },
      {
        field: 'pwdDteE',
        label: '密码有效期结束',
        type: FormFieldType.DATE,
        required: true,
        placeholder: undefined
      },
      {
        field: 'haltCode',
        label: '停用状态',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: undefined,
        initialValue: 'N',
        selectOptions: [
          { label: 'N', value: 'N' },
          { label: 'Y', value: 'Y' }
        ]
      },
      {
        field: 'memo',
        label: '备注',
        type: FormFieldType.TEXTAREA,
        placeholder: undefined,
        textareaRows: { minRows: 3, maxRows: 6 }
      },
      {
        field: 'password',
        label: '密码',
        type: FormFieldType.PASSWORD,
        required: true,
        placeholder: '至少8位，包含字母和数字',
        validators: [Validators.minLength(8), Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d).+$/)]
      },
      {
        field: 'repeate',
        label: '确认密码',
        type: FormFieldType.PASSWORD,
        required: true,
        placeholder: '请再次输入密码'
      }
    ],
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      const normalized = normalizeUserDates(formValue);
      assertPasswordValid(normalized['password'], normalized['repeate']);
      const { repeate, ...rest } = normalized as any;
      return rest;
    }
  };
}

export function getUserEditFormConfig(): FormModalConfig {
  return {
    title: '编辑用户',
    width: 720,
    submitText: '保存',
    fields: [
      {
        field: 'userId',
        label: '用户名',
        type: FormFieldType.INPUT,
        disabled: true
      },
      {
        field: 'employeeNum',
        label: '员工编号',
        type: FormFieldType.INPUT,
        placeholder: undefined
      },
      {
        field: 'employeeIdNum',
        label: '证件号',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: undefined
      },
      {
        field: 'userNameCn',
        label: '中文姓名',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: undefined
      },
      {
        field: 'userNameEn',
        label: '英文姓名',
        type: FormFieldType.INPUT,
        placeholder: undefined
      },
      {
        field: 'phoneNum',
        label: '电话',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: undefined
      },
      {
        field: 'phoneExtNum',
        label: '分机',
        type: FormFieldType.INPUT,
        placeholder: undefined
      },
      {
        field: 'joinDate',
        label: '入职日',
        type: FormFieldType.DATE,
        placeholder: undefined
      },
      {
        field: 'dimissionDate',
        label: '离职日',
        type: FormFieldType.DATE,
        placeholder: undefined
      },
      {
        field: 'loginS',
        label: '起始登陆时间',
        type: FormFieldType.NUMBER,
        required: true,
        placeholder: '请输入 0-24',
        numberConfig: { min: 0, max: 24, step: 1, precision: 0 },
        validators: [Validators.min(0), Validators.max(24)]
      },
      {
        field: 'loginE',
        label: '最终登陆时间',
        type: FormFieldType.NUMBER,
        required: true,
        placeholder: '请输入 0-24',
        numberConfig: { min: 0, max: 24, step: 1, precision: 0 },
        validators: [Validators.min(0), Validators.max(24)]
      },
      {
        field: 'pwdDteS',
        label: '密码有效期开始',
        type: FormFieldType.DATE,
        required: true,
        placeholder: undefined
      },
      {
        field: 'pwdDteE',
        label: '密码有效期结束',
        type: FormFieldType.DATE,
        required: true,
        placeholder: undefined
      },
      {
        field: 'haltCode',
        label: '停用状态',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: undefined,
        selectOptions: [
          { label: 'N', value: 'N' },
          { label: 'Y', value: 'Y' }
        ]
      },
      {
        field: 'memo',
        label: '备注',
        type: FormFieldType.TEXTAREA,
        placeholder: undefined,
        textareaRows: { minRows: 3, maxRows: 6 }
      },
      {
        field: 'password',
        label: '密码（不修改请留空）',
        type: FormFieldType.PASSWORD,
        required: false,
        placeholder: '至少8位，包含字母和数字',
        validators: [Validators.minLength(8), Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d).+$/)]
      },
      {
        field: 'repeate',
        label: '确认密码',
        type: FormFieldType.PASSWORD,
        required: false,
        placeholder: '修改密码时需确认'
      }
    ],
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      const normalized = normalizeUserDates(formValue);
      const password = String(normalized['password'] ?? '').trim();
      const repeate = String(normalized['repeate'] ?? '').trim();

      if (!password) {
        const { password: _password, repeate: _repeate, ...rest } = normalized as any;
        return rest;
      }

      assertPasswordValid(password, repeate);

      const { repeate: _repeate, ...rest } = normalized as any;
      return rest;
    }
  };
}

export function getUserViewFormConfig(): FormModalConfig {
  return {
    title: '查看用户',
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
      { field: 'userId', label: '用户名', type: FormFieldType.INPUT, disabled: true },
      { field: 'employeeNum', label: '员工编号', type: FormFieldType.INPUT, disabled: true },
      { field: 'employeeIdNum', label: '证件号', type: FormFieldType.INPUT, disabled: true },
      { field: 'userNameCn', label: '中文姓名', type: FormFieldType.INPUT, disabled: true },
      { field: 'userNameEn', label: '英文姓名', type: FormFieldType.INPUT, disabled: true },
      { field: 'phoneNum', label: '电话', type: FormFieldType.INPUT, disabled: true },
      { field: 'phoneExtNum', label: '分机', type: FormFieldType.INPUT, disabled: true },
      { field: 'joinDate', label: '入职日', type: FormFieldType.DATE, disabled: true },
      { field: 'dimissionDate', label: '离职日', type: FormFieldType.DATE, disabled: true },
      { field: 'loginS', label: '起始登陆时间', type: FormFieldType.NUMBER, disabled: true },
      { field: 'loginE', label: '最终登陆时间', type: FormFieldType.NUMBER, disabled: true },
      { field: 'pwdDteS', label: '密码有效期开始', type: FormFieldType.DATE, disabled: true },
      { field: 'pwdDteE', label: '密码有效期结束', type: FormFieldType.DATE, disabled: true },
      { field: 'haltCode', label: '停用状态', type: FormFieldType.INPUT, disabled: true },
      { field: 'memo', label: '备注', type: FormFieldType.TEXTAREA, disabled: true, textareaRows: { minRows: 3, maxRows: 6 } }
    ]
  };
}
