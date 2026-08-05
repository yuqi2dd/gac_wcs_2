import {
  assignCases,
  cancelAssign,
  checkAssign,
  downloadAssignResult,
  getResultOptions,
  preAssign,
  queryRegions,
  queryResult,
  updateDueDate,
  updateDueDateBatch,
  updatePlacType,
  updatePlacTypeBatch,
  updatePosition,
  updatePositionBatch,
} from './api';
import type {
  AssignResultRow,
  OptionItem,
  RegionRow,
  ResultOptionsResponse,
  ResultQueryRequest,
  ResultRow,
} from './types';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { history } from '@umijs/max';
import { App, Button, DatePicker, Select, Space, Table, Typography } from 'antd';
import type { Dayjs } from 'dayjs';
import dayjs from 'dayjs';
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';

type ViewMode = 'regions' | 'result' | 'assignResult';

const ERROR_LABELS: Record<string, string> = {
  UNMATCHED_TASKCATEGORY: '未匹配任务队列',
  UNMATCHED_POSITION: '未匹配岗位',
  UNMATCHED_AGENT: '未匹配外包公司',
  UNMATCHED_USER: '未匹配处理人',
  CASE_NOT_FOUND: '案件不存在',
};

/**
 * 批量外包派案页：区域汇总 → 预派案结果（筛选/三要素）→ 确认派案结果。
 */
