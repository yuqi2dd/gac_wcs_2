import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  OUTSOC_VALID_LABEL_KEYS,
  REPAIR_STATUS_LABEL_KEYS,
  REPAIR_STATUS_VALUES,
  ROLE_LABEL_KEYS,
  SECURITY_TYPE_LABEL_KEYS,
  VALID_LABEL_KEYS,
} from '@/features/tab-page/infoRepair/constants';

const toLabelMap = (keys: Record<string, string>, t: (key: string) => string) =>
  Object.fromEntries(
    Object.entries(keys).map(([code, labelKey]) => [code, t(labelKey)]),
  );

const toOptions = (keys: Record<string, string>, t: (key: string) => string) =>
  Object.entries(keys).map(([value, labelKey]) => ({
    value,
    label: t(labelKey),
  }));

/** 信息修复页签枚举 label / Select options（经 i18n 翻译） */
export function useInfoRepairLabels() {
  const { t } = useTranslation();

  return useMemo(
    () => ({
      roleLabels: toLabelMap(ROLE_LABEL_KEYS, t),
      validLabels: toLabelMap(VALID_LABEL_KEYS, t),
      outsocValidLabels: toLabelMap(OUTSOC_VALID_LABEL_KEYS, t),
      securityTypeLabels: toLabelMap(SECURITY_TYPE_LABEL_KEYS, t),
      roleOptions: toOptions(ROLE_LABEL_KEYS, t),
      validOptions: toOptions(VALID_LABEL_KEYS, t),
      outsocValidOptions: toOptions(OUTSOC_VALID_LABEL_KEYS, t),
      repairStatusOptions: REPAIR_STATUS_VALUES.map((value) => ({
        value,
        label: t(REPAIR_STATUS_LABEL_KEYS[value]),
      })),
    }),
    [t],
  );
}
