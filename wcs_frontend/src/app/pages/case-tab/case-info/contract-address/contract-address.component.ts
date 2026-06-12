import { Component, input, output, ChangeDetectionStrategy, inject, TemplateRef, viewChild, AfterViewInit, ChangeDetectorRef } from '@angular/core';

import { mapLocaleSelectOptions } from '@app/utils/locale-option';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalModule, NzModalService } from 'ng-zorro-antd/modal';

import { getAddressAddFormConfig, getAddressEditFormConfig } from './contract-address-form.config';
import { CaseInfoService, CustomerCaseInfoAddressDeleteRequest, CustomerCaseInfoAddressSaveRequest, WcsAddressEditQuery } from '../case-info.service';

export interface AddressInfo {
  id?: string;
  addressTypeCde?: string;
  source: string;
  dataType: string;
  relationShip: string;
  contactPersonName: string;
  detailedAddress: string;
  creator: string;
  createTime: string;
  updateTime: string;
  remarks: string;
}

@Component({
  selector: 'app-contract-address',
  templateUrl: './contract-address.component.html',
  styleUrls: ['./contract-address.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, NzModalModule, DataListComponent, TranslatePipe]
})
export class ContractAddressComponent implements AfterViewInit {
  private modal = inject(NzModalService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private formModalService = inject(FormModalService);
  private cdr = inject(ChangeDetectorRef);
  private caseInfoService = inject(CaseInfoService);

  accountId = input<string>('');
  caseId = input<string>('');
  taskId = input<string>('');

  // 地址列表
  addressList = input<AddressInfo[]>([]);

  // 地址变更通知
  readonly addressChange = output<void>();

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
        title: '详细地址',
        field: 'detailedAddress'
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
      },
      {
        title: '地址状态备注',
        field: 'remarks'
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
  operationTpl = viewChild<TemplateRef<NzSafeAny>>('operationTpl');
  tableBtns = viewChild<TemplateRef<NzSafeAny>>('tableBtns');

  ngAfterViewInit(): void {
    // 在视图初始化后添加操作列
    const operationTemplate = this.operationTpl();
    if (operationTemplate) {
      this.tableConfig.headers.push({
        title: '操作',
        tdTemplate: operationTemplate,
        width: 150
      });
      this.cdr.detectChanges();
    }
  }

  // 打开新增对话框
  openAddDialog(): void {
    const config = getAddressAddFormConfig();
    const accountId = this.accountId();
    const caseId = this.caseId();
    const taskId = this.taskId();
    const firstRow = this.addressList()?.[0] as NzSafeAny | undefined;
    const defaultId = firstRow?.id || firstRow?.addressSeq || firstRow?.addressId || '';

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
            this.caseInfoService.saveWcsAddressAdd(payload).subscribe({
              next: () => {
                this.message.success(this.i18nService.translate('添加成功'));
                this.addressChange.emit();
              },
              error: () => {
                this.message.error(this.i18nService.translate('操作失败'));
              }
            });
          }
        });
    };

    if (!accountId || !caseId || !taskId) {
      this.message.error(this.i18nService.translate('操作失败'));
      return;
    }

    this.caseInfoService.getWcsAddressEdit({ accountId, caseId, taskId, id: defaultId }).subscribe({
      next: data => {
        const roleOptions = this.mapSelectOptions((data as { roleList?: NzSafeAny; bpRole?: NzSafeAny })?.roleList || (data as { bpRole?: NzSafeAny })?.bpRole);
        const addressTypeOptions = this.mapSelectOptions((data as { addressTypeList?: NzSafeAny; addressType?: NzSafeAny })?.addressTypeList || (data as { addressType?: NzSafeAny })?.addressType);
        this.applyEditOptions(config, roleOptions, addressTypeOptions);
        openAdd();
      },
      error: () => {
        this.message.error(this.i18nService.translate('操作失败'));
      }
    });
  }

  // 打开编辑对话框
  openEditDialog(address: AddressInfo): void {
    const config = getAddressEditFormConfig();
    const accountId = this.accountId();
    const caseId = this.caseId();
    const taskId = this.taskId();
    const id = address.id || (address as NzSafeAny)?.addressSeq || (address as NzSafeAny)?.addressId;

    const openDialog = (initialData: Record<string, NzSafeAny>): void => {
      this.formModalService
        .openEdit(config, initialData, {
          accountId,
          caseId,
          taskId
        })
        .subscribe(result => {
          if (result) {
            const payload = this.buildSaveRequest(result as Record<string, NzSafeAny>, address);
            this.caseInfoService.saveWcsAddressAdd(payload).subscribe({
              next: () => {
                this.message.success(this.i18nService.translate('编辑成功'));
                this.addressChange.emit();
              },
              error: () => {
                this.message.error(this.i18nService.translate('操作失败'));
              }
            });
          }
        });
    };

    if (!accountId || !caseId || !taskId || !id) {
      this.message.error(this.i18nService.translate('操作失败'));
      return;
    }

    const query: WcsAddressEditQuery = { accountId, caseId, taskId, id };
    this.caseInfoService.getWcsAddressEdit(query).subscribe({
      next: data => {
        const roleOptions = this.mapSelectOptions((data as { roleList?: NzSafeAny; bpRole?: NzSafeAny })?.roleList || (data as { bpRole?: NzSafeAny })?.bpRole);
        const addressTypeOptions = this.mapSelectOptions((data as { addressTypeList?: NzSafeAny; addressType?: NzSafeAny })?.addressTypeList || (data as { addressType?: NzSafeAny })?.addressType);
        this.applyEditOptions(config, roleOptions, addressTypeOptions);

        const payloadData = data as Record<string, NzSafeAny>;
        const wcsAddress = (payloadData as { wcsAddress?: Record<string, NzSafeAny> })?.wcsAddress || {};
        const initialData: Record<string, NzSafeAny> = {
          ...(address as Record<string, NzSafeAny>),
          relationShip: wcsAddress['bpRoleCde'] || wcsAddress['role'] || address.relationShip,
          contactPersonName: wcsAddress['bpName'] || wcsAddress['name'] || payloadData['bpName'] || address.contactPersonName,
          dataType: wcsAddress['addressTypeCde'] || wcsAddress['addressType'] || address.dataType,
          detailedAddress: wcsAddress['addressDetail'] || address.detailedAddress,
          remarks: wcsAddress['postCode'] || address.remarks,
          id: wcsAddress['id'] || address.id
        };

        openDialog(initialData);
      },
      error: () => {
        this.message.error(this.i18nService.translate('操作失败'));
      }
    });
  }

  // 删除地址
  deleteAddress(address: AddressInfo): void {
    this.modal.confirm({
      nzTitle: this.i18nService.translate('确认删除'),
      nzContent: this.i18nService.translate('确定要删除地址 {address} 吗？', { address: address.detailedAddress }),
      nzOkText: this.i18nService.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18nService.translate('取消'),
      nzOnOk: () => {
        const accountId = this.accountId();
        const caseId = this.caseId();
        const taskId = this.taskId();
        const id = address.id;
        const addressTypeCde = address.addressTypeCde || address.dataType;

        const doDelete = (typeCde: string): void => {
          const req: CustomerCaseInfoAddressDeleteRequest = {
            accountId,
            caseId,
            taskId: taskId || '',
            id: id || '',
            addressTypeCde: typeCde
          };

          this.caseInfoService.deleteWcsAddress(req).subscribe({
            next: () => {
              this.message.success(this.i18nService.translate('删除成功'));
              this.addressChange.emit();
            },
            error: () => {
              this.message.error(this.i18nService.translate('操作失败'));
            }
          });
        };

        if (!accountId || !caseId || !id) {
          this.message.error(this.i18nService.translate('操作失败'));
          return;
        }

        if (addressTypeCde) {
          doDelete(addressTypeCde);
          return;
        }

        if (!taskId) {
          this.message.error(this.i18nService.translate('操作失败'));
          return;
        }

        const query: WcsAddressEditQuery = { accountId, caseId, taskId, id };
        this.caseInfoService.getWcsAddressEdit(query).subscribe({
          next: data => {
            const resolvedType = (data as { addressTypeCde?: string; address_type_code?: string })?.addressTypeCde || (data as { address_type_code?: string })?.address_type_code || '';
            if (!resolvedType) {
              this.message.error(this.i18nService.translate('操作失败'));
              return;
            }
            doDelete(resolvedType);
          },
          error: () => {
            this.message.error(this.i18nService.translate('操作失败'));
          }
        });
      }
    });
  }

  private buildSaveRequest(formValue: Record<string, NzSafeAny>, fallback?: AddressInfo): CustomerCaseInfoAddressSaveRequest {
    const accountId = this.accountId();
    const caseId = this.caseId();
    const taskId = this.taskId();
    const roleValue = (formValue['relationShip'] as string | undefined) || fallback?.relationShip;
    const addressTypeValue = (formValue['dataType'] as string | undefined) || fallback?.dataType;

    return {
      accountId,
      caseId,
      taskId: taskId || '',
      id: (formValue['id'] as string | undefined) || fallback?.id,
      role: roleValue,
      bpRoleCde: roleValue,
      name: (formValue['contactPersonName'] as string | undefined) || fallback?.contactPersonName,
      addressDetail: (formValue['detailedAddress'] as string | undefined) || fallback?.detailedAddress,
      addressType: addressTypeValue,
      addressTypeCde: addressTypeValue,
      roleDsc: roleValue,
      addressTypeDsc: addressTypeValue,
      postCode: formValue['remarks'] as string | undefined
    };
  }

  private mapSelectOptions(raw: NzSafeAny): Array<{ label: string; value: NzSafeAny }> | null {
    const storedLocale = localStorage.getItem('app-locale');
    const currentLocale = storedLocale || this.i18nService.getlocale();
    const isChinese = currentLocale === 'zh-CN';

    return mapLocaleSelectOptions(raw, isChinese);
  }

  private applyEditOptions(
    config: ReturnType<typeof getAddressEditFormConfig>,
    roleOptions: Array<{ label: string; value: NzSafeAny }> | null,
    addressTypeOptions: Array<{ label: string; value: NzSafeAny }> | null
  ): void {
    const roleField = config.fields.find(field => field.field === 'relationShip');
    if (roleField && roleOptions && roleOptions.length > 0) {
      roleField.selectOptions = roleOptions;
    }

    const addressTypeField = config.fields.find(field => field.field === 'dataType');
    if (addressTypeField && addressTypeOptions && addressTypeOptions.length > 0) {
      addressTypeField.selectOptions = addressTypeOptions;
    }
  }
}
