import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { finalize, map, switchMap } from 'rxjs/operators';

import { MessageManagementService, MessageReceiveListItem, MessageReceiveQueryRequest } from '@app/pages/message/message-management/message-management.service';
import { getNoticeViewFormConfig } from '@app/pages/message/notice-management/notice-management-form.config';
import { NoticeDetail, NoticeListItem, NoticeManagementService, NoticeQueryRequest, NoticeRoleOption } from '@app/pages/message/notice-management/notice-management.service';
import { MessageUnreadStore } from '@core/services/common/message-unread.store';
import { SearchCommonVO } from '@core/services/types';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { formatDate, formatDateTime } from '@utils/date';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzListModule } from 'ng-zorro-antd/list';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { NzTabsModule } from 'ng-zorro-antd/tabs';
import { NzTypographyModule } from 'ng-zorro-antd/typography';

@Component({
  selector: 'app-home-notice',
  templateUrl: './home-notice.component.html',
  styleUrls: ['./home-notice.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzBadgeModule, NzCardModule, NzTabsModule, NzListModule, NzTypographyModule, NzSpinModule, TranslatePipe, DatePipe]
})
export class HomeNoticeComponent {
  private messageService = inject(MessageManagementService);
  private noticeService = inject(NoticeManagementService);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  private formModalService = inject(FormModalService);
  private unreadStore = inject(MessageUnreadStore);

  readonly messageClick = output<{ messageId: number; receiveId?: number }>();

  noticeList = signal<NoticeListItem[]>([]);
  messageList = signal<MessageReceiveListItem[]>([]);
  noticeLoading = signal<boolean>(false);
  messageLoading = signal<boolean>(false);
  noticeRoleOptions = signal<NoticeRoleOption[]>([]);
  messageUnreadCount = this.unreadStore.count;

  reload(): void {
    this.loadNotices();
    this.loadMessages();
    this.loadNoticeOptions();
  }

  goNoticeManagement(): void {
    this.router.navigate(['/default/message/notice-management']);
  }

  goMessageManagement(): void {
    this.router.navigate(['/default/message/message-management']);
  }

  openNoticeDetail(item: NoticeListItem): void {
    this.noticeService
      .detail(item.noticeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getNoticeViewFormConfig();
        const roleNames = this.resolveRoleNames(detail.roleIds);
        config.initialData = this.buildNoticeViewData(detail, roleNames);
        this.formModalService.open(config).subscribe();
      });
  }

  onMessageClick(item: MessageReceiveListItem): void {
    this.messageClick.emit({
      messageId: item.messageId,
      receiveId: item.receiveId
    });
  }

  private loadNotices(): void {
    const req: SearchCommonVO<NoticeQueryRequest> = {
      pageIndex: 1,
      pageSize: 10
    };
    this.noticeLoading.set(true);
    this.noticeService
      .query(req)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.noticeLoading.set(false);
        })
      )
      .subscribe(data => {
        this.noticeList.set(data.list ?? []);
      });
  }

  private loadMessages(): void {
    const unreadReq: SearchCommonVO<MessageReceiveQueryRequest> = {
      pageIndex: 1,
      pageSize: 5,
      filters: { msgRead: 'N' }
    };

    this.messageLoading.set(true);

    this.messageService
      .queryReceive(unreadReq)
      .pipe(
        switchMap(unreadData => {
          const unreadList = unreadData.list ?? [];
          if (unreadList.length > 0) {
            return of(unreadList);
          }
          const latestReq: SearchCommonVO<MessageReceiveQueryRequest> = {
            pageIndex: 1,
            pageSize: 5
          };
          return this.messageService.queryReceive(latestReq).pipe(map(latestData => latestData.list ?? []));
        }),
        finalize(() => {
          this.messageLoading.set(false);
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: messageList => {
          this.messageList.set(messageList);
        },
        error: () => {
          this.messageList.set([]);
        }
      });
  }

  private loadNoticeOptions(): void {
    this.noticeService
      .options()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.noticeRoleOptions.set(res.roles || []);
      });
  }

  private resolveRoleNames(roleIds?: string[] | null): string {
    if (!roleIds || roleIds.length === 0) {
      return '-';
    }
    const map = new Map(this.noticeRoleOptions().map(option => [option.value, option.label] as const));
    return roleIds.map(roleId => map.get(roleId) || roleId).join(', ');
  }

  private buildNoticeViewData(detail: NoticeDetail, roleNames: string): Record<string, unknown> {
    return {
      title: detail.title,
      body: detail.body,
      roleNames,
      invalidDate: formatDate(detail.invalidDate),
      createUser: detail.createUser,
      createDatetime: formatDateTime(detail.createDatetime),
      modifyUser: detail.modifyUser || '-',
      modifyDatetime: formatDateTime(detail.modifyDatetime)
    };
  }
}
