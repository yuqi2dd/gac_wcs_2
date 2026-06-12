import { inject, Injectable } from '@angular/core';

import { PositionIdKey, TokenKey, TokenPre, UserIdKey } from '@config/constant';
import { LoginInOutService } from '@core/services/common/login-in-out.service';

import { WindowService } from '../services/common/window.service';

@Injectable({
  providedIn: 'root'
})
export class StartupService {
  private loginInOutService = inject(LoginInOutService);
  private windowSer = inject(WindowService);

  load(): Promise<void> {
    const token = this.windowSer.getSessionStorage(TokenKey)?.replace(TokenPre, '');
    const userId = this.windowSer.getSessionStorage(UserIdKey);
    const positionId = this.windowSer.getSessionStorage(PositionIdKey);
    if (token) {
      if (userId && positionId) {
        return this.loginInOutService.loginIn(token, positionId, userId);
      }
    }
    return new Promise(resolve => {
      return resolve();
    });
  }
}
