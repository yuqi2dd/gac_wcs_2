import { type ProColumns, ProTable } from '@ant-design/pro-components';
import { FieldGrid, type TabPageField } from '@/components/FieldGrid';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  getSensitiveDisplayValue,
  useContractDesensitizationContext,
} from '@/features/desensitization/contract-viewing';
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

/** 统一把字段清单转换成网格组件可消费的结构，并在这里兜底敏感值显示。 */
const toGridFields = (
  sectionKey: string,
  fields: CaseInfoLabelValue[],
  revealSensitive: boolean,
  valueHighlightClass?: string,
): TabPageField[] =>
  fields.map((field) => ({
    label: field.label,
    value: field.highlight ? (
      <span className={valueHighlightClass}>
        {getSensitiveDisplayValue(field.value, {
          fieldKey: `caseInfo.${sectionKey}.${field.label}`,
          legacyFieldType: field.sensitiveType,
          revealSensitive,
        })}
      </span>
    ) : (
      getSensitiveDisplayValue(field.value, {
        fieldKey: `caseInfo.${sectionKey}.${field.label}`,
        legacyFieldType: field.sensitiveType,
        revealSensitive,
      })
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

/** 案件信息页签统一复用合同维度脱敏状态，不再在页签内部各自维护遮罩规则。 */
const CaseInfoTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useTabPageStyles();
  const { revealSensitive } = useContractDesensitizationContext();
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
    () => [
      { label: '合同号', value: data?.header?.contractNo || '-' },
      { label: '申请号', value: data?.header?.applicationNo || '-' },
      { label: '产品组', value: data?.header?.productGroup || '-' },
      { label: '联合贷', value: data?.header?.jointLoanFlag || '-' },
      { label: '合作银行', value: data?.header?.partnerBank || '-' },
    ],
    [data?.header],
  );

  const contactGroupColumns = useMemo<ProColumns<CaseInfoContactGroup>[]>(
    () => [
      { title: t('角色'), dataIndex: 'role', width: 120 },
      {
        title: t('客户姓名'),
        dataIndex: 'customerName',
        width: 160,
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'caseInfo.contactGroups.customerName',
            revealSensitive,
          }),
      },
      { title: t('性别'), dataIndex: 'gender', width: 80 },
      {
        title: t('联系信息'),
        render: (_, record) => (
          <Space direction="vertical" size={2}>
            {(record.contacts ?? []).map((item, index) => (
              <Text key={`${item.kind}-${item.value}-${index}`}>
                {item.contactType || '-'}:{' '}
                {getSensitiveDisplayValue(item.value, {
                  fieldKey: 'caseInfo.contactGroups.contacts.value',
                  legacyFieldType: item.sensitiveType,
                  revealSensitive,
                })}
                {item.memo ? ` (${item.memo})` : ''}
              </Text>
            ))}
          </Space>
        ),
      },
    ],
    [revealSensitive, t],
  );

  const customerColumns = useMemo<ProColumns<CaseInfoCustomer>[]>(
    () => [
      {
        title: t('客户姓名'),
        dataIndex: 'customerName',
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'caseInfo.customers.customerName',
            revealSensitive,
          }),
      },
      { title: t('证件类型'), dataIndex: 'idType' },
      {
        title: t('证件号码'),
        dataIndex: 'idNo',
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'caseInfo.customers.idNo',
            revealSensitive,
          }),
      },
      { title: t('职业'), dataIndex: 'occupation', ellipsis: true },
      { title: t('单位'), dataIndex: 'unit', ellipsis: true },
      { title: t('五级分类'), dataIndex: 'fiveLevel' },
    ],
    [revealSensitive, t],
  );

  const otherPhoneColumns = useMemo<ProColumns<CaseInfoOtherPhone>[]>(
    () => [
      { title: `${t('角色')}/${t('关系')}`, dataIndex: 'role' },
      {
        title: t('名称'),
        dataIndex: 'name',
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'caseInfo.otherPhones.name',
            revealSensitive,
          }),
      },
      { title: t('电话类型'), dataIndex: 'phoneType' },
      { title: t('区号'), dataIndex: 'areaNo' },
      {
        title: t('电话号码'),
        dataIndex: 'phoneNo',
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'caseInfo.otherPhones.phoneNo',
            revealSensitive,
          }),
      },
    ],
    [revealSensitive, t],
  );

  const bankAccountColumns = useMemo<ProColumns<CaseInfoBankAccount>[]>(
    () => [
      {
        title: t('客户姓名'),
        dataIndex: 'customerName',
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'caseInfo.bankAccounts.customerName',
            revealSensitive,
          }),
      },
      {
        title: t('银行账号'),
        dataIndex: 'accountNo',
        render: (dom) =>
          getSensitiveDisplayValue(dom as string | null | undefined, {
            fieldKey: 'caseInfo.bankAccounts.accountNo',
            revealSensitive,
          }),
      },
      { title: t('银行名称'), dataIndex: 'bankName' },
      { title: t('支行名称'), dataIndex: 'branchName' },
    ],
    [revealSensitive, t],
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
    () => toGridFields('overdueInfo', data?.overdueInfo ?? [], revealSensitive, styles.valueHighlight),
    [data?.overdueInfo, revealSensitive, styles.valueHighlight],
  );

  const strawBuyerFields = useMemo(
    () =>
      toGridFields(
        'strawBuyerInfo',
        data?.strawBuyerInfo ?? [],
        revealSensitive,
        styles.valueHighlight,
      ),
    [data?.strawBuyerInfo, revealSensitive, styles.valueHighlight],
  );

  const contractFields = useMemo(
    () =>
      toGridFields(
        'contractInfo',
        data?.contractInfo ?? [],
        revealSensitive,
        styles.valueHighlight,
      ),
    [data?.contractInfo, revealSensitive, styles.valueHighlight],
  );

  const assetFields = useMemo(
    () =>
      toGridFields(
        'assetInfo',
        data?.assetInfo ?? [],
        revealSensitive,
        styles.valueHighlight,
      ),
    [data?.assetInfo, revealSensitive, styles.valueHighlight],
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
