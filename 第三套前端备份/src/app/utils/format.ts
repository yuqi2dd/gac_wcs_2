/**
 * 通用格式化工具
 * 提供常用的数据格式化功能
 */

/**
 * 格式化是/否（Y/N 转换为 是/否）
 * @param value 值（通常是 'Y' 或 'N'）
 * @param yesText 当值为 Y 时显示的文本，默认"是"
 * @param noText 当值为 N 时显示的文本，默认"否"
 * @param defaultValue 当值为空或其他值时显示的文本，默认"-"
 * @returns 格式化后的文本
 *
 * @example
 * formatYesNo('Y')  // '是'
 * formatYesNo('N')  // '否'
 * formatYesNo('Y', '启用', '禁用')  // '启用'
 * formatYesNo(null)  // '-'
 */
export function formatYesNo(value: any, yesText: string = '是', noText: string = '否', defaultValue: string = '-'): string {
  if (!value) return defaultValue;

  const upperValue = String(value).toUpperCase();

  if (upperValue === 'Y' || upperValue === 'YES' || upperValue === '1' || upperValue === 'TRUE') {
    return yesText;
  }

  if (upperValue === 'N' || upperValue === 'NO' || upperValue === '0' || upperValue === 'FALSE') {
    return noText;
  }

  return defaultValue;
}

/**
 * 格式化启用/禁用状态
 * @param value 值
 * @param defaultValue 默认值
 * @returns 格式化后的文本
 *
 * @example
 * formatEnableStatus('Y')  // '启用'
 * formatEnableStatus('N')  // '禁用'
 */
export function formatEnableStatus(value: any, defaultValue: string = '-'): string {
  return formatYesNo(value, '启用', '禁用', defaultValue);
}

/**
 * 格式化有效/无效状态
 * @param value 值
 * @param defaultValue 默认值
 * @returns 格式化后的文本
 *
 * @example
 * formatValidStatus('Y')  // '有效'
 * formatValidStatus('N')  // '无效'
 */
export function formatValidStatus(value: any, defaultValue: string = '-'): string {
  return formatYesNo(value, '有效', '无效', defaultValue);
}

/**
 * 格式化金额（添加千分位分隔符）
 * @param value 金额值
 * @param decimals 小数位数，默认2位
 * @param symbol 货币符号，默认为空
 * @param defaultValue 默认值
 * @returns 格式化后的金额字符串
 *
 * @example
 * formatAmount(1234.56)  // '1,234.56'
 * formatAmount(1234.56, 2, '¥')  // '¥1,234.56'
 * formatAmount(1234.5, 0)  // '1,235'
 * formatAmount(null)  // '-'
 */
export function formatAmount(value: number | string | null | undefined, decimals: number = 2, symbol: string = '', defaultValue: string = '-'): string {
  if (value === null || value === undefined || value === '') {
    return defaultValue;
  }

  const num = typeof value === 'string' ? parseFloat(value) : value;

  if (isNaN(num)) {
    return defaultValue;
  }

  // 格式化为固定小数位
  const fixed = num.toFixed(decimals);

  // 添加千分位分隔符
  const parts = fixed.split('.');
  parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',');

  const formatted = parts.join('.');

  return symbol ? `${symbol}${formatted}` : formatted;
}

/**
 * 格式化百分比
 * @param value 数值（0-100 或 0-1）
 * @param decimals 小数位数，默认2位
 * @param isDecimal 输入是否为小数形式（0-1），默认false
 * @param defaultValue 默认值
 * @returns 格式化后的百分比字符串
 *
 * @example
 * formatPercent(45.678)  // '45.68%'
 * formatPercent(0.45678, 2, true)  // '45.68%'
 * formatPercent(45.678, 0)  // '46%'
 * formatPercent(null)  // '-'
 */
