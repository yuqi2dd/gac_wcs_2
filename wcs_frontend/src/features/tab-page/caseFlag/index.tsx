import { FieldGrid, type TabPageField } from '@/components/FieldGrid';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getCaseFlagTab } from '@/features/tab-page/caseFlag/api';
import type { CaseFlagAddressSection, CaseFlagTabDto } from '@/features/tab-page/caseFlag/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { Card, Empty, Skeleton, Tag } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const toAddressFields = (
  section: CaseFlagAddressSection | null | undefined,
): TabPageField[] => [
  {
    label: '当事人',
    value: section?.borrower,
  },
  {
    label: '共同借款人',
    value: section?.coborrower,
  },
  {
    label: '担保人',
    value: section?.guarantor,
  },
];

const CaseFlagTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const [data, setData] = useState<CaseFlagTabDto>();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!detail.caseId) {
      return;
    }
    setLoading(true);
    getCaseFlagTab(detail.caseId, detail.taskId, detail.taskCategoryId)
      .then(setData)
      .finally(() => setLoading(false));
  }, [detail.caseId, detail.taskCategoryId, detail.taskId]);

  const renderLitigaValue = (value?: string | null) => {
    if (!value || value === 'N') {
      return '';
    }
    if (value === 'W') {
      return t('等待回传');
    }
    if (value === 'Y') {
      return 'Y';
    }
    return value;
  };

  const homeAddressFields = useMemo(
    () => toAddressFields(data?.homeAddress),
    [data?.homeAddress],
  );
  const unitAddressFields = useMemo(
    () => toAddressFields(data?.unitAddress),
    [data?.unitAddress],
  );

  const caseFlagFields = useMemo<TabPageField[]>(
    () => [
      { label: '欺诈标识', value: data?.fraudCode },
      { label: '敏感客户群标识', value: data?.clientGroupCode },
      { label: '代购人情况标识', value: data?.strawBuyer },
      { label: '实地催收情况标识', value: data?.fieldFlag },
      { label: '车辆情况标识', value: data?.vehicleFlag },
      { label: '催收员定位', value: data?.gpsFlag },
      { label: '停催标识', value: data?.collectionPauseFlag },
      { label: '是否已签署变更管辖权协议', value: data?.signJurisdictionFlag },
      { label: '核销后不再追偿标识', value: data?.ncaWriteoffFlag },
      { label: '手工风险标识', value: data?.manualRiskFlag },
      { label: '是否已失联', value: data?.lostContactFlag },
      { label: '诉讼标识', value: renderLitigaValue(data?.litigaFlag) || '-' },
      {
        label: '免抵押标识',
        value: data?.mortageFlag === 'Y' ? <Tag color="error">Y</Tag> : data?.mortageFlag,
      },
    ],
    [data, t],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载案件标识。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  return (
    <div className={styles.root}>
      <Card title={t('家庭地址标识')} size="small">
        <FieldGrid fields={homeAddressFields} />
      </Card>
      <Card title={t('单位地址标识')} size="small">
        <FieldGrid fields={unitAddressFields} />
      </Card>

      <Card title={t('案件标识')} size="small">
        <FieldGrid fields={caseFlagFields} />
      </Card>
    </div>
  );
};

export default CaseFlagTab;
