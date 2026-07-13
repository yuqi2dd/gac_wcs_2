import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  ContractDesensitizationActionButton,
  ContractDesensitizationContext,
  ContractDesensitizationCountdownTag,
  ContractDesensitizationStatusAlert,
  useContractDesensitization,
} from '@/features/desensitization/contract-viewing';
import { getTaskDetailTabComponent } from '@/features/tab-page/registry';
import { PageContainer, ProDescriptions } from '@ant-design/pro-components';
import { useLocation, useNavigate, useParams } from '@umijs/max';
import { Alert, Button, Space, Tabs } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';

const readonlyTabs = [
  { code: 'tab_caseInfo', name: '案件信息' },
  { code: 'tab_collectionHistory', name: '催收历史' },
  { code: 'tab_feeWaiveoff', name: '费用减免' },
  { code: 'tab_WriteOffRepmentInfo', name: '核销还款' },
  { code: 'tab_viewLitigaInfo', name: '诉讼信息' },
  { code: 'tab_outsourcingInfo', name: '外包信息' },
  { code: 'tab_approveInquery', name: '审批查询' },
  { code: 'tab_repaymentPlan', name: '还款计划' },
  { code: 'tab_Ddpayment', name: 'DD Payment' },
  { code: 'tab_CMSHistory', name: 'CMS历史' },
  { code: 'tab_CaseFlag', name: '案件标识' },
  { code: 'tab_cfvInfo', name: 'CFV' },
  { code: 'tab_carInfo', name: '车辆信息' },
];

/** 查询态案件详情只读承载多个旧页签，并在容器顶部统一维护合同维度的脱敏查看状态。 */
const CollectionCaseQueryDetailPage: React.FC = () => {
  const { t } = useTranslation();
  const params = useParams();
  const location = useLocation();
  const navigate = useNavigate();

  const query = useMemo(() => new URLSearchParams(location.search), [location.search]);
  const caseId = params.caseId ?? '';
  const contractNo = query.get('contractNo') ?? undefined;
  const contractId = query.get('contractId') ?? undefined;
  const businessPartnerName = query.get('businessPartnerName') ?? undefined;
  const backPath = query.get('backPath') ?? '/collection-query/case-query';

  const detail = useMemo<CollectionTaskDetailDto>(
    () => ({
      taskId: '',
      taskCategoryId: '',
      caseId,
      contractNo,
      contractId,
      bpName: businessPartnerName,
      canTransfer: false,
      canCloseManual: false,
      canCloseClosing: false,
      operations: [],
      tabPages: readonlyTabs.map((tab, index) => ({
        tabPageCode: tab.code,
        tabPageName: tab.name,
        pageOrder: index + 1,
      })),
      navigationContext: {},
    }),
    [businessPartnerName, caseId, contractId, contractNo],
  );

  const overviewColumns = useMemo(
    () => [
      { title: t('案件号'), dataIndex: 'caseId' },
      { title: t('合同号'), dataIndex: 'contractNo' },
      { title: t('借款人'), dataIndex: 'bpName' },
      { title: t('合同ID'), dataIndex: 'contractId' },
    ],
    [t],
  );
  const desensitization = useContractDesensitization(contractNo, t);

  const tabs = useMemo(() => {
    const items = [
      {
        key: 'overview',
        label: t('查询概览'),
        children: (
          <ProDescriptions
            bordered
            size="small"
            column={2}
            columns={overviewColumns}
            dataSource={detail}
          />
        ),
      },
    ];

    readonlyTabs.forEach((tab) => {
      const TabComponent = getTaskDetailTabComponent(tab.code);
      items.push({
        key: tab.code,
        label: t(tab.name),
        children: TabComponent ? (
          <TabComponent detail={detail} />
        ) : (
          <Alert
            showIcon
            type="info"
            message={t('该案件页签暂未迁移。')}
            description={tab.code}
          />
        ),
      });
    });

    return items;
  }, [detail, overviewColumns, t]);

  return (
    <PageContainer
      title={t('案件详情-{{caseNo}}', { caseNo: contractNo || caseId })}
      extra={
        <Space>
          <ContractDesensitizationCountdownTag state={desensitization} />
          <ContractDesensitizationActionButton state={desensitization} />
          <Button onClick={() => navigate(backPath)}>{t('返回列表')}</Button>
        </Space>
      }
    >
      <Alert
        showIcon
        type="info"
        style={{ marginBottom: 12 }}
        message={t('当前详情按查询场景只读展示，任务处理操作不在本页承载。')}
      />
      <Space direction="vertical" size={12} style={{ width: '100%' }}>
        <ContractDesensitizationStatusAlert state={desensitization} />
        <ContractDesensitizationContext.Provider value={desensitization}>
          <Tabs items={tabs} />
        </ContractDesensitizationContext.Provider>
      </Space>
    </PageContainer>
  );
};

export default CollectionCaseQueryDetailPage;
