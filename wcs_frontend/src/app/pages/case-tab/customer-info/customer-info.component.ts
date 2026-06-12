import { Component, input, signal, effect, inject, ChangeDetectionStrategy } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';

import { customerBasicInfoTableConfig, phoneListTableConfig, addressListTableConfig } from './customer-info-table.config';
import { CustomerInfoService, CustomerBasicInfo, PhoneItem, AddressItem } from './customer-info.service';

@Component({
  selector: 'app-customer-info',
  templateUrl: './customer-info.component.html',
  styleUrls: ['./customer-info.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, TranslatePipe, DataTableComponent, DataListComponent]
})
export class CustomerInfoComponent {
  private customerInfoService = inject(CustomerInfoService);

  caseId = input<string>('');

  // 表格配置
  readonly customerBasicInfoTableConfig = customerBasicInfoTableConfig;
  readonly phoneListTableConfig = phoneListTableConfig;
  readonly addressListTableConfig = addressListTableConfig;

  // 客户基本信息
  basicInfo = signal<CustomerBasicInfo | Record<string, never>>({});

  // 电话列表
  phoneList = signal<PhoneItem[]>([]);

  // 地址列表
  addressList = signal<AddressItem[]>([]);

  constructor() {
    effect(() => {
      const caseId = this.caseId();
      if (caseId) {
        this.loadCustomerInfo(caseId);
      }
    });
  }

  private loadCustomerInfo(caseId: string): void {
    this.customerInfoService.getCustomerInfo(caseId).subscribe({
      next: data => {
        if (data) {
          if (data.basicInfo) {
            this.basicInfo.set(data.basicInfo);
          }
          if (data.phoneList) {
            this.phoneList.set(data.phoneList);
          }
          if (data.addressList) {
            this.addressList.set(data.addressList);
          }
        }
      },
      error: (error: unknown) => {
        console.error('加载客户信息失败:', error);
      }
    });
  }
}
