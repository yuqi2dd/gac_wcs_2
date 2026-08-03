import {
  getCaseQuitInit,
  queryCaseQuitList,
  submitCaseQuit,
} from '@/features/outsource/case-quit/api';
import type {
  CaseQuitFilters,
  CaseQuitInitResponse,
  CaseQuitOption,
  CaseQuitRecord,
  SelectScope,
} from '@/features/outsource/case-quit/types';
import type { ActionType, ProColumns, ProFormInstance } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { App, Button, Radio, Space, Typography } from 'antd';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type FilterFormValues = CaseQuitFilters & {
  contractNoKeyword?: string;
};

const toSelectOptions = (items: CaseQuitOption[] | undefined) =>
  (items ?? []).map((item) => ({
    label: item.label || item.value,
    value: item.value,
  }));

/**
 * 外包案件手工退案页面：
 * 查询外包中案件，支持本页/全选后批量退回待外包队列。
 */
const CaseQuitPage: React.FC = () => {
  const { t } = useTranslation();
  const { message, modal } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const formRef = useRef<ProFormInstance | undefined>(undefined);
  const latestFiltersRef = useRef<CaseQuitFilters>({});
  const pageRowsRef = useRef<CaseQuitRecord[]>([]);
  const hasQueriedRef = useRef(false);

  const [initData, setInitData] = useState<CaseQuitInitResponse>();
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectScope, setSelectScope] = useState<SelectScope>('NONE');
  const [submitting, setSubmitting] = useState(false);

  const autoQueriedRef = useRef(false);

  useEffect(() => {
    void (async () => {
      const response = await getCaseQuitInit();
      setInitData(response);
    })();
  }, []);

  // 等区域下拉 options 就绪后再写默认值并自动查询
  useEffect(() => {
    if (!initData || autoQueriedRef.current) {
      return;
    }
    const firstRegion = initData.regions?.[0]?.value;
    if (!firstRegion) {
      return;
    }
    autoQueriedRef.current = true;
    formRef.current?.setFieldsValue({ regionCde: firstRegion });
    setTimeout(() => {
      formRef.current?.submit();
    }, 0);
  }, [initData]);

  /** 选择范围变化时，同步勾选当前页行。 */
  const refreshSelectionByScope = (scope: SelectScope) => {
    if (scope === 'NONE') {
      setSelectedRowKeys([]);
      return;
    }
    if (scope === 'ALL') {
      setSelectedRowKeys(pageRowsRef.current.map((item) => item.taskId));
    }
  };

  useEffect(() => {
    refreshSelectionByScope(selectScope);
  }, [selectScope]);

  /**
   * 组装查询条件。
   * 运算符按旧页面各字段首个可选项默认，避免查询区堆叠大量运算符下拉。
   */
  const buildFilters = (params: Partial<FilterFormValues>): CaseQuitFilters => ({
    agentId: params.agentId || undefined,
    agentIdOp: '=',
    taskCategoryId: params.taskCategoryId || undefined,
    taskCategoryIdOp: '=',
    dueDate1: params.dueDate1 ? dayjs(params.dueDate1).format('YYYY-MM-DD') : undefined,
    dueDate1Op: '>=',
    dueDate2: params.dueDate2 ? dayjs(params.dueDate2).format('YYYY-MM-DD') : undefined,
    dueDate2Op: '<=',
    caseId: params.caseId || undefined,
    caseIdOp: '=',
    vehicleRegNbr: params.vehicleRegNbr || undefined,
    vehicleRegNbrOp: '=',
    bpName: params.bpName || undefined,
    bpNameOp: 'like',
    contractNo: params.contractNoKeyword || params.contractNo || undefined,
    contractNoOp: '=',
    cityNme: params.cityNme || undefined,
    cityNmeOp: '=',
    stateNme: params.stateNme || undefined,
    stateNmeOp: '=',
    regionCde: params.regionCde || undefined,
    regionCdeOp: '=',
    orderBy: params.orderBy || 'OutsourceCase.dueDate',
    orderSort: params.orderSort || 'ASC',
  });

  const ensureSelection = () => {
    if (selectScope === 'NONE' || (selectScope === 'PAGE' && selectedRowKeys.length === 0)) {
      message.warning(t('请选择需要退案的任务'));
      return false;
    }
    return true;
  };

  /** 执行退案：ALL 按当前筛选全量，PAGE 按勾选 taskId。 */
  const runQuit = () => {
    if (!ensureSelection()) {
      return;
    }
    if (!latestFiltersRef.current.regionCde) {
      message.warning(t('区域代码不能为空，请确认已分配专员处理区域！'));
      return;
    }
    const isAll = selectScope === 'ALL';
    modal.confirm({
      title: isAll ? t('确认退回当前查询结果全部案件吗') : t('确认退回选中案件吗'),
      content: isAll
        ? t('系统将按当前筛选条件处理全部命中记录。')
        : t('将对勾选任务执行手工退案。'),
      onOk: async () => {
        setSubmitting(true);
        try {
          const result = await submitCaseQuit({
            taskIds: selectScope === 'PAGE' ? selectedRowKeys.map(String) : undefined,
            selectScope: isAll ? 'ALL' : 'PAGE',
            filters: latestFiltersRef.current,
          });
          message.success(`${t('外包退案成功')}：${result.quitCount}`);
          setSelectScope('NONE');
          actionRef.current?.reload();
        } finally {
          setSubmitting(false);
        }
      },
    });
  };

  const columns = useMemo<ProColumns<CaseQuitRecord>[]>(
    () => [
      {
        title: t('外包公司'),
        dataIndex: 'agentId',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: toSelectOptions(initData?.agents),
          showSearch: true,
          allowClear: true,
          optionFilterProp: 'label',
        },
      },
      {
        title: t('任务队列'),
        dataIndex: 'taskCategoryId',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: toSelectOptions(initData?.taskCategories),
          showSearch: true,
          allowClear: true,
          optionFilterProp: 'label',
        },
      },
      {
        title: t('退案日期1'),
        dataIndex: 'dueDate1',
        hideInTable: true,
        valueType: 'date',
      },
      {
        title: t('退案日期2'),
        dataIndex: 'dueDate2',
        hideInTable: true,
        valueType: 'date',
      },
      {
        title: t('案件ID'),
        dataIndex: 'caseId',
        hideInTable: true,
      },
      {
        title: t('车牌号'),
        dataIndex: 'vehicleRegNbr',
        hideInTable: true,
      },
      {
        title: t('当事人'),
        dataIndex: 'bpName',
        hideInTable: true,
      },
      {
        title: t('合同号'),
        dataIndex: 'contractNoKeyword',
        hideInTable: true,
      },
      {
        title: t('城市'),
        dataIndex: 'cityNme',
        hideInTable: true,
      },
      {
        title: t('省份'),
        dataIndex: 'stateNme',
        hideInTable: true,
      },
      {
        title: t('区域代码'),
        dataIndex: 'regionCde',
        hideInTable: true,
        valueType: 'select',
        formItemProps: {
          rules: [
            {
              required: true,
              message: t('区域代码不能为空，请确认已分配专员处理区域！'),
            },
          ],
        },
        fieldProps: {
          options: toSelectOptions(initData?.regions),
          showSearch: true,
          allowClear: true,
          optionFilterProp: 'label',
        },
        // 初始化后由 options 回填首个区域，对齐旧系统默认选中
      },
      {
        title: t('设置排序字段'),
        dataIndex: 'orderBy',
        hideInTable: true,
        valueType: 'select',
        initialValue: 'OutsourceCase.dueDate',
        fieldProps: {
          options: [{ label: t('退案日期'), value: 'OutsourceCase.dueDate' }],
        },
      },
      {
        title: t('排序方向'),
        dataIndex: 'orderSort',
        hideInTable: true,
        valueType: 'select',
        initialValue: 'ASC',
        valueEnum: {
          ASC: { text: t('升序') },
          DESC: { text: t('降序') },
        },
      },
      {
        title: t('区域名称'),
        dataIndex: 'regionName',
        search: false,
        width: 120,
        ellipsis: true,
      },
      {
        title: t('城市'),
        dataIndex: 'cityName',
        search: false,
        width: 100,
      },
      {
        title: t('省份'),
        dataIndex: 'stateName',
        search: false,
        width: 100,
      },
      {
        title: t('当事人'),
        dataIndex: 'businessPartnerName',
        search: false,
        width: 140,
        ellipsis: true,
      },
      {
        title: t('合同号'),
        dataIndex: 'contractNo',
        search: false,
        width: 140,
        ellipsis: true,
      },
      {
        title: t('逾期天数'),
        dataIndex: 'overdueDays',
        search: false,
        width: 100,
      },
      {
        title: t('逾期金额'),
        dataIndex: 'totalOdAmt',
        search: false,
        width: 120,
      },
      {
        title: t('外包公司'),
        dataIndex: 'agentName',
        search: false,
        width: 140,
        ellipsis: true,
      },
      {
        title: t('手别'),
        dataIndex: 'hand',
        search: false,
        width: 80,
      },
      {
        title: t('外包日期'),
        dataIndex: 'placDate',
        search: false,
        width: 120,
      },
      {
        title: t('退案日期'),
        dataIndex: 'dueDate',
        search: false,
        width: 120,
      },
      {
        title: t('外包金额'),
        dataIndex: 'placAmount',
        search: false,
        width: 120,
      },
      {
        title: t('任务队列名称'),
        dataIndex: 'taskCategoryName',
        search: false,
        width: 140,
        ellipsis: true,
      },
    ],
    [initData, t],
  );

  return (
    <PageContainer
      title={t('外包案件手工退案')}
      subTitle={t('查询外包中案件并执行手工退案，退回待外包队列。')}
    >
      <ProTable<CaseQuitRecord, FilterFormValues>
        actionRef={actionRef}
        size="small"
        rowKey="taskId"
        columns={columns}
        manualRequest
        form={{ ignoreRules: false, syncToUrl: false }}
        request={async (params) => {
          const filters = buildFilters(params);
          if (!filters.regionCde) {
            message.warning(t('区域代码不能为空，请确认已分配专员处理区域！'));
            return { data: [], success: true, total: 0 };
          }
          latestFiltersRef.current = filters;
          hasQueriedRef.current = true;
          const page = await queryCaseQuitList({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters,
          });
          pageRowsRef.current = page.list;
          if (selectScope === 'ALL') {
            setSelectedRowKeys(page.list.map((item) => item.taskId));
          }
          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
        formRef={formRef}
        rowSelection={{
          selectedRowKeys,
          onChange: (keys) => {
            setSelectedRowKeys(keys);
            setSelectScope(keys.length > 0 ? 'PAGE' : 'NONE');
          },
        }}
        search={{ labelWidth: 120, defaultCollapsed: false, span: 8 }}
        options={{ reload: true, density: true, setting: true }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
        scroll={{ x: 1600 }}
        tableAlertRender={false}
        toolbar={{
          actions: [
            <Radio.Group
              key="scope"
              value={
                selectScope === 'ALL' || selectScope === 'NONE'
                  ? selectScope
                  : undefined
              }
              onChange={(event) => setSelectScope(event.target.value as SelectScope)}
              optionType="button"
              buttonStyle="solid"
              options={[
                { label: t('查询结果全选'), value: 'ALL' },
                { label: t('取消全选'), value: 'NONE' },
              ]}
            />,
            <Button key="quit" type="primary" loading={submitting} onClick={runQuit}>
              {t('外包退案')}
            </Button>,
          ],
        }}
      />

      <Space direction="vertical" size={4} style={{ marginTop: 8 }}>
        <Typography.Paragraph type="secondary" style={{ marginBottom: 0 }}>
          {t('当前用户')}：{initData?.userId || '-'} / {t('当前岗位')}：
          {initData?.positionId || '-'}
        </Typography.Paragraph>
        <Typography.Paragraph type="secondary" style={{ marginBottom: 0 }}>
          {selectScope === 'ALL'
            ? t('当前操作范围为全部查询结果，执行时将按当前筛选条件处理全部命中记录。')
            : t('当前操作范围为勾选记录。')}
        </Typography.Paragraph>
      </Space>
    </PageContainer>
  );
};

export default CaseQuitPage;
