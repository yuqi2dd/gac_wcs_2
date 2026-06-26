/** 枚举 code → i18n key（中文作 key，见 locales/index.ts 英文映射） */
export const ROLE_LABEL_KEYS: Record<string, string> = {
  A: '主申',
  B: '共申',
  C: '担保人',
  R: '其他',
};

export const VALID_LABEL_KEYS: Record<string, string> = {
  Y: '有效',
  N: '无效',
  F: '不确定',
};

export const OUTSOC_VALID_LABEL_KEYS: Record<string, string> = {
  'OSTP-Y': '修复电话有效',
  'OSTP-N': '修复电话无效',
  'OSTP-F': '修复电话不确定',
  'OSTA-Y': '修复地址有效',
  'OSTA-N': '修复地址无效',
  'OSTA-F': '修复地址不确定',
};

export const REPAIR_STATUS_VALUES = ['A', 'B', 'C', 'D', 'E'] as const;

export const REPAIR_STATUS_LABEL_KEYS: Record<string, string> = {
  A: '一次修复成功',
  B: '一次修复失败',
  C: '二次修复成功',
  D: '二次修复失败',
  E: '外包修复',
};

export const SECURITY_TYPE_LABEL_KEYS: Record<string, string> = {
  AA: '行政区域',
  SS: '社保',
  AF: '公积金',
};

export const toLabelMap = (
  keys: Record<string, string>,
  t: (key: string) => string,
) =>
  Object.fromEntries(
    Object.entries(keys).map(([code, labelKey]) => [code, t(labelKey)]),
  );

export const toSelectOptions = (
  keys: Record<string, string>,
  t: (key: string) => string,
) =>
  Object.entries(keys).map(([value, labelKey]) => ({
    value,
    label: t(labelKey),
  }));
