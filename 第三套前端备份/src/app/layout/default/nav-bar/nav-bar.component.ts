import { NgTemplateOutlet, AsyncPipe } from '@angular/common';
import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef, inject, DestroyRef, booleanAttribute, input, computed } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { ActivatedRoute, NavigationEnd, Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { filter, map, mergeMap, skip, switchMap, tap } from 'rxjs/operators';

import { ThemeMode } from '@app/layout/default/setting-drawer/setting-drawer.component';
import { I18nService } from '@core/services/common/i18n.service';
import { TabService } from '@core/services/common/tab.service';
import { Menu } from '@core/services/types';
import { AuthDirective } from '@shared/directives/auth.directive';
import { MenuStoreService } from '@store/common-store/menu-store.service';
import { SplitNavStoreService } from '@store/common-store/split-nav-store.service';
import { ThemeService } from '@store/common-store/theme.service';
import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';
import { fnStopMouseEvent } from '@utils/tools';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzNoAnimationModule } from 'ng-zorro-antd/core/no-animation';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMenuModule } from 'ng-zorro-antd/menu';

@Component({
  selector: 'app-nav-bar',
  templateUrl: './nav-bar.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzMenuModule, NzNoAnimationModule, NgTemplateOutlet, NzButtonModule, NzIconModule, RouterLink, AsyncPipe, AuthDirective]
})
export class NavBarComponent implements OnInit {
  readonly isMixinHead = input(false, { transform: booleanAttribute }); // 是混合模式顶部导航
  readonly isMixinLeft = input(false, { transform: booleanAttribute });

  private router = inject(Router);
  private userInfoService = inject(UserInfoStoreService);
  private menuServices = inject(MenuStoreService);
  private splitNavStoreService = inject(SplitNavStoreService);
  private activatedRoute = inject(ActivatedRoute);
  private tabService = inject(TabService);
  private cdr = inject(ChangeDetectorRef);
  private themesService = inject(ThemeService);
  private i18nService = inject(I18nService);

  routerPath = this.router.url;
  menus: Menu[] = [];
  copyMenus: Menu[] = [];
  authCodeArray = computed(() => {
    return this.userInfoService.$userInfo().authCode;
  });

  $isNightTheme = computed(() => this.themesService.$isNightTheme());
  // 下游仍按 Observable 组合主题状态，这里桥接 Signal 状态源。
  themesOptions$ = toObservable(this.themesService.$themesOptions);
  isCollapsed$ = toObservable(this.themesService.$isCollapsed);
  isOverMode$ = toObservable(this.themesService.$isOverModeTheme);
  leftMenuArray$ = toObservable(this.splitNavStoreService.$splitLeftNavArray);
  subTheme$: Observable<NzSafeAny>;

  themesMode: ThemeMode['key'] = 'side';
  isOverMode = false;
  isCollapsed = false;
  isMixinMode = false;
  leftMenuArray: Menu[] = [];
  noAnimation = true;

  destroyRef = inject(DestroyRef);

