import { Pipe, PipeTransform, inject, ChangeDetectorRef, effect, DestroyRef } from '@angular/core';

import { I18nService } from '@core/services/common/i18n.service';

/**
 * 国际化翻译管道
 * 使用方式: {{ '用户名' | translate }}
 * 带参数: {{ '欢迎您，{username}，您已成功登录！' | translate: {username: 'John'} }}
 */
@Pipe({
  name: 'translate',
  pure: false, // 设置为非纯管道以便响应语言变化
  standalone: true
})
export class TranslatePipe implements PipeTransform {
  private i18nService = inject(I18nService);
  private cdr = inject(ChangeDetectorRef);
  private destroyRef = inject(DestroyRef);
  private effectRef;

  constructor() {
    // 当语言变化时触发变更检测
    this.effectRef = effect(() => {
      // 订阅locale变化
      this.i18nService.locale();
      // 触发变更检测
      this.cdr.markForCheck();
    });

    // 在组件销毁时清理 effect
    this.destroyRef.onDestroy(() => {
      if (this.effectRef) {
        this.effectRef.destroy();
      }
    });
  }

  transform(key: string | null | undefined, params?: Record<string, string | number>): string {
    if (!key) {
      return '';
    }
    return this.i18nService.translate(key, params);
  }
}
