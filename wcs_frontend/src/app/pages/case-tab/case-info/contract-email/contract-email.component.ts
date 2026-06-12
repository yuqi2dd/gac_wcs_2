import { Component, input, output, ChangeDetectionStrategy, inject, TemplateRef, viewChild, AfterViewInit, ChangeDetectorRef } from '@angular/core';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalModule, NzModalService } from 'ng-zorro-antd/modal';

import { getEmailAddFormConfig, getEmailEditFormConfig } from './contract-email-form.config';
import { CaseInfoService, CustomerCaseInfoEmailDeleteRequest, CustomerCaseInfoEmailEditQuery } from '../case-info.service';

export interface EmailInfo {
  id?: string;
  emailTypeCde?: string;
  status?: string;
  role: string;
  name: string;
  email: string;
  infoSource: string;
  validFlag: string;
}

@Component({
  selector: 'app-contract-email',
  templateUrl: './contract-email.component.html',
  styleUrls: ['./contract-email.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, NzModalModule, DataListComponent, TranslatePipe]
})
export class ContractEmailComponent implements AfterViewInit {
  private modal = inject(NzModalService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private formModalService = inject(FormModalService);
  private cdr = inject(ChangeDetectorRef);
  private caseInfoService = inject(CaseInfoService);

  accountId = input<string>('');
  caseId = input<string>('');
  taskId = input<string>('');

  // 邮箱列表
  emailList = input<EmailInfo[]>([]);

  readonly emailChange = output<void>();

  // 表格配置
  tableConfig: AntTableConfig = {
    headers: [
      {
        title: '角色',
        field: 'role'
      },
      {
        title: '姓名',
        field: 'name'
      },
      {
        title: '邮箱',
        field: 'email'
      },
      {
        title: '信息来源',
        field: 'infoSource'
      },
      {
        title: '有效标志',
        field: 'validFlag'
      }
    ],
    total: 0,
    showCheckbox: false,
    showPagination: false,
    isNormalTable: false,
    loading: false,
    pageSize: 10,
    pageIndex: 1
  };

  // 模板引用
  operationTpl = viewChild<TemplateRef<any>>('operationTpl');
  tableBtns = viewChild<TemplateRef<any>>('tableBtns');

  ngAfterViewInit(): void {
    // 在视图初始化后添加操作列
    const operationTemplate = this.operationTpl();
    if (operationTemplate) {
      this.tableConfig.headers.push({
        title: '操作',
        tdTemplate: operationTemplate,
        width: 120
      });
      this.cdr.detectChanges();
    }
  }

  // 打开新增对话框
  openAddDialog(): void {
    const config = getEmailAddFormConfig();
    const accountId = this.accountId();
    const caseId = this.caseId();
    const taskId = this.taskId();

    if (!accountId || !caseId || !taskId) {
      this.message.error(this.i18nService.translate('操作失败'));
      return;
    }

    const openAdd = (): void => {
      this.formModalService
        .openAdd(config, {
          accountId,
          caseId,
          taskId
        })
        .subscribe(result => {
          if (result) {
            const payload = this.buildSaveRequest(result as Record<string, unknown>);
            this.caseInfoService.saveWcsEmailAdd(payload).subscribe({
              next: () => {
                this.message.success(this.i18nService.translate('添加成功'));
                this.emailChange.emit();
              },
              error: () => {
                this.message.error(this.i18nService.translate('操作失败'));
              }
            });
          }
        });
    };

    this.caseInfoService.getWcsEmailAdd({ accountId, caseId, taskId }).subscribe({
      next: data => {
        this.applyOptionsFromResponse(config, data);
        openAdd();
      },
      error: () => {
        this.message.error(this.i18nService.translate('操作失败'));
      }
    });
  }

  // 打开编辑对话框
  openEditDialog(email: EmailInfo): void {
    const config = getEmailEditFormConfig();
    const accountId = this.accountId();
    const caseId = this.caseId();
    const taskId = this.taskId();
    const id = email.id;

    if (!accountId || !caseId || !taskId || !id) {
      this.message.error(this.i18nService.translate('操作失败'));
      return;
    }

    const query: CustomerCaseInfoEmailEditQuery = { accountId, caseId, taskId, id };
    this.caseInfoService.getWcsEmailEdit(query).subscribe({
      next: data => {
        this.applyOptionsFromResponse(config, data);
        const initialData = { ...(email as Record<string, NzSafeAny>), ...(data as Record<string, NzSafeAny>) };
        this.formModalService
          .openEdit(config, initialData, {
            accountId,
            caseId,
            taskId
          })
          .subscribe(result => {
            if (result) {
              const payload = this.buildSaveRequest(result as Record<string, unknown>, email);
              this.caseInfoService.saveWcsEmailEdit(payload).subscribe({
                next: () => {
                  this.message.success(this.i18nService.translate('编辑成功'));
                  this.emailChange.emit();
                },
                error: () => {
                  this.message.error(this.i18nService.translate('操作失败'));
                }
              });
            }
          });
      },
      error: () => {
        this.message.error(this.i18nService.translate('操作失败'));
      }
    });
  }

  // 删除邮箱
  deleteEmail(email: EmailInfo): void {
    this.modal.confirm({
      nzTitle: this.i18nService.translate('确认删除'),
      nzContent: this.i18nService.translate('确定要删除邮箱 {email} 吗？', { email: email.email }),
      nzOkText: this.i18nService.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18nService.translate('取消'),
      nzOnOk: () => {
        const accountId = this.accountId();
        const caseId = this.caseId();
        const taskId = this.taskId();
        const id = email.id;
        const emailTypeCde = email.emailTypeCde;

        if (!accountId || !caseId || !taskId || !id || !emailTypeCde) {
          this.message.error(this.i18nService.translate('操作失败'));
          return;
        }

        const req: CustomerCaseInfoEmailDeleteRequest = { accountId, caseId, taskId, id, emailTypeCde };
        this.caseInfoService.deleteWcsEmail(req).subscribe({
          next: () => {
            this.message.success(this.i18nService.translate('删除成功'));
            this.emailChange.emit();
          },
          error: () => {
            this.message.error(this.i18nService.translate('操作失败'));
          }
        });
      }
    });
  }

  private buildSaveRequest(formValue: Record<string, NzSafeAny>, fallback?: EmailInfo): Record<string, NzSafeAny> {
    const accountId = this.accountId();
    const caseId = this.caseId();
    const taskId = this.taskId();

    return {
      accountId,
      caseId,
      taskId,
      id: (formValue['id'] as string | undefined) || fallback?.id,
      emailTypeCde: (formValue['emailTypeCde'] as string | undefined) || fallback?.emailTypeCde,
      role: formValue['role'],
      name: formValue['name'],
      email: formValue['email'],
      infoSource: formValue['infoSource'],
      validFlag: formValue['validFlag']
    };
  }

  private applyOptionsFromResponse(config: ReturnType<typeof getEmailAddFormConfig>, data: Record<string, NzSafeAny>): void {
    const roleOptions = this.mapSelectOptions(data['roleList']);
    const validOptions = this.mapRadioOptions(data['validList']);

    const roleField = config.fields.find(field => field.field === 'role');
    if (roleField && roleOptions && roleOptions.length > 0) {
      roleField.selectOptions = roleOptions;
    }

    const validField = config.fields.find(field => field.field === 'validFlag');
    if (validField && validOptions && validOptions.length > 0) {
      validField.radioOptions = validOptions;
    }
  }

  private mapSelectOptions(raw: NzSafeAny): Array<{ label: string; value: NzSafeAny }> | null {
    if (!Array.isArray(raw)) {
      return null;
    }

    return raw
      .map(item => {
        if (typeof item === 'string') {
          return { label: item, value: item };
        }

        const option = item as Record<string, NzSafeAny>;
        const label = option['value'] || option['label'] || option['name'] || option['desc_local'] || option['desc_en'] || option['code'] || option['id'];
        const value = option['id'] || option['code'] || option['value'] || label;
        if (!label || !value) {
          return null;
        }
        return { label, value };
      })
      .filter((item): item is { label: string; value: NzSafeAny } => !!item);
  }

  private mapRadioOptions(raw: NzSafeAny): Array<{ label: string; value: NzSafeAny }> | null {
    if (!Array.isArray(raw)) {
      return null;
    }

    return raw
      .map(item => {
        if (typeof item === 'string') {
          return { label: item, value: item };
        }

        const option = item as Record<string, NzSafeAny>;
        const label = option['value'] || option['label'] || option['name'] || option['desc_local'] || option['desc_en'] || option['code'] || option['id'];
        const value = option['id'] || option['code'] || option['value'] || label;
        if (!label || !value) {
          return null;
        }
        return { label, value };
      })
      .filter((item): item is { label: string; value: NzSafeAny } => !!item);
  }
}
