import { AsyncPipe, NgTemplateOutlet } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';

import { MessageManagementService, MessageReceiveQueryRequest } from '@app/pages/message/message-management/message-management.service';
import { I18nService, Locale } from '@core/services/common/i18n.service';
import { LoginInOutService } from '@core/services/common/login-in-out.service';
import { MessageUnreadStore } from '@core/services/common/message-unread.store';
import { WindowService } from '@core/services/common/window.service';
import { HomeService, Position } from '@core/services/http/home/home.service';
import { SearchCommonVO } from '@core/services/types';
import { environment } from '@env/environment';
import { AccountService, UserPsd } from '@services/system/account.service';
import { MessageDetailModalService } from '@shared/components/message-detail-modal/message-detail-modal.service';
import { ScreenLessHiddenDirective } from '@shared/directives/screen-less-hidden.directive';
import { ToggleFullscreenDirective } from '@shared/directives/toggle-fullscreen.directive';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';
import { ModalBtnStatus } from '@widget/base-modal';
import { ChangePasswordService } from '@widget/biz-widget/change-password/change-password.service';
import { SearchRouteService } from '@widget/common-widget/search-route/search-route.service';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzDropDownModule } from 'ng-zorro-antd/dropdown';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMenuModule } from 'ng-zorro-antd/menu';
import { NzMessageService } from 'ng-zorro-antd/message';
import { ModalOptions } from 'ng-zorro-antd/modal';
import { NzToolTipModule } from 'ng-zorro-antd/tooltip';

import { HomeNoticeComponent } from '../home-notice/home-notice.component';

@Component({
  selector: 'app-layout-head-right-menu',
  templateUrl: './layout-head-right-menu.component.html',
  styleUrls: ['./layout-head-right-menu.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    AsyncPipe,
    NgTemplateOutlet,
    NzToolTipModule,
    NzIconModule,
    NzButtonModule,
    ToggleFullscreenDirective,
    NzDropDownModule,
    NzBadgeModule,
    NzMenuModule,
    HomeNoticeComponent,
    ScreenLessHiddenDirective,
    TranslatePipe
  ]
})
export class LayoutHeadRightMenuComponent implements OnInit {
  readonly homeNotice = viewChild(HomeNoticeComponent);
  user!: UserPsd;

  private router = inject(Router);
  private changePasswordModalService = inject(ChangePasswordService);
  private loginOutService = inject(LoginInOutService);
  private windowServe = inject(WindowService);
  private searchRouteService = inject(SearchRouteService);
  private message = inject(NzMessageService);
  private userInfoService = inject(UserInfoStoreService);
  private accountService = inject(AccountService);
  private homeService = inject(HomeService);
  private i18nService = inject(I18nService);
  private messageUnreadStore = inject(MessageUnreadStore);
  private messageService = inject(MessageManagementService);
  private messageDetailModal = inject(MessageDetailModalService);
  private destroyRef = inject(DestroyRef);
  // ↓ 新增：從 environment 讀取，compile time 決定，不會變動
  protected readonly isExternalLogin = environment.externalLogin === true;
  userInfo = computed(() => {
    return this.userInfoService.$userInfo();
  });

  // 业务日期
  $businessDate = signal<string>('');

  // 岗位列表
  $positions = signal<Position[]>([]);

  // 当前选中的岗位
  $currentPosition = signal<Position | null>(null);

  // 当前语言
  currentLocale = computed(() => this.i18nService.locale());
  currentLocaleName = computed(() => this.i18nService.getLocaleName());
  unreadCount$ = toObservable(this.messageUnreadStore.count);

  // 语言选项
  languages: Array<{ locale: Locale; name: string }> = [
    { locale: 'zh-CN', name: '简体中文' },
    { locale: 'en-US', name: 'English' }
  ];

  constructor() {}

  ngOnInit(): void {
    const resolvedPositionId = this.userInfo().positionId;

    // 获取业务日期
    this.homeService
      .getHomeData(resolvedPositionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(homeData => {
        this.$businessDate.set(homeData.businessDate);
        this.$positions.set(homeData.positions);
        this.$currentPosition.set(homeData.position);
      });

    // 获取岗位列表

    // 获取当前岗位

    this.loadUnreadCount();
  }

  // 修改密码
  changePassWorld(): void {
    this.changePasswordModalService.show({ nzTitle: '修改密码' }).subscribe(({ modalValue, status }) => {
      if (status === ModalBtnStatus.Cancel) {
        return;
      }
      this.user = {
        id: this.userInfo().userId,
        oldPassword: modalValue.oldPassword,
        newPassword: modalValue.newPassword
      };
      this.accountService.editAccountPsd(this.user).subscribe({
        next: () => {
          if(this.isExternalLogin){
            this.loginOutService.externalLogout();
          }else {
            this.loginOutService.loginOut().then();
          }

          this.message.success(this.i18nService.translate('修改成功，请重新登录'));
        },
        error: err => {
          this.message.error(err?.message || this.i18nService.translate('操作失败'));
        }
      });
    });
  }

  showSearchModal(): void {
    const modalOptions: ModalOptions = {
      nzClosable: false,
      nzMaskClosable: true,
      nzStyle: { top: '48px' },
      nzFooter: null,
      nzBodyStyle: { padding: '0' }
    };
    this.searchRouteService.show(modalOptions);
  }

  goLogin(): void {
    if(this.isExternalLogin){
      this.loginOutService.externalLogout();
    }else {
      this.loginOutService.loginOut().then();
    }
  }

  clean(): void {
    this.windowServe.clearStorage();
    this.windowServe.clearSessionStorage();
    if(this.isExternalLogin){
      this.loginOutService.externalLogout();
    }else {
      this.loginOutService.loginOut().then();
    }
    this.message.success(this.i18nService.translate('清除成功，请重新登录'));
  }

  handleNoticeVisible(visible: boolean): void {
    if (visible) {
      this.loadUnreadCount();
      this.homeNotice()?.reload();
    }
  }

  onNoticeMessageClick(data: { messageId: number; receiveId?: number }): void {
    const ref = this.messageDetailModal.open({
      messageId: data.messageId,
      receiveId: data.receiveId
    });

    ref.afterClose.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.loadUnreadCount();
    });
  }

  private refreshUnreadCount(): void {
    this.loadUnreadCount();
  }

  private loadUnreadCount(): void {
    const req: SearchCommonVO<MessageReceiveQueryRequest> = {
      pageIndex: 1,
      pageSize: 1,
      filters: { msgRead: 'N' }
    };
    this.messageService
      .queryReceive(req)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(page => {
        this.messageUnreadStore.set(page.total ?? 0);
      });
  }

  showMessage(): void {
    this.message.info(this.i18nService.translate('切换成功'));
  }

  // 切换语言
  changeLanguage(locale: Locale): void {
    this.i18nService.setLocale(locale);
    this.message.success(this.i18nService.translate('切换成功'));
  }

  goPage(path: string): void {
    this.router.navigateByUrl(`/default/page-demo/personal/${path}`);
  }

  // 切换岗位
  changePosition(position: Position): void {
    this.loginOutService
      .reloadMenuByPosition(position.positionId)
      .then(() => {
        this.$currentPosition.set(position);
        this.message.success(this.i18nService.translate('已切换到岗位：{positionName}', { positionName: position.positionName }));
        this.router.navigate(['/default/databoard']);
      })
      .catch(() => {
        this.message.error(this.i18nService.translate('操作失败'));
      });
  }
}
