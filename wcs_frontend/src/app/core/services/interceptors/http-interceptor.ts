import { HttpErrorResponse, HttpHeaders, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, of, throwError } from 'rxjs';
import { catchError, filter } from 'rxjs/operators';

import { TokenKey } from '@config/constant';
import { WindowService } from '@core/services/common/window.service';

interface CustomHttpConfig {
  headers?: HttpHeaders;
}

// eslint-disable-next-line @typescript-eslint/no-explicit-any
function handleError(error: HttpErrorResponse, request: HttpRequest<any>): Observable<never> {
  const status = error.status;
  const responseMessage = typeof error.error?.message === 'string' ? error.error.message : '';
  let errMsg = responseMessage;
  if (status === 0) {
    errMsg = '网络出现未知的错误，请检查您的网络。';
  }
  if (!errMsg && status >= 300 && status < 400) {
    errMsg = `请求被服务器重定向，状态码为${status}`;
  }
  if (!errMsg && status >= 400 && status < 500) {
    errMsg = `客户端出错，可能是发送的数据有误，状态码为${status}`;
  }
  if (!errMsg && status >= 500) {
    errMsg = `服务器发生错误，状态码为${status}`;
  }

  const orgUrl = new URL(request.url);
  const destUrl = new URL(error.url || '');

  if (orgUrl.host !== destUrl.host) {
    if (error.url !== null) {
      handleRedirect(error.url);
      return of();
    }
  }

  return throwError(() => {
    return {
      code: status,
      message: errMsg
    };
  });
}

function handleRedirect(redirectUrl: string): void {
  if (redirectUrl.startsWith('http')) {
    window.location.href = redirectUrl;
  } else {
    const router = inject(Router);
    router.navigateByUrl(redirectUrl);
  }
}

export const httpInterceptorService: HttpInterceptorFn = (req, next) => {
  const windowServe = inject(WindowService);
  const token = windowServe.getSessionStorage(TokenKey);
  let httpConfig: CustomHttpConfig = {};
  if (token) {
    httpConfig = { headers: req.headers.set(TokenKey, token) };
  }
  const copyReq = req.clone(httpConfig);
  return next(copyReq).pipe(
    filter(e => e.type !== 0),
    catchError(error => handleError(error, copyReq))
  );
};
