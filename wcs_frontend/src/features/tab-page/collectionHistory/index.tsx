import {
  type ProColumns,
  ProForm,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  getCollectionHistoryTab,
  saveCollectionHistoryMemo,
} from '@/features/tab-page/collectionHistory/api';
import type {
  CollectionHistoryActionCodeRow,
  CollectionHistoryFilter,
  CollectionHistoryMemoDto,
  CollectionHistoryRow,
  CollectionHistoryTabDto,
  CollectionHistoryTaskTraceRow,
} from '@/features/tab-page/collectionHistory/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import { DownOutlined, UpOutlined } from '@ant-design/icons';
import { Button, Card, DatePicker, Empty, Form, Skeleton, message } from 'antd';
import { createStyles } from 'antd-style';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const { RangePicker } = DatePicker;

type ExpandSectionKey = 'taskTrace' | 'actionCodes' | 'collectionHistory';

type QueryFormValues = {
  userIdKeyword?: string;
  actionCodeKeyword?: string;
  memoKeyword?: string;
  collectionDateRange?: [dayjs.Dayjs, dayjs.Dayjs];
};

const useLocalStyles = createStyles(({ token, css }) => ({
  memoMeta: css`
    margin-top: 8px;
    color: ${token.colorTextSecondary};
  `,
  filterRow: css`
    margin-bottom: 12px;
  `,
}));

const CollectionHistoryTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles: tabStyles } = useTabPageStyles();
  const { styles } = useLocalStyles();
  const [queryForm] = Form.useForm<QueryFormValues>();
  const [memoForm] = Form.useForm<{ memoContent?: string }>();
  const [data, setData] = useState<CollectionHistoryTabDto>();
  const [loading, setLoading] = useState(false);
  const [savingMemo, setSavingMemo] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();
  const [expandedSections, setExpandedSections] = useState<Record<ExpandSectionKey, boolean>>({
    taskTrace: false,
    actionCodes: false,
    collectionHistory: true,
  });
  const caseId = detail.caseId;

  const toggleSection = (key: ExpandSectionKey) => {
    setExpandedSections((current) => ({
      ...current,
      [key]: !current[key],
    }));
  };

  const renderToggle = (key: ExpandSectionKey) => (
    <Button
      type="link"
      icon={expandedSections[key] ? <UpOutlined /> : <DownOutlined />}
      onClick={() => toggleSection(key)}
    >
      {expandedSections[key] ? t('收起') : t('展开')}
    </Button>
  );

  const loadData = async (filters?: Partial<CollectionHistoryFilter>) => {
    if (!caseId) {
      return;
    }
    setLoading(true);
    try {
      const next = await getCollectionHistoryTab(caseId, filters);
      setData(next);
      memoForm.setFieldsValue({ memoContent: next.memo?.memoContent ?? '' });
      queryForm.setFieldsValue({
        userIdKeyword: next.filter?.userIdKeyword ?? undefined,
        actionCodeKeyword: next.filter?.actionCodeKeyword ?? undefined,
        memoKeyword: next.filter?.memoKeyword ?? undefined,
        collectionDateRange:
          next.filter?.collectionDateFrom && next.filter?.collectionDateTo
            ? [
                dayjs(next.filter.collectionDateFrom, 'YYYY-MM-DD'),
                dayjs(next.filter.collectionDateTo, 'YYYY-MM-DD'),
              ]
            : undefined,
      });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadData();
  }, [caseId]);

  const taskTraceColumns = useMemo<ProColumns<CollectionHistoryTaskTraceRow>[]>(
    () => [
      { title: t('用户ID'), dataIndex: 'userId' },
      { title: t('实际处理人'), dataIndex: 'actualHandler' },
      { title: t('代管人'), dataIndex: 'entrustmentUser' },
      { title: t('任务队列ID'), dataIndex: 'taskCategoryId' },
      { title: t('队列名称'), dataIndex: 'taskCategoryName' },
      { title: t('岗位'), dataIndex: 'positionName' },
      { title: t('任务类型'), dataIndex: 'taskType' },
      { title: t('创建时间'), dataIndex: 'createTime' },
      { title: t('关闭日期'), dataIndex: 'closedTime' },
    ],
    [t],
  );

  const actionCodeColumns = useMemo<ProColumns<CollectionHistoryActionCodeRow>[]>(
    () => [
      { title: t('用户ID'), dataIndex: 'collectionUser' },
      { title: t('催收代码'), dataIndex: 'collectionCodeName' },
      { title: t('催收备注'), dataIndex: 'collectionCodeComment' },
      { title: t('录入日期'), dataIndex: 'commitDate' },
    ],
    [t],
  );

  const collectionHistoryColumns = useMemo<ProColumns<CollectionHistoryRow>[]>(
    () => [
      { title: t('催收日期'), dataIndex: 'collectionDate', width: 170 },
      { title: t('联系方式'), dataIndex: 'contactType', width: 120 },
      { title: t('联系人'), dataIndex: 'contactPerson', width: 120 },
      { title: t('催收代码'), dataIndex: 'collectionCode', width: 140 },
      { title: t('催收结果'), dataIndex: 'collectionResult', width: 120 },
      { title: t('催收备注'), dataIndex: 'collectionCodeComment', width: 180 },
      { title: t('约会时间'), dataIndex: 'notifyTime', width: 170 },
      { title: t('承诺金额'), dataIndex: 'commitAmount', width: 120 },
      { title: t('承诺日期'), dataIndex: 'commitDate', width: 170 },
      { title: t('合同号'), dataIndex: 'contractNo', width: 140 },
      { title: t('用户ID'), dataIndex: 'collectionUser', width: 120 },
    ],
    [t],
  );

  const handleQuery = async () => {
    const values = queryForm.getFieldsValue();
    const range = values.collectionDateRange;
    await loadData({
      userIdKeyword: values.userIdKeyword || undefined,
      actionCodeKeyword: values.actionCodeKeyword || undefined,
      memoKeyword: values.memoKeyword || undefined,
      collectionDateFrom: range?.[0]?.format('YYYY-MM-DD'),
      collectionDateTo: range?.[1]?.format('YYYY-MM-DD'),
    });
  };

  const handleReset = async () => {
    queryForm.resetFields();
    await loadData();
  };

  const handleSaveMemo = async () => {
    const memoContent = memoForm.getFieldValue('memoContent');
    if (!memoContent?.trim()) {
      messageApi.error(t('备注内容不能为空'));
      return;
    }
    setSavingMemo(true);
    try {
      const saved = await saveCollectionHistoryMemo({
        caseId: caseId!,
        memoContent,
      });
      memoForm.setFieldsValue({ memoContent: saved.memoContent ?? '' });
      setData((current) =>
        current
          ? {
              ...current,
              memo: saved as CollectionHistoryMemoDto,
            }
          : current,
      );
      messageApi.success(t('保存成功'));
    } finally {
      setSavingMemo(false);
    }
  };

  if (!caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载催收历史。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 10 }} />;
  }

  const memo = data?.memo;

  return (
    <div className={tabStyles.root}>
      {contextHolder}

      <Card title={t('备注内容')} size="small">
        <ProForm form={memoForm} submitter={false} layout="vertical">
          <ProFormTextArea
            name="memoContent"
            label={t('备注内容')}
            fieldProps={{ rows: 4, maxLength: 300, showCount: true }}
          />
          <Button type="primary" loading={savingMemo} onClick={() => void handleSaveMemo()}>
            {t('保存')}
          </Button>
        </ProForm>
        {memo ? (
          <div className={styles.memoMeta}>
            {t('最后备注人')}: {memo.userName || memo.userId || '-'} | {t('最后备注时间')}:{' '}
            {memo.createTime || '-'}
          </div>
        ) : null}
      </Card>

      {data?.taskTraceVisible ? (
        <Card title={t('任务轨迹')} size="small" extra={renderToggle('taskTrace')}>
          {expandedSections.taskTrace ? (
            <ProTable<CollectionHistoryTaskTraceRow>
              size="small"
              search={false}
              options={false}
              rowKey={(record, index) => `${record.userId}-${record.taskCategoryId}-${index}`}
              pagination={false}
              dataSource={data?.taskTrace ?? []}
              locale={{ emptyText: t('暂无任务轨迹') }}
              columns={taskTraceColumns}
            />
          ) : null}
        </Card>
      ) : null}

      <Card title={t('行动代码历史')} size="small" extra={renderToggle('actionCodes')}>
        {expandedSections.actionCodes ? (
          <ProTable<CollectionHistoryActionCodeRow>
            size="small"
            search={false}
            options={false}
            rowKey={(record, index) => `${record.collectionUser}-${record.commitDate}-${index}`}
            pagination={false}
            dataSource={data?.actionCodes ?? []}
            locale={{ emptyText: t('暂无行动代码历史') }}
            columns={actionCodeColumns}
          />
        ) : null}
      </Card>

      <Card title={t('催收历史')} size="small" extra={renderToggle('collectionHistory')}>
        {expandedSections.collectionHistory ? (
          <>
            <ProForm
              form={queryForm}
              layout="inline"
              submitter={false}
              className={styles.filterRow}
            >
              <ProFormText name="userIdKeyword" label={t('用户ID')} fieldProps={{ allowClear: true }} />
              <ProFormText
                name="actionCodeKeyword"
                label={t('催收代码')}
                fieldProps={{ allowClear: true }}
              />
              <ProFormText name="memoKeyword" label={t('备注')} fieldProps={{ allowClear: true }} />
              <ProForm.Item name="collectionDateRange" label={t('催收日期')}>
                <RangePicker />
              </ProForm.Item>
              <ProForm.Item>
                <Button type="primary" loading={loading} onClick={() => void handleQuery()}>
                  {t('查询')}
                </Button>
              </ProForm.Item>
              <ProForm.Item>
                <Button onClick={() => void handleReset()}>{t('重置')}</Button>
              </ProForm.Item>
            </ProForm>

            <ProTable<CollectionHistoryRow>
              size="small"
              search={false}
              options={false}
              rowKey={(record, index) =>
                `${record.collectionDate}-${record.collectionUser}-${index}`
              }
              pagination={false}
              loading={loading}
              dataSource={data?.collectionHistory ?? []}
              locale={{ emptyText: t('暂无催收历史') }}
              expandable={{
                expandedRowRender: (record) => record.collectionComment || t('无备注'),
                rowExpandable: () => true,
                defaultExpandAllRows: true,
                expandIcon: () => null,
                showExpandColumn: false,
              }}
              columns={collectionHistoryColumns}
            />
          </>
        ) : null}
      </Card>
    </div>
  );
};

export default CollectionHistoryTab;
