import {
  Button,
  Empty,
  Skeleton,
  Space,
  Table,
  Tooltip,
  Typography,
} from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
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
import { TabPageSection } from '@/features/tab-page/components/TabPageSection';
import { useTabPageStyles } from '@/features/tab-page/styles';

const { Text } = Typography;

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

const FieldGrid: React.FC<{ fields: CaseInfoLabelValue[] }> = ({ fields }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  return (
    <div className={styles.grid}>
      {fields.map((field, index) => (
        <div className={styles.cell} key={`${field.label}-${index}`}>
          <div className={styles.label}>{t(field.label)}</div>
          <div
            className={`${styles.value} ${field.highlight ? styles.valueHighlight : ''}`}
          >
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

const CaseInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({
  detail,
}) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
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
      <TabPageSection
        title={t('客户联系信息')}
        toolbar={renderDisabledActions(disabledActions)}
      >
        <FieldGrid fields={headerFields} />
        <Table<CaseInfoContactGroup>
          size="small"
          rowKey={(record, index) =>
            `${record.role}-${record.customerName}-${index}`
          }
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
                      {item.contactType || '-'}:{' '}
                      {maskValue(item.value, item.sensitiveType)}
                      {item.memo ? ` (${item.memo})` : ''}
                    </Text>
                  ))}
                </Space>
              ),
            },
          ]}
        />
      </TabPageSection>

      <TabPageSection title={t('客户信息')}>
        <Table<CaseInfoCustomer>
          size="small"
          rowKey={(record, index) =>
            `${record.customerName}-${record.idNo}-${index}`
          }
          pagination={false}
          dataSource={data?.customers ?? []}
          columns={[
            {
              title: t('客户姓名'),
              dataIndex: 'customerName',
              render: (value) => maskValue(value as string, 'name'),
            },
            { title: t('证件类型'), dataIndex: 'idType' },
            {
              title: t('证件号码'),
              dataIndex: 'idNo',
              render: (value) => maskValue(value as string, 'idCard'),
            },
            { title: t('职业'), dataIndex: 'occupation', ellipsis: true },
            { title: t('单位'), dataIndex: 'unit', ellipsis: true },
            { title: t('五级分类'), dataIndex: 'fiveLevel' },
          ]}
        />
      </TabPageSection>

      <TabPageSection title={t('其他联系电话')}>
        <Table<CaseInfoOtherPhone>
          size="small"
          rowKey={(record, index) =>
            `${record.role}-${record.name}-${record.phoneNo}-${index}`
          }
          pagination={false}
          dataSource={data?.otherPhones ?? []}
          columns={[
            { title: `${t('角色')}/${t('关系')}`, dataIndex: 'role' },
            {
              title: t('名称'),
              dataIndex: 'name',
              render: (value) => maskValue(value as string, 'name'),
            },
            { title: t('电话类型'), dataIndex: 'phoneType' },
            { title: t('区号'), dataIndex: 'areaNo' },
            {
              title: t('电话号码'),
              dataIndex: 'phoneNo',
              render: (value) => maskValue(value as string, 'phone'),
            },
          ]}
        />
      </TabPageSection>

      <TabPageSection title={t('逾期信息')}>
        <FieldGrid fields={data?.overdueInfo ?? []} />
      </TabPageSection>

      <TabPageSection title={t('代购信息')}>
        <FieldGrid fields={data?.strawBuyerInfo ?? []} />
      </TabPageSection>

      <TabPageSection title={t('合同信息')}>
        <FieldGrid fields={data?.contractInfo ?? []} />
      </TabPageSection>

      <TabPageSection title={t('资产信息')}>
        <FieldGrid fields={data?.assetInfo ?? []} />
      </TabPageSection>

      <TabPageSection title={t('银行账号')}>
        <Table<CaseInfoBankAccount>
          size="small"
          rowKey={(record, index) => `${record.accountNo}-${index}`}
          pagination={false}
          dataSource={data?.bankAccounts ?? []}
          columns={[
            {
              title: t('客户姓名'),
              dataIndex: 'customerName',
              render: (value) => maskValue(value as string, 'name'),
            },
            { title: t('银行账号'), dataIndex: 'accountNo' },
            { title: t('银行名称'), dataIndex: 'bankName' },
            { title: t('支行名称'), dataIndex: 'branchName' },
          ]}
        />
      </TabPageSection>

      <TabPageSection title={t('并行任务')}>
        <Table<CaseInfoParallelTask>
          size="small"
          rowKey={(record, index) =>
            `${record.taskCategoryName}-${record.userId}-${index}`
          }
          pagination={false}
          dataSource={data?.parallelTasks ?? []}
          locale={{ emptyText: t('不存在并行任务') }}
          columns={[
            { title: t('任务队列名称'), dataIndex: 'taskCategoryName' },
            { title: t('岗位名称'), dataIndex: 'positionName' },
            { title: t('用户ID'), dataIndex: 'userId' },
          ]}
        />
      </TabPageSection>

      <TabPageSection title={t('话术模板')}>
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
      </TabPageSection>
    </div>
  );
};

export default CaseInfoTab;
