import { type ProColumns, ProTable } from '@ant-design/pro-components';
import { Button, Card } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';
import { useTabPageStyles } from '@/features/tab-page/styles';

type RecordTableSectionProps<T extends { id: string }> = {
  title: string;
  expanded: boolean;
  onToggle: () => void;
  onAdd: () => void;
  columns: ProColumns<T>[];
  dataSource: T[];
  locale: { emptyText: string };
};

/** 电话/地址/外包栏共用的折叠表格区块 */
export function RecordTableSection<T extends { id: string }>({
  title,
  expanded,
  onToggle,
  onAdd,
  columns,
  dataSource,
  locale,
}: RecordTableSectionProps<T>) {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();

  return (
    <Card>
      <div className={styles.sectionHeader}>
        <span>{title}</span>
        <div className={styles.sectionActions}>
          <Button type="primary" onClick={onAdd}>
            {t('添加')}
          </Button>
          <Button type="link" onClick={onToggle}>
            {expanded ? t('收起') : t('展开')}
          </Button>
        </div>
      </div>
      {expanded ? (
        <ProTable<T>
          rowKey="id"
          search={false}
          options={false}
          pagination={false}
          size="small"
          locale={locale}
          columns={columns}
          dataSource={dataSource}
        />
      ) : null}
    </Card>
  );
}
