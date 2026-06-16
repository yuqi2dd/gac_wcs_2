import { Component, inject, signal, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';

import { ContractAddressComponent } from '@app/pages/case-tab/case-info/contract-address/contract-address.component';
import { DefaultInfoSectionComponent } from '@app/pages/case-tab/case-info/contract-default/default-info-section.component';
import { ContractEmailComponent } from '@app/pages/case-tab/case-info/contract-email/contract-email.component';
import { ContractPhoneComponent } from '@app/pages/case-tab/case-info/contract-phone/contract-phone.component';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NZ_MODAL_DATA, NzModalRef } from 'ng-zorro-antd/modal';
import { NzSpinModule } from 'ng-zorro-antd/spin';

import { CustomerInfoApiService, CustomerInfoPreviewData } from './customer-info-api.service';

export interface CustomerInfoModalData {
  caseId: string;
  taskId?: string;
}

@Component({
  selector: 'app-customer-info-modal',
  templateUrl: './customer-info-modal.component.html',
  styleUrls: ['./customer-info-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, NzSpinModule, ContractPhoneComponent, ContractAddressComponent, ContractEmailComponent, DefaultInfoSectionComponent]
})
export class CustomerInfoModalComponent implements OnInit {
  private modal = inject(NzModalRef);
  private apiService = inject(CustomerInfoApiService);
  private cdr = inject(ChangeDetectorRef);
  readonly nzModalData: CustomerInfoModalData = inject(NZ_MODAL_DATA);

  loading = signal<boolean>(true);
  accountId = signal<string>('');
  caseId = signal<string>('');
  taskId = signal<string>('');
  // 联系电话列表
  phoneList = signal<any[]>([]);

  // 联系地址列表
  addressList = signal<any[]>([]);
  // 邮箱信息列表
  emailList = signal<any[]>([]);
  // 默认短信号码
  defaultSms = signal<any>({});
  // 默认邮寄地址
  defaultMailingAddress = signal<any>({});
  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    const { caseId, taskId } = this.nzModalData;
    this.caseId.set(caseId);
    this.taskId.set(taskId || '');

    this.apiService.getCustomerInfoView(taskId || '', caseId).subscribe({
      next: (data: CustomerInfoPreviewData) => {
        this.processData(data);
        this.loading.set(false);
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('加载客户信息失败:', error);
        this.loading.set(false);
        this.cdr.detectChanges();
      }
    });
  }

  private processData(data: CustomerInfoPreviewData): void {
    if (data.accountId) {
      this.accountId.set(data.accountId);
    }
    if (data.phoneList) {
      const mappedPhoneList = data.phoneList.map(phone => ({
        source: phone.msgSource || '-',
        dataType: phone.phoneTypeCde || '-',
        relationShip: phone.bpRole || '-',
        contactPersonName: phone.bpName || '-',
        phoneNumber: phone.phoneNo || '-',
        recentContactTime: '-',
        creator: '-', // customer-info API 不返回此字段
        createTime: '-', // customer-info API 不返回此字段
        updateTime: '-' // customer-info API 不返回此字段
      }));
      this.phoneList.set(mappedPhoneList);
    }
    if (data.addressList) {
      const mappedAddressList = data.addressList.map(address => ({
        source: address.msgSource || '-',
        dataType: address.addressTypeCde || '-',
        relationShip: address.bpRole || '-',
        contactPersonName: address.bpName || '-',
        detailedAddress: address.addressDetail || '-',
        creator: '-', // customer-info API 不返回此字段
        createTime: '-', // customer-info API 不返回此字段
        updateTime: '-', // customer-info API 不返回此字段
        remarks: address.validateInfo || '-'
      }));
      this.addressList.set(mappedAddressList);
    }

    if (data.wcsEmailList) {
      const mappedEmailList = data.wcsEmailList.map(email => ({
        role: email.bpRole,
        name: email.bpName,
        email: email.emailDetail,
        infoSource: email.msgSource,
        validFlag: email.validateInfo
      }));
      this.emailList.set(mappedEmailList);
    }

    if (data.defaultSMS) {
      this.defaultSms.set({
        role: data.defaultSMS.bpRole,
        name: data.defaultSMS.bpName,
        mobilePhone: data.defaultSMS.defaultPhoneNo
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

  /**
   * 更新弹窗内默认短信号码；保存入口接入前仅维护本地展示状态。
   */
  onDefaultSmsChange(phone: any): void {
    this.defaultSms.set(phone);
  }

  onEmailChange(): void {
    this.loading.set(true);
    this.loadData();
  }

  /**
   * 更新弹窗内默认邮寄地址；保存入口接入前仅维护本地展示状态。
   */
  onDefaultAddressChange(address: any): void {
    this.defaultMailingAddress.set(address);
  }

  handleClose(): void {
    this.modal.destroy();
  }
}