export function formatPercent(value: number | string | null | undefined, decimals: number = 2, isDecimal: boolean = false, defaultValue: string = '-'): string {
  if (value === null || value === undefined || value === '') {
    return defaultValue;
  }

  const num = typeof value === 'string' ? parseFloat(value) : value;

  if (isNaN(num)) {
    return defaultValue;
  }

  const percent = isDecimal ? num * 100 : num;
  return `${percent.toFixed(decimals)}%`;
}

/**
 * 格式化手机号（中间4位替换为星号）
 * @param value 手机号
 * @param defaultValue 默认值
 * @returns 格式化后的手机号
 *
 * @example
 * formatPhone('13812345678')  // '138****5678'
 * formatPhone('12345')  // '12345'（长度不足不处理）
 * formatPhone(null)  // '-'
 */
export function formatPhone(value: string | null | undefined, defaultValue: string = '-'): string {
  if (!value) return defaultValue;

  const phone = String(value);

  // 手机号长度为11位时才进行脱敏
  if (phone.length === 11) {
    return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
  }

  return phone;
}

/**
 * 格式化身份证号（显示前6位和后4位）
 * @param value 身份证号
 * @param defaultValue 默认值
 * @returns 格式化后的身份证号
 *
 * @example
 * formatIdCard('110101199001011234')  // '110101********1234'
 * formatPhone(null)  // '-'
 */
export function formatIdCard(value: string | null | undefined, defaultValue: string = '-'): string {
  if (!value) return defaultValue;

  const idCard = String(value);

  // 身份证号长度为15位或18位时才进行脱敏
  if (idCard.length === 15 || idCard.length === 18) {
    return idCard.replace(/(\d{6})\d+(\d{4})/, '$1********$2');
  }

  return idCard;
}

/**
 * 格式化映射（根据键值对映射）
 * @param value 值
 * @param map 映射对象
 * @param defaultValue 默认值
 * @returns 映射后的值
 *
 * @example
 * const statusMap = { '1': '待审核', '2': '已通过', '3': '已拒绝' };
 * formatMap('1', statusMap)  // '待审核'
 * formatMap('4', statusMap)  // '-'
 * formatMap('4', statusMap, '未知')  // '未知'
 */
export function formatMap(value: any, map: Record<string, string>, defaultValue: string = '-'): string {
  if (value === null || value === undefined || value === '') {
    return defaultValue;
  }

  const key = String(value);
  return map[key] || defaultValue;
}

/**
 * 截断文本（超出长度显示省略号）
 * @param value 文本
 * @param maxLength 最大长度
 * @param suffix 后缀，默认'...'
 * @param defaultValue 默认值
 * @returns 截断后的文本
 *
 * @example
 * formatEllipsis('这是一段很长的文本内容', 10)  // '这是一段很长的文...'
 * formatEllipsis('短文本', 10)  // '短文本'
 * formatEllipsis(null)  // '-'
 */
export function formatEllipsis(value: string | null | undefined, maxLength: number = 20, suffix: string = '...', defaultValue: string = '-'): string {
  if (!value) return defaultValue;

  const text = String(value);

  if (text.length <= maxLength) {
    return text;
  }

  return text.substring(0, maxLength) + suffix;
}

/**
 * 将HTML实体转为正常字符
 * @param value 值
 * @returns 转换后的值
 *
 * @example
 * decodeHtmlEntities('&gt;')  // '>'
 */
// 公共方法：
export function decodeHtmlEntities(text: string): string {
  return (text ?? '')
    .replace(/<\s*br\s*\/?\s*>/gi, '\n')
    .replace(/&nbsp;/gi, ' ')
    .replace(/&gt;?/g, '>')
    .replace(/&lt;?/g, '<')
    .replace(/&amp;?/g, '&')
    .replace(/&quot;?/g, '"')
    .replace(/(&apos;?|&#39;)/g, "'")
    .replace(/&#62;?/g, '>')
    .replace(/&#60;?/g, '<')
    .replace(/&#38;?/g, '&')
    .replace(/\r\n/g, '\n')
    .replace(/\r/g, '\n');
}
