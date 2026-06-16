import { inject, Injectable } from '@angular/core';
import { from, Observable } from 'rxjs';
import { switchMap } from 'rxjs/operators';

// import { MENU_TOKEN } from '@config/menu';
import { Menu } from '@core/services/types';
import { BaseHttpService } from '@services/base-http.service';
// import { MenusService } from '@services/system/menus.service';

export interface UserLogin {
  userName: string;
  password: string;
}

export interface QuietLoginResult {
  actionResult: string;
  actionType: string;
  actionMessage: string;
  userId: string;
  positionId: string;
  accessToken?: string;
  token?: string;
}

interface LoginPublicKeyResult {
  algorithm: string;
  publicKey: string;
  cipherTextPrefix: string;
}

@Injectable({
  providedIn: 'root'
})
export class LoginService {
  http = inject(BaseHttpService);
  // private menus = inject(MENU_TOKEN);

  public login(params: UserLogin): Observable<QuietLoginResult> {
    return this.http.get<LoginPublicKeyResult>('/login/public-key').pipe(
      switchMap(keyInfo =>
        from(this.encryptQuietLoginRequest(params, keyInfo)).pipe(
          switchMap(payload => this.http.post<QuietLoginResult>('/login/quiet-logon', payload, { needSuccessInfo: false }))
        )
      )
    );
  }

  public loginOut(): Observable<void> {
    return this.http.post<void>('/login/logout', {}, { needSuccessInfo: false });
  }

  public externalLoginOut(): Observable<string> {
    return this.http.get('/rest/logout', null, { needSuccessInfo: false });
  }

  public getMenuByUserAuthCode(userAuthCode: string[]): Observable<Menu[]> {
    return this.http.post(`/auth/menu`, userAuthCode);
  }

  private async encryptQuietLoginRequest(params: UserLogin, keyInfo: LoginPublicKeyResult): Promise<Record<string, string>> {
    return {
      userName: await this.encryptWithRsaOaep(params.userName, keyInfo.publicKey, keyInfo.cipherTextPrefix),
      password: await this.encryptWithRsaOaep(params.password, keyInfo.publicKey, keyInfo.cipherTextPrefix),
      actionType: 'doLogin'
    };
  }

  private async encryptWithRsaOaep(plainText: string, publicKeyBase64: string, cipherTextPrefix: string): Promise<string> {
    if (!window.crypto?.subtle) {
      throw new Error('Web Crypto API is not available in current browser');
    }

    const publicKeyBuffer = this.base64ToArrayBuffer(publicKeyBase64);
    const cryptoKey = await window.crypto.subtle.importKey('spki', publicKeyBuffer, { name: 'RSA-OAEP', hash: 'SHA-256' }, false, ['encrypt']);
    const encryptedBuffer = await window.crypto.subtle.encrypt({ name: 'RSA-OAEP' }, cryptoKey, new TextEncoder().encode(plainText));
    return `${cipherTextPrefix}${this.uint8ArrayToBase64(new Uint8Array(encryptedBuffer))}`;
  }

  private base64ToArrayBuffer(base64: string): ArrayBuffer {
    const binary = atob(base64);
    const buffer = new ArrayBuffer(binary.length);
    const bytes = new Uint8Array(buffer);
    for (let i = 0; i < binary.length; i += 1) {
      bytes[i] = binary.charCodeAt(i);
    }
    return buffer;
  }

  private uint8ArrayToBase64(bytes: Uint8Array): string {
    let binary = '';
    bytes.forEach(item => {
      binary += String.fromCharCode(item);
    });
    return btoa(binary);
  }
}
