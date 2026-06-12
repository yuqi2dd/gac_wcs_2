import { Injectable, inject } from '@angular/core';

import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';

/*
 * 水印服务
 * */
@Injectable({
  providedIn: 'root'
})
export class WaterMarkService {
  watermark = '';
  private lastUserId: string | number | null = null;
  private userInfoService = inject(UserInfoStoreService);

  getWatermark(): string {
    const userId = this.userInfoService.$userInfo().userId;
    const userIdText = userId === null || userId === undefined ? '' : `worldline-${String(userId)}`;

    if (!this.watermark || this.lastUserId !== userIdText) {
      const canvas = document.createElement('canvas');
      canvas.width = 332;
      canvas.height = 286;
      const ctx = canvas.getContext('2d');
      ctx!.fillStyle = 'rgba(24,144,255,0.15)';
      ctx!.font = '16px Georgia';
      ctx!.setTransform(1, -0.4, 0.4, 1, 0, 0);
      ctx!.fillText(userIdText, 10, 100);
      this.watermark = canvas.toDataURL('image/png');
      this.lastUserId = userIdText;
    }
    return this.watermark;
  }
}
