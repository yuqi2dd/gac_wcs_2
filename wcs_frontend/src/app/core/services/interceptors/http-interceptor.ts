import { HttpErrorResponse, HttpHeaders, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, of, throwError } from 'rxjs';
import { catchError, filter } from 'rxjs/operators';

import { TokenKey } from '@config/constant';
import { WindowService } from '@core/services/common/window.service';

import { NzMessageService } from 'ng-zorro-antd/message';

interface CustomHttpConfig {
  headers?: HttpHeaders;
}

function getResponseMessage(error: HttpErrorResponse): string {
  const body = error.error as unknown;
  if (body && typeof body === 'object') {
    const message = (body as { message?: unknown }).message;
    if (typeof message === 'string' && message.trim()) {
      return message;
    }
    const errorText = (body as { error?: unknown }).error;
    if (typeof errorText === 'string' && errorText.trim()) {
      return errorText;
    }
  }

  if (typeof body === 'string') {
    const text = body.trim();
    if (!text) {
      return '';
    }
    try {
      const parsed = JSON.parse(text) as { message?: unknown; error?: unknown };
      if (typeof parsed.message === 'string' && parsed.message.trim()) {
        return parsed.message;
      }
      if (typeof parsed.error === 'string' && parsed.error.trim()) {
        return parsed.error;
      }
    } catch {
      return text;
    }
    return text;
  }

  return '';
}

// eslint-disable-next-line @typescript-eslint/no-explicit-any
function handleError(error: HttpErrorResponse, request: HttpRequest<any>, messageService: NzMessageService): Observable<never> {
  const status = error.status;
  const responseMessage = getResponseMessage(error);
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

  if (status !== 401 && errMsg) {
    messageService.error(errMsg);
  }

  return throwError(() => {
    return {
      code: status,
      message: errMsg,
      notified: status !== 401 && !!errMsg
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
  const messageService = inject(NzMessageService);
  const token = windowServe.getSessionStorage(TokenKey);
  let httpConfig: CustomHttpConfig = {};
  if (token) {
    httpConfig = { headers: req.headers.set(TokenKey, token) };
  }
  const copyReq = req.clone(httpConfig);
  return next(copyReq).pipe(
    filter(e => e.type !== 0),
    catchError(error => handleError(error, copyReq, messageService))
  );
};
