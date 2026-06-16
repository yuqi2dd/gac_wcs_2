import { inject, Injectable } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterStateSnapshot, TitleStrategy } from '@angular/router';

import { I18nService } from '@core/services/common/i18n.service';

@Injectable({
  providedIn: 'root'
})
export class CustomPageTitleResolverService extends TitleStrategy {
  readonly title = inject(Title);
  readonly i18nService = inject(I18nService);
  constructor() {
    super();
  }

  override updateTitle(routerState: RouterStateSnapshot): void {
    const title = this.buildTitle(routerState);
    if (title !== undefined) {
      const translated = this.i18nService.translate(String(title));
      this.title.setTitle(`${translated} - worldline`);
    }
  }
}
