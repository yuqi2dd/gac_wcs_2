import { CommonModule, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';

import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { getApprovalStatusKey, getSyncStatusKey, getWaiveTypeKey } from '@app/utils/waive-common-utils';
import { I18nService } from '@core/services/common/i18n.service';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';

import { NZ_MODAL_DATA } from 'ng-zorro-antd/modal';

import { batchwaiveSubmitData, WaiverItem } from '../batchwaive-approve.service';
import { batchWaiveInfoTableConfig, waiverListConfig } from './batchwaive-approve-finish.config';

@Component({
  selector: 'app-batchwaive-approve-finish',
  templateUrl: './batchwaive-approve-finish.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, TranslatePipe, DataListComponent, DataTableComponent],
  providers: [DecimalPipe]
})
export class BatchwaiveSubmitComponent implements OnInit {
  private i18nService = inject(I18nService);
  public resultData: batchwaiveSubmitData = inject(NZ_MODAL_DATA);

  public batchwaiveConfig = batchWaiveInfoTableConfig;
  public displayData = signal<any | null>(null);

  public dynamicWaiverListConfig = signal(waiverListConfig);
  public waiverList = signal<WaiverItem[]>([]);

  ngOnInit(): void {
    if (!this.resultData) return;

    this.prepareDataTable();
    this.prepareDataList();
  }

  private prepareDataTable(): void {
    const statusKey = getApprovalStatusKey(this.resultData.isApprove);
    const formattedData = {
      ...this.resultData,
      isApprove: statusKey ? this.i18nService.translate(statusKey) : '-'
    };
    this.displayData.set(formattedData);
  }

  private prepareDataList(): void {
    this.waiverList.set(this.resultData.waiverlist || []);

    const newConfig = JSON.parse(JSON.stringify(waiverListConfig));

    if (this.resultData.isApprove !== '0') {
      newConfig.headers = newConfig.headers.filter((h: { field: string }) => h.field !== 'isSyn' && h.field !== 'synMsg');
    }

    newConfig.headers.forEach((header: any) => {
      if (header.field === 'waiveType') {
        header.formatter = (waiveTypeValue: string) => {
          const key = getWaiveTypeKey(waiveTypeValue);
          return key ? this.i18nService.translate(key) : '-';
        };
      }
      if (header.field === 'isSyn') {
        header.formatter = (isSynValue: string) => {
          const key = getSyncStatusKey(isSynValue);
          return key ? this.i18nService.translate(key) : '-';
        };
      }
    });

    this.dynamicWaiverListConfig.set(newConfig);
  }
}
