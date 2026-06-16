import { Component, input, signal, effect, inject, ChangeDetectionStrategy, computed } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormRadioOption } from '@shared/components/form-modal/form-modal.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDescriptionsModule } from 'ng-zorro-antd/descriptions';
import { NzMessageService } from 'ng-zorro-antd/message';

import { overdueInfoTableConfig } from './case-info-table.config';
import { CaseInfoService, MailingDefaultSetQueryData, SmsDefaultSetQueryData } from './case-info.service';
import { CaseExtendInfoComponent } from '../case-extend-info/case-extend-info.component';
import { ContractAddressComponent } from './contract-address/contract-address.component';
import { DefaultInfoSectionComponent } from './contract-default/default-info-section.component';
import { DefaultAddressInfo, DefaultSmsInfo } from './contract-default/default-info.types';
import { getMailingDefaultSetDialogConfig } from './contract-default/mailing-default-set-dialog/mailing-default-set-dialog.config';
import { getSmsDefaultSetDialogConfig } from './contract-default/sms-default-set-dialog/sms-default-set-dialog.config';
import { ContractEmailComponent } from './contract-email/contract-email.component';
import { ContractPhoneComponent } from './contract-phone/contract-phone.component';

@Component({
  selector: 'app-case-info',
  templateUrl: './case-info.component.html',
  styleUrls: ['./case-info.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    NzCardModule,
    NzDescriptionsModule,
    NzButtonModule,
    ContractPhoneComponent,
    ContractAddressComponent,
    ContractEmailComponent,
    DefaultInfoSectionComponent,
    TranslatePipe,
    DataTableComponent,
    DataListComponent,
    CaseExtendInfoComponent
  ]
})
export class CaseInfoComponent {
  private caseInfoService = inject(CaseInfoService);
  private formModalService = inject(FormModalService);
  private i18nService = inject(I18nService);
  private message = inject(NzMessageService);

  accountId = input<string>('');
  caseId = input<string>('');
  taskId = input<string>('');
  taskTypeId = input<string>('');

  private viewAccountId = signal<string>('');
  private viewCaseId = signal<string>('');
  private viewTaskId = signal<string>('');

  readonly accountIdForCrud = computed(() => this.viewAccountId() || this.accountId());
  readonly caseIdForCrud = computed(() => this.viewCaseId() || this.caseId());
  readonly taskIdForCrud = computed(() => this.viewTaskId() || this.taskId());

  // 表格配置
  readonly overdueInfoTableConfig = overdueInfoTableConfig;

  // 催收脚本模板表格配置
  collectionScriptsTableConfig: AntTableConfig = {
    headers: [
      {
        title: '模板名称',
        field: 'templateName',
        width: 300
      },
      {
        title: '内容',
        field: 'contents'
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

  // 逾期信息
  overdueInfo = signal<NzSafeAny>({});

  // 催收脚本模板列表
  phoneTemplateList = signal<NzSafeAny[]>([]);

  // 联系电话列表
  phoneList = signal<NzSafeAny[]>([]);

  // 联系地址列表
  addressList = signal<NzSafeAny[]>([]);

  // 邮箱信息列表
  emailList = signal<NzSafeAny[]>([]);

  // 默认短信号码
  defaultSms = signal<DefaultSmsInfo>({});

  // 默认邮寄地址
  defaultMailingAddress = signal<DefaultAddressInfo>({});

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      const caseId = this.caseId();
      const taskId = this.taskId();

      if (caseId && taskId) {
        this.loadCaseInfo(taskId, caseId);
      }
    });
  }

