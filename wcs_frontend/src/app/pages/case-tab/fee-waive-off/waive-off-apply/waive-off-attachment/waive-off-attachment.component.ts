import { Component, OnInit, inject, signal, ChangeDetectionStrategy, computed } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NZ_MODAL_DATA, NzModalRef } from 'ng-zorro-antd/modal';
import { NzTableModule, NzTableQueryParams } from 'ng-zorro-antd/table';
import { NzUploadModule } from 'ng-zorro-antd/upload';

import { getWaiveOffAttachmentConfig } from './waive-off-attachment.config';
import { AttachmentResponse, WaiveOffAttachmentService } from '../waive-off-attachment/waive-off-attachment.service';

export interface WaiveOffAttachmentModalData {
  caseId?: string;
  taskId?: string;
  accountId?: string;
  fileId?: string;
  waiveOff?: 'Y' | 'N';
}

@Component({
  selector: 'app-waive-off-apply',
  templateUrl: './waive-off-attachment.html',
  styleUrls: ['./waive-off-attachment.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, NzFormModule, NzInputModule, NzTableModule, NzButtonModule, NzUploadModule, NzIconModule, DataListComponent, TranslatePipe]
})
export class WaiveOffAttachmentComponent implements OnInit {
  public modalData: WaiveOffAttachmentModalData = inject(NZ_MODAL_DATA);
  private modalRef = inject(NzModalRef);
  private message = inject(NzMessageService);
  private attachmentService = inject(WaiveOffAttachmentService);
  private readonly fixedPageSize = 20;
  public attachmentConfig = { ...getWaiveOffAttachmentConfig };
  public feeResults = signal<AttachmentResponse[]>([]);
  public selectedItems = signal<AttachmentResponse[]>([]);
  public isDownload = signal<string>('N');
  public showDownloadButton = computed(() => this.isDownload() === 'Y');
  public canDownload = computed(() => this.showDownloadButton() && !!this.modalData.fileId && this.feeResults().length > 0);

  ngOnInit(): void {
    this.attachmentConfig.pageSize = this.fixedPageSize;
    this.loadAttachments(1);
  }

  public onPageIndexChange(params: NzTableQueryParams): void {
    this.loadAttachments(params.pageIndex);
  }

  public downloadAttachment(): void {
    if (!this.canDownload()) {
      return;
    }
    this.attachmentService
      .downloadAttachment({
        caseId: this.modalData.caseId,
        taskId: this.modalData.taskId,
        accountId: this.modalData.accountId,
        fileId: this.modalData.fileId,
        waiveOff: this.modalData.waiveOff ?? 'Y'
      })
      .subscribe({
        next: blob => {
          const fileName = `${this.modalData.fileId ?? 'attachment'}.zip`;
          const link = document.createElement('a');
          const url = window.URL.createObjectURL(blob as Blob);
          link.href = url;
          link.download = fileName;
          link.click();
          window.URL.revokeObjectURL(url);
        },
        error: (err: NzSafeAny) => {
          this.message.error(err?.message || 'Download failed');
        }
      });
  }

  private loadAttachments(pageIndex: number): void {
    this.attachmentConfig.loading = true;
    this.attachmentService
      .getAttachment({
        caseId: this.modalData.caseId,
        taskId: this.modalData.taskId,
        accountId: this.modalData.accountId,
        fileId: this.modalData.fileId,
        waiveOff: this.modalData.waiveOff ?? 'Y',
        page: pageIndex,
        size: this.fixedPageSize
      })
      .subscribe({
        next: data => {
          this.feeResults.set(data.attachments);
          this.isDownload.set(data.isDownload ?? 'N');
          this.attachmentConfig.total = data.total;
          this.attachmentConfig.pageIndex = data.pageIndex;
          this.attachmentConfig.loading = false;
        },
        error: () => {
          this.feeResults.set([]);
          this.attachmentConfig.total = 0;
          this.attachmentConfig.pageIndex = pageIndex;
          this.attachmentConfig.loading = false;
        }
      });
  }

  public onSelectionChange(selected: AttachmentResponse[]): void {
    this.selectedItems.set(selected);
    this.attachmentConfig.loading = false;
  }

  public closeModal(): void {
    this.modalRef.close();
  }
}
