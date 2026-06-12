import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { LoginInOutService } from '@core/services/common/login-in-out.service';
import { environment } from '@env/environment';
import { BaseHttpService } from '../http/base-http.service';
import { TokenKey, ExternalLoginRedirectCountKey } from '@app/config/constant';
import { WindowService } from '@core/services/common/window.service';

interface ExternalLoginResult {
  actionResult: string;
  actionMessage: string;
  userId: string;
  positionId: string;
  token: string;
}

/**
 * 外部登录初始化服务，在启用外部登录时获取一次性登录结果并限制失败重定向次数。
 */
@Injectable({
  providedIn: 'root'
})
export class ExternalLoginService {
  constructor(
    private http: BaseHttpService,
    private loginInOutService: LoginInOutService,
    private router: Router,
    private windowServe: WindowService
  ) {}

  private readonly MAX_REDIRECT_ATTEMPTS = 3;
  getToken(): Observable<ExternalLoginResult> {
    return this.http.get<ExternalLoginResult>('/rest/login');
  }

  /**
   * 应用初始化阶段尝试外部登录；连续失败超过上限后停留在登录页。
   */
  login(): void {
    const count = this.getRedirectCount();

    if (count >= this.MAX_REDIRECT_ATTEMPTS) {
      this.router.navigate(['/login/login-form']);
      return;
    }
    const token = this.windowServe.getSessionStorage(TokenKey);
    if (environment.externalLogin === true && !token) {
      this.getToken().subscribe({
        next: data => {
          this.loginInOutService.loginIn(data.token, data.positionId, data.userId).then(() => {
            this.router.navigateByUrl('/default/home');
          });
        },
        error: () => {
          this.incrementRedirectCount();
          window.location.href = window.location.origin + '/';
        },
        complete: () => {}
      });
    }
  }

  private getRedirectCount(): number {
    const count = sessionStorage.getItem(ExternalLoginRedirectCountKey);
    return count ? parseInt(count, 10) : 0;
  }

  private incrementRedirectCount(): number {
    const count = this.getRedirectCount() + 1;
    sessionStorage.setItem(ExternalLoginRedirectCountKey, count.toString());
    return count;
  }
}

