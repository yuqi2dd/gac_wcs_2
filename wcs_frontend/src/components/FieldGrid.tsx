import React from 'react';
import { useTranslation } from 'react-i18next';
import { useTabPageStyles } from '@/features/tab-page/styles';

export type TabPageField = {
  label: string;
  value?: React.ReactNode;
  span?: number;
};

type FieldGridProps = {
  fields: TabPageField[];
};

/** 5 列等宽字段网格，多区块复用同一套样式时列宽自然对齐 */
export const FieldGrid: React.FC<FieldGridProps> = ({ fields }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();

  return (
    <div className={styles.grid}>
      {fields.map((field) => (
        <div
          className={styles.cell}
          key={field.label}
          style={
            field.span && field.span > 1
              ? { gridColumn: `span ${field.span}` }
              : undefined
          }
        >
          <div className={styles.label}>{t(field.label)}</div>
          <div className={styles.value}>{field.value ?? '-'}</div>
        </div>
      ))}
    </div>
  );
};
