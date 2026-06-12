import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { inject, Injectable, Injector } from '@angular/core';
import { EMPTY, Observable, throwError } from 'rxjs';
import { catchError, filter, map } from 'rxjs/operators';

import { PositionIdKey, UserIdKey } from '@config/constant';
import { I18nService } from '@core/services/common/i18n.service';
import { WindowService } from '@core/services/common/window.service';
import { localUrl } from '@env/environment';
import * as qs from 'qs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { LOGOUT_SERVICE_TOKEN, ILogoutService } from '../common/token/logout.token';

export interface HttpCustomConfig {
  needSuccessInfo?: boolean;
  successMsg?: string;
  showLoading?: boolean;
  otherUrl?: boolean;
  headers?: HttpHeaders | Record<string, string | null | undefined>;
}

export interface ActionResult<T> {
  code: number;
  message: string;
  data: T;
}

/**
 * HTTP 基础服务，统一拼接接口地址、岗位/用户请求头、响应解包和错误处理。
 */
@Injectable({
  providedIn: 'root'
})
export class BaseHttpService {
  uri: string;
  http = inject(HttpClient);
  message = inject(NzMessageService);
  i18nService = inject(I18nService);
  windowService = inject(WindowService);
  private injector = inject(Injector);

  // 登出服务延迟解析，避免 HTTP 拦截与登录服务之间形成循环依赖。
  private get logoutService(): ILogoutService {
    return this.injector.get(LOGOUT_SERVICE_TOKEN);
  }
  protected constructor() {
    this.uri = localUrl;
  }

  /**
   * 为业务接口补齐当前用户和岗位请求头，同时保留调用方传入的额外 header。
   */
  private getCommonHeaders(extraHeaders?: HttpHeaders | Record<string, string | null | undefined>): HttpHeaders {
    const userId = this.windowService.getSessionStorage(UserIdKey) ?? '';
    const positionId = this.windowService.getSessionStorage(PositionIdKey) ?? '';
    let headers = new HttpHeaders();
    if (userId) {
      headers = headers.set(UserIdKey, userId);
    }
    if (positionId) {
      headers = headers.set(PositionIdKey, positionId);
    }
    if (extraHeaders instanceof HttpHeaders) {
      extraHeaders.keys().forEach(key => {
        const value = extraHeaders.get(key);
        if (value !== null) {
          headers = headers.set(key, value);
        }
      });
    } else if (extraHeaders) {
      Object.entries(extraHeaders).forEach(([key, value]) => {
        if (value) {
          headers = headers.set(key, value);
        }
      });
    }
    return headers;
  }

  get<T>(path: string, param?: NzSafeAny, config?: HttpCustomConfig): Observable<T> {
    config = config || { needSuccessInfo: false };
    const reqPath = this.getUrl(path, config);
    const params = new HttpParams({ fromString: qs.stringify(param) });
    const headers = this.getCommonHeaders(config.headers);

    return this.http.get<ActionResult<T>>(reqPath, { params, headers }).pipe(this.resultHandle<T>(config));
  }

  delete<T>(path: string, param?: NzSafeAny, config?: HttpCustomConfig): Observable<T> {
    config = config || { needSuccessInfo: false };
    const reqPath = this.getUrl(path, config);
    const params = new HttpParams({ fromString: qs.stringify(param) });
    const headers = this.getCommonHeaders(config.headers);
    return this.http.delete<ActionResult<T>>(reqPath, { params, headers }).pipe(this.resultHandle<T>(config));
  }

  post<T>(path: string, param?: NzSafeAny, config?: HttpCustomConfig): Observable<T> {
    config = config || { needSuccessInfo: false };
    const reqPath = this.getUrl(path, config);
    const headers = this.getCommonHeaders(config.headers);
    return this.http.post<ActionResult<T>>(reqPath, param, { headers }).pipe(this.resultHandle<T>(config));
  }

  put<T>(path: string, param?: NzSafeAny, config?: HttpCustomConfig): Observable<T> {
    config = config || { needSuccessInfo: false };
    const reqPath = this.getUrl(path, config);
    const headers = this.getCommonHeaders(config.headers);
    return this.http.put<ActionResult<T>>(reqPath, param, { headers }).pipe(this.resultHandle<T>(config));
  }

