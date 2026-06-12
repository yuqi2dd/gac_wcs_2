import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { getApprovalStatusKey, getSyncStatusKey } from '@app/utils/waive-common-utils';

import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef } from 'ng-zorro-antd/modal';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { NzTableModule } from 'ng-zorro-antd/table';

import { batchwaiveApproveService, record2, waiveHistory } from '../batchwaive-approve.service';
import { waivehistoryModalConfig } from './waive-history.config';

@Component({
  selector: 'app-waiver-history',
  standalone: true,
  imports: [CommonModule, DataListComponent, NzTableModule, NzSpinModule],
  templateUrl: './waiver-history.component.html'
})
export class WaiverHistoryComponent implements OnInit {
  procInstId = input<string>('');

  private i18nService = inject(I18nService);
  private message = inject(NzMessageService);
  private approveService = inject(batchwaiveApproveService);
  private modalRef = inject(NzModalRef);
  public waivehistoryConfig = waivehistoryModalConfig;

  loading = signal<boolean>(false);
  historyData = signal<record2[]>([]);

  ngOnInit(): void {
    this.getDataList(this.procInstId());
    const statusHeader = this.waivehistoryConfig.headers.find(header => header.field === 'isApprove');

    if (statusHeader) {
      statusHeader.formatter = (value: string) => {
        const key = getApprovalStatusKey(value);
        return key ? this.i18nService.translate(key) : '-';
      };
    }

    const isSynHeader = this.waivehistoryConfig.headers.find(header => header.field === 'isSyn');

    if (isSynHeader) {
      isSynHeader.formatter = (value: string) => {
        const key = getSyncStatusKey(value);
        return key ? this.i18nService.translate(key) : '-';
      };
    }
  }

  getDataList(procInstId: string): void {
    this.loading.set(true);
    this.approveService
      .getWaiverHistory(procInstId)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: (response: waiveHistory[]) => {
          if (response && Array.isArray(response) && response.length > 0) {
            const extractedData: record2[] = response.map(historyItem => historyItem.record2);
            this.historyData.set(extractedData);
          }
        },
        error: () => {
          this.message.error(this.i18nService.translate('获取审批详情失败'));
          this.historyData.set([]);
        }
      });
  }

  close(): void {
    this.modalRef.destroy();
  }
}
