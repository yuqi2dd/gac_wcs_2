import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getCaseFlagTab } from '@/features/tab-page/caseFlag/api';
import type {
  CaseFlagAddressSection,
  CaseFlagItem,
  CaseFlagTabDto,
} from '@/features/tab-page/caseFlag/types';
import { Empty, Skeleton } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  section: css`
    border: 1px solid ${token.colorBorderSecondary};
    border-radius: 6px;
    overflow: hidden;
    background: ${token.colorBgContainer};
  `,
  sectionTitle: css`
    padding: 10px 12px;
    font-weight: 600;
    background: ${token.colorFillAlter};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  table: css`
    width: 100%;
    border-collapse: collapse;

    th,
    td {
      border: 1px solid ${token.colorBorderSecondary};
      padding: 8px 10px;
      vertical-align: top;
    }

    th {
      background: ${token.colorFillQuaternary};
      color: ${token.colorTextSecondary};
      font-weight: 500;
      text-align: left;
    }
  `,
  mortageHighlight: css`
    display: inline-block;
    padding: 0 6px;
    background: #ff4d4f;
    color: #fff;
    font-weight: 600;
  `,
}));

const EMPTY_TEXT = '无';
const WAITING_LITIGATION_TEXT = '等待回传';
const MISSING_CASE_ID_TEXT =
  '当前任务缺少案件ID，无法加载案件标识。';
const ADDRESS_SECTION_TITLE = '地址类标识';
const HOME_ADDRESS_TITLE = '家庭地址';
const UNIT_ADDRESS_TITLE = '单位地址';
const PARTY_LABEL = '当事人';
const COBORROWER_LABEL = '共同借款人';
const GUARANTOR_LABEL = '担保人';
const CASE_FLAG_TITLE = '案件标识';

const Section: React.FC<{ title: string; children: React.ReactNode }> = ({
  title,
  children,
}) => {
  const { styles } = useStyles();
  return (
    <section className={styles.section}>
      <div className={styles.sectionTitle}>{title}</div>
      {children}
    </section>
  );
};

const AddressTable: React.FC<{
  title: string;
  data?: CaseFlagAddressSection | null;
}> = ({ title, data }) => {
  const { styles } = useStyles();
  return (
    <Section title={title}>
      <table className={styles.table}>
        <thead>
          <tr>
            <th>{PARTY_LABEL}</th>
            <th>{COBORROWER_LABEL}</th>
            <th>{GUARANTOR_LABEL}</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td>{displayDefault(data?.borrower)}</td>
            <td>{displayDefault(data?.coborrower)}</td>
            <td>{displayDefault(data?.guarantor)}</td>
          </tr>
        </tbody>
      </table>
    </Section>
  );
};

const displayDefault = (value?: string | null) => (value ? value : EMPTY_TEXT);

const displayLitigaFlag = (value?: string | null) => {
  if (value === 'W') {
    return WAITING_LITIGATION_TEXT;
  }
  if (value === 'Y') {
    return 'Y';
  }
  return '';
};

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

  const caseFlagItems = useMemo<CaseFlagItem[]>(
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
      { label: '诉讼标识', value: data?.litigaFlag, blankWhenEmpty: true },
      { label: '免抵押标识', value: data?.mortageFlag, highlight: data?.mortageFlag === 'Y' },
    ],
    [data],
  );

  if (!detail.caseId) {
    return <Empty description={t(MISSING_CASE_ID_TEXT)} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  return (
    <div className={styles.root}>
      <Section title={ADDRESS_SECTION_TITLE}>
        <AddressTable title={HOME_ADDRESS_TITLE} data={data?.homeAddress} />
        <AddressTable title={UNIT_ADDRESS_TITLE} data={data?.unitAddress} />
      </Section>

      <Section title={CASE_FLAG_TITLE}>
        <table className={styles.table}>
          <tbody>
            <tr>
              <th>{caseFlagItems[0].label}</th>
              <td>{displayDefault(caseFlagItems[0].value)}</td>
              <th>{caseFlagItems[1].label}</th>
              <td>{displayDefault(caseFlagItems[1].value)}</td>
              <th>{caseFlagItems[2].label}</th>
              <td>{displayDefault(caseFlagItems[2].value)}</td>
              <th>{caseFlagItems[3].label}</th>
              <td>{displayDefault(caseFlagItems[3].value)}</td>
            </tr>
            <tr>
              <th>{caseFlagItems[4].label}</th>
              <td>{displayDefault(caseFlagItems[4].value)}</td>
              <th>{caseFlagItems[5].label}</th>
              <td>{displayDefault(caseFlagItems[5].value)}</td>
              <th>{caseFlagItems[6].label}</th>
              <td>{displayDefault(caseFlagItems[6].value)}</td>
              <th>{caseFlagItems[7].label}</th>
              <td>{displayDefault(caseFlagItems[7].value)}</td>
            </tr>
            <tr>
              <th>{caseFlagItems[8].label}</th>
              <td>{displayDefault(caseFlagItems[8].value)}</td>
              <th>{caseFlagItems[9].label}</th>
              <td>{displayDefault(caseFlagItems[9].value)}</td>
              <th>{caseFlagItems[10].label}</th>
              <td>{displayDefault(caseFlagItems[10].value)}</td>
              <th>{caseFlagItems[11].label}</th>
              <td>{displayLitigaFlag(caseFlagItems[11].value)}</td>
            </tr>
            <tr>
              <th>{caseFlagItems[12].label}</th>
              <td>
                {caseFlagItems[12].highlight && caseFlagItems[12].value === 'Y' ? (
                  <span className={styles.mortageHighlight}>Y</span>
                ) : (
                  displayDefault(caseFlagItems[12].value)
                )}
              </td>
              <th />
              <td />
              <th />
              <td />
              <th />
              <td />
            </tr>
          </tbody>
        </table>
      </Section>
    </div>
  );
};

export default CaseFlagTab;
