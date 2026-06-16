import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Popconfirm, Space } from 'antd';
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createEtChargeRule,
  deleteEtChargeRule,
  queryEtChargeRules,
  updateEtChargeRule,
} from './api';
import { EtChargeRuleModal } from './components/EtChargeRuleModal';
import type {
  EtChargeRuleCreateRequest,
  EtChargeRuleDto,
  EtChargeRuleUpdateRequest,
} from './types';

const normalizeEmpty = <T,>(value: T | null | undefined) =>
  value === null || value === undefined || value === '' ? '-' : value;

const validateRanges = (
  values: Partial<EtChargeRuleCreateRequest>,
  t: (key: string) => string,
) => {
  if (
    values.rentalIdStart !== undefined &&
    values.rentalIdEnd !== undefined &&
    values.rentalIdStart > values.rentalIdEnd
  ) {
    throw new Error(t('实际已还款期数-开始必须小于或等于实际已还款期数-结束'));
  }
  if (
    values.customerRteStart !== undefined &&
    values.customerRteEnd !== undefined &&
    values.customerRteStart > values.customerRteEnd
  ) {
    throw new Error(t('客户利率-开始(%)必须小于或等于客户利率-结束(%)'));
  }
  if (
    values.overdueDdStart !== undefined &&
    values.overdueDdEnd !== undefined &&
    values.overdueDdStart > values.overdueDdEnd
  ) {
    throw new Error(t('逾期天数-开始必须小于或等于逾期天数-结束'));
  }
};

const EtChargeRulePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [currentRecord, setCurrentRecord] = useState<EtChargeRuleDto>();

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<EtChargeRuleDto>[] = [
    { title: t('补偿金类型'), dataIndex: 'etConfigTypeLabel', search: false },
    { title: t('优先级别'), dataIndex: 'priorityId', search: false },
    {
      title: t('实际已还款期数-开始'),
      dataIndex: 'rentalIdStart',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
    {
      title: t('实际已还款期数-结束'),
      dataIndex: 'rentalIdEnd',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
    {
      title: t('客户利率-开始(%)'),
      dataIndex: 'customerRteStart',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
    {
      title: t('客户利率-结束(%)'),
      dataIndex: 'customerRteEnd',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
    {
      title: t('逾期天数-开始'),
      dataIndex: 'overdueDdStart',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
    {
      title: t('逾期天数-结束'),
      dataIndex: 'overdueDdEnd',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
    {
      title: t('合同状态'),
      dataIndex: 'requestStatusDsc',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
    {
      title: t('金融产品名称'),
      dataIndex: 'financialProductNme',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
    {
      title: t('ET违约金的计算比例(%)'),
      dataIndex: 'etChargePercentage',
      search: false,
    },
    {
      title: t('备注'),
      dataIndex: 'remark',
      search: false,
      renderText: (value) => normalizeEmpty(value),
    },
  ];

  return (
    <PageContainer
      title={t('提前还款补偿金比例规则配置')}
      subTitle={t('维护提前还款补偿金比例规则。')}
    >
      <ProTable<EtChargeRuleDto>
        rowKey="id"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 140,
            render: (_, record) =>
              access.canManagePrepaymentChargeRules ? (
                <Space size={0}>
                  <Button
                    type="link"
                    onClick={() => {
                      setCurrentRecord(record);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                  <Popconfirm
                    title={t('确认删除提前还款补偿金比例规则 {{priorityId}}？', {
                      priorityId: record.priorityId,
                    })}
                    onConfirm={async () => {
                      await deleteEtChargeRule(record.id);
                      message.success(t('删除成功'));
                      reloadTable();
                    }}
                  >
                    <Button type="link" danger>
                      {t('删除')}
                    </Button>
                  </Popconfirm>
                </Space>
              ) : null,
          },
        ]}
        search={false}
        pagination={false}
        toolBarRender={() =>
          access.canManagePrepaymentChargeRules
            ? [
                <Button
                  key="create"
                  type="primary"
                  onClick={() => {
                    setCurrentRecord(undefined);
                    setModalMode('create');
                    setModalOpen(true);
                  }}
                >
                  {t('新增')}
                </Button>,
              ]
            : []
        }
        request={async () => {
          const data = await queryEtChargeRules();
          return { data, success: true, total: data.length };
        }}
        scroll={{ x: 1600 }}
      />

      {access.canManagePrepaymentChargeRules ? (
        <EtChargeRuleModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          onOpenChange={setModalOpen}
          onSubmit={async (
            values: EtChargeRuleCreateRequest | EtChargeRuleUpdateRequest,
          ) => {
            validateRanges(values, t);
            if (modalMode === 'create') {
              await createEtChargeRule(values as EtChargeRuleCreateRequest);
              message.success(t('创建成功'));
            } else {
              const payload = values as EtChargeRuleUpdateRequest;
              await updateEtChargeRule(payload.id, payload);
              message.success(t('更新成功'));
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}
    </PageContainer>
  );
};

export default EtChargeRulePage;