  // 加载案件信息
  private loadCaseInfo(taskId: string, caseId: string): void {
    this.caseInfoService.getCustomerCaseInfoView(taskId, caseId).subscribe({
      next: data => {
        if (data) {
          this.viewAccountId.set(data.accountId || '');
          this.viewCaseId.set(data.caseId || caseId);
          this.viewTaskId.set(data.taskId || taskId);

          if (data.phoneList) {
            const mappedPhoneList = data.phoneList.map(phone => ({
              id: phone.phoneSeq,
              phoneTypeCde: phone.phoneTypeCde,
              source: phone.msgSource,
              dataType: phone.phoneType || phone.phoneTypeCde,
              relationShip: phone.bpRole,
              contactPersonName: phone.bpName,
              phoneNumber: phone.phoneNo,
              recentContactTime: '',
              creator: '',
              createTime: '',
              updateTime: ''
            }));
            this.phoneList.set(mappedPhoneList);
          }

          if (data.addressList) {
            const mappedAddressList = data.addressList.map(address => ({
              id: address.addressSeq,
              addressTypeCde: address.addressTypeCde,
              source: address.msgSource,
              dataType: address.addressType || address.addressTypeCde,
              relationShip: address.bpRole,
              contactPersonName: address.bpName,
              detailedAddress: address.addressDetail,
              creator: '',
              createTime: '',
              updateTime: '',
              remarks: ''
            }));
            this.addressList.set(mappedAddressList);
          }

          if (data.wcsEmailList) {
            const mappedEmailList = data.wcsEmailList.map(email => ({
              id: email.id,
              emailTypeCde: email.emailTypeCde,
              status: email.status,
              role: email.bpRole,
              name: email.bpName,
              email: email.emailDetail,
              infoSource: email.msgSource,
              validFlag: email.validateInfo
            }));
            this.emailList.set(mappedEmailList);
          }

          const defaultSms = data.defaultSMS || (data as { defaultSms?: { bpRole: string; bpName: string; defaultPhoneNo: string } })?.defaultSms;
          if (defaultSms) {
            this.defaultSms.set({
              role: defaultSms.bpRole,
              name: defaultSms.bpName,
              mobilePhone: defaultSms.defaultPhoneNo
            });
          }

          if (data.defaultMailingAddress) {
            this.defaultMailingAddress.set({
              role: data.defaultMailingAddress.bpRole,
              name: data.defaultMailingAddress.bpName,
              address: data.defaultMailingAddress.defaultAddressDetail
            });
          }
        }
      },
      error: (error: unknown) => {
        console.error('加载案件信息失败:', error);
      }
    });
  }

  onAddressChange(): void {
    const caseId = this.caseIdForCrud();
    const taskId = this.taskIdForCrud();

    if (!caseId || !taskId) {
      return;
    }

    this.loadCaseInfo(taskId, caseId);
  }

  onPhoneChange(): void {
    const caseId = this.caseIdForCrud();
    const taskId = this.taskIdForCrud();

    if (!caseId || !taskId) {
      return;
    }

    this.loadCaseInfo(taskId, caseId);
  }

  onEmailChange(): void {
    const caseId = this.caseIdForCrud();
    const taskId = this.taskIdForCrud();

    if (!caseId || !taskId) {
      return;
    }

    this.loadCaseInfo(taskId, caseId);
  }

  // 处理默认短信号码变更
  onDefaultSmsChange(phone: DefaultSmsInfo): void {
    const accountId = this.accountIdForCrud();
    const caseId = this.caseIdForCrud();
    const taskId = this.taskIdForCrud();

    if (!accountId || !caseId) {
      this.message.error(this.i18nService.translate('操作失败'));
      return;
    }

    this.caseInfoService.getSmsDefaultSet(accountId, caseId, taskId).subscribe({
      next: queryData => {
        const phoneOptions = this.buildSmsPhoneOptions(queryData);
        const currentPhone = (phone?.mobilePhone as string | undefined) || '';
        const selectedPhone = phoneOptions.find(item => item.value === currentPhone)?.value || phoneOptions[0]?.value || '';

        const dialogConfig = getSmsDefaultSetDialogConfig({
          borName: queryData.borName || phone?.name || '',
          selectedPhone,
          phoneOptions,
          onValidateFailed: () => {
            this.message.warning(this.i18nService.translate('请选择短信号码'));
          },
          onCancel: () => {
            this.formModalService.getLastModalInstance()?.close();
          },
          onConfirm: async selected => {
            await firstValueFrom(
              this.caseInfoService.saveSmsDefaultSet({
                caseId,
                taskId: taskId || undefined,
                accountId,
                phoneNo: selected,
                smsdefault: selected
              })
            );

            this.formModalService.getLastModalInstance()?.close(true);
            this.loadCaseInfo(taskId, caseId);
          }
        });

        this.formModalService.open(dialogConfig, {
          accountId,
          caseId,
          taskId
        });
      },
      error: error => {
        console.error('获取默认短信号码列表失败:', error);
        this.message.error(this.i18nService.translate('操作失败'));
      }
    });
  }

