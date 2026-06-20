import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getCaseFlagTab } from '@/features/tab-page/caseFlag/api';
import type {
  CaseFlagAddressSection,
  CaseFlagTabDto,
} from '@/features/tab-page/caseFlag/types';
import {
  ProDescriptions,
  type ProDescriptionsItemProps,
} from '@ant-design/pro-components';
import { Empty, Skeleton } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type AddressRecord = {
  party?: string | null;
  coborrower?: string | null;
  guarantor?: string | null;
};

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  section: css`
    display: flex;
    flex-direction: column;
    gap: 12px;
  `,
  title: css`
    font-size: 15px;
    font-weight: 600;
    color: ${token.colorTextHeading};
  `,
  subtitle: css`
    font-size: 14px;
    font-weight: 600;
    color: ${token.colorText};
  `,
  highlight: css`
    display: inline-block;
    padding: 0 6px;
    background: #ff4d4f;
    color: #fff;
    font-weight: 600;
    border-radius: 4px;
  `,
}));

const toAddressRecord = (section?: CaseFlagAddressSection | null): AddressRecord => ({
  party: section?.borrower,
  coborrower: section?.coborrower,
  guarantor: section?.guarantor,
});

const CaseFlagTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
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

  const renderValue = (value?: string | null) => value || t('无');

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

  const homeAddress = useMemo(() => toAddressRecord(data?.homeAddress), [data?.homeAddress]);
  const unitAddress = useMemo(() => toAddressRecord(data?.unitAddress), [data?.unitAddress]);

  const addressColumns = useMemo<ProDescriptionsItemProps<AddressRecord>[]>(
    () => [
      {
        title: t('当事人'),
        dataIndex: 'party',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('共同借款人'),
        dataIndex: 'coborrower',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('担保人'),
        dataIndex: 'guarantor',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
    ],
    [t],
  );

  const caseFlagColumns = useMemo<ProDescriptionsItemProps<CaseFlagTabDto>[]>(
    () => [
      {
        title: t('欺诈标识'),
        dataIndex: 'fraudCode',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('敏感客户群标识'),
        dataIndex: 'clientGroupCode',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('代购人情况标识'),
        dataIndex: 'strawBuyer',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('实地催收情况标识'),
        dataIndex: 'fieldFlag',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('车辆情况标识'),
        dataIndex: 'vehicleFlag',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('催收员定位'),
        dataIndex: 'gpsFlag',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('停催标识'),
        dataIndex: 'collectionPauseFlag',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('是否已签署变更管辖权协议'),
        dataIndex: 'signJurisdictionFlag',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('核销后不再追偿标识'),
        dataIndex: 'ncaWriteoffFlag',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('手工风险标识'),
        dataIndex: 'manualRiskFlag',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('是否已失联'),
        dataIndex: 'lostContactFlag',
        renderText: (value) => renderValue(value as string | null | undefined),
      },
      {
        title: t('诉讼标识'),
        dataIndex: 'litigaFlag',
        renderText: (value) => renderLitigaValue(value as string | null | undefined),
      },
      {
        title: t('免抵押标识'),
        dataIndex: 'mortageFlag',
        render: (_, record) =>
          record?.mortageFlag === 'Y' ? (
            <span className={styles.highlight}>Y</span>
          ) : (
            renderValue(record?.mortageFlag)
          ),
      },
    ],
    [styles.highlight, t],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载案件标识。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  return (
    <div className={styles.root}>
      <div className={styles.section}>
        <div className={styles.title}>{t('地址类标识')}</div>

        <div className={styles.subtitle}>{t('家庭地址')}</div>
        <ProDescriptions<AddressRecord>
          column={3}
          bordered
          size="small"
          columns={addressColumns}
          dataSource={homeAddress}
        />

        <div className={styles.subtitle}>{t('单位地址')}</div>
        <ProDescriptions<AddressRecord>
          column={3}
          bordered
          size="small"
          columns={addressColumns}
          dataSource={unitAddress}
        />
      </div>

      <div className={styles.section}>
        <div className={styles.title}>{t('案件标识')}</div>
        <ProDescriptions<CaseFlagTabDto>
          column={5}
          bordered
          size="small"
          columns={caseFlagColumns}
          dataSource={data}
          emptyText={t('无')}
        />
      </div>
    </div>
  );
};

export default CaseFlagTab;
