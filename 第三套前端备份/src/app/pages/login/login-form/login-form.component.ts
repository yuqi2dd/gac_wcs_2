import { Component, OnInit, ChangeDetectionStrategy, inject, DestroyRef, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormGroup, Validators, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { NavigationEnd, Router } from '@angular/router';
import { filter, finalize, switchMap, take, tap } from 'rxjs/operators';
import { environment } from '@env/environment';
import { LoginService, QuietLoginResult } from '@app/pages/login/login-form/login.service';
import { I18nService } from '@core/services/common/i18n.service';
import { LoginInOutService } from '@core/services/common/login-in-out.service';
import { SpinService } from '@core/services/store/common-store/spin.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { fnCheckForm } from '@utils/tools';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCheckboxModule } from 'ng-zorro-antd/checkbox';
import { NzWaveModule } from 'ng-zorro-antd/core/wave';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzNotificationService } from 'ng-zorro-antd/notification';
import { NzTabsModule } from 'ng-zorro-antd/tabs';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { merge, of, timer } from 'rxjs';
import { PositionIdKey, TokenKey, UserIdKey } from '@app/config/constant';
import { WindowService } from '@app/core/services/common/window.service';
import { ExternalLoginRedirectCountKey } from '@config/constant';

@Component({
  selector: 'app-login-form',
  templateUrl: './login-form.component.html',
  styleUrls: ['./login-form.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [FormsModule, NzFormModule, ReactiveFormsModule, NzTabsModule, NzGridModule, NzButtonModule, NzInputModule, NzWaveModule, NzCheckboxModule, NzIconModule, TranslatePipe, NzSpinModule]
})
export class LoginFormComponent implements OnInit {
  validateForm!: FormGroup;
  destroyRef = inject(DestroyRef);
  // ↓ 新增：從 environment 讀取，compile time 決定，不會變動
  protected readonly isExternalLogin = environment.externalLogin === true;
  isBusy = signal(false); // ✅ signal 確保 zoneless 也能偵測變更
  private readonly MAX_REDIRECT_ATTEMPTS  = 3;
  private fb = inject(FormBuilder);
  private notification = inject(NzNotificationService);
  private router = inject(Router);
  private spinService = inject(SpinService);
  private loginService = inject(LoginService);
  private loginInOutService = inject(LoginInOutService);
  private i18nService = inject(I18nService);
  private windowServe = inject(WindowService);

  submitForm(): void {
    // 校验表单
    if (!fnCheckForm(this.validateForm)) {
      return;
    }
    // 设置全局loading
    this.spinService.$globalSpinStore.set(true);
    // 获取表单的值
    const param = this.validateForm.getRawValue();
    // 调用登录接口
    this.loginService
      .login(param)
      .pipe(
        // 无论如何设置全局loading为false
        finalize(() => {
          this.spinService.$globalSpinStore.set(false);
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(result => {
        this.handleLoginResult(result);
      });
  }

  private handleLoginResult(result: QuietLoginResult): void {
    const messageKey = this.getActionMessageKey(result.actionMessage);

    if (result.actionResult === 'success' || result.actionResult === 'noticePsd') {
      const token = result.accessToken || result.token;
      if (!token) {
        this.notification.error(this.i18nService.translate('温馨提示'), result.actionMessage || 'Missing access token');
        return;
      }
      this.loginInOutService
        .loginIn(token, result.positionId, result.userId)
        .then(() => {
          this.router.navigateByUrl('default/home');
        })
        .finally(() => {
          if (result.actionResult === 'noticePsd') {
            this.notification.warning(this.i18nService.translate('温馨提示'), this.i18nService.translate('密码即将过期，请尽快修改。'));
            return;
          }
          this.notification.blank(this.i18nService.translate('温馨提示'), this.i18nService.translate('欢迎您，{username}，您已成功登录！', { username: result.userId }));
        });
      return;
    }

    const message = messageKey ? this.i18nService.translate(messageKey) : result.actionMessage;
    this.notification.error(this.i18nService.translate('温馨提示'), message);
  }

  private getActionMessageKey(actionMessage?: string): string | null {
    switch (actionMessage) {
      case 'UserOrPWDEmtry':
        return '用户名或密码不能为空';
      case 'UserNoPosition':
        return '用户未配置岗位';
      case 'pwdExpired':
        return '密码已过期';
      case 'pwdIncorrect':
        return '用户名或密码错误';
      case 'UnsupportedActionType':
        return '不支持的登录操作';
      default:
        return null;
    }
  }

  ngOnInit(): void {
    // ↓ 外部登入模式：不初始化表單，也不清除 cache（ExternalLoginService 自行處理）
    const token = this.windowServe.getSessionStorage(TokenKey);
    if (this.isExternalLogin) {
    // ✅ 偵測手動 Reload，重置計數
    if (this.isManualReload()) {
      this.clearRedirectCount();
    }
      this.checkRedirectStatus();// ✅ 檢查是否已達上限
      if (!this.isBusy()) {
        if(token) {
          this.navigateHome();
        }else{
          this.startTimer(); // ✅ 未達上限才啟動 timer
        }

      }
      return;
    }
    // 只要进入登录页面，就清除各种缓存
    this.loginInOutService.loginOut();
    this.validateForm = this.fb.group({
      userName: [null, [Validators.required]],
      password: [null, [Validators.required]],
      remember: [null]
    });
  }

  private checkRedirectStatus(): void {
    const count = this.getRedirectCount();
    if (count >= this.MAX_REDIRECT_ATTEMPTS) {
      this.isBusy.set(true); // ✅ 已達上限，顯示忙碌訊息
    }
  }

  private startTimer(): void {
    const routerEvents$ = this.router.events.pipe(
      filter(event => event instanceof NavigationEnd),
      filter((event: NavigationEnd) =>
        event.urlAfterRedirects.includes('/login/login-form')
      )
    );
    merge(
      of(null),      // ✅ 首次進入：立刻觸發（補上已錯過的 NavigationEnd）
      routerEvents$  // ✅ 之後每次導航回來也觸發
    ).pipe(
      switchMap(() => timer(1800)), // ✅ 等待 1.8 秒
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(() => {
      this.redirectRoot();
    }
    );
  }

  private navigateHome(): void {
        const token = this.windowServe.getSessionStorage(TokenKey);
        const userId = this.windowServe.getSessionStorage(UserIdKey);
        const positionId = this.windowServe.getSessionStorage(PositionIdKey);
        if (token && userId && positionId) {
          // ✅ 成功：清除計數，導頁
          this.clearRedirectCount();
          this.router.navigate(['/default/home']);
        }
        else {
          this.clearCash();//有缺data清cash
        }

  }

  private redirectRoot(): void {
    const count = this.getRedirectCount();

    if (count < this.MAX_REDIRECT_ATTEMPTS) {
      // ✅ 未達 3 次：計數 +1，執行跳轉
      this.incrementRedirectCount();
      window.location.href = window.location.origin + '/';
    } else {
      // ✅ 已達 3 次：顯示忙碌，停止
      this.isBusy.set(true);
    }
  }

  private async clearCash(): Promise<void> {
    await this.loginInOutService.clearSessionCash();
    await this.loginInOutService.clearSessionCash();
    window.location.href = window.location.origin + '/';
  }

  // ── sessionStorage 操作 ──────────────────────────────

  private getRedirectCount(): number {
    const count = sessionStorage.getItem(ExternalLoginRedirectCountKey);
    return count ? parseInt(count, 10) : 0;
  }

  private incrementRedirectCount(): number {
    const count = this.getRedirectCount() + 1;
    sessionStorage.setItem(ExternalLoginRedirectCountKey, count.toString());
    return count;
  }

  private clearRedirectCount(): void {
    sessionStorage.removeItem(ExternalLoginRedirectCountKey);
  }

  private isManualReload(): boolean {
    const navigationEntry = performance.getEntriesByType('navigation')[0] as PerformanceNavigationTiming;
    const isReload = navigationEntry?.type === 'reload';
    return isReload;
  }
}
