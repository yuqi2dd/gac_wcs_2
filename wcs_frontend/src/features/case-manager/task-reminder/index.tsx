import {
  PageContainer,
  ProDescriptions,
  ProTable,
  type ActionType,
  type ProColumns,
} from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Drawer, Popconfirm, Space, Tag } from 'antd';
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  deleteTaskReminders,
  openTaskReminder,
  queryTaskReminders,
} from './api';
import type { TaskReminderDetail, TaskReminderListItem } from './types';

const TaskReminderPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [viewRecord, setViewRecord] = useState<TaskReminderDetail>();
  const [viewOpen, setViewOpen] = useState(false);

  const reloadTable = () => {
    actionRef.current?.reload();
    setSelectedRowKeys([]);
  };

  const columns: ProColumns<TaskReminderListItem>[] = [
    { title: t('合同号'), dataIndex: 'contractNo', width: 160, search: false },
    {
      title: t('客户名称'),
      dataIndex: 'businessPartnerName',
      width: 180,
      search: false,
    },
    { title: t('逾期天数'), dataIndex: 'overdueDd', width: 100, search: false },
    { title: t('逾期金额'), dataIndex: 'totalOdAmt', width: 140, search: false },
    {
      title: t('提醒类型'),
      dataIndex: 'taskCategoryName',
      width: 160,
      search: false,
    },
    {
      title: t('任务处理岗'),
      dataIndex: 'taskPositionName',
      width: 160,
      search: false,
    },
    {
      title: t('创建日期'),
      dataIndex: 'createDate',
      width: 180,
      search: false,
    },
    {
      title: t('状态'),
      dataIndex: 'status',
      width: 100,
      search: false,
      render: (_, record) => {
        const viewed = record.status === 'Y';
        return (
          <Tag color={viewed ? 'success' : 'warning'}>
            {viewed ? t('已查看') : t('未查看')}
          </Tag>
        );
      },
    },
    {
      title: t('操作'),
      valueType: 'option',
      width: 100,
      render: (_, record) => (
        <Space size={0}>
          <Button
            type="link"
            onClick={async () => {
              const detail = await openTaskReminder({ remindId: record.remindId });
              setViewRecord(detail);
              setViewOpen(true);
              actionRef.current?.reload();
            }}
          >
            {t('查看')}
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer
      title={t('任务提醒')}
      subTitle={t('查看并清理当前岗位下的任务提醒。')}
    >
      <ProTable<TaskReminderListItem>
        rowKey="remindId"
        size={"small"}
        search={false}
        actionRef={actionRef}
        columns={columns}
        pagination={{ showSizeChanger: true, defaultPageSize: 100 }}
        rowSelection={
          access.canHandleTaskReminder
            ? {
                selectedRowKeys,
                onChange: setSelectedRowKeys,
              }
            : undefined
        }
        toolBarRender={() =>
          access.canHandleTaskReminder
            ? [
                <Popconfirm
                  key="delete"
                  title={t('确认删除选中的提醒吗？')}
                  disabled={selectedRowKeys.length === 0}
                  onConfirm={async () => {
                    await deleteTaskReminders({
                      remindIds: selectedRowKeys.map(String),
                    });
                    message.success(t('删除成功'));
                    reloadTable();
                  }}
                >
                  <Button danger disabled={selectedRowKeys.length === 0}>
                    {t('删除')}
                  </Button>
                </Popconfirm>,
              ]
            : []
        }
        request={async (params) => {
          const response = await queryTaskReminders({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
          });
          return {
            data: response.items,
            success: true,
            total: response.total,
          };
        }}
      />

      <Drawer
        title={t('提醒内容')}
        width={640}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<TaskReminderDetail>
            column={1}
            dataSource={viewRecord}
            columns={[
              { title: t('状态'), dataIndex: 'status', renderText: (value) => (value === 'Y' ? t('已查看') : t('未查看')) },
              {
                title: t('提醒内容'),
                dataIndex: 'content',
                render: (_, record) => record.content || '--',
              },
            ]}
          />
        ) : null}
      </Drawer>
    </PageContainer>
  );
};

export default TaskReminderPage;
