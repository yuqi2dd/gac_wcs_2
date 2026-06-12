import { inject, Injectable, signal } from '@angular/core';
import { Observable } from 'rxjs';

import { JwtHelperService } from '@auth0/angular-jwt';
import { AccountService } from '@services/system/account.service';

export interface UserInfo {
  userName: string;
  userId: number | string;
  authCode: string[];
  positionId: string;
  token: string;
}

@Injectable({
  providedIn: 'root'
})
export class UserInfoStoreService {
  $userInfo = signal<UserInfo>({ userId: -1, userName: '', authCode: [], positionId: '', token: '' });

  userService = inject(AccountService);

  parsToken(token: string): UserInfo {
    const helper = new JwtHelperService();
    try {
      const { userName, sub } = helper.decodeToken(token);
      return {
        userId: sub,
        userName,
        authCode: [],
        positionId: '',
        token: ''
      };
    } catch (e) {
      return {
        userId: -1,
        userName: '',
        authCode: [],
        positionId: '',
        token: ''
      };
    }
  }

  getUserAuthCodeByUserId(userId: number | string): Observable<string[]> {
    return this.userService.getAccountAuthCode(userId as number);
  }
}
