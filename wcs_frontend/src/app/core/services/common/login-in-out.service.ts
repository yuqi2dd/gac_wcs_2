import { DestroyRef, inject, Injectable } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { firstValueFrom, Observable, of } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';

import { PositionIdKey, TokenKey, TokenPre, UserIdKey } from '@config/constant';
import { SimpleReuseStrategy } from '@core/services/common/reuse-strategy';
import { TabService } from '@core/services/common/tab.service';
import { WindowService } from '@core/services/common/window.service';
import { Menu } from '@core/services/types';
import { LoginService } from '@app/pages/login/login-form/login.service';
import { MenuStoreService } from '@store/common-store/menu-store.service';
import { UserInfo, UserInfoStoreService } from '@store/common-store/userInfo-store.service';

import { HomeService } from '../http/home/home.service';

/**
 * 登录登出服务，负责会话缓存、岗位菜单、Tab 缓存和登录跳转状态维护。
 */
@Injectable({
  providedIn: 'root'
})
export class LoginInOutService {
  private readonly fixedDashboardMenu: Menu = {
    id: 'fixed-dashboard',
    fatherId: '0',
    path: '/default/databoard',
    orderNum: -1,
    menuName: '首页',
    menuType: 'C',
    icon: 'dashboard',
    code: 'fixed-dashboard',
    visible: true,
    status: false,
    open: false,
    selected: false,
    children: []
  };

  private destroyRef = inject(DestroyRef);
  private activatedRoute = inject(ActivatedRoute);
  private tabService = inject(TabService);
  private loginService = inject(LoginService);
  private router = inject(Router);
  private userInfoService = inject(UserInfoStoreService);
  private homeService = inject(HomeService);
  private menuService = inject(MenuStoreService);
  private windowServe = inject(WindowService);

  /**
   * 按权限码获取菜单，保留给权限码模式的菜单加载入口。
   */
  getMenuByUserAuthCode(authCode: string[]): Observable<Menu[]> {
    return this.loginService.getMenuByUserAuthCode(authCode);
  }

  /**
   * 按岗位获取首页菜单。
   */
  getMenuByHome(positionId: string): Observable<Menu[]> {
    return this.homeService.getMenu(positionId);
  }

  /**
   * 切换岗位后刷新菜单、用户状态和会话中的岗位编号。
   */
  reloadMenuByPosition(positionId: string): Promise<void> {
    const currentUserInfo = this.userInfoService.$userInfo();
    this.userInfoService.$userInfo.set({
      ...currentUserInfo,
      positionId
    });
    this.windowServe.setSessionStorage(PositionIdKey, String(positionId));
    this.homeService.clearHomeDataCache(positionId);

    return new Promise((resolve, reject) => {
      this.getMenuByHome(positionId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe({
          next: menus => {
            menus = menus.filter(item => {
              item.selected = false;
              item.open = false;
              return item.menuType === 'C';
            });
            menus = this.prependFixedDashboardMenu(menus);
            this.menuService.setMenuArrayStore(menus);
            resolve();
          },
          error: err => reject(err)
        });
    });
  }

  /**
   * 登录成功后写入 token、用户和岗位缓存，并初始化菜单。
   */
  loginIn(token: string, positionId: string, userId: string): Promise<void> {
    return new Promise(resolve => {
      this.homeService.clearHomeDataCache();
      this.windowServe.setSessionStorage(TokenKey, TokenPre + token);
      const userInfo: UserInfo = {
        userId: userId,
        userName: '',
        authCode: [],
        positionId: positionId,
        token: token
      };
      this.windowServe.setSessionStorage(UserIdKey, String(userInfo.userId));
      this.windowServe.setSessionStorage(PositionIdKey, String(userInfo.positionId));
      // 当前菜单由岗位授权驱动，权限码只保留在用户状态中。
      this.userInfoService.$userInfo.set(userInfo);
      this.getMenuByHome(userInfo.positionId)
        .pipe(
          finalize(() => {
            resolve();
          }),
          takeUntilDestroyed(this.destroyRef)
        )
        .subscribe(menus => {
          menus = menus.filter(item => {
            item.selected = false;
            item.open = false;
            return item.menuType === 'C';
          });
          menus = this.prependFixedDashboardMenu(menus);
          this.menuService.setMenuArrayStore(menus);
          resolve();
        });
    });
  }

  private prependFixedDashboardMenu(menus: Menu[]): Menu[] {
    const filteredMenus = menus.filter(menu => menu.path !== this.fixedDashboardMenu.path && menu.id !== this.fixedDashboardMenu.id);
    return [{ ...this.fixedDashboardMenu }, ...filteredMenus];
  }

  /**
   * 清理路由复用和页签缓存，避免登出后恢复上一个用户的页面状态。
   */
  clearTabCash(): Promise<void> {
    return SimpleReuseStrategy.deleteAllRouteSnapshot(this.activatedRoute.snapshot).then(() => {
      return new Promise(resolve => {
        this.tabService.clearTabs();
        resolve();
      });
    });
  }

  /**
   * 清理会话、首页缓存和菜单状态。
   */
  clearSessionCash(): Promise<void> {
    return new Promise(resolve => {
      this.windowServe.removeSessionStorage(TokenKey);
      this.windowServe.removeSessionStorage(UserIdKey);
      this.windowServe.removeSessionStorage(PositionIdKey);
      this.homeService.clearHomeDataCache();
      this.menuService.setMenuArrayStore([]);
      resolve();
    });
  }

  /**
   * 后端登出后回到登录页，并清理本地会话状态。
   */
  loginOut(): Promise<void> {
    this.loginService.loginOut().pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
    return this.router
      .navigate(['/login/login-form'])
      .then(() => {
        return this.clearTabCash();
      })
      .then(() => {
        return this.clearSessionCash();
      });
  }

  /**
   * 外部登出先清理本地状态，再跳回站点根路径并尝试通知后端登出。
   */
  public async externalLogout(): Promise<void> {
    await this.clearTabCash();
    await this.clearSessionCash();
    window.location.href = window.location.origin + '/';

    try {
      await firstValueFrom(
        this.loginService.externalLoginOut().pipe(
          catchError(err => {
            console.warn('登出 API 失败，忽略并继续', err);
            return of(null);
          })
        )
      );
    } catch (err) {
      console.warn('登出发生异常', err);
    }
  }

  /**
   * 认证失效时清理本地状态并回到站点根路径，触发登录流程重新开始。
   */
  public async execute401Action(): Promise<void> {
    await this.clearTabCash();
    await this.clearSessionCash();
    window.location.href = window.location.origin + '/';
  }
}

