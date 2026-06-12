import { Component, ChangeDetectionStrategy, inject, computed } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { I18nService, Locale } from '@core/services/common/i18n.service';
import { environment } from '@env/environment';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzDropDownModule } from 'ng-zorro-antd/dropdown';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMenuModule } from 'ng-zorro-antd/menu';
import { NzMessageService } from 'ng-zorro-antd/message';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzIconModule, NzButtonModule, RouterOutlet, NzDropDownModule, NzMenuModule]
})
export class LoginComponent {
  private i18nService = inject(I18nService);
  private message = inject(NzMessageService);
  // ↓ 新增：從 environment 讀取，compile time 決定，不會變動
  protected readonly isExternalLogin = environment.externalLogin === true;
  // 当前语言
  currentLocale = computed(() => this.i18nService.locale());
  currentLocaleName = computed(() => this.i18nService.getLocaleName());

  // 语言选项
  languages: Array<{ locale: Locale; name: string }> = [
    { locale: 'zh-CN', name: '简体中文' },
    { locale: 'en-US', name: 'English' }
  ];

  // 切换语言
  changeLanguage(locale: Locale): void {
    this.i18nService.setLocale(locale);
    this.message.success(this.i18nService.translate('切换成功'));
  }
}
