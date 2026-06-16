import type { Settings as LayoutSettings } from '@ant-design/pro-components';

const STORAGE_KEY = 'wcs.react.preferences';

export type ThemePreferences = {
  themeMode: 'light' | 'realDark';
  colorPrimary: string;
  layoutMode: NonNullable<LayoutSettings['layout']>;
  fixedHeader: boolean;
  fixedSider: boolean;
  locale: string;
};

const canUseStorage = () => typeof window !== 'undefined';

export const getStoredPreferences = (): Partial<ThemePreferences> => {
  if (!canUseStorage()) {
    return {};
  }

  const raw = window.localStorage.getItem(STORAGE_KEY);
  if (!raw) {
    return {};
  }

  try {
    return JSON.parse(raw) as Partial<ThemePreferences>;
  } catch {
    window.localStorage.removeItem(STORAGE_KEY);
    return {};
  }
};

export const savePreferences = (preferences: Partial<ThemePreferences>) => {
  if (!canUseStorage()) {
    return;
  }

  const merged = {
    ...getStoredPreferences(),
    ...preferences,
  };
  window.localStorage.setItem(STORAGE_KEY, JSON.stringify(merged));
};

export const updateStoredLocale = (locale: string) => {
  savePreferences({ locale });
};

export const toLayoutSettings = (
  preferences: Partial<ThemePreferences>,
): Partial<LayoutSettings> => ({
  navTheme: preferences.themeMode,
  colorPrimary: preferences.colorPrimary,
  layout: preferences.layoutMode,
  fixedHeader: preferences.fixedHeader,
  fixSiderbar: preferences.fixedSider,
});

export const fromLayoutSettings = (
  settings: Partial<LayoutSettings>,
  fallbackLocale = 'zh-CN',
): ThemePreferences => ({
  themeMode:
    settings.navTheme === 'realDark' ? 'realDark' : ('light' as const),
  colorPrimary: settings.colorPrimary ?? '#0f766e',
  layoutMode: settings.layout ?? 'mix',
  fixedHeader: settings.fixedHeader ?? true,
  fixedSider: settings.fixSiderbar ?? true,
  locale: getStoredPreferences().locale ?? fallbackLocale,
});
