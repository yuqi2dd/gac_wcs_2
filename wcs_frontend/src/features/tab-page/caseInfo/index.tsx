import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  getCaseInfoDetail,
  getCaseInfoVirtualAccount,
  saveCaseInfoTelMemo,
} from '@/features/tab-page/caseInfo/api';
import type {
  CaseInfoContact,
  CaseInfoCustomer,
  CaseInfoDetail,
  CaseInfoKeyValue,
  CaseInfoOtherContact,
  CaseInfoRuntimeParams,
  CaseInfoStrawBuyer,
  CaseInfoVirtualAccount,
} from '@/features/tab-page/caseInfo/types';
import {
  EyeInvisibleOutlined,
  EyeOutlined,
  ReloadOutlined,
  SaveOutlined,
} from '@ant-design/icons';
import { ProCard } from '@ant-design/pro-components';
import {
  App,
  Alert,
  Button,
  Descriptions,
  Input,
  Modal,
  Space,
  Table,
  Tag,
  Typography,
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type CaseInfoTabProps = {
  detail: CollectionTaskDetailDto;
};

const dash = (value?: React.ReactNode | null) => value || '-';

const SensitiveText: React.FC<{ value?: string | null }> = ({ value }) => {
  const [visible, setVisible] = useState(false);
  if (!value || value === '无') {
    return <>{value || '-'}</>;
  }
  const masked = value.length <= 4 ? '****' : `${value.slice(0, 2)}****${value.slice(-2)}`;
  return (
    <Space size={4}>
      <Typography.Text>{visible ? value : masked}</Typography.Text>
      <Button
        type="text"
        size="small"
        icon={visible ? <EyeInvisibleOutlined /> : <EyeOutlined />}
        onClick={() => setVisible((current) => !current)}
      />
    </Space>
  );
};

const buildRuntimeParams = (detail: CollectionTaskDetailDto): CaseInfoRuntimeParams => ({
  caseId: detail.caseId,
  taskId: detail.taskId,
  taskCategoryId: detail.taskCategoryId,
  contractNo: detail.contractNo,
});

const GridSection: React.FC<{
  title: string;
  rows: CaseInfoKeyValue[];
  columns?: number;
}> = ({ title, rows, columns = 5 }) => (
  <ProCard title={title}>
    <Descriptions
      bordered
      size="small"
      column={{ xs: 1, md: Math.min(columns, 3), xl: columns }}
      items={rows.map((item) => ({
        key: item.label,
        label: item.label,
        children: item.highlight ? (
          <Typography.Text style={{ color: '#c62828', fontWeight: 600 }}>
            {dash(item.value)}
          </Typography.Text>
        ) : (
          dash(item.value)
        ),
      }))}
    />
  </ProCard>
);

const buildContactGenderMap = (customers: CaseInfoCustomer[]) => {
  const map = new Map<string, string>();
  customers.forEach((item) => {
    const key = `${item.roleCode ?? ''}::${item.customerName ?? ''}`;
    if (item.gender) {
      map.set(key, item.gender);
    }
  });
  return map;
};

const CaseInfoTab: React.FC<CaseInfoTabProps> = ({ detail }) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [loading, setLoading] = useState(false);
  const [savingPhone, setSavingPhone] = useState<string>();
  const [virtualAccountLoading, setVirtualAccountLoading] = useState(false);
  const [data, setData] = useState<CaseInfoDetail>();
  const [virtualAccount, setVirtualAccount] = useState<CaseInfoVirtualAccount | null>();
  const [memoDrafts, setMemoDrafts] = useState<Record<string, string>>({});
  const [cbisCustomer, setCbisCustomer] = useState<CaseInfoCustomer>();

  const runtimeParams = useMemo(() => buildRuntimeParams(detail), [detail]);

  useEffect(() => {
    if (!runtimeParams.caseId) {
      return;
    }
    setLoading(true);
    void getCaseInfoDetail(runtimeParams)
      .then((response) => {
        setData(response);
        setVirtualAccount(response.virtualAccount);
        const drafts: Record<string, string> = {};
        response.contacts
          .filter((item) => item.phone && item.contactValue)
          .forEach((item) => {
            drafts[item.contactValue as string] = item.memo ?? '';
          });
        setMemoDrafts(drafts);
      })
      .finally(() => setLoading(false));
  }, [runtimeParams]);

  const contactGenderMap = useMemo(
    () => buildContactGenderMap(data?.customers ?? []),
    [data?.customers],
  );

  const summaryItems = useMemo<CaseInfoKeyValue[]>(
    () => [
      { label: t('案件号'), value: data?.summary?.caseId },
      { label: t('合同号'), value: data?.summary?.contractNo },
      { label: t('申请号'), value: data?.summary?.proposalNo },
      { label: t('借款人'), value: data?.summary?.borrowerName },
      { label: t('产品组'), value: data?.summary?.productGroup },
      { label: t('证件类型'), value: data?.summary?.idType },
      { label: t('证件号'), value: data?.summary?.idNumber },
      { label: t('性别'), value: data?.summary?.gender },
      { label: t('单位'), value: data?.summary?.unitName },
      { label: t('联合贷款'), value: data?.summary?.jointLoanFlag },
    ],
    [data?.summary, t],
  );

  const contactColumns: ColumnsType<CaseInfoContact> = [
    { title: t('角色'), dataIndex: 'roleName', width: 120 },
    {
      title: t('客户名称'),
      dataIndex: 'customerName',
      width: 160,
      render: (value) => <SensitiveText value={value} />,
    },
    {
      title: t('性别'),
      key: 'gender',
      width: 90,
      render: (_, row) =>
        dash(row.gender ?? contactGenderMap.get(`${row.roleCode ?? ''}::${row.customerName ?? ''}`)),
    },
    { title: t('类型'), dataIndex: 'contactType', width: 140 },
    {
      title: t('区号'),
      dataIndex: 'areaCode',
      width: 100,
      render: (value) => dash(value),
    },
    {
      title: t('联系方式'),
      dataIndex: 'contactValue',
      width: 220,
      render: (value) => <SensitiveText value={value} />,
    },
    {
      title: t('电话备注'),
      dataIndex: 'memo',
      width: 300,
      render: (_, row) => {
        if (!row.phone || !row.contactValue) {
          return '-';
        }
        const telNbr = row.contactValue;
        return (
          <Space.Compact style={{ width: '100%' }}>
            <Input
              maxLength={20}
              value={memoDrafts[telNbr] ?? ''}
              disabled={!data?.permissions.canSaveTelMemo}
              onChange={(event) =>
                setMemoDrafts((current) => ({
                  ...current,
                  [telNbr]: event.target.value,
                }))
              }
            />
            <Button
              icon={<SaveOutlined />}
              loading={savingPhone === telNbr}
              disabled={!data?.summary?.contractId || !data.permissions.canSaveTelMemo}
              onClick={async () => {
                if (!data?.summary?.contractId) {
                  return;
                }
                setSavingPhone(telNbr);
                try {
                  await saveCaseInfoTelMemo({
                    contractId: data.summary.contractId,
                    telNbr,
                    memo: memoDrafts[telNbr],
                  });
                  message.success(t('保存成功'));
                } finally {
                  setSavingPhone(undefined);
                }
              }}
            />
          </Space.Compact>
        );
      },
    },
  ];

  const customerColumns: ColumnsType<CaseInfoCustomer> = [
    { title: t('角色'), dataIndex: 'roleName', width: 120 },
    {
      title: t('客户名称'),
      dataIndex: 'customerName',
      width: 160,
      render: (value) => <SensitiveText value={value} />,
    },
    { title: t('性别'), dataIndex: 'gender', width: 80 },
    { title: t('证件类型'), dataIndex: 'idType', width: 120 },
    {
      title: t('证件号'),
      dataIndex: 'idNumber',
      width: 180,
      render: (value) => <SensitiveText value={value} />,
    },
    { title: t('职业'), dataIndex: 'occupation', width: 140 },
    { title: t('单位'), dataIndex: 'unitName', width: 180 },
    { title: t('五级分类'), dataIndex: 'loanClassification', width: 140 },
    {
      title: t('CBIS信息'),
      width: 120,
      render: (_, row) =>
        row.cbisVisible ? (
          <Button type="link" onClick={() => setCbisCustomer(row)}>
            {t('查看')}
          </Button>
        ) : (
          '-'
        ),
    },
  ];

  const otherContactColumns: ColumnsType<CaseInfoOtherContact> = [
    { title: t('角色/关系'), dataIndex: 'role', width: 180 },
    {
      title: t('名称'),
      dataIndex: 'name',
      width: 160,
      render: (value) => <SensitiveText value={value} />,
    },
    { title: t('电话类型'), dataIndex: 'phoneType', width: 180 },
    { title: t('区号'), dataIndex: 'areaCode', width: 100, render: (value) => dash(value) },
    {
      title: t('电话号码'),
      dataIndex: 'phoneNumber',
      width: 180,
      render: (value) => <SensitiveText value={value} />,
    },
  ];

  const strawBuyerItems = useMemo<CaseInfoKeyValue[]>(
    () => {
      const strawBuyer: CaseInfoStrawBuyer | null | undefined = data?.strawBuyer;
      return [
        { label: t('代购标识'), value: strawBuyer?.strawBuyerFlag ?? '无' },
        { label: t('代购人姓名'), value: strawBuyer?.strawBuyerName ?? '无' },
        { label: t('身份证号'), value: strawBuyer?.idNumber ?? '无' },
        { label: t('联系电话'), value: strawBuyer?.contactPhone ?? '无' },
        { label: t('居住地址'), value: strawBuyer?.residentialAddress ?? '无' },
        { label: t('工作地址'), value: strawBuyer?.workAddress ?? '无' },
        { label: t('单位地址'), value: strawBuyer?.unitAddress ?? '无' },
      ];
    },
    [data?.strawBuyer, t],
  );

  if (!runtimeParams.caseId) {
    return <Alert showIcon type="warning" message={t('当前任务缺少 caseId，无法加载案件信息。')} />;
  }

  return (
    <Space direction="vertical" size={16} style={{ width: '100%' }}>
      {loading && !data ? <Alert showIcon type="info" message={t('正在加载案件信息。')} /> : null}
      {data ? (
        <>
          <GridSection title={t('案件概要')} rows={summaryItems} columns={5} />

          <ProCard title={t('客户联系方式')}>
            <Table
              rowKey={(row, index) => `${row.roleCode ?? ''}-${row.contactKind ?? ''}-${row.contactValue ?? index}`}
              size="small"
              columns={contactColumns}
              dataSource={data.contacts}
              pagination={false}
              scroll={{ x: 1300 }}
            />
          </ProCard>

          <ProCard title={t('客户信息')}>
            <Table
              rowKey={(row, index) => `${row.roleCode ?? ''}-${row.customerName ?? index}`}
              size="small"
              columns={customerColumns}
              dataSource={data.customers}
              pagination={false}
              scroll={{ x: 1280 }}
            />
          </ProCard>

          <ProCard title={t('其他联系电话')}>
            <Table
              rowKey={(row, index) => `${row.role ?? ''}-${row.name ?? ''}-${row.phoneNumber ?? index}`}
              size="small"
              columns={otherContactColumns}
              dataSource={data.otherContacts}
              pagination={false}
              scroll={{ x: 900 }}
            />
          </ProCard>

          <GridSection title={t('逾期及财务信息')} rows={data.overdueInfo} columns={5} />
          <GridSection title={t('合同信息')} rows={data.contractInfo} columns={4} />
          <GridSection title={t('代购信息')} rows={strawBuyerItems} columns={4} />
          <GridSection title={t('车辆及资产信息')} rows={data.assetInfo} columns={4} />
          <GridSection title={t('经销商信息')} rows={data.dealerInfo} columns={4} />
          <GridSection title={t('案件标识')} rows={data.caseFlags} columns={5} />

          <ProCard title={t('付款账户')}>
            <Table
              rowKey={(row, index) => `${row.accountNumber ?? index}`}
              size="small"
              columns={[
                { title: t('付款人'), dataIndex: 'payerName', width: 160 },
                {
                  title: t('账号'),
                  dataIndex: 'accountNumber',
                  width: 220,
                  render: (value) => <SensitiveText value={value} />,
                },
                { title: t('银行'), dataIndex: 'bankName', width: 180 },
                { title: t('支行'), dataIndex: 'branchName', width: 180 },
              ]}
              dataSource={data.paymentAccounts}
              pagination={false}
              scroll={{ x: 760 }}
            />
          </ProCard>

          <ProCard
            title={t('虚拟账户')}
            extra={
              <Button
                icon={<ReloadOutlined />}
                loading={virtualAccountLoading}
                disabled={!data.permissions.canQueryVirtualAccount}
                onClick={async () => {
                  setVirtualAccountLoading(true);
                  try {
                    setVirtualAccount(await getCaseInfoVirtualAccount(runtimeParams.caseId as string));
                  } finally {
                    setVirtualAccountLoading(false);
                  }
                }}
              >
                {t('查询')}
              </Button>
            }
          >
            <Descriptions
              bordered
              size="small"
              column={{ xs: 1, md: 3 }}
              items={[
                {
                  key: 'accountNo',
                  label: t('银行账号'),
                  children: <SensitiveText value={virtualAccount?.accountNo} />,
                },
                { key: 'accountBankName', label: t('银行名称'), children: dash(virtualAccount?.accountBankName) },
                { key: 'status', label: t('账户状态'), children: dash(virtualAccount?.status) },
              ]}
            />
          </ProCard>

          <ProCard title={t('并行任务')}>
            <Table
              rowKey={(row, index) => `${row.taskCategory ?? ''}-${row.positionName ?? ''}-${index}`}
              size="small"
              columns={[
                { title: t('任务队列'), dataIndex: 'taskCategory' },
                { title: t('岗位'), dataIndex: 'positionName' },
                { title: t('用户'), dataIndex: 'userId' },
              ]}
              dataSource={data.parallelTasks}
              pagination={false}
            />
          </ProCard>

          <ProCard title={t('催收话术')}>
            <Table
              rowKey={(row, index) => row.templateId ?? `${index}`}
              size="small"
              columns={[
                { title: t('模板'), dataIndex: 'templateName', width: 220 },
                { title: t('内容'), dataIndex: 'content' },
              ]}
              dataSource={data.collectionScripts}
              pagination={false}
            />
          </ProCard>
        </>
      ) : null}

      <Modal
        title={t('CBIS信息')}
        open={!!cbisCustomer}
        onCancel={() => setCbisCustomer(undefined)}
        footer={null}
      >
        {cbisCustomer ? (
          <Space direction="vertical" size={16} style={{ width: '100%' }}>
            <Descriptions
              bordered
              size="small"
              column={1}
              items={[
                { key: 'name', label: t('客户名称'), children: <SensitiveText value={cbisCustomer.customerName} /> },
                { key: 'idType', label: t('证件类型'), children: dash(cbisCustomer.idType) },
                { key: 'idNumber', label: t('证件号'), children: <SensitiveText value={cbisCustomer.idNumber} /> },
              ]}
            />
            <Alert
              showIcon
              type="info"
              message={t('CBIS 查询弹窗入口已补齐，详细查询页待后续单独迁移。')}
            />
          </Space>
        ) : null}
      </Modal>
    </Space>
  );
};

export default CaseInfoTab;
