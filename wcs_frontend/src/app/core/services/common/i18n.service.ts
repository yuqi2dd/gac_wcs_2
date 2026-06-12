import { computed, inject, Injectable, signal } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

import legacyKeyMapJson from '@assets/i18n/legacy-key-map.json';
import messagesJson from '@assets/i18n/messages.json';

import { en_US, NzI18nService, zh_CN } from 'ng-zorro-antd/i18n';

export type Locale = 'zh-CN' | 'en-US';

export interface Translation {
  [key: string]: string;
}

@Injectable({
  providedIn: 'root'
})
export class I18nService {
  private nzI18n = inject(NzI18nService);
  private $locale = signal<Locale>('zh-CN');
  private localeSubject = new BehaviorSubject<Locale>('zh-CN');
  locale$: Observable<Locale> = this.localeSubject.asObservable();
  private translations: Record<Locale, Translation> = {
    'zh-CN': {},
    'en-US': {}
  };
  private legacyKeyMap = legacyKeyMapJson as Record<string, string>;
  locale = computed(() => this.$locale());

  constructor() {
    const savedLocale = localStorage.getItem('app-locale');
    const deprecatedTraditionalChineseLocale = 'zh' + '-TW';
    if (savedLocale === 'zh-CN' || savedLocale === 'en-US') {
      this.setLocale(savedLocale);
    } else if (savedLocale === deprecatedTraditionalChineseLocale) {
      this.setLocale('zh-CN');
    }
  }

  setTranslations(locale: Locale, translation: Translation): void {
    this.translations[locale] = translation;
  }

  loadTranslations(): Promise<void> {
    try {
      const config = messagesJson;
      if (!config) {
        throw new Error('Translation config is null or undefined');
      }
      this.parseFlatI18nConfig(config);
      return Promise.resolve();
    } catch (error) {
      console.error('[I18n] Failed to load translations:', error);
      return Promise.reject(error);
    }
  }

  private parseFlatI18nConfig(config: Record<string, Partial<Record<Locale, string>>>): void {
    for (const key in config) {
      const item = config[key];
      if (item && typeof item === 'object') {
        if (item['zh-CN']) {
          this.setTranslation('zh-CN', key, item['zh-CN']);
        }
        if (item['en-US']) {
          this.setTranslation('en-US', key, item['en-US']);
        }
      }
    }
  }

  private setTranslation(locale: Locale, key: string, value: string): void {
    this.translations[locale][key] = value;
  }

  setLocale(locale: Locale): void {
    this.$locale.set(locale);
    this.localeSubject.next(locale);
    localStorage.setItem('app-locale', locale);
    this.nzI18n.setLocale(this.mapNzLocale(locale));
  }

  private mapNzLocale(locale: Locale): typeof zh_CN | typeof en_US {
    switch (locale) {
      case 'en-US':
        return en_US;
      default:
        return zh_CN;
    }
  }

  getlocale(): Locale {
    return this.localeSubject.value;
  }

  translate(key: string, params?: Record<string, string | number>): string {
    const locale = this.$locale();
    const resolvedKey = this.resolveKey(key);
    const translation = this.getTranslation(resolvedKey, locale);

    if (!translation || translation.trim() === '') {
      return key;
    }
    if (params) {
      return this.interpolate(translation, params);
    }
    return translation;
  }

  private resolveKey(key: string): string {
    if (this.translations['zh-CN'][key]) {
      return key;
    }
    return this.legacyKeyMap[key] || key;
  }

  private getTranslation(key: string, locale: Locale): string {
    return this.translations[locale][key] || '';
  }

  private interpolate(text: string, params: Record<string, string | number>): string {
    return text.replace(/\{(\w+)\}/g, (match, key) => {
      return params[key] !== undefined ? String(params[key]) : match;
    });
  }

  getLocaleName(): string {
    const localeNames: Record<Locale, string> = {
      'zh-CN': '简体中文',
      'en-US': 'English'
    };
    return localeNames[this.$locale()];
  }
}
