import CarInfoImportModal from '@/features/case-manager/collection-tasks/CarInfoImportModal';
import {
  batchApplyCollectionTaskDesensitization,
  queryCollectionTasks,
} from '@/features/case-manager/collection-tasks/api';
import type {
  CollectionTaskCategory,
  CollectionTaskListItem,
  CollectionTaskQueryRequest,
  CollectionTaskQueryResponse,
} from '@/features/case-manager/collection-tasks/types';
import {
  CheckCircleOutlined,
  DownOutlined,
  ProfileOutlined,
} from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useNavigate } from '@umijs/max';
import { App, Button, Card, Popover, Space, Typography } from 'antd';
import { createStyles } from 'antd-style';
import dayjs from 'dayjs';
import React, { useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

const orderOptions = [
  { label: '城市区域', value: 'cc.region_cde' },
  { label: '省份', value: 'cc.state_cde' },
  { label: '城市', value: 'cc.city_cde' },
  { label: 'PTP结果', value: 'cc.ptp_result' },
  { label: '合同号', value: 'contract.EXTERNAL_CONTRACT_NBR' },
  { label: '核销状态', value: 'cc.WRITE_OFF_FLAG' },
  { label: '本金余额', value: 'cc.RESIDE_DUE_PRINCIPAL_AMT' },
  { label: '风险等级', value: 'cc.risk_level' },
  { label: '建单时间', value: 'task.create_time' },
  { label: '预约日期', value: 'task.appoint_date' },
  { label: '最后行动代码', value: 'cc.last_collection_code' },
  { label: '最后行动时间', value: 'cc.last_collection_time' },
  { label: '逾期天数', value: 'cc.overdue_dd' },
  { label: '逾期金额', value: 'cc.total_Od_Amt' },
  { label: '当前租期', value: 'cc.curr_Rental_Id' },
];

type FilterFormValues = {
  bpName?: string;
  contractNo?: string;
  createTime?: string;
  province?: string;
  city?: string;
  actionCode?: string;
  overdueDD1?: string;
  overdueDD2?: string;
  outstandingAmt1?: string;
  outstandingAmt2?: string;
  scoreCard1?: string;
  scoreCard2?: string;
  m2RiskLevel?: string;
  repossStatus?: string;
  jlFlag?: string;
  lawstep?: string;
  firstOrderField?: string;
  firstSort?: string;
  secondOrderField?: string;
  secondSort?: string;
};

const defaultQueryValues: Partial<FilterFormValues> = {
  firstSort: 'DESC',
  secondSort: 'DESC',
};

const normalizeFilterValues = (values?: Partial<FilterFormValues>): Partial<CollectionTaskQueryRequest> => ({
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
  scoreCard1: values?.scoreCard1 || undefined,
  scoreCard2: values?.scoreCard2 || undefined,
  m2RiskLevel: values?.m2RiskLevel || undefined,
  repossStatus: values?.repossStatus || undefined,
  jlFlag: values?.jlFlag || undefined,
  lawstep: values?.lawstep || undefined,
  firstOrderField: values?.firstOrderField || undefined,
  firstSort: values?.firstSort || 'DESC',
  secondOrderField: values?.secondOrderField || undefined,
  secondSort: values?.secondSort || 'DESC',
});

const useStyles = createStyles(({ token, css }) => ({
  queuePopover: css`
    width: 680px;
    max-width: calc(100vw - 80px);
  `,
  queueRow: css`
    display: grid;
    grid-template-columns: minmax(180px, 1fr) 100px 86px 86px 86px;
    gap: 12px;
    align-items: center;
    padding: 8px 10px;
    cursor: pointer;
    border-radius: ${token.borderRadiusSM}px;

    &:hover {
      background: ${token.colorFillTertiary};
    }
  `,
  queueHeader: css`
    color: ${token.colorTextSecondary};
    cursor: default;
    font-size: 12px;

    &:hover {
      background: transparent;
    }
  `,
}));

const getCategoryLabel = (item?: CollectionTaskCategory | null) =>
  item?.taskCategoryNameCn || item?.taskCategoryNameEn || item?.taskCategoryId || '-';

const buildDetailUrl = (
  record: CollectionTaskListItem,
  taskCategoryId?: string | null,
  type?: string | null,
) => {
  const params = new URLSearchParams();
  if (taskCategoryId) params.set('taskCategoryId', taskCategoryId);
  if (type) params.set('type', type);
  if (record.contractNo) params.set('contractNo', record.contractNo);
  if (record.bpName) params.set('bpName', record.bpName);
  const borrowerContract = [record.bpName, record.contractNo].filter(Boolean).join('-');
  const tabTitle = `任务详情-${borrowerContract || record.contractNo || record.taskId}`;
  if (tabTitle) params.set('tabTitle', tabTitle);
  return `/case-manager/collection-tasks/detail/${encodeURIComponent(record.taskId)}?${params.toString()}`;
};

const readOptionalField = (record: CollectionTaskListItem, field: string) =>
  (record as CollectionTaskListItem & Record<string, string | null | undefined>)[field] ?? '-';

const CollectionTasksPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const navigate = useNavigate();
  const { styles, cx } = useStyles();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [page, setPage] = useState<CollectionTaskQueryResponse>();
  const [selectedRows, setSelectedRows] = useState<CollectionTaskListItem[]>([]);
  const [importModalOpen, setImportModalOpen] = useState(false);
  const [queueParams, setQueueParams] =
    useState<Pick<CollectionTaskQueryRequest, 'taskCategoryId' | 'type'>>({});

  const activeCategory = useMemo(
    () =>
      page?.categories.find(
        (item) =>
          item.taskCategoryId === page.selectedTaskCategoryId &&
          item.type === page.selectedType,
      ),
    [page],
  );

  const searchColumns = useMemo<ProColumns<CollectionTaskListItem>[]>(
    () => [
      { title: t('合同号'), dataIndex: 'contractNo', valueType: 'text', hideInTable: true },
      { title: t('当事人'), dataIndex: 'bpName', valueType: 'text', hideInTable: true },
      { title: t('最后行动代码'), dataIndex: 'actionCode', valueType: 'text', hideInTable: true },
      {
        title: t('逾期天数'),
        dataIndex: 'overdueDDRange',
        valueType: 'digitRange',
        hideInTable: true,
        search: {
          transform: (value) => {
            if (!Array.isArray(value)) {
              return {};
            }
            const [start, end] = value as [number | null | undefined, number | null | undefined];
            return {
              overdueDD1: start != null ? String(start) : undefined,
              overdueDD2: end != null ? String(end) : undefined,
            };
          },
        },
      },
      {
        title: t('逾期金额'),
        dataIndex: 'outstandingAmtRange',
        valueType: 'digitRange',
        hideInTable: true,
        search: {
          transform: (value) => {
            if (!Array.isArray(value)) {
              return {};
            }
            const [start, end] = value as [number | null | undefined, number | null | undefined];
            return {
              outstandingAmt1: start != null ? String(start) : undefined,
              outstandingAmt2: end != null ? String(end) : undefined,
            };
          },
        },
      },
      {
        title: t('M1催收评分'),
        dataIndex: 'scoreCardRange',
        valueType: 'digitRange',
        hideInTable: true,
        search: {
          transform: (value) => {
            if (!Array.isArray(value)) {
              return {};
            }
            const [start, end] = value as [number | null | undefined, number | null | undefined];
            return {
              scoreCard1: start != null ? String(start) : undefined,
              scoreCard2: end != null ? String(end) : undefined,
            };
          },
        },
      },
      { title: t('派单日期'), dataIndex: 'createTime', valueType: 'date', hideInTable: true, hideInSearch: true },
      { title: t('省份'), dataIndex: 'province', valueType: 'text', hideInTable: true },
      { title: t('城市'), dataIndex: 'city', valueType: 'text', hideInTable: true, hideInSearch: true },
      {
        title: t('M2风险等级'),
        dataIndex: 'm2RiskLevel',
        valueType: 'select',
        hideInTable: true,
        hideInSearch: true,
        valueEnum: { Y: { text: 'Y' }, N: { text: 'N' } },
      },
      {
        title: t('收车状态'),
        dataIndex: 'repossStatus',
        valueType: 'select',
        hideInTable: true,
        hideInSearch: true,
        valueEnum: {
          Y: { text: t('已收车') },
          P: { text: t('已放车') },
          N: { text: t('未收车') },
        },
      },
      {
        title: t('联合贷标识'),
        dataIndex: 'jlFlag',
        valueType: 'select',
        hideInTable: true,
        hideInSearch: true,
        valueEnum: { Y: { text: 'Y' }, N: { text: 'N' } },
      },
      { title: t('诉讼阶段'), dataIndex: 'lawstep', valueType: 'text', hideInTable: true, hideInSearch: true },
      {
        title: t('第一排序字段'),
        dataIndex: 'firstOrderField',
        valueType: 'select',
        hideInTable: true,
        fieldProps: { options: orderOptions, allowClear: true },
      },
      {
        title: t('第一排序方向'),
        dataIndex: 'firstSort',
        valueType: 'select',
        hideInTable: true,
        valueEnum: { DESC: { text: 'DESC' }, ASC: { text: 'ASC' } },
      },
      {
        title: t('第二排序字段'),
        dataIndex: 'secondOrderField',
        valueType: 'select',
        hideInTable: true,
        fieldProps: { options: orderOptions, allowClear: true },
      },
      {
        title: t('第二排序方向'),
        dataIndex: 'secondSort',
        valueType: 'select',
        hideInTable: true,
        valueEnum: { DESC: { text: 'DESC' }, ASC: { text: 'ASC' } },
      },
    ],
    [t],
  );

  const listColumns = useMemo<ProColumns<CollectionTaskListItem>[]>(
    () => [
      {
        title: t('处理'),
        key: 'action',
        width: 70,
        fixed: 'left',
        search: false,
        render: (_, record) => (
          <Button
            type="link"
            onClick={() =>
              navigate(
                buildDetailUrl(
                  record,
                  page?.selectedTaskCategoryId,
                  page?.selectedType,
                ),
              )
            }
          >
            {t('处理')}
          </Button>
        ),
      },
      { title: t('当事人'), dataIndex: 'bpName', width: 100, ellipsis: true, search: false },
      { title: t('合同号'), dataIndex: 'contractNo', width: 100, ellipsis: true, search: false },
      { title: t('联合贷标识'), dataIndex: 'jlFlag', width: 90, search: false },
      { title: t('逾期天数'), dataIndex: 'totalOdDays', width: 80, search: false },
      { title: t('M1等级'), dataIndex: 'riskLevel', width: 80, search: false },
      { title: t('M1评分'), dataIndex: 'scoreCard', width: 80, search: false },
      { title: t('M2等级'), dataIndex: 'm2RiskLevel', width: 80, search: false },
      { title: t('M2评分'), dataIndex: 'm2ScoreCard', width: 80, search: false },
      { title: t('剩余金额'), dataIndex: 'totalOdAmt', width: 100, search: false },
      { title: t('车型'), dataIndex: 'carStyle', width: 120, search: false, ellipsis: true },
      { title: t('约会日期'), dataIndex: 'appointTime', width: 160, search: false },
      { title: t('区域'), dataIndex: 'regionName', width: 100, search: false },
      { title: t('省份'), dataIndex: 'provinceName', width: 100, search: false },
      { title: t('城市'), dataIndex: 'cityName', width: 100, search: false },
      { title: t('行动代码'), dataIndex: 'lastActionName', width: 80, search: false },
      { title: t('最近行动时间'), dataIndex: 'lastActionTime', width: 160, search: false },
      {
        title: t('贷款金额'),
        dataIndex: 'loanAmount',
        width: 120,
        search: false,
        render: (_, record) => readOptionalField(record, 'loanAmount'),
      },
      {
        title: t('未偿本金'),
        dataIndex: 'unpaidPrincipal',
        width: 120,
        search: false,
        render: (_, record) => readOptionalField(record, 'unpaidPrincipal'),
      },
      { title: t('派单时间'), dataIndex: 'createTime', width: 160, search: false },
      {
        title: t('PTP标识'),
        dataIndex: 'ptpFlag',
        width: 90,
        search: false,
        render: (_, record) => readOptionalField(record, 'ptpFlag'),
      },
      { title: t('收车状态'), dataIndex: 'repossStatus', width: 80, search: false },
      { title: t('ABS标识'), dataIndex: 'absFlag', width: 80, search: false },
    ],
    [navigate, page?.selectedTaskCategoryId, page?.selectedType, t],
  );

  const queueContent = (
    <div className={styles.queuePopover}>
      <div className={cx(styles.queueRow, styles.queueHeader)}>
        <span>{t('任务队列')}</span>
        <span>{t('分配方式')}</span>
        <span>{t('总量')}</span>
        <span>{t('新任务')}</span>
        <span>{t('已处理')}</span>
      </div>
      {(page?.categories ?? []).map((item) => (
        <div
          className={styles.queueRow}
          key={`${item.type}-${item.taskCategoryId}`}
          onClick={() => {
            setQueueParams({
              taskCategoryId: item.taskCategoryId,
              type: item.type,
            });
            setSelectedRows([]);
            void actionRef.current?.reloadAndRest?.();
          }}
        >
          <Typography.Text ellipsis strong>
            {getCategoryLabel(item)}
          </Typography.Text>
          <Typography.Text type="secondary">{item.type}</Typography.Text>
          <span>{item.taskCount}</span>
          <Typography.Text type="danger">{item.newTaskCount}</Typography.Text>
          <Typography.Text type="success">{item.handledCount}</Typography.Text>
        </div>
      ))}
    </div>
  );

  return (
    <PageContainer title={t('任务处理')}>
      <Card size='small'>
        <Space>
          <ProfileOutlined />
          <Typography.Text strong>{getCategoryLabel(activeCategory)}</Typography.Text>
          {activeCategory ? (
            <Typography.Text type="secondary">
              {activeCategory.type} / {t('总量')} {activeCategory.taskCount} / {t('新任务')} {activeCategory.newTaskCount}
            </Typography.Text>
          ) : null}
        </Space>
        <Popover content={queueContent} trigger="hover" placement="bottomRight">
          <Button size="small" icon={<ProfileOutlined />}>
            {t('任务队列')} <DownOutlined />
          </Button>
        </Popover>
      </Card>

      <ProTable<CollectionTaskListItem>
        actionRef={actionRef}
        size="small"
        rowKey="taskId"
        headerTitle={t('任务列表')}
        columns={[...searchColumns, ...listColumns]}
        request={async (params) => {
          const response = await queryCollectionTasks({
            page: Number(params.current ?? 1),
            size: Number(params.pageSize ?? 10),
            taskCategoryId: queueParams.taskCategoryId,
            type: queueParams.type,
            ...defaultQueryValues,
            ...normalizeFilterValues(params as Partial<FilterFormValues>),
          });
          setPage(response);
          setSelectedRows([]);
          return {
            data: response.list,
            success: true,
            total: response.total,
          };
        }}
        params={queueParams}
        form={{ initialValues: defaultQueryValues }}
        search={{
          labelWidth: 100,
          span: 6,
          defaultCollapsed: true,
          searchText: t('查询'),
          resetText: t('重置'),
        }}
        options={{ reload: true, density: true, setting: true }}
        scroll={{ x: 2200 }}
        pagination={{ pageSize: 100 }}
        rowSelection={{
          selectedRowKeys: selectedRows.map((item) => item.taskId),
          onChange: (_, rows) => setSelectedRows(rows),
        }}
        tableAlertRender={false}
        toolBarRender={() => [
          <Button
            key="batch-desensitization"
            icon={<CheckCircleOutlined />}
            disabled={selectedRows.length === 0}
            onClick={async () => {
              const contractNos = selectedRows
                .map((item) => item.contractNo)
                .filter((item): item is string => Boolean(item));
              if (contractNos.length === 0) {
                message.warning(t('所选记录缺少合同号，无法发起批量申请。'));
                return;
              }
              const response = await batchApplyCollectionTaskDesensitization(contractNos);
              message.success(
                `${t('批量申请已提交')}：${response.successCount} ${t('成功')} / ${response.failCount} ${t('失败')}`,
              );
              setSelectedRows([]);
            }}
          >
            {t('批量脱敏申请')}
          </Button>,
          // 旧 tasklist：仅外包/诉讼/收车等专员岗位显示「导入车辆信息」
          page?.csUser ? (
            <Button key="import-car-info" onClick={() => setImportModalOpen(true)}>
              {t('导入车辆信息')}
            </Button>
          ) : null,
        ]}
        onRow={(record) => ({
          style:
            record.rowColor === 'R'
              ? { backgroundColor: '#fff1f0' }
              : record.rowColor === 'Y'
                ? { backgroundColor: '#fffbe6' }
                : {},
        })}
      />

      <CarInfoImportModal
        open={importModalOpen}
        taskCategoryId={page?.selectedTaskCategoryId ?? queueParams.taskCategoryId}
        type={page?.selectedType ?? queueParams.type}
        onClose={() => setImportModalOpen(false)}
        onImported={() => actionRef.current?.reload()}
      />
    </PageContainer>
  );
};

export default CollectionTasksPage;
