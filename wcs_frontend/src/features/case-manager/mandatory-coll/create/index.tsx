import {
  queryMandatoryCollCreatePage,
  queryMandatoryCollStages,
  submitMandatoryCollCreate,
} from '@/features/case-manager/mandatory-coll/api';
import type {
  MandatoryCollCreateFilters,
  MandatoryCollCreateRow,
  MandatoryCollStageOption,
} from '@/features/case-manager/mandatory-coll/types';
import type { ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useNavigate } from '@umijs/max';
import { App, Button, Select, Space, Tooltip } from 'antd';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { ActionType } from '@ant-design/pro-components';

const buildDetailUrl = (record: MandatoryCollCreateRow) => {
  const taskId = record.viewTaskId ?? '';
  const params = new URLSearchParams();
  if (record.viewTaskCategoryId) {
    params.set('taskCategoryId', record.viewTaskCategoryId);
  }
  if (record.viewType) {
    params.set('type', record.viewType);
  }
  if (record.contractNo) {
    params.set('contractNo', record.contractNo);
  }
  params.set('tabTitle', ['任务详情', record.contractNo].filter(Boolean).join('-'));
  return `/case-manager/collection-tasks/detail/${encodeURIComponent(taskId)}?${params.toString()}`;
};

const operatorOptions = [
  { label: '=', value: '=' },
  { label: 'like', value: 'like' },
  { label: 'in', value: 'in' },
];

const exactOperatorOptions = [{ label: '=', value: '=' }];
const requestStatusOperatorOptions = [
  { label: '=', value: '=' },
  { label: '>', value: '>' },
];

