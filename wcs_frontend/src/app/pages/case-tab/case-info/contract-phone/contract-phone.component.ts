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

import { getPhoneAddFormConfig, getPhoneEditFormConfig } from './contract-phone-form.config';
import { CaseInfoService, CustomerCaseInfoPhoneDeleteRequest, CustomerCaseInfoPhoneEditQuery } from '../case-info.service';

export interface PhoneInfo {
  id?: string;
  phoneTypeCde?: string;
  source: string;
  dataType: string;
  relationShip: string;
  contactPersonName: string;
  phoneNumber: string;
  countryCode?: string;
  areaCode?: string;
  extension?: string;
  isValid?: string;
  recentContactTime: string;
  creator: string;
  createTime: string;
  updateTime: string;
}

@Component({
  selector: 'app-contract-phone',
  templateUrl: './contract-phone.component.html',
  styleUrls: ['./contract-phone.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, NzModalModule, DataListComponent, TranslatePipe]
})
export class ContractPhoneComponent implements AfterViewInit {
  private modal = inject(NzModalService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private formModalService = inject(FormModalService);
  private cdr = inject(ChangeDetectorRef);
  private caseInfoService = inject(CaseInfoService);

  accountId = input<string>('');
  caseId = input<string>('');
  taskId = input<string>('');

  // 电话列表
  phoneList = input<PhoneInfo[]>([]);

  readonly phoneChange = output<void>();

  // 表格配置
  tableConfig: AntTableConfig = {
    headers: [
      {
        title: '来源',
        field: 'source'
      },
      {
        title: '数据类型',
        field: 'dataType'
      },
      {
        title: '关系',
        field: 'relationShip'
      },
      {
        title: '联系人姓名',
        field: 'contactPersonName'
      },
      {
        title: '最近联系时间',
        field: 'recentContactTime'
      },
      {
        title: '创建人',
        field: 'creator'
      },
      {
        title: '创建时间',
        field: 'createTime'
      },
      {
        title: '更新时间',
        field: 'updateTime'
      }
    ],
    total: 0,
    showCheckbox: false,
    showPagination: false,
    isNormalTable: false,
    loading: false,
    pageSize: 10,
    pageIndex: 1,
    xScroll: 1200
  };

  // 模板引用
  phoneNumberTpl = viewChild<TemplateRef<NzSafeAny>>('phoneNumberTpl');
  operationTpl = viewChild<TemplateRef<NzSafeAny>>('operationTpl');
  tableBtns = viewChild<TemplateRef<NzSafeAny>>('tableBtns');

  ngAfterViewInit(): void {
    // 在视图初始化后添加电话号码列和操作列
    const phoneNumberTemplate = this.phoneNumberTpl();
    const operationTemplate = this.operationTpl();

    if (phoneNumberTemplate) {
      this.tableConfig.headers.splice(4, 0, {
        title: '联系电话',
        tdTemplate: phoneNumberTemplate,
        width: 180
      });
    }

    if (operationTemplate) {
      this.tableConfig.headers.push({
        title: '操作',
        tdTemplate: operationTemplate,
        width: 150
      });
    }

    this.cdr.detectChanges();
  }

  // 打开新增对话框
  openAddDialog(): void {
    const config = getPhoneAddFormConfig();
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
            const payload = this.buildSaveRequest(result as Record<string, NzSafeAny>);
            this.caseInfoService.saveWcsPhoneAdd(payload).subscribe({
              next: () => {
                this.message.success(this.i18nService.translate('添加成功'));
                this.phoneChange.emit();
              },
              error: () => {
                this.message.error(this.i18nService.translate('操作失败'));
              }
            });
          }
        });
    };

    this.caseInfoService.getWcsPhoneAdd({ accountId, caseId, taskId }).subscribe({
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
  openEditDialog(phone: PhoneInfo): void {
    const config = getPhoneEditFormConfig();
    const accountId = this.accountId();
    const caseId = this.caseId();
    const taskId = this.taskId();
    const id = phone.id;

    if (!accountId || !caseId || !taskId || !id) {
      this.message.error(this.i18nService.translate('操作失败'));
      return;
    }

    const query: CustomerCaseInfoPhoneEditQuery = { accountId, caseId, taskId, id };
    this.caseInfoService.getWcsPhoneEdit(query).subscribe({
      next: data => {
        this.applyOptionsFromResponse(config, data);
        const initialData = { ...(phone as Record<string, NzSafeAny>), ...(data as Record<string, NzSafeAny>) };
        this.formModalService
          .openEdit(config, initialData, {
            accountId,
            caseId,
            taskId
          })
          .subscribe(result => {
            if (result) {
              const payload = this.buildSaveRequest(result as Record<string, NzSafeAny>, phone);
              this.caseInfoService.saveWcsPhoneEdit(payload).subscribe({
                next: () => {
                  this.message.success(this.i18nService.translate('编辑成功'));
                  this.phoneChange.emit();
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

  // 删除电话
  deletePhone(phone: PhoneInfo): void {
    this.modal.confirm({
      nzTitle: this.i18nService.translate('确认删除'),
      nzContent: this.i18nService.translate('确定要删除电话号码 {phone} 吗？', { phone: phone.phoneNumber }),
      nzOkText: this.i18nService.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18nService.translate('取消'),
      nzOnOk: () => {
        const accountId = this.accountId();
        const caseId = this.caseId();
        const taskId = this.taskId();
        const id = phone.id;
        const phoneTypeCde = phone.phoneTypeCde;

        if (!accountId || !caseId || !taskId || !id || !phoneTypeCde) {
          this.message.error(this.i18nService.translate('操作失败'));
          return;
        }

        const req: CustomerCaseInfoPhoneDeleteRequest = { accountId, caseId, taskId, id, phoneTypeCde };
        this.caseInfoService.deleteWcsPhone(req).subscribe({
          next: () => {
            this.message.success(this.i18nService.translate('删除成功'));
            this.phoneChange.emit();
          },
          error: () => {
            this.message.error(this.i18nService.translate('操作失败'));
          }
        });
      }
    });
  }

  /**
   * 触发拨号反馈；真实拨号能力接入前仅提示当前号码。
   */
  dialPhone(phoneNumber: string): void {
    this.message.info(`正在拨打: ${phoneNumber}`);
  }

  private buildSaveRequest(formValue: Record<string, NzSafeAny>, fallback?: PhoneInfo): Record<string, NzSafeAny> {
    const accountId = this.accountId();
    const caseId = this.caseId();
    const taskId = this.taskId();

    return {
      accountId,
      caseId,
      taskId,
      id: (formValue['id'] as string | undefined) || fallback?.id,
      phoneTypeCde: (formValue['dataType'] as string | undefined) || fallback?.phoneTypeCde,
      relationShip: (formValue['relationShip'] as string | undefined) || fallback?.relationShip,
      countryCode: formValue['countryCode'],
      areaCode: formValue['areaCode'],
      phoneNumber: formValue['phoneNumber'],
      extension: formValue['extension'],
      isValid: formValue['isValid']
    };
  }

  private applyOptionsFromResponse(config: ReturnType<typeof getPhoneAddFormConfig>, data: Record<string, NzSafeAny>): void {
    const roleOptions = this.mapSelectOptions(data['roleList'] || data['bpRole'] || data['role']);
    const phoneTypeOptions = this.mapSelectOptions(data['phoneTypeList'] || data['phoneType']);
    const validOptions = this.mapRadioOptions(data['validList']);

    const roleField = config.fields.find(field => field.field === 'relationShip');
    if (roleField && roleOptions && roleOptions.length > 0) {
      roleField.selectOptions = roleOptions;
    }

    const typeField = config.fields.find(field => field.field === 'dataType');
    if (typeField && phoneTypeOptions && phoneTypeOptions.length > 0) {
      typeField.selectOptions = phoneTypeOptions;
    }

    const validField = config.fields.find(field => field.field === 'isValid');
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

        const label = item?.value || item?.label || item?.name || item?.desc_local || item?.desc_en || item?.code || item?.id;
        const value = item?.id || item?.code || item?.value || label;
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

        const label = item?.value || item?.label || item?.name || item?.desc_local || item?.desc_en || item?.code || item?.id;
        const value = item?.id || item?.code || item?.value || label;
        if (!label || !value) {
          return null;
        }
        return { label, value };
      })
      .filter((item): item is { label: string; value: NzSafeAny } => !!item);
  }
}
