import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { map, shareReplay } from 'rxjs/operators';

import { PositionIdKey } from '@config/constant';
import { Menu } from '@core/services/types';
import { BaseHttpService } from '@services/base-http.service';

/**
 * 首页接口返回的当前岗位信息。
 */
export interface Position {
  positionId: string;
  org: string | null;
  parentPosition: string | null;
  positionName: string;
  positionNameEn: string;
  positionDesc: string;
  positionDescEn: string | null;
  phase: string | null;
  region: string | null;
  isOutsource: string;
  assignPattern: string | null;
  lmDelegOrgName: string | null;
  lmDelegOrgPhone: string | null;
  lmDelegOrgContact: string | null;
  positionNameI18N: string;
  positionDescI18N: string;
}

/**
 * 首页接口返回的菜单节点，按后端菜单分组结构递归组织。
 */
export interface MenuItem {
  id: string;
  name: string;
  nameFallback?: string | null;
  url: string | null;
  icon: string;
  soft: string | null;
  subMenus: MenuItem[] | null;
}

export interface MenuMap {
  [key: string]: MenuItem;
}

/**
 * 首页初始化数据，供岗位、菜单和业务日期初始化复用。
 */
export interface HomeData {
  position: Position;
  positions: Position[];
  menuMap: MenuMap;
  businessDate: string;
}

/**
 * 首页数据服务，缓存同一岗位的首页响应并转换前端菜单结构。
 */
@Injectable({
  providedIn: 'root'
})
export class HomeService {
  http = inject(BaseHttpService);
  private homeDataCache = new Map<string, Observable<HomeData>>();

  /**
   * 获取指定岗位的首页数据；同一岗位复用缓存，避免登录初始化和菜单加载重复请求。
   */
  public getHomeData(positionId: string): Observable<HomeData> {
    const cached = this.homeDataCache.get(positionId);
    if (cached) {
      return cached;
    }

    const homeData$ = this.http.get<HomeData>(`/home`, undefined, { headers: { [PositionIdKey]: positionId } }).pipe(shareReplay({ bufferSize: 1, refCount: false }));
    this.homeDataCache.set(positionId, homeData$);
    return homeData$;
  }

  public clearHomeDataCache(positionId?: string): void {
    if (positionId) {
      this.homeDataCache.delete(positionId);
      return;
    }
    this.homeDataCache.clear();
  }

  /**
   * 从首页数据中提取菜单，并转换为布局组件使用的字段结构。
   */
  public getMenu(positionId: string): Observable<Menu[]> {
    return this.getHomeData(positionId).pipe(map(homeData => this.convertMenuMapToMenuList(homeData.menuMap)));
  }

  /**
   * 将后端分组菜单转换为前端布局菜单，保持后端返回顺序作为显示顺序。
   */
  private convertMenuMapToMenuList(menuMap: MenuMap): Menu[] {
    const menuList: Menu[] = [];

    Object.values(menuMap).forEach((menuItem, index) => {
      const menu: Menu = {
        id: menuItem.id,
        fatherId: '0',
        path: menuItem.url || '',
        orderNum: index,
        menuName: menuItem.name,
        menuNameFallback: menuItem.nameFallback || menuItem.name,
        menuType: 'C',
        icon: menuItem.icon,
        code: menuItem.id,
        visible: true,
        status: false,
        children: menuItem.subMenus ? this.convertSubMenus(menuItem.subMenus, menuItem.id) : []
      };
      menuList.push(menu);
    });

    return menuList;
  }

  /**
   * 递归转换子菜单，并保留父节点编号用于菜单树渲染。
   */
  private convertSubMenus(subMenus: MenuItem[], parentId: string): Menu[] {
    return subMenus.map((subItem, index) => {
      const subMenu: Menu = {
        id: subItem.id,
        fatherId: parentId,
        path: subItem.url || '',
        orderNum: index,
        menuName: subItem.name,
        menuNameFallback: subItem.nameFallback || subItem.name,
        menuType: 'C',
        icon: subItem.icon,
        code: subItem.id,
        visible: true,
        status: false,
        children: subItem.subMenus ? this.convertSubMenus(subItem.subMenus, subItem.id) : []
      };
      return subMenu;
    });
  }

  /**
   * 获取当前岗位信息
   */
  public getCurrentPosition(positionId: string): Observable<Position> {
    return this.getHomeData(positionId).pipe(map(homeData => homeData.position));
  }

  /**
   * 获取所有岗位列表
   */
  public getAllPositions(positionId: string): Observable<Position[]> {
    return this.getHomeData(positionId).pipe(map(homeData => homeData.positions));
  }

  /**
   * 获取业务日期
   */
  public getBusinessDate(positionId: string): Observable<string> {
    return this.getHomeData(positionId).pipe(map(homeData => homeData.businessDate));
  }
}
