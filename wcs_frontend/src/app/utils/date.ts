import { DatePipe } from '@angular/common';

/**
 * 日期工具类
 * 提供常用的日期格式化功能
 */

// 创建 DatePipe 实例（使用中文环境）
const datePipe = new DatePipe('zh-CN');

/**
 * 格式化日期
 * @param value 日期值（Date | string | number）
 * @param format 格式字符串，默认 'yyyy-MM-dd'
 * @param defaultValue 当值为空或无效时返回的默认值，默认 '-'
 * @returns 格式化后的日期字符串
 *
 * @example
 * formatDate(new Date()) // '2024-12-25'
 * formatDate('2024-12-25', 'yyyy年MM月dd日') // '2024年12月25日'
 * formatDate(1703520000000, 'yyyy-MM-dd HH:mm:ss') // '2024-12-25 14:30:00'
 * formatDate(null) // '-'
 * formatDate(null, 'yyyy-MM-dd', '未设置') // '未设置'
 */
export function formatDate(value: Date | string | number | null | undefined, format: string = 'yyyy-MM-dd', defaultValue: string = '-'): string {
  if (!value) return defaultValue;

  const formatted = datePipe.transform(value, format);
  return formatted || defaultValue;
}

/**
 * 格式化日期时间（包含时分秒）
 * @param value 日期值
 * @param defaultValue 默认值
 * @returns 格式化后的日期时间字符串 (yyyy-MM-dd HH:mm:ss)
 *
 * @example
 * formatDateTime(new Date()) // '2024-12-25 14:30:45'
 */
export function formatDateTime(value: Date | string | number | null | undefined, defaultValue: string = '-'): string {
  return formatDate(value, 'yyyy-MM-dd HH:mm:ss', defaultValue);
}

/**
 * 格式化为短日期时间
 * @param value 日期值
 * @param defaultValue 默认值
 * @returns 格式化后的短日期时间字符串 (yyyy-MM-dd HH:mm)
 *
 * @example
 * formatShortDateTime(new Date()) // '2024-12-25 14:30'
 */
export function formatShortDateTime(value: Date | string | number | null | undefined, defaultValue: string = '-'): string {
  return formatDate(value, 'yyyy-MM-dd HH:mm', defaultValue);
}

/**
 * 格式化为中文日期
 * @param value 日期值
 * @param defaultValue 默认值
 * @returns 格式化后的中文日期字符串 (yyyy年MM月dd日)
 *
 * @example
 * formatChineseDate(new Date()) // '2024年12月25日'
 */
export function formatChineseDate(value: Date | string | number | null | undefined, defaultValue: string = '-'): string {
  return formatDate(value, 'yyyy年MM月dd日', defaultValue);
}

/**
 * 格式化为时间（仅时分秒）
 * @param value 日期值
 * @param defaultValue 默认值
 * @returns 格式化后的时间字符串 (HH:mm:ss)
 *
 * @example
 * formatTime(new Date()) // '14:30:45'
 */
export function formatTime(value: Date | string | number | null | undefined, defaultValue: string = '-'): string {
  return formatDate(value, 'HH:mm:ss', defaultValue);
}

/**
 * 格式化为短时间（仅时分）
 * @param value 日期值
 * @param defaultValue 默认值
 * @returns 格式化后的短时间字符串 (HH:mm)
 *
 * @example
 * formatShortTime(new Date()) // '14:30'
 */
export function formatShortTime(value: Date | string | number | null | undefined, defaultValue: string = '-'): string {
  return formatDate(value, 'HH:mm', defaultValue);
}

/**
 * 常用日期格式常量
 */
export const DateFormat = {
  /** 日期：yyyy-MM-dd */
  DATE: 'yyyy-MM-dd',
  /** 日期时间：yyyy-MM-dd HH:mm:ss */
  DATE_TIME: 'yyyy-MM-dd HH:mm:ss',
  /** 短日期时间：yyyy-MM-dd HH:mm */
  SHORT_DATE_TIME: 'yyyy-MM-dd HH:mm',
  /** 中文日期：yyyy年MM月dd日 */
  CHINESE_DATE: 'yyyy年MM月dd日',
  /** 中文日期时间：yyyy年MM月dd日 HH:mm:ss */
  CHINESE_DATE_TIME: 'yyyy年MM月dd日 HH:mm:ss',
  /** 时间：HH:mm:ss */
  TIME: 'HH:mm:ss',
  /** 短时间：HH:mm */
  SHORT_TIME: 'HH:mm',
  /** 年月：yyyy-MM */
  YEAR_MONTH: 'yyyy-MM',
  /** 月日：MM-dd */
  MONTH_DAY: 'MM-dd',
  /** ISO格式：yyyy-MM-ddTHH:mm:ss */
  ISO: "yyyy-MM-dd'T'HH:mm:ss"
} as const;

/**
 * 判断是否为有效日期
 * @param value 日期值
 * @returns 是否为有效日期
 *
 * @example
 * isValidDate(new Date()) // true
 * isValidDate('2024-12-25') // true
 * isValidDate('invalid') // false
 * isValidDate(null) // false
 */
export function isValidDate(value: any): boolean {
  if (!value) return false;

  const date = new Date(value);
  return !isNaN(date.getTime());
}

/**
 * 获取日期范围（今天、本周、本月等）
 */
export const DateRange = {
  /**
   * 获取今天的日期范围
   * @returns [开始时间, 结束时间]
   */
  today(): [Date, Date] {
    const start = new Date();
    start.setHours(0, 0, 0, 0);
    const end = new Date();
    end.setHours(23, 59, 59, 999);
    return [start, end];
  },

  /**
   * 获取本周的日期范围（周一到周日）
   * @returns [开始时间, 结束时间]
   */
  thisWeek(): [Date, Date] {
    const now = new Date();
    const day = now.getDay();
    const diff = day === 0 ? -6 : 1 - day; // 周日特殊处理

    const start = new Date(now);
    start.setDate(now.getDate() + diff);
    start.setHours(0, 0, 0, 0);

    const end = new Date(start);
    end.setDate(start.getDate() + 6);
    end.setHours(23, 59, 59, 999);

    return [start, end];
  },

  /**
   * 获取本月的日期范围
   * @returns [开始时间, 结束时间]
   */
  thisMonth(): [Date, Date] {
    const now = new Date();
    const start = new Date(now.getFullYear(), now.getMonth(), 1);
    start.setHours(0, 0, 0, 0);

    const end = new Date(now.getFullYear(), now.getMonth() + 1, 0);
    end.setHours(23, 59, 59, 999);

    return [start, end];
  },

  /**
   * 获取最近N天的日期范围
   * @param days 天数
   * @returns [开始时间, 结束时间]
   */
  lastDays(days: number): [Date, Date] {
    const end = new Date();
    end.setHours(23, 59, 59, 999);

    const start = new Date();
    start.setDate(start.getDate() - days + 1);
    start.setHours(0, 0, 0, 0);

    return [start, end];
  }
} as const;
