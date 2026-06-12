import { Component, OnInit, inject, signal, ChangeDetectionStrategy } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { I18nService } from '@core/services/common/i18n.service';
import { DataListComponent } from '@shared/components/data-list/data-list.component';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NZ_MODAL_DATA, NzModalRef } from 'ng-zorro-antd/modal';
import { NzTableModule } from 'ng-zorro-antd/table';
import { NzUploadModule } from 'ng-zorro-antd/upload';

import { approvalResultModalConfig } from './waiveoff-approve-finish.config';
import { WaiveoffSubmitData } from '../waiveoff-approve.service';

export interface WaiveOffSubmitModalData {
  submitData: WaiveoffSubmitData;
}

@Component({
  selector: 'app-waiveoff-approve-finish',
  templateUrl: './waiveoff-approve-finish.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, NzFormModule, NzInputModule, NzTableModule, NzButtonModule, NzUploadModule, NzIconModule, DataListComponent]
})
export class WaiveOffSubmitComponent implements OnInit {
  private i18nService = inject(I18nService);
  public resultData: WaiveoffSubmitData = inject(NZ_MODAL_DATA);
  private modalRef = inject(NzModalRef);
  public approvalResultModalConfig = approvalResultModalConfig;
  public submitData = signal<WaiveoffSubmitData[]>([]);
  public selectedItems = signal<WaiveoffSubmitData[]>([]);

  ngOnInit(): void {
    const statusHeader = this.approvalResultModalConfig.headers.find(header => header.field === 'isApprove');

    if (statusHeader) {
      statusHeader.formatter = (value: string) => this.getStatusText(value);
    }
    if (this.resultData) {
      this.submitData.set([this.resultData]);
      this.approvalResultModalConfig.total = 1;
    } else {
      this.submitData.set([]);
      this.approvalResultModalConfig.total = 0;
    }
    this.approvalResultModalConfig.loading = false;
  }

  public onSelectionChange(selected: WaiveoffSubmitData[]): void {
    this.selectedItems.set(selected);
  }

  public closeModal(): void {
    this.modalRef.close();
  }

  getStatusText(status?: string | null): string {
    switch (status) {
      case '0':
        return this.i18nService.translate('审批中');
      case '1':
        return this.i18nService.translate('已批准');
      case '2':
        return this.i18nService.translate('已拒绝');
      case '3':
        return this.i18nService.translate('已取消');
      default:
        return '-';
    }
  }
}