const CreateMandatoryCollPage: React.FC = () => {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { message } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [stageOptions, setStageOptions] = useState<MandatoryCollStageOption[]>([]);
  const [selectedStage, setSelectedStage] = useState<string>();
  const [selectedRows, setSelectedRows] = useState<MandatoryCollCreateRow[]>([]);

  useEffect(() => {
    void queryMandatoryCollStages().then((options) => {
      setStageOptions(options);
      setSelectedStage(options[0]?.value);
    });
  }, []);

  const columns = useMemo<ProColumns<MandatoryCollCreateRow>[]>(
    () => [
      {
        title: t('合同号操作符'),
        dataIndex: 'contractNoOperator',
        valueType: 'select',
        hideInTable: true,
        initialValue: '=',
        valueEnum: Object.fromEntries(operatorOptions.map((item) => [item.value, { text: item.label }])),
      },
      { title: t('合同号'), dataIndex: 'contractNo', hideInTable: true },
      {
        title: t('合同申请号操作符'),
        dataIndex: 'proposalNoOperator',
        valueType: 'select',
        hideInTable: true,
        initialValue: '=',
        valueEnum: Object.fromEntries(operatorOptions.map((item) => [item.value, { text: item.label }])),
      },
      { title: t('合同申请号'), dataIndex: 'proposalNo', hideInTable: true },
      {
        title: t('客户名称操作符'),
        dataIndex: 'customerNameOperator',
        valueType: 'select',
        hideInTable: true,
        initialValue: '=',
        valueEnum: Object.fromEntries(exactOperatorOptions.map((item) => [item.value, { text: item.label }])),
      },
      { title: t('客户名称'), dataIndex: 'customerName', hideInTable: true },
      {
        title: t('手机号操作符'),
        dataIndex: 'phoneNoOperator',
        valueType: 'select',
        hideInTable: true,
        initialValue: '=',
        valueEnum: Object.fromEntries(exactOperatorOptions.map((item) => [item.value, { text: item.label }])),
      },
      { title: t('手机号'), dataIndex: 'phoneNo', hideInTable: true },
      { title: t('证件类型'), dataIndex: 'idType', hideInTable: true },
      {
        title: t('证件号码操作符'),
        dataIndex: 'idNumberOperator',
        valueType: 'select',
        hideInTable: true,
        initialValue: '=',
        valueEnum: Object.fromEntries(exactOperatorOptions.map((item) => [item.value, { text: item.label }])),
      },
      { title: t('证件号码'), dataIndex: 'idNumber', hideInTable: true },
      {
        title: t('车牌号操作符'),
        dataIndex: 'plateNumberOperator',
        valueType: 'select',
        hideInTable: true,
        initialValue: '=',
        valueEnum: Object.fromEntries(
          [
            { label: '=', value: '=' },
            { label: 'like', value: 'like' },
          ].map((item) => [item.value, { text: item.label }]),
        ),
      },
      { title: t('车牌号'), dataIndex: 'plateNumber', hideInTable: true },
      { title: t('城市代码'), dataIndex: 'cityCode', hideInTable: true },
      {
        title: t('合同状态操作符'),
        dataIndex: 'requestStatusOperator',
        valueType: 'select',
        hideInTable: true,
        initialValue: '=',
        valueEnum: Object.fromEntries(
          requestStatusOperatorOptions.map((item) => [item.value, { text: item.label }]),
        ),
      },
      { title: t('合同状态'), dataIndex: 'requestStatusCode', hideInTable: true },
      {
        title: t('查看'),
        key: 'action',
        search: false,
        width: 70,
        render: (_, record) => {
          const disabled = !record.viewable || !record.viewTaskId;
          const button = (
            <Button
              type="link"
              disabled={disabled}
              onClick={() => {
                if (!disabled) {
                  navigate(buildDetailUrl(record));
                }
              }}
            >
              {t('查看')}
            </Button>
          );
          return disabled ? <Tooltip title={t('未找到可查看的当前任务')}><span>{button}</span></Tooltip> : button;
        },
      },
      { title: t('合同号'), dataIndex: 'contractNo', search: false, width: 140 },
      { title: t('客户名称'), dataIndex: 'businessPartnerName', search: false, width: 180 },
      { title: t('合同状态'), dataIndex: 'requestStatusDesc', search: false, width: 140 },
      { title: t('金融产品名称'), dataIndex: 'financialProductName', search: false, width: 180 },
    ],
    [navigate, t],
  );

  return (
    <PageContainer title={t('新增强制入催')} subTitle={t('查询合同并批量发起强制入催。')}>
      <ProTable<MandatoryCollCreateRow, MandatoryCollCreateFilters>
        rowKey={(record) => record.contractNo ?? record.contractId ?? ''}
        columns={columns}
        search={{ labelWidth: 110, defaultCollapsed: false }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
        actionRef={actionRef}
        rowSelection={{
          onChange: (_, rows) => setSelectedRows(rows),
        }}
        toolBarRender={() => [
          <Space key="toolbar">
            <Select
              style={{ width: 180 }}
              value={selectedStage}
              onChange={setSelectedStage}
              placeholder={t('请选择入催阶段')}
              options={stageOptions.map((item) => ({
                value: item.value,
                label: item.label,
              }))}
            />
            <Button
              type="primary"
              disabled={selectedRows.length === 0 || !selectedStage}
              onClick={async () => {
                if (!selectedStage) {
                  message.warning(t('请选择入催阶段'));
                  return;
                }
                const result = await submitMandatoryCollCreate(
                  selectedRows.map((item) => item.contractNo).filter(Boolean) as string[],
                  selectedStage,
                );
                message.success(
                  t('强制入催提交成功') +
                    `：${result.successCount}${t('条成功')}`,
                );
                setSelectedRows([]);
                actionRef.current?.reload();
              }}
            >
              {t('强制入催')}
            </Button>
          </Space>,
        ]}
        request={async (params) => {
          const page = await queryMandatoryCollCreatePage({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              contractNo: params.contractNo,
              contractNoOperator: params.contractNoOperator,
              proposalNo: params.proposalNo,
              proposalNoOperator: params.proposalNoOperator,
              customerName: params.customerName,
              customerNameOperator: params.customerNameOperator,
              phoneNo: params.phoneNo,
              phoneNoOperator: params.phoneNoOperator,
              idType: params.idType,
              idNumber: params.idNumber,
              idNumberOperator: params.idNumberOperator,
              plateNumber: params.plateNumber,
              plateNumberOperator: params.plateNumberOperator,
              cityCode: params.cityCode,
              requestStatusCode: params.requestStatusCode,
              requestStatusOperator: params.requestStatusOperator,
              orderByField: 'contract.CONTRACT_ID',
              orderSort: 'ASC',
            },
          });
          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
      />
    </PageContainer>
  );
};

export default CreateMandatoryCollPage;
