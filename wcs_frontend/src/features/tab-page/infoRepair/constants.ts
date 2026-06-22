export const ROLE_LABELS: Record<string, string> = {
  A: '主申',
  B: '共申',
  C: '担保人',
  R: '其他',
};

export const VALID_LABELS: Record<string, string> = {
  Y: '有效',
  N: '无效',
  F: '不确定',
};

export const OUTSOC_VALID_LABELS: Record<string, string> = {
  'OSTP-Y': '修复电话有效',
  'OSTP-N': '修复电话无效',
  'OSTP-F': '修复电话不确定',
  'OSTA-Y': '修复地址有效',
  'OSTA-N': '修复地址无效',
  'OSTA-F': '修复地址不确定',
};

export const REPAIR_STATUS_OPTIONS = [
  { value: 'A', label: '一次修复成功' },
  { value: 'B', label: '一次修复失败' },
  { value: 'C', label: '二次修复成功' },
  { value: 'D', label: '二次修复失败' },
  { value: 'E', label: '外包修复' },
];

export const SECURITY_TYPE_LABELS: Record<string, string> = {
  AA: '行政区域',
  SS: '社保',
  AF: '公积金',
};

export const ROLE_OPTIONS = Object.entries(ROLE_LABELS).map(([value, label]) => ({
  value,
  label,
}));

export const VALID_OPTIONS = Object.entries(VALID_LABELS).map(([value, label]) => ({
  value,
  label,
}));

export const OUTSOC_VALID_OPTIONS = Object.entries(OUTSOC_VALID_LABELS).map(
  ([value, label]) => ({
    value,
    label,
  }),
);
