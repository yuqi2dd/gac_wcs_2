import { type ProColumns, ProTable } from '@ant-design/pro-components';
import { FieldGrid, type TabPageField } from '@/components/FieldGrid';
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
import { useTabPageStyles } from '@/features/tab-page/styles';
import { Button, Card, Empty, Skeleton, Space, Tooltip, Typography } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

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

const toGridFields = (
  fields: CaseInfoLabelValue[],
  valueHighlightClass?: string,
): TabPageField[] =>
  fields.map((field) => ({
    label: field.label,
    value: field.highlight ? (
      <span className={valueHighlightClass}>{maskValue(field.value, field.sensitiveType)}</span>
    ) : (
      maskValue(field.value, field.sensitiveType)
    ),
  }));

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

  const headerFields = useMemo(
    () =>
      toGridFields(
        [
          { label: '合同号', value: data?.header?.contractNo, highlight: false },
          { label: '申请号', value: data?.header?.applicationNo, highlight: false },
          { label: '产品组', value: data?.header?.productGroup, highlight: false },
          { label: '联合贷', value: data?.header?.jointLoanFlag, highlight: false },
          { label: '合作银行', value: data?.header?.partnerBank, highlight: false },
        ],
        styles.valueHighlight,
      ),
    [data?.header, styles.valueHighlight],
  );

  const contactGroupColumns = useMemo<ProColumns<CaseInfoContactGroup>[]>(
    () => [
      { title: t('角色'), dataIndex: 'role', width: 120 },
      {
        title: t('客户姓名'),
        dataIndex: 'customerName',
        width: 160,
        render: (dom) => maskValue(dom as string, 'name'),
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
    ],
    [t],
  );

  const customerColumns = useMemo<ProColumns<CaseInfoCustomer>[]>(
    () => [
      {
        title: t('客户姓名'),
        dataIndex: 'customerName',
        render: (dom) => maskValue(dom as string, 'name'),
      },
      { title: t('证件类型'), dataIndex: 'idType' },
      {
        title: t('证件号码'),
        dataIndex: 'idNo',
        render: (dom) => maskValue(dom as string, 'idCard'),
      },
      { title: t('职业'), dataIndex: 'occupation', ellipsis: true },
      { title: t('单位'), dataIndex: 'unit', ellipsis: true },
      { title: t('五级分类'), dataIndex: 'fiveLevel' },
    ],
    [t],
  );

  const otherPhoneColumns = useMemo<ProColumns<CaseInfoOtherPhone>[]>(
    () => [
      { title: `${t('角色')}/${t('关系')}`, dataIndex: 'role' },
      {
        title: t('名称'),
        dataIndex: 'name',
        render: (dom) => maskValue(dom as string, 'name'),
      },
      { title: t('电话类型'), dataIndex: 'phoneType' },
      { title: t('区号'), dataIndex: 'areaNo' },
      {
        title: t('电话号码'),
        dataIndex: 'phoneNo',
        render: (dom) => maskValue(dom as string, 'phone'),
      },
    ],
    [t],
  );

  const bankAccountColumns = useMemo<ProColumns<CaseInfoBankAccount>[]>(
    () => [
      {
        title: t('客户姓名'),
        dataIndex: 'customerName',
        render: (dom) => maskValue(dom as string, 'name'),
      },
      { title: t('银行账号'), dataIndex: 'accountNo' },
      { title: t('银行名称'), dataIndex: 'bankName' },
      { title: t('支行名称'), dataIndex: 'branchName' },
    ],
    [t],
  );

  const parallelTaskColumns = useMemo<ProColumns<CaseInfoParallelTask>[]>(
    () => [
      { title: t('任务队列名称'), dataIndex: 'taskCategoryName' },
      { title: t('岗位名称'), dataIndex: 'positionName' },
      { title: t('用户ID'), dataIndex: 'userId' },
    ],
    [t],
  );

  const scriptColumns = useMemo<ProColumns<CaseInfoScriptTemplate>[]>(
    () => [
      { title: t('话术模板'), dataIndex: 'templateName', width: 220 },
      { title: t('话术内容'), dataIndex: 'content' },
    ],
    [t],
  );

  const overdueFields = useMemo(
    () => toGridFields(data?.overdueInfo ?? [], styles.valueHighlight),
    [data?.overdueInfo, styles.valueHighlight],
  );

  const strawBuyerFields = useMemo(
    () => toGridFields(data?.strawBuyerInfo ?? [], styles.valueHighlight),
    [data?.strawBuyerInfo, styles.valueHighlight],
  );

  const contractFields = useMemo(
    () => toGridFields(data?.contractInfo ?? [], styles.valueHighlight),
    [data?.contractInfo, styles.valueHighlight],
  );

  const assetFields = useMemo(
    () => toGridFields(data?.assetInfo ?? [], styles.valueHighlight),
    [data?.assetInfo, styles.valueHighlight],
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
      <Card
        title={t('客户联系信息')}
        size="small"
        extra={renderDisabledActions(disabledActions)}
      >
        <FieldGrid fields={headerFields} />
        <ProTable<CaseInfoContactGroup>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) => `${record.role}-${record.customerName}-${index}`}
          pagination={false}
          dataSource={data?.contactGroups ?? []}
          columns={contactGroupColumns}
        />
      </Card>

      <Card title={t('客户信息')} size="small">
        <ProTable<CaseInfoCustomer>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) => `${record.customerName}-${record.idNo}-${index}`}
          pagination={false}
          dataSource={data?.customers ?? []}
          columns={customerColumns}
        />
      </Card>

      <Card title={t('其他联系电话')} size="small">
        <ProTable<CaseInfoOtherPhone>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) => `${record.role}-${record.name}-${record.phoneNo}-${index}`}
          pagination={false}
          dataSource={data?.otherPhones ?? []}
          columns={otherPhoneColumns}
        />
      </Card>

      <Card title={t('逾期信息')} size="small">
        <FieldGrid fields={overdueFields} />
      </Card>

      <Card title={t('代购信息')} size="small">
        <FieldGrid fields={strawBuyerFields} />
      </Card>

      <Card title={t('合同信息')} size="small">
        <FieldGrid fields={contractFields} />
      </Card>

      <Card title={t('资产信息')} size="small">
        <FieldGrid fields={assetFields} />
      </Card>

      <Card title={t('银行账号')} size="small">
        <ProTable<CaseInfoBankAccount>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) => `${record.accountNo}-${index}`}
          pagination={false}
          dataSource={data?.bankAccounts ?? []}
          columns={bankAccountColumns}
        />
      </Card>

      <Card title={t('并行任务')} size="small">
        <ProTable<CaseInfoParallelTask>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) => `${record.taskCategoryName}-${record.userId}-${index}`}
          pagination={false}
          dataSource={data?.parallelTasks ?? []}
          locale={{ emptyText: t('不存在并行任务') }}
          columns={parallelTaskColumns}
        />
      </Card>

      <Card title={t('话术模板')} size="small">
        <ProTable<CaseInfoScriptTemplate>
          size="small"
          search={false}
          options={false}
          rowKey={(record, index) => `${record.templateName}-${index}`}
          pagination={false}
          dataSource={data?.scripts ?? []}
          columns={scriptColumns}
        />
      </Card>
    </div>
  );
};

export default CaseInfoTab;
