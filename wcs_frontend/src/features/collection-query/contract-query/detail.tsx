import { getContractDetail } from './api';
import type { ContractDetailResponse, PaymentAccountRow } from './types';
import {
  ContractDesensitizationActionButton,
  ContractDesensitizationCountdownTag,
  ContractDesensitizationStatusAlert,
  getSensitiveDisplayValue,
  useContractDesensitization,
} from '@/features/desensitization/contract-viewing';
import { PageContainer, ProDescriptions } from '@ant-design/pro-components';
import { useLocation, useNavigate, useParams } from '@umijs/max';
import { Button, Space, Table } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

/** 合同详情页只保留合同摘要和还款账号展示，敏感字段查看能力全部复用共享脱敏控制器。 */
const ContractQueryDetailPage: React.FC = () => {
  const { t } = useTranslation();
  const params = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const [detail, setDetail] = useState<ContractDetailResponse>();
  const [loading, setLoading] = useState(false);

  const query = useMemo(() => new URLSearchParams(location.search), [location.search]);
  const contractId = params.contractId ?? '';
  const backPath = query.get('backPath') ?? '/collection-query/contract-query';
  const desensitization = useContractDesensitization(detail?.summary.contractNo, t);

  const loadDetail = async () => {
    if (!contractId) {
      return;
    }

    setLoading(true);
    try {
      const response = await getContractDetail(contractId);
      setDetail(response);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadDetail();
  }, [contractId]);

  const summaryColumns = useMemo(
    () => [
      { title: t('合同号'), dataIndex: 'contractNo' },
      { title: t('合同状态'), dataIndex: 'contractStatus' },
      { title: t('产品'), dataIndex: 'financialProductName' },
      { title: t('合同起始日期'), dataIndex: 'contractStartDate' },
      { title: t('合同终止日期'), dataIndex: 'contractEndDate' },
      { title: t('合同创建日期'), dataIndex: 'contractCreationDate' },
      { title: t('贷款金额'), dataIndex: 'financedAmt' },
      { title: t('期数'), dataIndex: 'contractTerm' },
      { title: t('首付比例'), dataIndex: 'cashDepositPct' },
      { title: t('利率'), dataIndex: 'interestRate' },
      { title: t('贷款余额'), dataIndex: 'residualTotalAmt' },
      { title: t('已偿还本金'), dataIndex: 'settledAmt' },
      { title: t('剩余本金总额'), dataIndex: 'overdueAmt' },
      { title: t('未到期本金'), dataIndex: 'rentalAmt' },
      { title: t('到期利息总计'), dataIndex: 'overdueInterest' },
      { title: t('罚息'), dataIndex: 'odPenalty' },
      { title: t('付款日'), dataIndex: 'paymentDD' },
      { title: t('逾期应收款总计'), dataIndex: 'totalOdAmt' },
      { title: t('最近一次还款金额'), dataIndex: 'lastPayment' },
      { title: t('最近一次还款日期'), dataIndex: 'lastPayDate' },
      { title: t('本次逾期天数'), dataIndex: 'overdueDd' },
      { title: t('本期逾期天数'), dataIndex: 'currentTermOverdueDays' },
      { title: t('省'), dataIndex: 'stateName' },
      { title: t('市'), dataIndex: 'cityName' },
    ],
    [t],
  );

  const paymentColumns = useMemo<ColumnsType<PaymentAccountRow>>(
    () => [
      {
        title: t('还款人'),
        dataIndex: 'repaymentPerson',
        render: (value?: string | null) =>
          getSensitiveDisplayValue(value, {
            fieldKey: 'contractQuery.paymentAccounts.repaymentPerson',
            revealSensitive: desensitization.revealSensitive,
          }),
      },
      {
        title: t('银行账号'),
        dataIndex: 'accountNo',
        render: (value?: string | null) =>
          getSensitiveDisplayValue(value, {
            fieldKey: 'contractQuery.paymentAccounts.accountNo',
            revealSensitive: desensitization.revealSensitive,
          }),
      },
      {
        title: t('银行名称'),
        dataIndex: 'bankName',
        render: (value?: string | null) =>
          getSensitiveDisplayValue(value, {
            fieldKey: 'contractQuery.paymentAccounts.bankName',
            revealSensitive: desensitization.revealSensitive,
          }),
      },
      {
        title: t('支行名称'),
        dataIndex: 'branchName',
        render: (value?: string | null) => value || '-',
      },
    ],
    [desensitization.revealSensitive, t],
  );

  return (
    <PageContainer
      title={t('合同详情-{{contractNo}}', {
        contractNo: detail?.summary.contractNo || contractId,
      })}
      loading={loading}
      extra={
        <Space>
          <ContractDesensitizationCountdownTag state={desensitization} />
          <ContractDesensitizationActionButton state={desensitization} />
          <Button onClick={() => navigate(backPath)}>{t('返回列表')}</Button>
        </Space>
      }
    >
      <Space direction="vertical" size={16} style={{ width: '100%' }}>
        {detail ? <ContractDesensitizationStatusAlert state={desensitization} /> : null}

        <ProDescriptions
          bordered
          size="small"
          column={5}
          columns={summaryColumns}
          dataSource={detail?.summary}
        />

        <Table<PaymentAccountRow>
          rowKey={(_, index) => String(index)}
          size="small"
          pagination={false}
          columns={paymentColumns}
          dataSource={detail?.paymentAccounts ?? []}
          title={() => t('还款账号列表')}
        />
      </Space>
    </PageContainer>
  );
};

export default ContractQueryDetailPage;
