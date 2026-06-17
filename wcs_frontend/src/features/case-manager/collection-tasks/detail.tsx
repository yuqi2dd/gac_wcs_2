import {
  getCollectionTaskDetail,
} from '@/features/case-manager/collection-tasks/api';
import CollectionActionDrawer from '@/features/case-manager/collection-tasks/CollectionActionDrawer';
import TaskOperationDrawer from '@/features/case-manager/collection-tasks/TaskOperationDrawer';
import type {
  CollectionTaskDetailDto,
  CollectionTaskQueryRequest,
} from '@/features/case-manager/collection-tasks/types';
import {
  FormOutlined,
  MenuUnfoldOutlined,
} from '@ant-design/icons';
import { PageContainer, ProCard, ProDescriptions } from '@ant-design/pro-components';
import { useLocation, useNavigate, useParams } from '@umijs/max';
import {
  Alert,
  Button,
  Space,
  Tabs,
} from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type TaskTabItem = {
  key: string;
  label: React.ReactNode;
  children: React.ReactNode;
  disabled?: boolean;
};

const useStyles = createStyles(({ token, css }) => ({
  floatingActions: css`
    position: fixed;
    inset-inline-end: 0;
    top: 248px;
    z-index: 20;
    display: flex;
    flex-direction: column;
    gap: 8px;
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
  `,
}));

const buildTitle = (detail?: CollectionTaskDetailDto) => {
  if (!detail) {
    return '任务详情';
  }
  const borrowerContract = [detail.bpName, detail.contractNo].filter(Boolean).join('-');
  return `任务详情-${borrowerContract || detail.contractNo || detail.taskId}`;
};

const isSupportedTab = (name?: string | null, url?: string | null) => {
  const lowerName = (name ?? '').toLowerCase();
  const lowerUrl = (url ?? '').toLowerCase();
  return (
    lowerUrl.includes('viewcollectioninfo') ||
    lowerUrl.includes('caseinfo') ||
    lowerName.includes('collection')
  );
};

const CollectionTaskDetailPage: React.FC = () => {
  const { t } = useTranslation();
  const params = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const { styles } = useStyles();
  const [detail, setDetail] = useState<CollectionTaskDetailDto>();
  const [loading, setLoading] = useState(false);
  const [operationOpen, setOperationOpen] = useState(false);
  const [actionOpen, setActionOpen] = useState(false);

  const query = useMemo(() => new URLSearchParams(location.search), [location.search]);
  const taskId = params.taskId;
  const taskCategoryId = query.get('taskCategoryId') ?? undefined;
  const type = query.get('type') ?? undefined;

  const queryParams = useMemo<CollectionTaskQueryRequest>(
    () => ({
      taskCategoryId,
      type,
    }),
    [taskCategoryId, type],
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
      const response = await getCollectionTaskDetail(nextTaskId, nextTaskCategoryId, nextType);
      setDetail(response);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadDetail();
  }, [taskId, taskCategoryId, type]);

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

  const taskTabs = useMemo(() => {
    const items: TaskTabItem[] = [
      {
        key: 'overview',
        label: t('任务概览'),
        children: (
          <ProDescriptions column={2} bordered columns={overviewColumns} dataSource={detail} />
        ),
      },
    ];

    for (const tab of detail?.tabPages ?? []) {
      const name = tab.tabPageName ?? tab.tabPageNameEn ?? tab.tabPageCode;
      const supported = isSupportedTab(name, tab.tabPageUrl);
      items.push({
        key: tab.tabPageCode,
        label: name ?? tab.tabPageCode,
        disabled: !supported,
        children: supported ? (
          <ProDescriptions column={2} bordered columns={overviewColumns} dataSource={detail} />
        ) : (
          <Alert
            type="info"
            showIcon
            message={t('该旧系统页签已识别，但新系统承载页暂未迁移。')}
            description={tab.tabPageUrl || tab.tabPageScript || tab.tabPageCode}
          />
        ),
      });
    }
    return items;
  }, [detail, overviewColumns, t]);

  const handleNext = async (
    nextTaskId: string,
    nextTaskCategoryId?: string | null,
    nextType?: string | null,
  ) => {
    await loadDetail(nextTaskId, nextTaskCategoryId ?? undefined, nextType ?? undefined);
    const nextQuery = new URLSearchParams();
    if (nextTaskCategoryId) nextQuery.set('taskCategoryId', nextTaskCategoryId);
    if (nextType) nextQuery.set('type', nextType);
    navigate(`/case-manager/collection-tasks/detail/${encodeURIComponent(nextTaskId)}?${nextQuery.toString()}`);
  };

  return (
    <PageContainer
      title={buildTitle(detail)}
      loading={loading}
      extra={
        <Button onClick={() => navigate('/case-manager/collection-tasks')}>
          {t('返回列表')}
        </Button>
      }
    >
      {detail ? (
          <Tabs items={taskTabs} />
      ) : (
        <Alert showIcon type="info" message={t('正在加载任务详情。')} />
      )}

      {detail ? (
        <>
          <div className={styles.floatingActions}>
            <Button
              className={styles.floatingButton}
              icon={<MenuUnfoldOutlined />}
              onClick={() => setOperationOpen(true)}
            >
              {t('功能操作')}
            </Button>
            <Button
              className={styles.floatingButton}
              icon={<FormOutlined />}
              type="primary"
              onClick={() => setActionOpen(true)}
            >
              {t('催收行动')}
            </Button>
          </div>
          <TaskOperationDrawer
            open={operationOpen}
            operations={detail.operations ?? []}
            onClose={() => setOperationOpen(false)}
          />
          <CollectionActionDrawer
            detail={detail}
            open={actionOpen}
            queryParams={queryParams}
            onClose={() => setActionOpen(false)}
            onNext={handleNext}
            onClosed={() => navigate('/case-manager/collection-tasks')}
          />
        </>
      ) : null}
    </PageContainer>
  );
};

export default CollectionTaskDetailPage;
