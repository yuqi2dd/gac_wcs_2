import {
  getCollectionTaskDetail,
  getNextCollectionTask,
} from '@/features/case-manager/collection-tasks/api';
import {
  getAgentOutsourceCaseDetail,
  getNextAgentOutsourceCase,
} from '@/features/case-manager/agent-outsource-cases/api';
import { getNextMyCollectionTask } from '@/features/case-manager/my-collection-tasks/api';
import CollectionActionDrawer from '@/features/case-manager/collection-tasks/CollectionActionDrawer';
import TaskOperationDrawer from '@/features/case-manager/collection-tasks/TaskOperationDrawer';
import type {
  CollectionTaskDetailDto,
  CollectionTaskQueryRequest,
} from '@/features/case-manager/collection-tasks/types';
import {
  ContractDesensitizationActionButton,
  ContractDesensitizationContext,
  ContractDesensitizationCountdownTag,
  ContractDesensitizationStatusAlert,
  useContractDesensitization,
} from '@/features/desensitization/contract-viewing';
import { getTaskDetailTabComponent } from '@/features/tab-page/registry';
import {
  FormOutlined,
  AppstoreOutlined
} from '@ant-design/icons';
import { PageContainer, ProDescriptions } from '@ant-design/pro-components';
import { useAccess, useLocation, useNavigate, useParams } from '@umijs/max';
import { Alert, App, Button, Space, Tabs } from 'antd';
import { createStyles } from 'antd-style';
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type TaskTabItem = {
  key: string;
  label: React.ReactNode;
  children: React.ReactNode;
  disabled?: boolean;
};

type FloatingActionKey = 'operation' | 'action';

const useStyles = createStyles(({ token, css }) => ({
  floatingAction: css`
    position: fixed;
    inset-inline-end: 0;
    z-index: 20;
    user-select: none;
  `,
  floatingButton: css`
    width: 42px;
    min-width: 42px;
    height: 120px;
    padding: 8px 4px;
    border-start-end-radius: 0;
    border-end-end-radius: 0;
    writing-mode: vertical-rl;
    box-shadow: ${token.boxShadowSecondary};
    cursor: ns-resize;
  `,
}));

const buildTitle = (detail?: CollectionTaskDetailDto) => {
  if (!detail) {
    return '任务详情';
  }
  const borrowerContract = [detail.bpName, detail.contractNo].filter(Boolean).join('-');
  return `任务详情-${borrowerContract || detail.contractNo || detail.taskId}`;
};

