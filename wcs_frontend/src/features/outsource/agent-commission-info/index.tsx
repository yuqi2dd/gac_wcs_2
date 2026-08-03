import { type ActionType, PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { getAgentCommissionInfoOptions, queryAgentCommissionInfo } from './api';
import type { AgentCommissionInfoDto, AgentCommissionInfoOption } from './types';

/**
 * 外包佣金只读查询页。
 * 展示外包公司按月结算的佣金与回款金额，支持按公司、结算月份查询。
 */
const AgentCommissionInfoPage: React.FC = () => {
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { t } = useTranslation();
  const [agentOptions, setAgentOptions] = useState<AgentCommissionInfoOption[]>(
    [],
  );

  useEffect(() => {
    void getAgentCommissionInfoOptions()
      .then((response) => setAgentOptions(response.agents ?? []))
      .catch(() => setAgentOptions([]));
  }, []);

  const columns: ProColumns<AgentCommissionInfoDto>[] = [
    {
      title: t('外包公司名称'),
      dataIndex: 'agentId',
      valueType: 'select',
      fieldProps: {
        options: agentOptions.map((item) => ({
          value: item.value,
          label: item.label,
        })),
        allowClear: true,
        showSearch: true,
        optionFilterProp: 'label',
        placeholder: t('外包公司名称'),
      },
      render: (_, record) => record.agentName || record.agentId,
    },
    {
      title: t('结算佣金金额'),
      dataIndex: 'commission',
      search: false,
      valueType: 'digit',
      fieldProps: { precision: 2 },
    },
    {
      title: t('结算佣金月份'),
      dataIndex: 'commissionMonth',
      valueType: 'dateMonth',
      fieldProps: {
        format: 'YYYY-MM',
        style: { width: '100%', minWidth: 160 },
        placeholder: t('结算佣金月份'),
      },
    },
    {
      title: t('回款金额'),
      dataIndex: 'collectionAmt',
      search: false,
      valueType: 'digit',
      fieldProps: { precision: 2 },
    },
  ];

  return (
    <PageContainer
      title={t('外包佣金')}
      subTitle={t('查询外包公司按月结算的佣金与回款金额。')}
    >
      <ProTable<AgentCommissionInfoDto>
        rowKey="seq"
        actionRef={actionRef}
        columns={columns}
        options={{ density: true, reload: true, setting: true }}
        search={{
          labelWidth: 140,
          defaultCollapsed: false,
          span: 8,
        }}
        request={async (params) => {
          const commissionMonth =
            typeof params.commissionMonth === 'string'
              ? params.commissionMonth
              : (
                  params.commissionMonth as
                    | { format?: (pattern: string) => string }
                    | undefined
                )?.format?.('YYYY-MM');
          const response = await queryAgentCommissionInfo({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            agentId: (params.agentId as string | undefined)?.trim() || undefined,
            commissionMonth: commissionMonth || undefined,
          });

          return {
            data: response.items,
            success: true,
            total: response.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />
    </PageContainer>
  );
};

export default AgentCommissionInfoPage;
