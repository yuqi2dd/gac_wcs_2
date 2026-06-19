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
import { DownOutlined, UpOutlined } from '@ant-design/icons';
import { Button, DatePicker, Empty, Form, Input, Skeleton, Table, message } from 'antd';
import { createStyles } from 'antd-style';
import dayjs from 'dayjs';
import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

const { RangePicker } = DatePicker;
const { TextArea } = Input;
type ExpandSectionKey = 'taskTrace' | 'actionCodes' | 'collectionHistory';

const useStyles = createStyles(({ token, css }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  section: css`
    border: 1px solid ${token.colorBorderSecondary};
    border-radius: 6px;
    overflow: hidden;
    background: ${token.colorBgContainer};
  `,
  sectionTitle: css`
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 12px;
    font-weight: 600;
    background: ${token.colorFillAlter};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  sectionAction: css`
    padding: 0;
    font-weight: 400;
  `,
  sectionBody: css`
    padding: 12px;
  `,
  memoMeta: css`
    margin-top: 8px;
    color: ${token.colorTextSecondary};
  `,
  filterRow: css`
    margin-bottom: 12px;
  `,
}));

const Section: React.FC<{ title: string; children: React.ReactNode }> = ({ title, children }) => {
  const { styles } = useStyles();
  return (
    <section className={styles.section}>
      <div className={styles.sectionTitle}>
        <span>{title}</span>
      </div>
      <div className={styles.sectionBody}>{children}</div>
    </section>
  );
};

const CollectionHistoryTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const [queryForm] = Form.useForm();
  const [memoForm] = Form.useForm();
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
      className={styles.sectionAction}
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

  if (!caseId) {
    return <Empty description={t('当前任务缺少案件ID，无法加载催收历史。')} />;
  }

  if (loading && !data) {
    return <Skeleton active paragraph={{ rows: 10 }} />;
  }

  const memo = data?.memo;

  const handleQuery = async () => {
    const values = queryForm.getFieldsValue();
    const range = values.collectionDateRange as [dayjs.Dayjs, dayjs.Dayjs] | undefined;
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
        caseId,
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

  return (
    <div className={styles.root}>
      {contextHolder}
      <Section title={t('备注内容')}>
        <Form form={memoForm} layout="vertical">
          <Form.Item name="memoContent" label={t('备注内容')}>
            <TextArea rows={4} maxLength={300} showCount />
          </Form.Item>
          <Button type="primary" loading={savingMemo} onClick={() => void handleSaveMemo()}>
            {t('保存')}
          </Button>
        </Form>
        {memo ? (
          <div className={styles.memoMeta}>
            {t('最后备注人')}: {memo.userName || memo.userId || '-'} | {t('最后备注时间')}:{' '}
            {memo.createTime || '-'}
          </div>
        ) : null}
      </Section>

      {data?.taskTraceVisible ? (
        <section className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>{t('任务轨迹')}</span>
            {renderToggle('taskTrace')}
          </div>
          <div className={styles.sectionBody}>
          {expandedSections.taskTrace ? (
            <Table<CollectionHistoryTaskTraceRow>
              size="small"
              rowKey={(record, index) => `${record.userId}-${record.taskCategoryId}-${index}`}
              pagination={false}
              dataSource={data?.taskTrace ?? []}
              locale={{ emptyText: t('暂无任务轨迹') }}
              columns={[
                { title: t('用户ID'), dataIndex: 'userId' },
                { title: t('实际处理人'), dataIndex: 'actualHandler' },
                { title: t('代管人'), dataIndex: 'entrustmentUser' },
                { title: t('任务队列ID'), dataIndex: 'taskCategoryId' },
                { title: t('队列名称'), dataIndex: 'taskCategoryName' },
                { title: t('岗位'), dataIndex: 'positionName' },
                { title: t('任务类型'), dataIndex: 'taskType' },
                { title: t('创建时间'), dataIndex: 'createTime' },
                { title: t('关闭日期'), dataIndex: 'closedTime' },
              ]}
            />
          ) : null}
          </div>
        </section>
      ) : null}

      <section className={styles.section}>
        <div className={styles.sectionTitle}>
          <span>{t('行动代码历史')}</span>
          {renderToggle('actionCodes')}
        </div>
        <div className={styles.sectionBody}>
        {expandedSections.actionCodes ? (
          <Table<CollectionHistoryActionCodeRow>
            size="small"
            rowKey={(record, index) => `${record.collectionUser}-${record.commitDate}-${index}`}
            pagination={false}
            dataSource={data?.actionCodes ?? []}
            locale={{ emptyText: t('暂无行动代码历史') }}
            columns={[
              { title: t('用户ID'), dataIndex: 'collectionUser' },
              { title: t('催收代码'), dataIndex: 'collectionCodeName' },
              { title: t('催收备注'), dataIndex: 'collectionCodeComment' },
              { title: t('录入日期'), dataIndex: 'commitDate' },
            ]}
          />
        ) : null}
        </div>
      </section>

      <section className={styles.section}>
        <div className={styles.sectionTitle}>
          <span>{t('催收历史')}</span>
          {renderToggle('collectionHistory')}
        </div>
        <div className={styles.sectionBody}>
        {expandedSections.collectionHistory ? (
          <>
            <Form form={queryForm} layout="inline" className={styles.filterRow}>
              <Form.Item name="userIdKeyword" label={t('用户ID')}>
                <Input allowClear />
              </Form.Item>
              <Form.Item name="actionCodeKeyword" label={t('催收代码')}>
                <Input allowClear />
              </Form.Item>
              <Form.Item name="memoKeyword" label={t('备注')}>
                <Input allowClear />
              </Form.Item>
              <Form.Item name="collectionDateRange" label={t('催收日期')}>
                <RangePicker />
              </Form.Item>
              <Form.Item>
                <Button type="primary" loading={loading} onClick={() => void handleQuery()}>
                  {t('查询')}
                </Button>
              </Form.Item>
              <Form.Item>
                <Button onClick={() => void handleReset()}>{t('重置')}</Button>
              </Form.Item>
            </Form>

            <Table<CollectionHistoryRow>
              size="small"
              rowKey={(record, index) => `${record.collectionDate}-${record.collectionUser}-${index}`}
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
              columns={[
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
              ]}
            />
          </>
        ) : null}
        </div>
      </section>
    </div>
  );
};

export default CollectionHistoryTab;