  // 处理默认邮寄地址变更
  onDefaultAddressChange(address: DefaultAddressInfo): void {
    const accountId = this.accountIdForCrud();
    const caseId = this.caseIdForCrud();
    const taskId = this.taskIdForCrud();

    if (!accountId || !caseId) {
      this.message.error(this.i18nService.translate('操作失败'));
      return;
    }

    this.caseInfoService.getMailingDefaultSet(accountId, caseId, taskId).subscribe({
      next: queryData => {
        const addressOptions = this.buildAddressOptions(queryData);
        const currentAddress = address?.address || '';
        const selectedAddress = addressOptions.find(item => item.value === currentAddress)?.value || addressOptions[0]?.value || '';

        const dialogConfig = getMailingDefaultSetDialogConfig({
          borName: queryData.borName || address?.name || '',
          selectedAddress,
          addressOptions,
          onValidateFailed: () => {
            this.message.warning(this.i18nService.translate('请选择邮寄地址'));
          },
          onCancel: () => {
            this.formModalService.getLastModalInstance()?.close();
          },
          onConfirm: async selected => {
            await firstValueFrom(
              this.caseInfoService.saveMailingDefaultSet({
                caseId,
                taskId: taskId || undefined,
                accountId,
                addressdefault: selected
              })
            );

            this.formModalService.getLastModalInstance()?.close(true);
            this.loadCaseInfo(taskId, caseId);
          }
        });

        this.formModalService.open(dialogConfig, {
          accountId,
          caseId,
          taskId
        });
      },
      error: error => {
        console.error('获取默认邮寄地址列表失败:', error);
        this.message.error(this.i18nService.translate('操作失败'));
      }
    });
  }

  private buildSmsPhoneOptions(data: SmsDefaultSetQueryData): FormRadioOption[] {
    const cmsOptions = (data.mobileList || [])
      .map(item => ({
        label: item.cust_mobile_phone,
        value: item.cust_mobile_phone
      }))
      .filter(item => !!item.value);

    const wcsOptions = (data.mobileWcs || [])
      .map(item => ({
        label: `${item.PHONE_NBR}(WCS)`,
        value: item.PHONE_NBR
      }))
      .filter(item => !!item.value);

    return [...cmsOptions, ...wcsOptions];
  }

  private buildAddressOptions(data: MailingDefaultSetQueryData): FormRadioOption[] {
    const cmsOptions = (data.addressList || [])
      .map(item => {
        const address = item.address_detail;
        return {
          label: address,
          value: address
        };
      })
      .filter(item => !!item.value);

    const wcsOptions = (data.addressWcs || [])
      .map(item => {
        const address = item.address_detail;
        return {
          label: `${address}(WCS)`,
          value: address
        };
      })
      .filter(item => !!item.value);

    const merged = [...cmsOptions, ...wcsOptions];
    const seen = new Set<string>();
    return merged.filter(option => {
      const value = String(option.value ?? '');
      if (!value || seen.has(value)) {
        return false;
      }
      seen.add(value);
      return true;
    });
  }
}
