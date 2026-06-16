// logout.token.ts
import { InjectionToken } from '@angular/core';

export interface ILogoutService {
  execute401Action(): Promise<void>;
}

export const LOGOUT_SERVICE_TOKEN = new InjectionToken<ILogoutService>('LOGOUT_SERVICE_TOKEN');
