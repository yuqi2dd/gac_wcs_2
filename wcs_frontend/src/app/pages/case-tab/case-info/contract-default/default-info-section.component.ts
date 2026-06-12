import { Component, ChangeDetectionStrategy, input, output, TemplateRef, viewChild, AfterViewInit, ChangeDetectorRef, inject } from '@angular/core';

import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';

import { getDefaultSmsTableConfig, getDefaultAddressTableConfig } from './default-info-table.config';
import { DefaultAddressInfo, DefaultSmsInfo } from './default-info.types';

/**
 * 默认信息区域组件
 * 显示默认短信号码和默认邮寄地址
 */
@Component({
  selector: 'app-default-info-section',
  templateUrl: './default-info-section.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DataListComponent, TranslatePipe, NzButtonModule]
})
export class DefaultInfoSectionComponent implements AfterViewInit {
  private cdr = inject(ChangeDetectorRef);

  // 输入
  defaultSms = input<DefaultSmsInfo>({});
  defaultMailingAddress = input<DefaultAddressInfo>({});

  // 输出事件
  readonly smsChange = output<DefaultSmsInfo>();
  readonly addressChange = output<DefaultAddressInfo>();

  // 表格配置
  defaultSmsTableConfig: AntTableConfig = getDefaultSmsTableConfig();
  defaultAddressTableConfig: AntTableConfig = getDefaultAddressTableConfig();

  // 模板引用
  smsOperationTpl = viewChild<TemplateRef<unknown>>('smsOperationTpl');
  addressOperationTpl = viewChild<TemplateRef<unknown>>('addressOperationTpl');

  ngAfterViewInit(): void {
    // 在视图初始化后添加操作列
    const smsOperation = this.smsOperationTpl();
    if (smsOperation) {
      this.defaultSmsTableConfig.headers.push({
        title: '操作',
        tdTemplate: smsOperation,
        width: 120
      });
    }

    const addressOperation = this.addressOperationTpl();
    if (addressOperation) {
      this.defaultAddressTableConfig.headers.push({
        title: '操作',
        tdTemplate: addressOperation,
        width: 120
      });
    }

    this.cdr.detectChanges();
  }

  setDefaultSms(phone: DefaultSmsInfo): void {
    this.smsChange.emit(phone);
  }

  setDefaultAddress(address: DefaultAddressInfo): void {
    this.addressChange.emit(address);
  }
}
