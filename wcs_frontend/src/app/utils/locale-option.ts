import { NzSafeAny } from 'ng-zorro-antd/core/types';

export interface LocaleOptionSource {
  desc_local?: string;
  desc_en?: string;
  label?: string;
  name?: string;
  code?: string;
  id?: string;
  value?: string;
}

const RELATION_ZH_MAP: Record<string, string> = {
  'co-borrower': '共同借款人',
  'co.borrower': '共同借款人',
  'repay person': '实际还款人',
  garentee: '担保人',
  guarantor: '担保人',
  borrower: '借款人',
  others: '其他'
};

const ADDRESS_TYPE_ZH_MAP: Record<string, string> = {
  mailing: '邮寄地址',
  home: '家庭地址',
  office: '单位地址',
  'account address': '账户地址',
  swift: 'SWIFT',
  hukou: '户籍地址',
  other: '其他',
  others: '其他'
};

function normalizeRelationKeyword(text: string): string {
  return text.trim().toLowerCase().replace(/\s+/g, ' ');
}

function toChineseRelationFallback(text: string): string {
  const normalized = normalizeRelationKeyword(text);

  if (RELATION_ZH_MAP[normalized]) {
    return RELATION_ZH_MAP[normalized];
  }

  if (normalized.includes('co-borrower') || normalized.includes('co.borrower')) {
    return text.replace(/co[.-]?borrower/gi, '共同借款人');
  }

  if (normalized.includes('repay person')) {
    return text.replace(/repay\s+person/gi, '实际还款人');
  }

  if (normalized.includes('garentee') || normalized.includes('guarantor')) {
    return text.replace(/garentee|guarantor/gi, '担保人');
  }

  if (normalized.includes('borrower')) {
    return text.replace(/borrower/gi, '借款人');
  }

  if (normalized.includes('others')) {
    return text.replace(/others/gi, '其他');
  }

  return text;
}

function toChineseAddressTypeFallback(text: string): string {
  const normalized = normalizeRelationKeyword(text);

  if (ADDRESS_TYPE_ZH_MAP[normalized]) {
    return ADDRESS_TYPE_ZH_MAP[normalized];
  }

  if (normalized.includes('account address')) {
    return text.replace(/account\s+address/gi, '账户地址');
  }

  if (normalized.includes('mailing')) {
    return text.replace(/mailing/gi, '邮寄地址');
  }

  if (normalized.includes('office')) {
    return text.replace(/office/gi, '单位地址');
  }

  if (normalized.includes('home')) {
    return text.replace(/home/gi, '家庭地址');
  }

  if (normalized.includes('hukou')) {
    return text.replace(/hukou/gi, '户籍地址');
  }

  if (normalized.includes('other')) {
    return text.replace(/others?|other/gi, '其他');
  }

  return text;
}

export function getLocaleOptionLabel(item: LocaleOptionSource, isChinese: boolean): string {
  if (isChinese && !item.desc_local) {
    const fallbackText = item.desc_en || item.label || item.name || item.value || item.code || item.id || '';
    if (fallbackText) {
      return toChineseAddressTypeFallback(toChineseRelationFallback(fallbackText));
    }
  }

  return (isChinese ? item.desc_local : item.desc_en) || item.label || item.name || item.value || item.code || item.id || '';
}

export function mapLocaleSelectOptions(raw: NzSafeAny, isChinese: boolean): Array<{ label: string; value: NzSafeAny }> | null {
  if (!Array.isArray(raw)) {
    return null;
  }

  return raw
    .map(item => {
      if (typeof item === 'string') {
        return { label: item, value: item };
      }

      const value = item?.value || item?.code || item?.id || item?.label || item?.name;
      if (!value) {
        return null;
      }

      return {
        label: getLocaleOptionLabel(item as LocaleOptionSource, isChinese) || value,
        value
      };
    })
    .filter((item): item is { label: string; value: NzSafeAny } => !!item);
}
