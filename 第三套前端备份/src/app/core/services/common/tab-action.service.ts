// tab-action.service.ts
import { Injectable, signal } from '@angular/core';

export interface TabAction {
  action: string;           // 要執行的動作名稱
  payload?: unknown;        // 可附帶資料
}

@Injectable({
  providedIn: 'root'
})
export class TabActionService {
  // ✅ 用 Signal 傳遞動作指令
  readonly pendingAction = signal<TabAction | null>(null);

  /** 發送動作指令 */
  dispatch(action: TabAction): void {
    this.pendingAction.set(action);
  }

  /** 清除動作指令（執行後呼叫） */
  clear(): void {
    this.pendingAction.set(null);
  }
}
