import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, DestroyRef, OnInit, inject, signal, TemplateRef, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { MessageDetail, MessageManagementService, MessageReceiveQueryRequest } from '@app/pages/message/message-management/message-management.service';
import { I18nService } from '@core/services/common/i18n.service';
import { MessageUnreadStore } from '@core/services/common/message-unread.store';
import { SearchCommonVO } from '@core/services/types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NZ_MODAL_DATA, NzModalRef, NzModalService } from 'ng-zorro-antd/modal';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { NzTypographyModule } from 'ng-zorro-antd/typography';

export interface MessageDetailModalData {
  messageId: number;
  receiveId?: number;
}

@Component({
  selector: 'app-message-detail-modal',
  templateUrl: './message-detail-modal.component.html',
  styleUrls: ['./message-detail-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, NzInputModule, NzSpinModule, NzTypographyModule, TranslatePipe]
})
export class MessageDetailModalComponent implements OnInit {
  readonly replyTpl = viewChild.required<TemplateRef<unknown>>('replyTpl');

  private modalData = inject<MessageDetailModalData>(NZ_MODAL_DATA);
  private modal = inject(NzModalService);
  private modalRef = inject(NzModalRef, { optional: true });
  private messageService = inject(MessageManagementService);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private unreadStore = inject(MessageUnreadStore);
  private destroyRef = inject(DestroyRef);

  loading = signal<boolean>(true);
  detail = signal<MessageDetail | null>(null);
  replyBody = signal<string>('');
  replySubmitting = signal<boolean>(false);
  private replyModalRef: NzModalRef | null = null;
  private markedRead = false;

  ngOnInit(): void {
    this.loadDetail();
  }

  openReply(): void {
    this.replyBody.set('');
    this.replyModalRef = this.modal.create({
      nzTitle: this.i18n.translate('回复消息'),
      nzContent: this.replyTpl(),
      nzFooter: null,
      nzWidth: 520
    });
  }

  submitReply(): void {
    const body = this.replyBody().trim();
    if (!body) {
      this.message.warning(this.i18n.translate('请输入回复内容'));
      return;
    }

    this.replySubmitting.set(true);
    this.messageService
      .reply({ messageId: this.modalData.messageId, replyBody: body })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.replySubmitting.set(false))
      )
      .subscribe(() => {
        this.replyModalRef?.close();
        this.replyModalRef = null;
        this.loadDetail(true);
      });
  }

  closeReply(): void {
    this.replyModalRef?.close();
    this.replyModalRef = null;
  }

  close(): void {
    this.modalRef?.close();
  }

  private loadDetail(silent?: boolean): void {
    if (!silent) {
      this.loading.set(true);
    }
    this.messageService
      .detail(this.modalData.messageId, this.modalData.receiveId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.loading.set(false))
      )
      .subscribe(detail => {
        this.detail.set(detail);
        this.markReadAfterOpen();
      });
  }

  private markReadAfterOpen(): void {
    if (this.markedRead) {
      return;
    }
    const receiveId = this.modalData.receiveId;
    if (!receiveId) {
      return;
    }
    if (this.detail()?.msgRead === 'Y') {
      return;
    }
    this.markedRead = true;
    this.messageService
      .markRead(receiveId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        const current = this.detail();
        if (current) {
          this.detail.set({ ...current, msgRead: 'Y' });
        }
        this.refreshUnreadCount();
      });
  }

  private refreshUnreadCount(): void {
    const req: SearchCommonVO<MessageReceiveQueryRequest> = {
      pageIndex: 1,
      pageSize: 1,
      filters: { msgRead: 'N' }
    };
    this.messageService
      .queryReceive(req)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(page => {
        this.unreadStore.set(page.total ?? 0);
      });
  }
}
