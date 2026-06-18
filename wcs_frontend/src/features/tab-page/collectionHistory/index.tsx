import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  deleteCollectionHistoryMemo,
  getCollectionHistoryDetail,
  saveCollectionHistoryMemo,
} from '@/features/tab-page/collectionHistory/api';
import type {
  CollectionHistoryActionCode,
  CollectionHistoryDetail,
  CollectionHistoryItem,
  CollectionHistoryRuntimeParams,
  CollectionHistoryTaskTrace,
} from '@/features/tab-page/collectionHistory/types';
import { DeleteOutlined, SearchOutlined, SaveOutlined } from '@ant-design/icons';
import { ProCard } from '@ant-design/pro-components';
import { App, Alert, Button, Collapse, DatePicker, Form, Input, Space, Table, Tag, Typography } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const { RangePicker } = DatePicker;

type CollectionHistoryTabProps = {
  detail: CollectionTaskDetailDto;
};

type QueryFormValues = {
  userid?: string;
  actionCode?: string;
  memo?: string;
  collectionDateRange?: [dayjs.Dayjs, dayjs.Dayjs];
};

const buildRuntimeParams = (detail: CollectionTaskDetailDto): CollectionHistoryRuntimeParams => ({
  caseId: detail.caseId,
  taskId: detail.taskId,
  taskCategoryId: detail.taskCategoryId,
  contractNo: detail.contractNo,
});

const dash = (value?: React.ReactNode | null) => value || '-';

const buildQueryParams = (
  base: CollectionHistoryRuntimeParams,
  values?: QueryFormValues,
): CollectionHistoryRuntimeParams => ({
  ...base,
  userid: values?.userid?.trim() || undefined,
  actionCode: values?.actionCode?.trim() || undefined,
  memo: values?.memo?.trim() || undefined,
  collectionDate1: values?.collectionDateRange?.[0]?.format('YYYY-MM-DD'),
  collectionDate2: values?.collectionDateRange?.[1]?.format('YYYY-MM-DD'),
});