/** 任务态案件详情容器统一维护合同维度脱敏状态，保证多个页签共用同一次授权和查看时段。 */
const CollectionTaskDetailPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const access = useAccess();
  const params = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const { styles } = useStyles();
  const [detail, setDetail] = useState<CollectionTaskDetailDto>();
  const [loading, setLoading] = useState(false);
  const [operationOpen, setOperationOpen] = useState(false);
  const [actionOpen, setActionOpen] = useState(false);
  const [activeTabKey, setActiveTabKey] = useState('overview');
  const [tabRefreshVersion, setTabRefreshVersion] = useState<Record<string, number>>({});
  const [floatingTop, setFloatingTop] = useState<Record<FloatingActionKey, number>>({
    operation: 248,
    action: 384,
  });
  const dragStateRef = useRef<{
    key: FloatingActionKey;
    startY: number;
    startTop: number;
    moved: boolean;
  } | null>(null);

  const query = useMemo(() => new URLSearchParams(location.search), [location.search]);
  const taskId = params.taskId;
  const taskCategoryId = query.get('taskCategoryId') ?? undefined;
  const type = query.get('type') ?? undefined;
  const source = query.get('source') ?? undefined;
  const backPath = query.get('backPath') ?? '/case-manager/collection-tasks';
  const readOnly = query.get('readOnly') === 'true' || !access.canHandleCollectionTasks;
  const taskQueryDetailRoute = location.pathname.startsWith('/collection-query/task-query/detail/');

  const queryParams = useMemo<CollectionTaskQueryRequest>(
    () => ({
      taskCategoryId,
      type,
      bpName: query.get('bpName') ?? undefined,
      contractNo: query.get('contractNo') ?? undefined,
      createTime: query.get('createTime') ?? undefined,
      province: query.get('province') ?? undefined,
      city: query.get('city') ?? undefined,
      actionCode: query.get('actionCode') ?? undefined,
      overdueDD1: query.get('overdueDD1') ?? undefined,
      overdueDD2: query.get('overdueDD2') ?? undefined,
      outstandingAmt1: query.get('outstandingAmt1') ?? undefined,
      outstandingAmt2: query.get('outstandingAmt2') ?? undefined,
      scoreCard1: query.get('scoreCard1') ?? undefined,
      scoreCard2: query.get('scoreCard2') ?? undefined,
      m2RiskLevel: query.get('m2RiskLevel') ?? undefined,
      writeoffStatus: query.get('writeoffStatus') ?? undefined,
      repossStatus: query.get('repossStatus') ?? undefined,
      agentId: query.get('agentId') ?? undefined,
      jlFlag: query.get('jlFlag') ?? undefined,
      absFlag: query.get('absFlag') ?? undefined,
      lawstep: query.get('lawstep') ?? undefined,
      firstOrderField: query.get('firstOrderField') ?? undefined,
      firstSort: query.get('firstSort') ?? undefined,
      secondOrderField: query.get('secondOrderField') ?? undefined,
      secondSort: query.get('secondSort') ?? undefined,
    }),
    [query, taskCategoryId, type],
  );

  const loadDetail = async (
    nextTaskId = taskId,
    nextTaskCategoryId = taskCategoryId,
    nextType = type,
  ) => {
    if (!nextTaskId) {
      return;
    }
    setLoading(true);
    try {
      const response = source === 'agent-outsource-cases'
        ? await getAgentOutsourceCaseDetail(nextTaskId, nextTaskCategoryId)
        : await getCollectionTaskDetail(nextTaskId, nextTaskCategoryId, nextType);
      setDetail(response);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadDetail();
  }, [source, taskId, taskCategoryId, type]);

  useEffect(() => {
    if (!detail) {
      setActiveTabKey('overview');
      return;
    }

    const availableTabKeys = new Set([
      'overview',
      ...(detail.tabPages ?? []).map((tab) => tab.tabPageCode),
    ]);
    if (!availableTabKeys.has(activeTabKey)) {
      setActiveTabKey('overview');
    }
  }, [activeTabKey, detail]);

  useEffect(() => {
    const handlePointerMove = (event: PointerEvent) => {
      const dragState = dragStateRef.current;
      if (!dragState) {
        return;
      }

      const offsetY = event.clientY - dragState.startY;
      if (Math.abs(offsetY) > 4) {
        dragState.moved = true;
      }

      const minTop = 140;
      const maxTop = Math.max(minTop, window.innerHeight - 140);
      const nextTop = Math.min(Math.max(dragState.startTop + offsetY, minTop), maxTop);

      setFloatingTop((current) => ({
        ...current,
        [dragState.key]: nextTop,
      }));
    };

    const clearDragState = () => {
      window.setTimeout(() => {
        dragStateRef.current = null;
      }, 0);
    };

    window.addEventListener('pointermove', handlePointerMove);
    window.addEventListener('pointerup', clearDragState);
    window.addEventListener('pointercancel', clearDragState);

    return () => {
      window.removeEventListener('pointermove', handlePointerMove);
      window.removeEventListener('pointerup', clearDragState);
      window.removeEventListener('pointercancel', clearDragState);
    };
  }, []);

  const overviewColumns = useMemo(
    () => [
      {
        title: t('任务队列'),
        dataIndex: 'taskCategoryName',
        renderText: () => detail?.taskCategoryName || detail?.taskCategoryId || '-',
      },
      { title: t('合同号'), dataIndex: 'contractNo' },
      { title: t('借款人'), dataIndex: 'bpName' },
      { title: t('岗位'), dataIndex: 'positionName' },
      {
        title: t('当前用户'),
        dataIndex: 'userName',
        renderText: (value?: string | null) => value || '-',
      },
      { title: t('省份'), dataIndex: 'provinceName' },
      { title: t('城市'), dataIndex: 'cityName' },
      { title: t('区域'), dataIndex: 'regionName' },
      { title: t('逾期天数'), dataIndex: 'totalOdDays' },
      { title: t('逾期金额'), dataIndex: 'totalOdAmt' },
      { title: t('风险等级'), dataIndex: 'riskLevel' },
      { title: t('M1催收评分'), dataIndex: 'scoreCard' },
    ],
    [detail, t],
  );
  const desensitization = useContractDesensitization(detail?.contractNo, t);

  const handleTabRefresh = useCallback((tabKey: string) => {
    setActiveTabKey(tabKey);
    setTabRefreshVersion((current) => ({
      ...current,
      [tabKey]: (current[tabKey] ?? 0) + 1,
    }));
  }, []);

  const renderRefreshableTabLabel = useCallback((tabKey: string, label: React.ReactNode) => (
    <span
      onContextMenu={(event) => {
        event.preventDefault();
        handleTabRefresh(tabKey);
      }}
    >
      {label}
    </span>
  ), [handleTabRefresh]);

  const taskTabs = useMemo(() => {
    const items: TaskTabItem[] = [
      {
        key: 'overview',
        label: renderRefreshableTabLabel('overview', t('任务概览')),
        children: (
          <ProDescriptions
            key={`overview-${tabRefreshVersion.overview ?? 0}`}
            column={2}
            bordered
            columns={overviewColumns}
            dataSource={detail}
          />
        ),
      },
    ];

    if (!detail) {
      return items;
    }

    for (const tab of detail.tabPages ?? []) {
      const name = tab.tabPageName ?? tab.tabPageNameEn ?? tab.tabPageCode;
      const TabComponent = getTaskDetailTabComponent(tab.tabPageCode);
      const refreshVersion = tabRefreshVersion[tab.tabPageCode] ?? 0;
      items.push({
        key: tab.tabPageCode,
        label: renderRefreshableTabLabel(tab.tabPageCode, name ?? tab.tabPageCode),
        disabled: !TabComponent,
        children: TabComponent ? (
          <TabComponent key={`${tab.tabPageCode}-${refreshVersion}`} detail={detail} />
        ) : (
          <Alert
            key={`${tab.tabPageCode}-${refreshVersion}`}
            type="info"
            showIcon
            message={t('该旧系统页签已识别，但新系统承载页暂未迁移。')}
            description={tab.tabPageUrl || tab.tabPageScript || tab.tabPageCode}
          />
        ),
      });
    }
    return items;
  }, [detail, overviewColumns, renderRefreshableTabLabel, t, tabRefreshVersion]);

  const handleNext = async () => {
    if (!detail) {
      return;
    }
    // 详情 URL 可能残留行级当事人/合同号，不能当作队列轮询条件
    const nextQueryParams: CollectionTaskQueryRequest = {
      ...queryParams,
      bpName: undefined,
      contractNo: undefined,
    };
    const next = source === 'agent-outsource-cases'
      ? await getNextAgentOutsourceCase(detail.taskId, nextQueryParams)
      : source === 'my-collection-tasks'
        ? await getNextMyCollectionTask(detail.taskId)
        : await getNextCollectionTask(detail.taskId, nextQueryParams);
    const nextTaskId = next.taskId;
    // 无下一条未处理任务时回列表（对齐旧 NONE）
    if (!nextTaskId) {
      message.info(t('当前队列没有下一任务'));
      navigate(backPath);
      return;
    }
    const nextTaskCategoryId = next.taskCategoryId;
    const nextType = next.type;
    await loadDetail(nextTaskId, nextTaskCategoryId ?? undefined, nextType ?? undefined);
    const nextQuery = new URLSearchParams();
    if (nextTaskCategoryId) nextQuery.set('taskCategoryId', nextTaskCategoryId);
    if (nextType) nextQuery.set('type', nextType);
    if (source) nextQuery.set('source', source);
    if (backPath) nextQuery.set('backPath', backPath);
    for (const [key, value] of Object.entries(nextQueryParams)) {
      if (!value || ['taskCategoryId', 'type', 'bpName', 'contractNo'].includes(key)) {
        continue;
      }
      nextQuery.set(key, String(value));
    }
    const detailPath = source === 'agent-outsource-cases'
      ? `/case-manager/agent-outsource-cases/detail/${encodeURIComponent(nextTaskId)}`
      : taskQueryDetailRoute
        ? `/collection-query/task-query/detail/${encodeURIComponent(nextTaskId)}`
      : `/case-manager/collection-tasks/detail/${encodeURIComponent(nextTaskId)}`;
    navigate(`${detailPath}?${nextQuery.toString()}`);
  };

  const startDragging = (key: FloatingActionKey, event: React.PointerEvent<HTMLElement>) => {
    dragStateRef.current = {
      key,
      startY: event.clientY,
      startTop: floatingTop[key],
      moved: false,
    };
  };

  const stopClickAfterDrag = (event: React.MouseEvent<HTMLElement>) => {
    if (dragStateRef.current?.moved) {
      event.preventDefault();
      event.stopPropagation();
    }
  };

  // 转发成功后源任务已关闭，对齐旧 getNextTask：跳下一任务或回列表
  const handleTransferred = async () => {
    setOperationOpen(false);
    await handleNext();
  };

  return (
    <PageContainer
      title={buildTitle(detail)}
      loading={loading}
      extra={
        <Space>
          <ContractDesensitizationCountdownTag state={desensitization} />
          <ContractDesensitizationActionButton state={desensitization} />
          <Button onClick={() => navigate(backPath)}>
            {t('返回列表')}
          </Button>
        </Space>
      }
    >
      {detail ? (
        <Space direction="vertical" size={12} style={{ width: '100%' }}>
          <ContractDesensitizationStatusAlert state={desensitization} />
          <ContractDesensitizationContext.Provider value={desensitization}>
            <Tabs activeKey={activeTabKey} items={taskTabs} onChange={setActiveTabKey} />
          </ContractDesensitizationContext.Provider>
        </Space>
      ) : (
        <Alert showIcon type="info" message={t('正在加载任务详情。')} />
      )}

      {detail && !readOnly ? (
        <>
          <div className={styles.floatingAction} style={{ top: floatingTop.operation }}>
            <Button
              className={styles.floatingButton}
              icon={<AppstoreOutlined />}
              onPointerDown={(event) => startDragging('operation', event)}
              onMouseUp={stopClickAfterDrag}
              onClick={() => setOperationOpen(true)}
            >
              {t('功能操作')}
            </Button>
          </div>
          <div className={styles.floatingAction} style={{ top: floatingTop.action }}>
            <Button
              className={styles.floatingButton}
              icon={<FormOutlined />}
              type="primary"
              onPointerDown={(event) => startDragging('action', event)}
              onMouseUp={stopClickAfterDrag}
              onClick={() => setActionOpen(true)}
            >
              {t('催收行动')}
            </Button>
          </div>
          <TaskOperationDrawer
            open={operationOpen}
            taskId={detail.taskId}
            operations={detail.operations ?? []}
            onClose={() => setOperationOpen(false)}
            onTransferred={handleTransferred}
            onParallelSaved={() => loadDetail()}
            onOperateSaved={() => loadDetail()}
          />
          <CollectionActionDrawer
            detail={detail}
            open={actionOpen}
            onClose={() => setActionOpen(false)}
            onNext={handleNext}
            onClosed={() => navigate(backPath)}
            onSaved={() => loadDetail()}
          />
        </>
      ) : null}
    </PageContainer>
  );
};

export default CollectionTaskDetailPage;
