import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getCaseInfoTab } from '@/features/tab-page/caseInfo/api';
import type {
  CaseInfoBankAccount,
  CaseInfoContactGroup,
  CaseInfoCustomer,
  CaseInfoDisabledAction,
  CaseInfoLabelValue,
  CaseInfoOtherPhone,
  CaseInfoParallelTask,
  CaseInfoScriptTemplate,
  CaseInfoTabDto,
} from '@/features/tab-page/caseInfo/types';
import { Button, Empty, Skeleton, Space, Table, Tooltip, Typography } from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const { Text } = Typography;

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
  grid: css`
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    border-top: 1px solid ${token.colorBorderSecondary};

    @media (max-width: 1200px) {
      grid-template-columns: repeat(3, minmax(0, 1fr));
    }

    @media (max-width: 720px) {
      grid-template-columns: 1fr;
    }
  `,
  cell: css`
    min-width: 0;
    display: grid;
    grid-template-columns: 132px minmax(0, 1fr);
    border-right: 1px solid ${token.colorBorderSecondary};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  label: css`
    padding: 8px 10px;
    background: ${token.colorFillQuaternary};
    color: ${token.colorTextSecondary};
  `,
  value: css`
    min-width: 0;
    padding: 8px 10px;
    word-break: break-word;
  `,
  valueHighlight: css`
    background: #ffdddd;
    color: #a61d24;
    font-weight: 600;
  `,
  actions: css`
    padding: 10px 12px;
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
}));

const maskValue = (value?: string | null, sensitiveType?: string | null) => {
  if (!value) {
    return '-';
  }
  if (!sensitiveType) {
    return value;
  }
  if (value.length <= 4) {
    return '*'.repeat(value.length);
  }
  if (sensitiveType === 'name') {
    return `${value.slice(0, 1)}${'*'.repeat(Math.max(value.length - 1, 1))}`;
  }
  return `${value.slice(0, 3)}${'*'.repeat(Math.max(value.length - 6, 3))}${value.slice(-3)}`;
};

const Section: React.FC<{
  title: string;
  children: React.ReactNode;
}> = ({ title, children }) => {
  const { styles } = useStyles();
  return (
    <section className={styles.section}>
      <div className={styles.sectionTitle}>{title}</div>
      {children}
    </section>
  );
};

const FieldGrid: React.FC<{ fields: CaseInfoLabelValue[] }> = ({ fields }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  return (
    <div className={styles.grid}>
      {fields.map((field, index) => (
        <div className={styles.cell} key={`${field.label}-${index}`}>
          <div className={styles.label}>{t(field.label)}</div>
          <div className={`${styles.value} ${field.highlight ? styles.valueHighlight : ''}`}>
            {maskValue(field.value, field.sensitiveType)}
          </div>
        </div>
      ))}
    </div>
  );
};

const renderDisabledActions = (actions: CaseInfoDisabledAction[]) => {
  if (!actions.length) {
    return null;
  }
  return (
    <Space wrap>
      {actions.map((action) => (
        <Tooltip title={action.reason || '暂未迁移'} key={action.action}>
          <Button size="small" disabled>
            {action.label}
          </Button>
        </Tooltip>
      ))}
    </Space>
  );
};

const CaseInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const [data, setData] = useState<CaseInfoTabDto>();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!detail.caseId) {
      return;
    }
    setLoading(true);
    getCaseInfoTab(detail.caseId, detail.taskId, detail.taskCategoryId)
      .then(setData)
      .finally(() => setLoading(false));
  }, [detail.caseId, detail.taskCategoryId, detail.taskId]);

  // 字段顺序按旧 ViewCollectionInfo.jsp 顶部汇总区和 workbench_strings_zh.properties 保持。
  const headerFields = useMemo<CaseInfoLabelValue[]>(
    () => [
      { label: '合同号', value: data?.header?.contractNo, highlight: false },
      { label: '申请号', value: data?.header?.applicationNo, highlight: false },
      { label: '产品组', value: data?.header?.productGroup, highlight: false },
      { label: '联合贷', value: data?.header?.jointLoanFlag, highlight: false },
      { label: '合作银行', value: data?.header?.partnerBank, highlight: false },
    ],
    [data],
  );

  if (!detail.caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载案件信息。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  const disabledActions = data?.disabledActions ?? [];

  return (
    <div className={styles.root}>
      <Section title={t('客户联系信息')}>
        <div className={styles.actions}>{renderDisabledActions(disabledActions)}</div>
        <FieldGrid fields={headerFields} />
        <Table<CaseInfoContactGroup>
          size="small"
          rowKey={(record, index) => `${record.role}-${record.customerName}-${index}`}
          pagination={false}
          dataSource={data?.contactGroups ?? []}
          columns={[
            { title: t('角色'), dataIndex: 'role', width: 120 },
            {
              title: t('客户姓名'),
              dataIndex: 'customerName',
              width: 160,
              render: (value) => maskValue(value as string, 'name'),
            },
            { title: t('性别'), dataIndex: 'gender', width: 80 },
            {
              title: t('联系信息'),
              render: (_, record) => (
                <Space direction="vertical" size={2}>
                  {(record.contacts ?? []).map((item, index) => (
                    <Text key={`${item.kind}-${item.value}-${index}`}>
                      {item.contactType || '-'}: {maskValue(item.value, item.sensitiveType)}
                      {item.memo ? ` (${item.memo})` : ''}
                    </Text>
                  ))}
                </Space>
              ),
            },
          ]}
        />
      </Section>

      <Section title={t('客户信息')}>
        <Table<CaseInfoCustomer>
          size="small"
          rowKey={(record, index) => `${record.customerName}-${record.idNo}-${index}`}
          pagination={false}
          dataSource={data?.customers ?? []}
          columns={[
            { title: t('客户姓名'), dataIndex: 'customerName', render: (value) => maskValue(value as string, 'name') },
            { title: t('证件类型'), dataIndex: 'idType' },
            { title: t('证件号码'), dataIndex: 'idNo', render: (value) => maskValue(value as string, 'idCard') },
            { title: t('职业'), dataIndex: 'occupation', ellipsis: true },
            { title: t('单位'), dataIndex: 'unit', ellipsis: true },
            { title: t('五级分类'), dataIndex: 'fiveLevel' },
          ]}
        />
      </Section>

      <Section title={`${t('其他')} ${t('联系电话')}`}>
        <Table<CaseInfoOtherPhone>
          size="small"
          rowKey={(record, index) => `${record.role}-${record.name}-${record.phoneNo}-${index}`}
          pagination={false}
          dataSource={data?.otherPhones ?? []}
          columns={[
            { title: `${t('角色')}/${t('关系')}`, dataIndex: 'role' },
            { title: t('名称'), dataIndex: 'name', render: (value) => maskValue(value as string, 'name') },
            { title: t('电话类型'), dataIndex: 'phoneType' },
            { title: t('区号'), dataIndex: 'areaNo' },
            { title: t('电话号码'), dataIndex: 'phoneNo', render: (value) => maskValue(value as string, 'phone') },
          ]}
        />
      </Section>

      <Section title={t('逾期信息')}>
        <FieldGrid fields={data?.overdueInfo ?? []} />
      </Section>

      <Section title={t('代购信息')}>
        <FieldGrid fields={data?.strawBuyerInfo ?? []} />
      </Section>

      <Section title={t('合同信息')}>
        <FieldGrid fields={data?.contractInfo ?? []} />
      </Section>

      <Section title={t('资产信息')}>
        <FieldGrid fields={data?.assetInfo ?? []} />
      </Section>

      <Section title={t('银行账号')}>
        <Table<CaseInfoBankAccount>
          size="small"
          rowKey={(record, index) => `${record.accountNo}-${index}`}
          pagination={false}
          dataSource={data?.bankAccounts ?? []}
          columns={[
            { title: t('客户姓名'), dataIndex: 'customerName', render: (value) => maskValue(value as string, 'name') },
            { title: t('银行账号'), dataIndex: 'accountNo' },
            { title: t('银行名称'), dataIndex: 'bankName' },
            { title: t('支行名称'), dataIndex: 'branchName' },
          ]}
        />
      </Section>

      <Section title={t('并行任务')}>
        <Table<CaseInfoParallelTask>
          size="small"
          rowKey={(record, index) => `${record.taskCategoryName}-${record.userId}-${index}`}
          pagination={false}
          dataSource={data?.parallelTasks ?? []}
          locale={{ emptyText: t('不存在并行任务') }}
          columns={[
            { title: t('任务队列名称'), dataIndex: 'taskCategoryName' },
            { title: t('岗位名称'), dataIndex: 'positionName' },
            { title: t('用户ID'), dataIndex: 'userId' },
          ]}
        />
      </Section>

      <Section title={t('话术模板')}>
        <Table<CaseInfoScriptTemplate>
          size="small"
          rowKey={(record, index) => `${record.templateName}-${index}`}
          pagination={false}
          dataSource={data?.scripts ?? []}
          columns={[
            { title: t('话术模板'), dataIndex: 'templateName', width: 220 },
            { title: t('话术内容'), dataIndex: 'content' },
          ]}
        />
      </Section>
    </div>
  );
};

export default CaseInfoTab;