const CollectionHistoryTab: React.FC<CollectionHistoryTabProps> = ({ detail }) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [form] = Form.useForm<QueryFormValues>();
  const [loading, setLoading] = useState(false);
  const [savingMemo, setSavingMemo] = useState(false);
  const [deletingMemo, setDeletingMemo] = useState(false);
  const [memoContent, setMemoContent] = useState('');
  const [data, setData] = useState<CollectionHistoryDetail>();

  const runtimeParams = useMemo(() => buildRuntimeParams(detail), [detail]);

  const loadData = async (params: CollectionHistoryRuntimeParams) => {
    if (!params.caseId) {
      return;
    }
    setLoading(true);
    try {
      const response = await getCollectionHistoryDetail(params);
      setData(response);
      setMemoContent(response.memo?.memoContent ?? '');
      form.setFieldsValue({
        userid: response.runtime?.userid ?? undefined,
        actionCode: response.runtime?.actionCode ?? undefined,
        memo: response.runtime?.memo ?? undefined,
        collectionDateRange:
          response.runtime?.collectionDate1 && response.runtime?.collectionDate2
            ? [
                dayjs(response.runtime.collectionDate1, 'YYYY-MM-DD'),
                dayjs(response.runtime.collectionDate2, 'YYYY-MM-DD'),
              ]
            : undefined,
      });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadData(runtimeParams);
  }, [runtimeParams]);

  const collectionColumns = useMemo<ColumnsType<CollectionHistoryItem>>(
    () => {
      const columns: ColumnsType<CollectionHistoryItem> = [
        { title: t('催收时间'), dataIndex: 'createDatetime', width: 160 },
        { title: t('联系方式'), dataIndex: 'contactType', width: 120 },
        { title: t('联系人'), dataIndex: 'contactPersonName', width: 120 },
        { title: t('行动代码'), dataIndex: 'collectionCodeName', width: 180 },
        {
          title: t('催收结果'),
          dataIndex: 'collectionResultLabel',
          width: 140,
          render: (value, row) => dash(value || row.collectionResultCode),
        },
        { title: t('行动代码备注'), dataIndex: 'collectionCodeComment', width: 220 },
        { title: t('预约时间'), dataIndex: 'notifyTime', width: 160 },
        { title: t('承诺金额'), dataIndex: 'commitAmount', width: 110, render: dash },
        { title: t('承诺日期'), dataIndex: 'commitDate', width: 160, render: dash },
        { title: t('合同号'), dataIndex: 'contractNo', width: 160, render: dash },
      ];
      if (data?.canViewOperator) {
        columns.push({ title: t('用户 ID'), dataIndex: 'collectionUser', width: 120, render: dash });
      }
      columns.push({
        title: t('备注'),
        dataIndex: 'collectionComment',
        width: 280,
        render: (value) => (
          <Typography.Paragraph style={{ marginBottom: 0 }} ellipsis={{ rows: 2, expandable: true }}>
            {dash(value)}
          </Typography.Paragraph>
        ),
      });
      return columns;
    },
    [data?.canViewOperator, t],
  );

  const actionCodeColumns = useMemo<ColumnsType<CollectionHistoryActionCode>>(
    () => [
      { title: t('用户 ID'), dataIndex: 'collectionUser', width: 120, render: dash },
      { title: t('行动代码'), dataIndex: 'collectionCodeName', width: 180, render: dash },
      { title: t('行动代码备注'), dataIndex: 'collectionCodeComment', width: 240, render: dash },
      { title: t('录入时间'), dataIndex: 'commitDate', width: 160, render: dash },
    ],
    [t],
  );

  const taskTraceColumns = useMemo<ColumnsType<CollectionHistoryTaskTrace>>(
    () => [
      { title: t('用户 ID'), dataIndex: 'userId', width: 120, render: dash },
      { title: t('实际处理人'), dataIndex: 'handler', width: 140, render: dash },
      { title: t('委托用户'), dataIndex: 'entrustmentUser', width: 140, render: dash },
      { title: t('任务类型 ID'), dataIndex: 'taskCategoryId', width: 140, render: dash },
      { title: t('任务类型'), dataIndex: 'taskCategoryName', width: 180, render: dash },
      { title: t('岗位'), dataIndex: 'positionName', width: 160, render: dash },
      {
        title: t('任务来源'),
        dataIndex: 'createTypeLabel',
        width: 120,
        render: (value, row) =>
          value ? (
            <Tag color={row.createType === 'M' ? 'gold' : 'blue'}>{value}</Tag>
          ) : (
            '-'
          ),
      },
      { title: t('创建时间'), dataIndex: 'createTime', width: 160, render: dash },
      { title: t('关闭时间'), dataIndex: 'closedTime', width: 160, render: dash },
    ],
    [t],
  );

  if (!runtimeParams.caseId) {
    return <Alert showIcon type="warning" message={t('当前任务缺少 caseId，无法加载催收历史。')} />;
  }

  return (
    <Space direction="vertical" size={16} style={{ width: '100%' }}>
      {loading && !data ? <Alert showIcon type="info" message={t('正在加载催收历史。')} /> : null}

      <ProCard
        title={t('案件 Memo')}
        extra={
          data?.memo?.createTime ? (
            <Typography.Text type="secondary">
              {`${data.memo.userId || '-'} ${data.memo.createTime || ''}`.trim()}
            </Typography.Text>
          ) : null
        }
      >
        <Space direction="vertical" size={12} style={{ width: '100%' }}>
          <Input.TextArea
            rows={4}
            maxLength={600}
            value={memoContent}
            onChange={(event) => setMemoContent(event.target.value)}
            placeholder={t('请输入案件 Memo')}
          />
          <Space>
            <Button
              type="primary"
              icon={<SaveOutlined />}
              loading={savingMemo}
              onClick={async () => {
                setSavingMemo(true);
                try {
                  await saveCollectionHistoryMemo({
                    caseId: runtimeParams.caseId as string,
                    memoContent,
                  });
                  message.success(t('保存成功'));
                  await loadData(buildQueryParams(runtimeParams, form.getFieldsValue()));
                } finally {
                  setSavingMemo(false);
                }
              }}
            >
              {t('保存')}
            </Button>
            <Button
              danger
              icon={<DeleteOutlined />}
              loading={deletingMemo}
              onClick={async () => {
                setDeletingMemo(true);
                try {
                  await deleteCollectionHistoryMemo(runtimeParams.caseId as string);
                  message.success(t('删除成功'));
                  await loadData(buildQueryParams(runtimeParams, form.getFieldsValue()));
                } finally {
                  setDeletingMemo(false);
                }
              }}
            >
              {t('删除')}
            </Button>
          </Space>
        </Space>
      </ProCard>

      <Collapse
        defaultActiveKey={data?.canViewOperator ? ['taskTrace', 'actionCode', 'collectionHistory'] : ['actionCode', 'collectionHistory']}
        items={[
          ...(data?.canViewOperator
            ? [{
                key: 'taskTrace',
                label: t('任务轨迹'),
                children: (
                  <Table
                    rowKey={(row, index) => `${row.userId ?? ''}-${row.createTime ?? ''}-${index}`}
                    size="small"
                    columns={taskTraceColumns}
                    dataSource={data?.taskTrace ?? []}
                    pagination={false}
                    scroll={{ x: 1360 }}
                  />
                ),
              }]
            : []),
          {
            key: 'actionCode',
            label: t('行动代码历史'),
            children: (
              <Table
                rowKey={(row, index) => `${row.collectionUser ?? ''}-${row.commitDate ?? ''}-${index}`}
                size="small"
                columns={actionCodeColumns}
                dataSource={data?.actionCodeHistory ?? []}
                pagination={false}
                scroll={{ x: 760 }}
              />
            ),
          },
          {
            key: 'collectionHistory',
            label: t('催收历史'),
            children: (
              <Space direction="vertical" size={16} style={{ width: '100%' }}>
                <Form<QueryFormValues> form={form} layout="inline" onFinish={(values) => void loadData(buildQueryParams(runtimeParams, values))}>
                  <Form.Item name="userid" label={t('用户 ID')}>
                    <Input allowClear style={{ width: 160 }} />
                  </Form.Item>
                  <Form.Item name="actionCode" label={t('行动代码')}>
                    <Input allowClear style={{ width: 180 }} />
                  </Form.Item>
                  <Form.Item name="memo" label={t('备注')}>
                    <Input allowClear style={{ width: 180 }} />
                  </Form.Item>
                  <Form.Item name="collectionDateRange" label={t('催收日期')}>
                    <RangePicker />
                  </Form.Item>
                  <Form.Item>
                    <Button type="primary" htmlType="submit" icon={<SearchOutlined />} loading={loading}>
                      {t('查询')}
                    </Button>
                  </Form.Item>
                </Form>

                <Table
                  rowKey={(row, index) => row.collectionId ?? `${row.createDatetime ?? ''}-${index}`}
                  size="small"
                  columns={collectionColumns}
                  dataSource={data?.collectionHistory ?? []}
                  pagination={false}
                  scroll={{ x: 1800 }}
                />
              </Space>
            ),
          },
        ]}
      />
    </Space>
  );
};

export default CollectionHistoryTab;