const AssignBatchPage: React.FC = () => {
  const { message, modal } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);

  const [view, setView] = useState<ViewMode>('regions');
  const [regions, setRegions] = useState<RegionRow[]>([]);
  const [preAssignedCount, setPreAssignedCount] = useState(0);
  const [selectedRegions, setSelectedRegions] = useState<string[]>([]);
  const [dueDate, setDueDate] = useState<Dayjs | null>(null);
  const [loadingRegions, setLoadingRegions] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const [options, setOptions] = useState<ResultOptionsResponse>();
  const [selectedCaseIds, setSelectedCaseIds] = useState<string[]>([]);
  const [rowEditors, setRowEditors] = useState<
    Record<string, { positionId?: string; placType?: string; dueDate?: string }>
  >({});
  const [batchPlacType, setBatchPlacType] = useState<string>();
  const [batchPositionId, setBatchPositionId] = useState<string>();
  const [batchDueDate, setBatchDueDate] = useState<Dayjs | null>(null);
  const [repeatedContractNos, setRepeatedContractNos] = useState<string[]>([]);
  const [assignResult, setAssignResult] = useState<AssignResultRow[]>([]);
  const [downloadCaseIds, setDownloadCaseIds] = useState<string[]>([]);
  const [preAssignErrors, setPreAssignErrors] = useState<
    { errorCode: string; errorData: string }[]
  >([]);

  /** 加载区域汇总。 */
  const loadRegions = useCallback(async () => {
    setLoadingRegions(true);
    try {
      const data = await queryRegions();
      setRegions(data.regions ?? []);
      setPreAssignedCount(data.preAssignedCount ?? 0);
    } finally {
      setLoadingRegions(false);
    }
  }, []);

  /** 加载结果页选项。 */
  const loadOptions = useCallback(async () => {
    const data = await getResultOptions();
    setOptions(data);
    if (data.placTypes?.length) {
      setBatchPlacType((prev) => prev ?? data.placTypes[0].value);
    }
    if (data.positions?.length) {
      setBatchPositionId((prev) => prev ?? data.positions[0].value);
    }
  }, []);

  useEffect(() => {
    void loadRegions();
  }, [loadRegions]);

  const cityOptions = useMemo(() => {
    if (!options?.cities) return [];
    return options.cities;
  }, [options]);

  const toSelect = (items?: OptionItem[]) =>
    (items ?? []).map((item) => ({ label: item.label, value: item.value }));

  /** 提交预派案：必须勾选区域且填写退案日期。 */
  const handlePreAssign = async () => {
    if (!selectedRegions.length) {
      message.warning('请选择要派的案件区域！');
      return;
    }
    if (!dueDate) {
      message.warning('请填写外包退案日期');
      return;
    }
    // 旧页仅支持单选区域提交；多选时取第一个勾选项保持兼容
    const regionCode = selectedRegions[0];
    setSubmitting(true);
    try {
      const result = await preAssign(regionCode, dueDate.format('YYYY-MM-DD'));
      setPreAssignErrors(result.errors ?? []);
      setPreAssignedCount(result.preAssignedCount ?? 0);
      await loadOptions();
      setView('result');
      actionRef.current?.reload();
      if (result.errors?.length) {
        message.warning(`预派案完成，有 ${result.errors.length} 条未匹配记录`);
      } else {
        message.success('预派案完成');
      }
    } finally {
      setSubmitting(false);
    }
  };

  const openResult = async () => {
    await loadOptions();
    setView('result');
    actionRef.current?.reload();
  };

  const requireSelection = () => {
    if (!selectedCaseIds.length) {
      message.warning('请先勾选案件');
      return false;
    }
    return true;
  };

  /** 派案：先 CheckAssign，再确认后 Assign。 */
  const handleAssign = async (type: 'ALL' | 'PART') => {
    if (type === 'PART' && !requireSelection()) return;
    const caseIds = type === 'PART' ? selectedCaseIds : [];
    // ABS 行已标红；派案前提示与旧 AbsCaseAssign 一致，统一二次确认
    const content =
      type === 'PART'
        ? '确认派选中案件？若含 ABS 案件将一并派发。'
        : '确认派所有预派案案件？若含 ABS 案件将一并派发。';

    modal.confirm({
      title: '确认派案',
      content,
      onOk: async () => {
        setSubmitting(true);
        try {
          const check = await checkAssign(type, caseIds);
          if (!check.ok) {
            message.error(check.message || '派案前校验失败');
            return;
          }
          const result = await assignCases(type, caseIds);
          setAssignResult(result.list ?? []);
          setDownloadCaseIds(result.caseIds ?? []);
          setView('assignResult');
          message.success('派案完成');
        } finally {
          setSubmitting(false);
        }
      },
    });
  };

  const handleCancel = () => {
    if (!requireSelection()) return;
    modal.confirm({
      title: '取消预派案',
      content: '确认取消勾选案件的预派案？',
      onOk: async () => {
        await cancelAssign(selectedCaseIds);
        message.success('已取消预派案');
        setSelectedCaseIds([]);
        actionRef.current?.reload();
      },
    });
  };

  /** 跳转案件详情（只读），返回路径指回批量派案。 */
  const openCaseDetail = (record: ResultRow) => {
    if (!record.caseId) {
      message.warning('案件号为空，无法查看案件信息');
      return;
    }
    const params = new URLSearchParams();
    if (record.contractNo) {
      params.set('contractNo', record.contractNo);
    }
    if (record.customerName) {
      params.set('businessPartnerName', record.customerName);
    }
    params.set('backPath', '/outsource/assign-batch');
    history.push(
      `/collection-query/case-query/detail/${encodeURIComponent(record.caseId)}?${params.toString()}`,
    );
  };

  const resultColumns = useMemo<ProColumns<ResultRow>[]>(() => {
    const placTypes = toSelect(options?.placTypes);
    const positions = toSelect(options?.positions);
    return [
      {
        title: '合同号',
        dataIndex: 'contractNo',
        width: 140,
        search: false,
        render: (_, record) => (
          <Typography.Link
            type={record.absFlag === 'Y' ? 'danger' : undefined}
            strong={record.absFlag === 'Y'}
            onClick={() => openCaseDetail(record)}
          >
            {record.contractNo}
          </Typography.Link>
        ),
      },
      { title: '省份', dataIndex: 'stateName', width: 90, search: false },
      { title: '客户姓名', dataIndex: 'customerName', width: 120, search: false },
      { title: '任务队列', dataIndex: 'taskCategoryName', width: 140, search: false },
      { title: '逾期天数', dataIndex: 'overdueDD', width: 90, search: false },
      {
        title: '外包类型',
        dataIndex: 'placType',
        width: 220,
        search: false,
        render: (_, record) => {
          const editor = rowEditors[record.caseId] ?? {};
          return (
            <Space direction="vertical" size={4}>
              <span>{record.placTypeName ?? record.placType}</span>
              <Space>
                <Select
                  style={{ width: 120 }}
                  options={placTypes}
                  value={editor.placType ?? record.placType}
                  onChange={(value) =>
                    setRowEditors((prev) => ({
                      ...prev,
                      [record.caseId]: { ...prev[record.caseId], placType: value },
                    }))
                  }
                />
                <Button
                  size="small"
                  onClick={async () => {
                    const placType = editor.placType ?? record.placType;
                    if (!placType) return;
                    const resp = await updatePlacType(record.caseId, placType);
                    if (resp.success) {
                      message.success('已更新外包类型');
                      actionRef.current?.reload();
                    } else {
                      message.error(resp.message || '更新失败');
                    }
                  }}
                >
                  确定
                </Button>
              </Space>
            </Space>
          );
        },
      },
      {
        title: '外包金额',
        dataIndex: 'placAmount',
        width: 110,
        search: false,
      },
      {
        title: '岗位',
        dataIndex: 'positionName',
        width: 220,
        search: false,
        render: (_, record) => {
          const editor = rowEditors[record.caseId] ?? {};
          return (
            <Space direction="vertical" size={4}>
              <span>{record.positionName}</span>
              <Space>
                <Select
                  style={{ width: 160 }}
                  options={positions}
                  showSearch
                  optionFilterProp="label"
                  value={editor.positionId ?? record.positionId}
                  onChange={(value) =>
                    setRowEditors((prev) => ({
                      ...prev,
                      [record.caseId]: { ...prev[record.caseId], positionId: value },
                    }))
                  }
                />
                <Button
                  size="small"
                  onClick={async () => {
                    const positionId = editor.positionId ?? record.positionId;
                    if (!positionId) return;
                    await updatePosition(record.caseId, positionId);
                    message.success('已更新岗位');
                    actionRef.current?.reload();
                  }}
                >
                  确定
                </Button>
              </Space>
            </Space>
          );
        },
      },
      {
        title: 'ABS',
        dataIndex: 'absFlag',
        width: 70,
        search: false,
        render: (value) =>
          value === 'Y' ? <Typography.Text type="danger">Y</Typography.Text> : (value as string) || '',
      },
      {
        title: '退案日期',
        dataIndex: 'dueDate',
        width: 240,
        search: false,
        render: (_, record) => {
          const editor = rowEditors[record.caseId] ?? {};
          return (
            <Space direction="vertical" size={4}>
              <span>{record.dueDate}</span>
              <Space>
                <DatePicker
                  value={editor.dueDate ? dayjs(editor.dueDate) : undefined}
                  onChange={(value) =>
                    setRowEditors((prev) => ({
                      ...prev,
                      [record.caseId]: {
                        ...prev[record.caseId],
                        dueDate: value ? value.format('YYYY-MM-DD') : undefined,
                      },
                    }))
                  }
                  disabledDate={(current) =>
                    !!current &&
                    (current.isBefore(dayjs().startOf('day')) ||
                      current.isAfter(dayjs().add(180, 'day')))
                  }
                />
                <Button
                  size="small"
                  onClick={async () => {
                    const value = editor.dueDate;
                    if (!value) {
                      message.error('退案日期不可为空，无法确认退案日期！');
                      return;
                    }
                    await updateDueDate(record.caseId, value);
                    message.success('已更新退案日期');
                    actionRef.current?.reload();
                  }}
                >
                  确定
                </Button>
              </Space>
            </Space>
          );
        },
      },
      // —— 查询区字段 ——
      {
        title: '区域',
        dataIndex: 'regionCde',
        hideInTable: true,
        valueType: 'select',
        fieldProps: { options: toSelect(options?.regions), allowClear: true },
      },
      {
        title: '省份',
        dataIndex: 'state',
        hideInTable: true,
        valueType: 'select',
        fieldProps: { options: toSelect(options?.states), allowClear: true },
      },
      {
        title: '城市',
        dataIndex: 'city',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: cityOptions.map((c) => ({ label: c.label, value: c.value })),
          allowClear: true,
          showSearch: true,
        },
      },
      {
        title: '手别',
        dataIndex: 'lastHand',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: ['1', '2', '3', '4', '5'].map((v) => ({ label: v, value: v })),
          allowClear: true,
        },
      },
      {
        title: '外包类型',
        dataIndex: 'placType',
        hideInTable: true,
        valueType: 'select',
        fieldProps: { options: placTypes, allowClear: true },
      },
      {
        title: '逾期天数',
        dataIndex: 'overdueDDRange',
        valueType: 'digitRange',
        hideInTable: true,
        search: {
          transform: (value) => {
            if (!Array.isArray(value)) {
              return {};
            }
            const [start, end] = value as [
              number | null | undefined,
              number | null | undefined,
            ];
            return {
              overdueDD1: start != null ? String(start) : undefined,
              overdueDD2: end != null ? String(end) : undefined,
            };
          },
        },
      },
      {
        title: '外包金额',
        dataIndex: 'placAmountRange',
        valueType: 'digitRange',
        hideInTable: true,
        search: {
          transform: (value) => {
            if (!Array.isArray(value)) {
              return {};
            }
            const [start, end] = value as [
              number | null | undefined,
              number | null | undefined,
            ];
            return {
              placAmount1: start != null ? String(start) : undefined,
              placAmount2: end != null ? String(end) : undefined,
            };
          },
        },
      },
      {
        title: '欺诈标识',
        dataIndex: 'fraudCode',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: [
            { label: '是', value: '0' },
            { label: '否', value: '1' },
          ],
          allowClear: true,
        },
      },
      {
        title: '核销标识',
        dataIndex: 'writeOffFlag',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: [
            { label: '已核销', value: '0' },
            { label: '未核销', value: '1' },
          ],
          allowClear: true,
        },
      },
      {
        title: 'VPS标识',
        dataIndex: 'vpsFlag',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: [
            { label: 'F', value: 'F' },
            { label: 'T', value: 'T' },
          ],
          allowClear: true,
        },
      },
      {
        title: 'ABS标识',
        dataIndex: 'absFlag',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: [
            { label: 'N', value: 'N' },
            { label: 'Y', value: 'Y' },
          ],
          allowClear: true,
        },
      },
      {
        title: '收车标识',
        dataIndex: 'repossStatus',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: [
            { label: '未收车', value: 'N' },
            { label: '已收车', value: 'Y' },
            { label: '已放车', value: 'P' },
          ],
          allowClear: true,
        },
      },
      {
        title: '免抵押标识',
        dataIndex: 'mortageFlag',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: [
            { label: 'N', value: 'N' },
            { label: 'Y', value: 'Y' },
          ],
          allowClear: true,
        },
      },
      {
        title: '风险标识',
        dataIndex: 'riskLevel',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: ['1', '2', '3', '4', '5', 'L', 'H'].map((v) => ({ label: v, value: v })),
          allowClear: true,
        },
      },
    ];
  }, [options, rowEditors, cityOptions, message]);

  /** 区域汇总视图。 */
  if (view === 'regions') {
    return (
      <PageContainer title="批量外包派案">
        <Table<RegionRow>
          rowKey="regionCode"
          loading={loadingRegions}
          dataSource={regions}
          pagination={false}
          rowSelection={{
            selectedRowKeys: selectedRegions,
            onChange: (keys) => setSelectedRegions(keys as string[]),
          }}
          columns={[
            { title: '区域代码', dataIndex: 'regionCode' },
            { title: '件数', dataIndex: 'count' },
            { title: '金额', dataIndex: 'amount' },
          ]}
        />
        <div style={{ marginTop: 16 }}>
          <Space wrap>
            <span>外包退案日期</span>
            <DatePicker
              value={dueDate}
              onChange={setDueDate}
              disabledDate={(current) =>
                !!current &&
                (current.isBefore(dayjs().startOf('day')) ||
                  current.isAfter(dayjs().add(180, 'day')))
              }
            />
            <Button
              type="primary"
              loading={submitting}
              disabled={
                !regions.length ||
                (preAssignedCount > 0 &&
                  regions[0] &&
                  preAssignedCount === regions[0].count &&
                  selectedRegions.includes(regions[0].regionCode))
              }
              onClick={() => void handlePreAssign()}
            >
              派案
            </Button>
            {preAssignedCount > 0 ? (
              <Button type="link" onClick={() => void openResult()}>
                已执行预派案案件数量: {preAssignedCount}
              </Button>
            ) : null}
          </Space>
        </div>
      </PageContainer>
    );
  }

  /** 派案结果视图。 */
  if (view === 'assignResult') {
    return (
      <PageContainer
        title="批量派案结果"
        onBack={() => {
          setView('regions');
          void loadRegions();
        }}
      >
        <Table<AssignResultRow>
          rowKey="caseId"
          dataSource={assignResult}
          pagination={false}
          columns={[
            { title: '合同号', dataIndex: 'contractNo' },
            { title: '省份', dataIndex: 'stateName' },
            { title: '客户姓名', dataIndex: 'customerName' },
            { title: '任务队列', dataIndex: 'taskCategoryName' },
            { title: '外包类型', dataIndex: 'placTypeName' },
            { title: '外包金额', dataIndex: 'placAmount' },
            { title: '岗位', dataIndex: 'positionName' },
            {
              title: '是否成功',
              dataIndex: 'success',
              render: (value) => (value ? 'Y' : 'N'),
            },
          ]}
        />
        <Space style={{ marginTop: 16 }}>
          <Button
            onClick={() => {
              setView('regions');
              void loadRegions();
            }}
          >
            返回
          </Button>
          <Button
            type="primary"
            disabled={!downloadCaseIds.length}
            onClick={() => void downloadAssignResult(downloadCaseIds)}
          >
            下载
          </Button>
        </Space>
      </PageContainer>
    );
  }

  /** 预派案结果视图。 */
  return (
    <PageContainer
      title="批量外包派案结果"
      onBack={() => {
        setView('regions');
        void loadRegions();
      }}
    >
      <ProTable<ResultRow>
        rowKey="caseId"
        actionRef={actionRef}
        columns={resultColumns}
        search={{ labelWidth: 100, defaultCollapsed: false }}
        rowSelection={{
          selectedRowKeys: selectedCaseIds,
          onChange: (keys) => setSelectedCaseIds(keys as string[]),
        }}
        request={async (params) => {
          const payload: ResultQueryRequest = {
            page: params.current,
            size: params.pageSize,
            regionCde: params.regionCde,
            state: params.state,
            city: params.city,
            lastHand: params.lastHand,
            placType: params.placType,
            overdueDD1: params.overdueDD1,
            overdueDD2: params.overdueDD2,
            placAmount1: params.placAmount1,
            placAmount2: params.placAmount2,
            fraudCode: params.fraudCode,
            writeOffFlag: params.writeOffFlag,
            vpsFlag: params.vpsFlag,
            absFlag: params.absFlag,
            repossStatus: params.repossStatus,
            mortageFlag: params.mortageFlag,
            riskLevel: params.riskLevel,
          };
          const data = await queryResult(payload);
          return {
            data: data.list ?? [],
            total: data.total ?? 0,
            success: true,
          };
        }}
        pagination={{ defaultPageSize: 20, showSizeChanger: true }}
        toolBarRender={() => [
          <Button key="all" type="primary" loading={submitting} onClick={() => void handleAssign('ALL')}>
            派所有案件
          </Button>,
          <Button key="part" loading={submitting} onClick={() => void handleAssign('PART')}>
            派选中案件
          </Button>,
          <Button key="cancel" danger onClick={handleCancel}>
            取消预派案
          </Button>,
        ]}
        headerTitle="预派案列表"
        footer={() => (
          <Space direction="vertical" style={{ width: '100%' }} size="middle">
            <Space wrap size="large" align="center">
              <Typography.Text strong>批量修改三要素：</Typography.Text>
              <Space size="middle">
                <span>外包类型</span>
                <Select
                  style={{ width: 140 }}
                  options={toSelect(options?.placTypes)}
                  value={batchPlacType}
                  onChange={setBatchPlacType}
                />
                <Button
                  onClick={async () => {
                    if (!requireSelection() || !batchPlacType) return;
                    modal.confirm({
                      title: '确认批量修改外包类型吗?',
                      onOk: async () => {
                        await updatePlacTypeBatch(selectedCaseIds, batchPlacType);
                        message.success('已批量更新外包类型');
                        actionRef.current?.reload();
                      },
                    });
                  }}
                >
                  确定
                </Button>
              </Space>
              <Space size="middle">
                <span>岗位</span>
                <Select
                  style={{ width: 200 }}
                  options={toSelect(options?.positions)}
                  showSearch
                  optionFilterProp="label"
                  value={batchPositionId}
                  onChange={setBatchPositionId}
                />
                <Button
                  onClick={async () => {
                    if (!requireSelection() || !batchPositionId) return;
                    modal.confirm({
                      title: '确认批量修改岗位ID吗?',
                      onOk: async () => {
                        const resp = await updatePositionBatch(
                          selectedCaseIds,
                          batchPositionId,
                        );
                        setRepeatedContractNos(resp.repeatedContractNos ?? []);
                        setSelectedCaseIds(resp.updatedCaseIds ?? []);
                        message.success('已批量更新岗位');
                        actionRef.current?.reload();
                      },
                    });
                  }}
                >
                  确定
                </Button>
              </Space>
              <Space size="middle">
                <span>退案日期</span>
                <DatePicker
                  value={batchDueDate}
                  onChange={setBatchDueDate}
                  disabledDate={(current) =>
                    !!current &&
                    (current.isBefore(dayjs().startOf('day')) ||
                      current.isAfter(dayjs().add(180, 'day')))
                  }
                />
                <Button
                  onClick={async () => {
                    if (!requireSelection() || !batchDueDate) return;
                    modal.confirm({
                      title: '确认批量修改退案日期吗?',
                      onOk: async () => {
                        await updateDueDateBatch(
                          selectedCaseIds,
                          batchDueDate.format('YYYY-MM-DD'),
                        );
                        message.success('已批量更新退案日期');
                        actionRef.current?.reload();
                      },
                    });
                  }}
                >
                  确定
                </Button>
              </Space>
            </Space>
            {repeatedContractNos.length ? (
              <Typography.Text type="danger">
                与上次派案岗位ID重复的合同：{repeatedContractNos.join('、')}
              </Typography.Text>
            ) : null}
            {preAssignErrors.length ? (
              <Table
                size="small"
                pagination={false}
                rowKey={(_, index) => String(index)}
                dataSource={preAssignErrors}
                columns={[
                  {
                    title: '错误类型',
                    dataIndex: 'errorCode',
                    render: (code: string) => ERROR_LABELS[code] || code,
                  },
                  { title: '错误原因', dataIndex: 'errorData' },
                ]}
              />
            ) : null}
          </Space>
        )}
      />
    </PageContainer>
  );
};

export default AssignBatchPage;