  constructor() {
    this.initMenus();

    // 监听语言切换，更新所有 tab 标题
    this.i18nService.locale();
    toObservable(this.i18nService.locale)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.updateAllTabTitles();
      });

    this.subTheme$ = this.isOverMode$.pipe(
      switchMap(res => {
        this.isOverMode = res;
        return this.themesOptions$;
      }),
      tap(options => {
        this.themesMode = options.mode;
        this.isMixinMode = this.themesMode === 'mixin';
      }),
      takeUntilDestroyed(this.destroyRef)
    );

    // 监听混合模式下左侧菜单数据源
    this.subMixinModeSideMenu();
    // 监听折叠菜单事件
    this.subIsCollapsed();
    this.router.events
      .pipe(
        filter(event => event instanceof NavigationEnd),
        filter((event: NavigationEnd) => {
          // 忽略刷新tab时的占用路由跳转
          return event.url !== '/default/refresh-empty';
        }),
        tap((event: NavigationEnd) => {
          this.subTheme$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
            // 主题切换为混合模式下，设置左侧菜单数据源
            // 如果放在ngInit监听里面，会在混合模式下，刷新完页面切换路由，runOutSideAngular
            if (this.isMixinMode) {
              this.setMixModeLeftMenu();
            }
          });
          // 做一个copyMenus来记录当前menu状态，因为顶部模式时是不展示子menu的，然而主题由顶部模式切换成侧边栏模式，要把当前顶部模式中菜单的状态体现于侧边栏模式的菜单中
          this.applyCurrentRoute(event.urlAfterRedirects || event.url);
          // 是折叠的菜单并且不是over菜单,解决折叠左侧菜单时，切换tab会有悬浮框菜单的bug
          if (this.isCollapsed && !this.isOverMode) {
            this.closeMenuOpen(this.menus);
          }

          // 顶部菜单模式，并且不是over模式，解决顶部模式时，切换tab会有悬浮框菜单的bug
          if (this.themesMode === 'top' && !this.isOverMode) {
            this.closeMenu();
          }
        }),
        map(() => this.activatedRoute),
        map(route => {
          while (route.firstChild) {
            route = route.firstChild;
          }
          return route;
        }),
        filter(route => {
          return route.outlet === 'primary';
        }),
        mergeMap(route => {
          return route.data;
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(routeData => {
        // 详情页是否是打开新tab页签形式
        const isNewTabDetailPage = routeData['newTab'] === 'true';
        this.routeEndAction(isNewTabDetailPage);
      });

  }

  initMenus(): void {
    this.menuServices
      .getMenuArrayStore()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(menusArray => {
        // 同步读取 Signal 当前值，不依赖 toObservable 的异步首次发射
        this.isCollapsed = this.themesService.$isCollapsed();

        this.menus = menusArray;

        // 仅非折叠状态才默认展开所有父菜单
        if (!this.isCollapsed) {
          this.initAllMenuOpen(this.menus);
        }
        this.copyMenus = this.cloneMenuArray(this.menus);
        this.clickMenuItem(this.menus);
        this.clickMenuItem(this.copyMenus);
        this.cdr.markForCheck();

        // ↓↓↓ 核心修复：使用 setTimeout(0) 替代 afterNextRender ↓↓↓
        // setTimeout(0) 作为新的宏任务，保证在 Zone.js 完成当前 CD 周期
        // （即菜单真正渲染到 DOM）之后才执行，此时再开启动画才安全。
        // afterNextRender 只保证第一次 CD 后触发，无法保证菜单数据已渲染。
        if (this.noAnimation) {
          setTimeout(() => {
            this.noAnimation = false;
            this.cdr.markForCheck();
          }, 0);
        }
        // ↑↑↑ 核心修复结束 ↑↑↑
      });
  }

  private initAllMenuOpen(menus: Menu[]): void {
    menus.forEach(item => {
      if (item.children && item.children.length > 0) {
        item.open = true;
        this.initAllMenuOpen(item.children);
      }
    });
  }

  /**
   * 混合模式下按当前选中的顶部菜单刷新左侧菜单数据源。
   */
  setMixModeLeftMenu(): void {
    this.menus.forEach(item => {
      if (item.selected) {
        this.splitNavStoreService.$splitLeftNavArray.set(item.children || []);
      }
    });
  }

  // 深拷贝克隆菜单数组
  cloneMenuArray(sourceMenuArray: Menu[], target: Menu[] = []): Menu[] {
    sourceMenuArray.forEach(item => {
      const obj: Menu = { menuName: '', menuType: 'C', path: '', id: -1, fatherId: -1, code: '' };
      for (const i in item) {
        if (item.hasOwnProperty(i)) {
          // @ts-ignore
          if (Array.isArray(item[i])) {
            // @ts-ignore
            obj[i] = this.cloneMenuArray(item[i]);
          } else {
            // @ts-ignore
            obj[i] = item[i];
          }
        }
      }
      target.push({ ...obj });
    });
    return target;
  }

  // 混合模式点击一级菜单，要让一级菜单下的第一个子菜单被选中
  changTopNav(index: number): void {
    // 当前选中的第一级菜单对象
    const currentTopNav = this.menus[index];
    let currentLeftNavArray = currentTopNav.children || [];
    // 如果一级菜单下有二级菜单
    if (currentLeftNavArray.length > 0) {
      // 当前左侧导航数组
      /*添加了权限版*/
      // 获取有权限的二级菜单集合（在左侧展示的）
      currentLeftNavArray = currentLeftNavArray.filter(item => {
        return this.authCodeArray().includes(item.code!);
      });
      // 如果第一个二级菜单，没有三级菜单
      if (currentLeftNavArray.length > 0 && !currentLeftNavArray[0].children) {
        this.router.navigateByUrl(currentLeftNavArray[0].path!);
      } else if (currentLeftNavArray.length > 0 && currentLeftNavArray[0].children) {
        // 如果有三级菜单，则跳转到第一个三级菜单
        this.router.navigateByUrl(currentLeftNavArray[0].children[0].path!);
      }
      /*添加了权限版结束*/
      /*注释的是没有权限版*/
      // const currentLeftNavArray = currentTopNav.children;
      // if (!currentLeftNavArray[0].children) {
      //   this.router.navigateByUrl(currentLeftNavArray[0].path!);
      //   this.splitNavStoreService.setSplitLeftNavArrayStore(currentLeftNavArray);
      // } else {
      //   this.router.navigateByUrl(currentLeftNavArray[0].children[0].path!);
      //   this.splitNavStoreService.setSplitLeftNavArrayStore(currentLeftNavArray);
      // }
    }
    this.splitNavStoreService.$splitLeftNavArray.set(currentLeftNavArray);
  }

  flatMenu(menus: Menu[], routePath: string): boolean {
    let hasSelected = false;
    menus.forEach(item => {
      item.selected = false;

      if (item.children && item.children.length > 0) {
        const childSelected = this.flatMenu(item.children, routePath);
        if (childSelected) {
          item.open = true;
          hasSelected = true;
        }
      } else {
        if (!item.newLinkFlag && this.isPathMatch(routePath, item.path)) {
          item.selected = true;
          hasSelected = true;
        }
      }
    });

    return hasSelected;
  }

  clickMenuItem(menus: Menu[]): void {
    if (!menus) {
      return;
    }
    const index = this.routerPath.indexOf('?') === -1 ? this.routerPath.length : this.routerPath.indexOf('?');
    const routePath = this.routerPath.substring(0, index);
    this.flatMenu(menus, routePath);
    this.cdr.markForCheck();
  }

  // 改变当前菜单展示状态
  changeOpen(currentMenu: Menu, allMenu: Menu[]): void {
    // 移除手风琴效果，由模板中 [(nzOpen)] 双向绑定处理
  }

  closeMenuOpen(menus: Menu[]): void {
    menus.forEach(menu => {
      menu.open = false;
      if (menu.children && menu.children.length > 0) {
        this.closeMenuOpen(menu.children);
      } else {
        return;
      }
    });
  }

  changeRoute(e: MouseEvent, menu: Menu): void {
    if (menu.newLinkFlag) {
      fnStopMouseEvent(e);
      window.open(menu.path, '_blank');
      return;
    }
    this.applyCurrentRoute(menu.path || this.routerPath);
    this.router.navigate([menu.path]);
  }

  displayMenuName(menu: Menu): string {
    const raw = (menu.menuName || '').trim();
    const candidates = [raw];

    for (const key of candidates) {
      if (!key) {
        continue;
      }
      const translated = this.i18nService.translate(key);
      if (translated !== key) {
        return translated;
      }
    }

    if (menu.menuNameFallback) {
      return menu.menuNameFallback;
    }
    return raw;
  }

  private isPathMatch(routePath: string, menuPath: string | null | undefined): boolean {
    if (!menuPath) return false;
    const normalizedMenu = menuPath.replace(/\/$/, '');
    const normalizedRoute = routePath.replace(/\/$/, '');
    return normalizedRoute === normalizedMenu || normalizedRoute.startsWith(`${normalizedMenu}/`);
  }

  private applyCurrentRoute(path: string): void {
    this.routerPath = path;
    this.clickMenuItem(this.menus);
    this.clickMenuItem(this.copyMenus);
    if (this.isMixinMode && this.leftMenuArray?.length) {
      this.clickMenuItem(this.leftMenuArray);
    }
  }

  // 监听折叠菜单事件
  subIsCollapsed(): void {
    this.isCollapsed$
      .pipe(
        skip(1), // 跳过首次异步发射，防止首次渲染后触发多余 CD 循环导致闪烁
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(isCollapsed => {
        this.isCollapsed = isCollapsed;
        // 菜单展开
        if (!this.isCollapsed) {
          if (this.copyMenus.length > 0) {
            this.menus = this.cloneMenuArray(this.copyMenus);
          }
          this.clickMenuItem(this.menus);
          // 混合模式下要在点击一下左侧菜单数据源,不然有二级菜单的菜单在折叠状态变为展开时，不open
          if (this.themesMode === 'mixin') {
            this.clickMenuItem(this.leftMenuArray);
          }
        } else {
          // 菜单收起
          this.copyMenus = this.cloneMenuArray(this.menus);
          this.closeMenuOpen(this.menus);
        }
        this.cdr.markForCheck();
      });
  }

  closeMenu(): void {
    this.clickMenuItem(this.menus);
    this.clickMenuItem(this.copyMenus);
    this.closeMenuOpen(this.menus);
  }

  // 监听混合模式下左侧菜单数据源
  private subMixinModeSideMenu(): void {
    this.leftMenuArray$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(res => {
      this.leftMenuArray = res;
    });
  }

  // 更新所有 tab 的标题（用于语言切换）
  private updateAllTabTitles(): void {
    const tabs = this.tabService.getTabArray();
    tabs.forEach(tab => {
      // 尝试从快照中获取原始的路由标题键
      const snapshot = tab.snapshotArray[tab.snapshotArray.length - 1];
      if (snapshot.routeConfig?.title && typeof snapshot.routeConfig.title === 'string') {
        const routeTitle = snapshot.routeConfig.title;
        // 如果标题包含 '.'，说明是国际化键，需要重新翻译
        if (routeTitle.includes('.')) {
          tab.title = this.i18nService.translate(routeTitle);
        }
      }
    });
    this.tabService.setTabsSourceData();
    this.cdr.markForCheck();
  }

  routeEndAction(isNewTabDetailPage = false): void {
    let route = this.activatedRoute;
    while (route.firstChild) {
      route = route.firstChild;
    }

    let title = 'Ant Design';
    if (typeof route.routeConfig?.title === 'string') {
      const routeTitle = route.routeConfig?.title;
      title = this.i18nService.translate(routeTitle);
    }

    this.tabService.addTab(
      {
        snapshotArray: [route.snapshot],
        title,
        path: this.routerPath
      },
      isNewTabDetailPage
    );
    this.tabService.findIndex(this.routerPath);
    // 混合模式时，切换tab，让左侧菜单也相应变化
    this.setMixModeLeftMenu();
  }

  ngOnInit(): void {
    // 顶部模式时要关闭menu的open状态
    this.subTheme$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(options => {
      if (options.mode === 'top' && !this.isOverMode) {
        this.closeMenu();
      }
    });
    this.routeEndAction();
  }
}
