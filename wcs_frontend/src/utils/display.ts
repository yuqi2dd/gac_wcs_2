/** 空值占位展示，默认 `-` */
export const displayText = (value?: string | null, emptyText = '-'): string => {
  if (value === null || value === undefined || value === '') {
    return emptyText;
  }
  return value;
};

/** 枚举 code → 文案映射，未命中时回退原值 */
export const displayCodeLabel = (
  value?: string | null,
  labels?: Record<string, string>,
  emptyText = '-',
): string => {
  if (!value) {
    return emptyText;
  }
  return labels?.[value] ?? value;
};