  downLoadWithBlob(path: string, param?: NzSafeAny, config?: HttpCustomConfig): Observable<NzSafeAny> {
    config = config || { needSuccessInfo: false };
    const reqPath = this.getUrl(path, config);
    return this.http.post(reqPath, param, {
      responseType: 'blob',
      headers: this.getCommonHeaders(config.headers).append('Content-Type', 'application/json')
    });
  }

  getUrl(path: string, config: HttpCustomConfig): string {
    let reqPath = this.uri + path;
    if (config.otherUrl) {
      reqPath = path;
    }
    return reqPath;
  }

  resultHandle<T>(config: HttpCustomConfig): (observable: Observable<ActionResult<T>>) => Observable<T> {
    return (observable: Observable<ActionResult<T>>) => {
      return observable.pipe(
        filter(item => {
          return this.handleFilter(item, !!config.needSuccessInfo, config.successMsg);
        }),
        map(item => {
          // ✅ 取得 item.data 內的 code（處理 null 和 {} 的情況）
          const dataCode = this.getDataCode(item.data);
          // ✅ 判斷 item.code 或 item.data.code 是否為 401
          if (item.code === 401 || dataCode === 401) {
            console.warn('[WARN] 401 Unauthorized，執行登出');
            this.logoutService.execute401Action();
            throw new Error('401');
          }else if (![200, 201].includes(item.code)) {
            console.error(`[ERROR] Request failed with code ${item.code}: ${item.message}: ${JSON.stringify(item)}`);
            throw new Error(item.message);
          }
          return item.data;
        }),
        catchError(err => {
          // 网络/HTTP 异常由 http-interceptor 统一转换为 { code, message }
          // 仅对 code===0 的网络异常做统一 toast，避免与业务侧自定义错误提示重复。
          const code = (err as NzSafeAny)?.code ?? (err as NzSafeAny)?.status;
          const message = this.getErrorMessage(err);

          // ✅ 情境一：HTTP Status 401
          if (code === 401) {
            console.warn('[WARN] HTTP 401 Unauthorized，執行登出');
            this.logoutService.execute401Action();
            return EMPTY; // ✅ 靜默結束，不顯示錯誤 toast
          }

          // ✅ 情境二：map 拋出 '401' 字串錯誤
          if (message === '401') {
            return EMPTY; // ✅ 靜默結束
          }

           // 其他網路錯誤
          if (message && this.shouldShowHttpError(err, code)) {
            this.message.error(message);
          }
          return throwError(() => err);
        })
      );
    };
  }

  handleFilter<T>(item: ActionResult<T>, needSuccessInfo: boolean, successMsg?: string): boolean {
    if (item == null) {
      console.warn('handleFilter: response is null');
      return false;
    }
    if (![200, 201].includes(item.code)) {
      this.message.error(item.message);
    } else if (needSuccessInfo) {
      // 如果 successMsg
      const message = successMsg ? this.i18nService.translate(successMsg) : this.i18nService.translate('操作成功');
      this.message.success(message);
    }
    return true;
  }

  private getDataCode(data: unknown): number | null {
    // ❌ null
    if (data === null || data === undefined) {
      return null;
    }

    // ❌ 非 object（string, number, boolean...）
    if (typeof data !== 'object') {
      return null;
    }

    // ❌ 空物件 {}（沒有 code 屬性）
    if (!('code' in data)) {
      return null;
    }

    // ✅ 有 code 屬性，取得值
    const code = (data as Record<string, unknown>)['code'];

    // ✅ 確保是數字
    return typeof code === 'number' ? code : null;
  }

  private getErrorMessage(err: unknown): string {
    const error = err as NzSafeAny;
    if (typeof error?.message === 'string' && error.message.trim()) {
      return error.message;
    }
    if (typeof error?.error?.message === 'string' && error.error.message.trim()) {
      return error.error.message;
    }
    if (typeof error?.error?.error === 'string' && error.error.error.trim()) {
      return error.error.error;
    }
    if (typeof error?.error === 'string' && error.error.trim()) {
      return error.error;
    }
    return '';
  }

  private shouldShowHttpError(err: unknown, code: unknown): boolean {
    const error = err as NzSafeAny;
    return !error?.notified && (code !== undefined || error?.error !== undefined);
  }
}
