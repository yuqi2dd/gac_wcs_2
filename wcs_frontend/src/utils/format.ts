import dayjs from 'dayjs';

const numberFormatter = new Intl.NumberFormat('en-US');

/**
 * Format a number with thousand separators.
 * Replaces numeral(val).format('0,0')
 */
export const formatNumber = (val: number | string): string => {
  const parsed = Number(val);
  return Number.isFinite(parsed) ? numberFormatter.format(parsed) : '';
};

/**
 * Format a number as yuan currency string.
 * Replaces `¥ ${numeral(val).format('0,0')}`
 */
export const formatYuan = (val: number | string) => `¥ ${formatNumber(val)}`;

export type FormatYesNoLabels = {
  yesLabel: string;
  noLabel: string;
};

/** Y/N 展示文案，labels 由调用方传入 t('是') / t('否') */
export const formatYesNo = (
  value?: string | null,
  labels?: FormatYesNoLabels,
): string | null | undefined => {
  if (!value) {
    return value;
  }
  if (value === 'Y') {
    return labels?.yesLabel ?? value;
  }
  if (value === 'N') {
    return labels?.noLabel ?? value;
  }
  return value;
};

/** 日期展示：YYYY-MM-DD */
export const formatDate = (
  value?: string | null,
): string | null | undefined => {
  if (!value) {
    return value;
  }
  const date = dayjs(value);
  return date.isValid() ? date.format('YYYY-MM-DD') : value;
};

/** 日期时间展示：YYYY-MM-DD HH:mm:ss */
export const formatDateTime = (
  value?: string | null,
): string | null | undefined => {
  if (!value) {
    return value;
  }
  const date = dayjs(value);
  return date.isValid() ? date.format('YYYY-MM-DD HH:mm:ss') : value;
};

/** 金额字符串展示（千分位） */
export const formatAmountValue = (
  value?: string | null,
): string | null | undefined => {
  if (!value) {
    return value;
  }
  const amount = Number(value);
  return Number.isFinite(amount) ? formatNumber(amount) : value;
};
