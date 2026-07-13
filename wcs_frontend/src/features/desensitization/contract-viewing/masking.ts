import { getConfiguredSensitiveFieldType } from './config';
import type { SensitiveFieldType } from './types';

/** 姓名遮罩规则对齐旧系统 `desensitization.js`，避免新旧页面展示结果不一致。 */
export const maskName = (value: string) => {
  if (value.length <= 1) {
    return value;
  }
  if (value.length === 2 || value.length === 3) {
    return `${value.charAt(0)}*${value.length === 3 ? value.charAt(2) : ''}`;
  }
  if (value.length >= 4 && value.length <= 6) {
    const start = value.charAt(0);
    const end =
      value.length > 4 ? value.substring(value.length - 2) : value.charAt(value.length - 1);
    return `${start}**${end}`;
  }
  return `${value.substring(0, 2)}****${value.substring(6)}`;
};

export const maskPhone = (value: string) => {
  const cleanValue = value.replace(/\D/g, '');
  if (cleanValue.length === 11) {
    return `${cleanValue.substring(0, 3)}*****${cleanValue.substring(8)}`;
  }
  if (cleanValue.length >= 7) {
    return `${cleanValue.substring(0, 3)}${'*'.repeat(cleanValue.length - 7)}${cleanValue.substring(cleanValue.length - 4)}`;
  }
  return value;
};

export const maskIdCard = (value: string) => {
  if (value.length === 18) {
    return `${value.substring(0, 3)}************${value.substring(15)}`;
  }
  if (value.length === 15) {
    return `${value.substring(0, 3)}*********${value.substring(12)}`;
  }
  return value;
};

export const maskBankAccount = (value: string) => {
  const cleanValue = value.replace(/\D/g, '');
  if (cleanValue.length > 6) {
    return `${cleanValue.substring(0, 6)}${'*'.repeat(cleanValue.length - 6)}`;
  }
  return value;
};

export const maskAddress = (value: string) => {
  if (value.length < 3) {
    return value;
  }
  const matchedRegion = value.match(/(.*?[省市区县])/);
  if (matchedRegion?.[1]) {
    const regionPart = matchedRegion[1];
    const remainingLength = value.length - regionPart.length;
    return `${regionPart}${'*'.repeat(Math.max(4, remainingLength))}`;
  }
  const keepLength = Math.floor(value.length / 3);
  return `${value.substring(0, keepLength)}${'*'.repeat(value.length - keepLength)}`;
};

export const maskSensitiveValue = (
  value: string,
  fieldType: SensitiveFieldType,
) => {
  switch (fieldType) {
    case 'name':
      return maskName(value);
    case 'idCard':
      return maskIdCard(value);
    case 'phone':
      return maskPhone(value);
    case 'bankAccount':
      return maskBankAccount(value);
    case 'address':
      return maskAddress(value);
    default:
      return value;
  }
};

type SensitiveDisplayOptions = {
  fieldKey: string;
  legacyFieldType?: string | null;
  revealSensitive: boolean;
  emptyText?: string;
};

/** 统一决定字段显示明文还是遮罩，页面层不再自行拼接 `*` 或本地判断字段类型。 */
export const getSensitiveDisplayValue = (
  value?: string | null,
  options?: SensitiveDisplayOptions,
) => {
  const emptyText = options?.emptyText ?? '-';
  if (!value) {
    return emptyText;
  }
  if (!options) {
    return value;
  }
  const fieldType = getConfiguredSensitiveFieldType(
    options.fieldKey,
    options.legacyFieldType,
  );
  if (!fieldType || options.revealSensitive) {
    return value;
  }
  return maskSensitiveValue(value, fieldType);
};
