import React from 'react';
import { useTabPageStyles } from '@/features/tab-page/styles';

type TabPageSectionProps = {
  title: React.ReactNode;
  actions?: React.ReactNode;
  toolbar?: React.ReactNode;
  children?: React.ReactNode;
};

/** caseInfo 风格区块：带标题栏的 bordered section */
export const TabPageSection: React.FC<TabPageSectionProps> = ({
  title,
  actions,
  toolbar,
  children,
}) => {
  const { styles } = useTabPageStyles();

  return (
    <section className={styles.section}>
      <div className={styles.sectionTitle}>
        <span>{title}</span>
        {actions ? (
          <div className={styles.sectionActions}>{actions}</div>
        ) : null}
      </div>
      {toolbar ? <div className={styles.sectionToolbar}>{toolbar}</div> : null}
      <div className={styles.sectionBody}>{children}</div>
    </section>
  );
};
