import { Injectable, signal, type Signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class MessageUnreadStore {
  private readonly unreadCount = signal<number>(0);
  readonly count: Signal<number> = this.unreadCount.asReadonly();

  set(count: number): void {
    this.unreadCount.set(count);
  }
}
