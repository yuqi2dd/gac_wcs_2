import { getAgentOutsourceCaseInit, queryAgentOutsourceCases } from '@/features/case-manager/agent-outsource-cases/api';
import type {
  AgentOutsourceCaseInitResponse,
  AgentOutsourceCaseListItem,
  AgentOutsourceCaseOption,
  AgentOutsourceCaseQueryRequest,
} from '@/features/case-manager/agent-outsource-cases/types';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useNavigate } from '@umijs/max';
import { App, Button, Typography } from 'antd';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type FilterFormValues = AgentOutsourceCaseQueryRequest;

const orderOptions = [
  { label: '城市区域', value: 'cc.region_cde' },
  { label: '省份', value: 'cc.state_cde' },
  { label: '城市', value: 'cc.city_cde' },
  { label: 'PTP结果', value: 'cc.ptp_result' },
  { label: '合同号', value: 'contract.EXTERNAL_CONTRACT_NBR' },
  { label: '核销状态', value: 'cc.WRITE_OFF_FLAG' },
  { label: '未偿本金', value: 'cc.RESIDE_DUE_PRINCIPAL_AMT' },
  { label: '预约日期', value: 'task.appoint_date' },
  { label: '最近行动代码', value: 'cc.last_collection_code' },
  { label: '最近行动时间', value: 'cc.last_collection_time' },
  { label: '逾期天数', value: 'cc.overdue_dd' },
  { label: '逾期金额', value: 'cc.total_Od_Amt' },
  { label: '当前租期', value: 'cc.curr_Rental_Id' },
];

const defaultQueryValues: Partial<FilterFormValues> = {
  firstSort: 'DESC',
  secondSort: 'DESC',
};

const toSelectOptions = (items: AgentOutsourceCaseOption[] | undefined) =>
  (items ?? []).map((item) => ({
    label: item.label ?? item.value,
    value: item.value,
  }));

const normalizeFilterValues = (values?: Partial<FilterFormValues>): Partial<AgentOutsourceCaseQueryRequest> => ({
  bpName: values?.bpName || undefined,
  contractNo: values?.contractNo || undefined,
  createTime: values?.createTime ? dayjs(values.createTime).format('YYYY-MM-DD') : undefined,
  province: values?.province || undefined,
  city: values?.city || undefined,
  actionCode: values?.actionCode || undefined,
  overdueDD1: values?.overdueDD1 || undefined,
  overdueDD2: values?.overdueDD2 || undefined,
  outstandingAmt1: values?.outstandingAmt1 || undefined,
  outstandingAmt2: values?.outstandingAmt2 || undefined,
  writeoffStatus: values?.writeoffStatus || undefined,
  repossStatus: values?.repossStatus || undefined,
  agentId: values?.agentId || undefined,
  taskCategoryId: values?.taskCategoryId || undefined,
  absFlag: values?.absFlag || undefined,
  firstOrderField: values?.firstOrderField || undefined,
  firstSort: values?.firstSort || 'DESC',
  secondOrderField: values?.secondOrderField || undefined,
  secondSort: values?.secondSort || 'DESC',
});

const AgentOutsourceCasesPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const navigate = useNavigate();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [initData, setInitData] = useState<AgentOutsourceCaseInitResponse>();
  const [currentAssignMethod, setCurrentAssignMethod] = useState<string>();
  const [lastQuery, setLastQuery] = useState<AgentOutsourceCaseQueryRequest>(defaultQueryValues);

  useEffect(() => {
    void (async () => {
      const response = await getAgentOutsourceCaseInit();
      setInitData(response);
      setCurrentAssignMethod(response.assignMethod ?? undefined);
      actionRef.current?.reload();
    })();
  }, []);

  const buildDetailUrl = (record: AgentOutsourceCaseListItem) => {
    const params = new URLSearchParams();
    params.set('source', 'agent-outsource-cases');
    params.set('backPath', '/case-manager/agent-outsource-cases');
    if (record.taskCategoryId) params.set('taskCategoryId', record.taskCategoryId);
    for (const [key, value] of Object.entries(lastQuery)) {
      if (value) {
        params.set(key, String(value));
      }
    }
    return `/case-manager/agent-outsource-cases/detail/${encodeURIComponent(record.taskId)}?${params.toString()}`;
  };

  const columns = useMemo<ProColumns<AgentOutsourceCaseListItem>[]>(() => [
    {
      title: t('处理'),
      key: 'action',
      fixed: 'left',
      width: 84,
      search: false,
      render: (_, record) => (
        <Button type="link" onClick={() => navigate(buildDetailUrl(record))}>
          {t('处理')}
        </Button>
      ),
    },
    { title: t('借款人'), dataIndex: 'bpName', hideInSearch: true, width: 120 },
    { title: t('职业'), dataIndex: 'occupation', hideInSearch: true, width: 100 },
    { title: t('逾期天数'), dataIndex: 'totalOdDays', hideInSearch: true, width: 100 },
    { title: t('逾期金额'), dataIndex: 'totalOdAmt', hideInSearch: true, width: 120 },
    { title: t('贷款产品'), dataIndex: 'product', hideInSearch: true, width: 120 },
    { title: t('车型'), dataIndex: 'carStyle', hideInSearch: true, width: 120 },
    { title: t('合同号'), dataIndex: 'contractNo', hideInSearch: true, width: 140 },
    { title: t('省份'), dataIndex: 'provinceName', hideInSearch: true, width: 100 },
    { title: t('城市'), dataIndex: 'cityName', hideInSearch: true, width: 100 },
    { title: t('最近行动代码'), dataIndex: 'lastActionName', hideInSearch: true, width: 130 },
    { title: t('外包公司'), dataIndex: 'agentName', hideInSearch: true, width: 140 },
    { title: t('最近行动时间'), dataIndex: 'lastActionTime', hideInSearch: true, width: 170 },
    { title: t('贷款金额'), dataIndex: 'loanAmount', hideInSearch: true, width: 120 },
    { title: t('未偿本金'), dataIndex: 'unpaidPrincipal', hideInSearch: true, width: 120 },
    { title: t('首付比例'), dataIndex: 'downpaymentPct', hideInSearch: true, width: 120 },
    { title: t('派单时间'), dataIndex: 'createTime', hideInSearch: true, width: 170 },
    { title: t('PTP标识'), dataIndex: 'ptpFlag', hideInSearch: true, width: 100 },
    { title: t('核销状态'), dataIndex: 'writeoffStatus', hideInSearch: true, width: 120 },
    { title: t('收车状态'), dataIndex: 'repossStatus', hideInSearch: true, width: 120 },
    { title: t('ABS标识'), dataIndex: 'absFlag', hideInSearch: true, width: 100 },
    { title: t('借款人'), dataIndex: 'bpName', hideInTable: true, valueType: 'text' },
    { title: t('合同号'), dataIndex: 'contractNo', hideInTable: true, valueType: 'text' },
    { title: t('派单时间'), dataIndex: 'createTime', hideInTable: true, valueType: 'date' },
    { title: t('省份'), dataIndex: 'province', hideInTable: true, valueType: 'text' },
    { title: t('城市'), dataIndex: 'city', hideInTable: true, valueType: 'text' },
    { title: t('最近行动代码'), dataIndex: 'actionCode', hideInTable: true, valueType: 'text' },
    { title: t('逾期天数从'), dataIndex: 'overdueDD1', hideInTable: true, valueType: 'text' },
    { title: t('逾期天数到'), dataIndex: 'overdueDD2', hideInTable: true, valueType: 'text' },
    { title: t('逾期金额从'), dataIndex: 'outstandingAmt1', hideInTable: true, valueType: 'text' },
    { title: t('逾期金额到'), dataIndex: 'outstandingAmt2', hideInTable: true, valueType: 'text' },
    {
      title: t('核销状态'),
      dataIndex: 'writeoffStatus',
      hideInTable: true,
      valueType: 'select',
      valueEnum: {
        Y: { text: t('已核销') },
        W: { text: t('核销中') },
        B: { text: t('待核销审批') },
        N: { text: t('未核销') },
      },
    },
    {
      title: t('收车状态'),
      dataIndex: 'repossStatus',
      hideInTable: true,
      valueType: 'select',
      valueEnum: {
        Y: { text: t('已收车') },
        P: { text: t('已放车') },
        N: { text: t('未收车') },
      },
    },
    {
      title: t('外包公司'),
      dataIndex: 'agentId',
      hideInTable: true,
      valueType: 'select',
      fieldProps: {
        options: toSelectOptions(initData?.agentList),
      },
    },
    {
      title: t('任务队列'),
      dataIndex: 'taskCategoryId',
      hideInTable: true,
      valueType: 'select',
      initialValue: initData?.selectedTaskCategoryId ?? undefined,
      fieldProps: {
        options: toSelectOptions(initData?.taskCategoryOptions),
        onChange: (value: string) => {
          const matched = initData?.taskCategoryOptions?.find((item) => item.value === value);
          setCurrentAssignMethod(matched?.assignMethod ?? undefined);
        },
      },
    },
    {
      title: t('ABS标识'),
      dataIndex: 'absFlag',
      hideInTable: true,
      valueType: 'select',
      valueEnum: {
        Y: { text: 'Y' },
        N: { text: 'N' },
        ABS: { text: 'ABS' },
        'ABS ON': { text: 'ABS ON' },
        'ABS DEL': { text: 'ABS DEL' },
      },
    },
    {
      title: t('第一排序字段'),
      dataIndex: 'firstOrderField',
      hideInTable: true,
      valueType: 'select',
      fieldProps: { options: orderOptions, allowClear: true },
    },
    {
      title: t('第一排序方向'),
      dataIndex: 'firstSort',
      hideInTable: true,
      valueType: 'select',
      initialValue: 'DESC',
      valueEnum: { DESC: { text: 'DESC' }, ASC: { text: 'ASC' } },
    },
    {
      title: t('第二排序字段'),
      dataIndex: 'secondOrderField',
      hideInTable: true,
      valueType: 'select',
      fieldProps: { options: orderOptions, allowClear: true },
    },
    {
      title: t('第二排序方向'),
      dataIndex: 'secondSort',
      hideInTable: true,
      valueType: 'select',
      initialValue: 'DESC',
      valueEnum: { DESC: { text: 'DESC' }, ASC: { text: 'ASC' } },
    },
  ], [initData?.agentList, initData?.selectedTaskCategoryId, initData?.taskCategoryOptions, navigate, t, lastQuery]);

  return (
    <PageContainer
      title={t('专员外包案件处理')}
      extra={
        currentAssignMethod ? (
          <Typography.Text type="secondary">
            {t('分配方式')}：{currentAssignMethod}
          </Typography.Text>
        ) : undefined
      }
    >
      <ProTable<AgentOutsourceCaseListItem>
        actionRef={actionRef}
        rowKey="taskId"
        columns={columns}
        headerTitle={t('案件列表')}
        search={{
          defaultCollapsed: false,
          collapseRender: false,
          labelWidth: 100,
          searchText: t('查询'),
          resetText: t('重置'),
        }}
        options={{ reload: true, density: true, setting: true }}
        scroll={{ x: 2600 }}
        pagination={{ pageSize: 10 }}
        toolBarRender={() => [
          <Button
            key="import-litiga"
            onClick={() => message.info(t('导入诉讼信息尚未在新系统接入，已记录在迁移日志中。'))}
          >
            {t('导入诉讼信息')}
          </Button>,
          initData?.iscsuser ? (
            <Button
              key="import-car"
              onClick={() => message.info(t('导入车辆信息尚未在新系统接入，已记录在迁移日志中。'))}
            >
              {t('导入车辆信息')}
            </Button>
          ) : null,
        ]}
        request={async (params) => {
          const payload = {
            page: Number(params.current ?? 1),
            size: Number(params.pageSize ?? 10),
            taskCategoryId: initData?.selectedTaskCategoryId ?? undefined,
            ...defaultQueryValues,
            ...normalizeFilterValues(params as Partial<FilterFormValues>),
          };
          setLastQuery(payload);
          const matched = initData?.taskCategoryOptions?.find((item) => item.value === payload.taskCategoryId);
          setCurrentAssignMethod(matched?.assignMethod ?? initData?.assignMethod ?? undefined);
          const response = await queryAgentOutsourceCases(payload);
          return {
            data: response.list,
            success: true,
            total: response.total,
          };
        }}
      />
    </PageContainer>
  );
};

export default AgentOutsourceCasesPage;
