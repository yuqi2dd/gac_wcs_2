import {
  PageContainer,
  ProDescriptions,
  ProTable,
  type ActionType,
  type ProColumns,
} from '@ant-design/pro-components';
import { history, useAccess, useModel } from '@umijs/max';
import {
  App,
  Button,
  Checkbox,
  Drawer,
  Form,
  Input,
  Popconfirm,
  Radio,
  Space,
  Spin,
  Tabs,
} from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  deleteMessageReply,
  deleteReceiveMessages,
  deleteSendMessage,
  fetchMessageDetail,
  fetchMessagePreAdd,
  notifyUnreadMessageRefresh,
  queryReceiveMessages,
  querySendMessages,
  replyMessage,
  sendMessage,
} from './api';
import type {
  MessageDetail,
  MessageListItem,
  MessageSelectOption,
} from './types';

/**
 * 消息管理：收到消息 / 发送消息 Tab，对齐旧 receivemessagelist / sendmessagelist。
 */
const MessageManagePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const { initialState } = useModel('@@initialState');
  const { message } = App.useApp();
  const currentUserId =
    initialState?.currentUser?.id || initialState?.currentUser?.username || '';
  const receiveRef = useRef<ActionType | undefined>(undefined);
  const sendRef = useRef<ActionType | undefined>(undefined);
  const [activeTab, setActiveTab] = useState('receive');
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [detail, setDetail] = useState<MessageDetail>();
  const [detailOpen, setDetailOpen] = useState(false);
  const [composeOpen, setComposeOpen] = useState(false);
  /** 打开「新建消息」拉取岗位/用户候选时的全屏加载 */
  const [composeLoading, setComposeLoading] = useState(false);
  const [positions, setPositions] = useState<MessageSelectOption[]>([]);
  const [users, setUsers] = useState<MessageSelectOption[]>([]);
  const [composeForm] = Form.useForm();
  const [replyForm] = Form.useForm();
  const [consumerType, setConsumerType] = useState<'position' | 'user'>(
    'position',
  );

  const canHandle = access.canHandleMessageManage;

  useEffect(() => {
    // 支持从顶栏跳转时固定到收件 Tab
    const search = history.location.search || '';
    if (search.includes('tab=send')) {
      setActiveTab('send');
    }
  }, []);

  const openDetail = async (record: MessageListItem, asReceive: boolean) => {
    const data = await fetchMessageDetail({
      messageId: record.messageId,
      receiId: asReceive ? record.mrId : undefined,
    });
    setDetail(data);
    setDetailOpen(true);
    replyForm.resetFields();
    if (asReceive) {
      receiveRef.current?.reload();
      notifyUnreadMessageRefresh();
    }
  };

  const openCompose = async () => {
    if (composeLoading) {
      return;
    }
    setComposeLoading(true);
    try {
      const pre = await fetchMessagePreAdd();
      setPositions(pre.positions ?? []);
      setUsers(pre.users ?? []);
      composeForm.resetFields();
      composeForm.setFieldsValue({
        consumerType: 'position',
        isPushMessage: 'N',
      });
      setConsumerType('position');
      setComposeOpen(true);
    } catch {
      message.error(t('加载失败'));
    } finally {
      setComposeLoading(false);
    }
  };

  const receiveColumns: ProColumns<MessageListItem>[] = [
    {
      title: t('是否已读'),
      dataIndex: 'msgRead',
      width: 90,
      search: false,
      render: (_, record) =>
        record.msgRead === 'Y' ? t('已读') : t('未读'),
    },
    {
      title: t('发送人'),
      dataIndex: 'senderId',
      width: 120,
      search: false,
    },
    {
      title: t('消息标题'),
      dataIndex: 'messageTitle',
      width: 180,
      search: false,
      render: (_, record) => (
        <span style={{ fontWeight: record.msgRead === 'N' ? 700 : 400 }}>
          {record.messageTitle}
        </span>
      ),
    },
    {
      title: t('创建时间'),
      dataIndex: 'createTime',
      width: 170,
      search: false,
    },
    {
      title: t('内容'),
      dataIndex: 'messageBody',
      search: false,
      ellipsis: true,
      render: (_, record) => (
        <span
          style={{ fontWeight: record.msgRead === 'N' ? 700 : 400 }}
          dangerouslySetInnerHTML={{ __html: record.messageBody || '' }}
        />
      ),
    },
    {
      title: t('操作'),
      valueType: 'option',
      width: 140,
      render: (_, record) => (
        <Space size={0}>
          <Button type="link" onClick={() => openDetail(record, true)}>
            {t('查看')}
          </Button>
          {canHandle ? (
            <Popconfirm
              title={t('确认删除该消息吗')}
              onConfirm={async () => {
                await deleteReceiveMessages({
                  receiveId: record.mrId,
                  messageId: record.messageId,
                });
                message.success(t('删除成功'));
                receiveRef.current?.reload();
                notifyUnreadMessageRefresh();
              }}
            >
              <Button type="link" danger>
                {t('删除')}
              </Button>
            </Popconfirm>
          ) : null}
        </Space>
      ),
    },
  ];

  const sendColumns: ProColumns<MessageListItem>[] = [
    {
      title: t('消息标题'),
      dataIndex: 'messageTitle',
      width: 200,
      search: false,
    },
    {
      title: t('创建时间'),
      dataIndex: 'createTime',
      width: 170,
      search: false,
    },
    {
      title: t('内容'),
      dataIndex: 'messageBody',
      search: false,
      ellipsis: true,
      render: (_, record) => (
        <span
          dangerouslySetInnerHTML={{ __html: record.messageBody || '' }}
        />
      ),
    },
    {
      title: t('操作'),
      valueType: 'option',
      width: 140,
      render: (_, record) => (
        <Space size={0}>
          <Button type="link" onClick={() => openDetail(record, false)}>
            {t('查看')}
          </Button>
          {canHandle ? (
            <Popconfirm
              title={t('确认删除该消息吗')}
              onConfirm={async () => {
                await deleteSendMessage({ messageId: record.messageId });
                message.success(t('删除成功'));
                sendRef.current?.reload();
              }}
            >
              <Button type="link" danger>
                {t('删除')}
              </Button>
            </Popconfirm>
          ) : null}
        </Space>
      ),
    },
  ];

  return (
    <PageContainer
      title={t('消息管理')}
      subTitle={t('查看收到与发送的站内消息。')}
    >
      {/* 新建消息预加载岗位/用户时全屏遮罩，禁止其它操作 */}
      <Spin spinning={composeLoading} tip={t('加载中')} fullscreen />
      <Tabs
        activeKey={activeTab}
        onChange={(key) => {
          if (composeLoading) {
            return;
          }
          setActiveTab(key);
          setSelectedRowKeys([]);
        }}
        items={[
          {
            key: 'receive',
            label: t('收到消息'),
            children: (
              <ProTable<MessageListItem>
                rowKey="mrId"
                size="small"
                search={false}
                actionRef={receiveRef}
                columns={receiveColumns}
                pagination={{ showSizeChanger: true, defaultPageSize: 20 }}
                rowSelection={
                  canHandle
                    ? {
                        selectedRowKeys,
                        onChange: setSelectedRowKeys,
                      }
                    : undefined
                }
                toolBarRender={() =>
                  canHandle
                    ? [
                        <Popconfirm
                          key="batchDel"
                          title={t('确认删除选中的消息吗')}
                          disabled={selectedRowKeys.length === 0}
                          onConfirm={async () => {
                            await deleteReceiveMessages({
                              mrIds: selectedRowKeys.map((k) => Number(k)),
                            });
                            message.success(t('删除成功'));
                            setSelectedRowKeys([]);
                            receiveRef.current?.reload();
                            notifyUnreadMessageRefresh();
                          }}
                        >
                          <Button disabled={selectedRowKeys.length === 0}>
                            {t('批量删除')}
                          </Button>
                        </Popconfirm>,
                      ]
                    : []
                }
                request={async (params) => {
                  const page = params.current || 1;
                  const size = params.pageSize || 20;
                  const data = await queryReceiveMessages({ page, size });
                  return {
                    data: data.items,
                    total: data.total,
                    success: true,
                  };
                }}
              />
            ),
          },
          {
            key: 'send',
            label: t('发送消息'),
            children: (
              <ProTable<MessageListItem>
                rowKey="mrId"
                size="small"
                search={false}
                actionRef={sendRef}
                columns={sendColumns}
                pagination={{ showSizeChanger: true, defaultPageSize: 20 }}
                toolBarRender={() =>
                  canHandle
                    ? [
                        <Button
                          key="new"
                          type="primary"
                          loading={composeLoading}
                          disabled={composeLoading}
                          onClick={() => void openCompose()}
                        >
                          {t('新建消息')}
                        </Button>,
                      ]
                    : []
                }
                request={async (params) => {
                  const page = params.current || 1;
                  const size = params.pageSize || 20;
                  const data = await querySendMessages({ page, size });
                  return {
                    data: data.items,
                    total: data.total,
                    success: true,
                  };
                }}
              />
            ),
          },
        ]}
      />

      <Drawer
        title={t('消息详情')}
        width={640}
        open={detailOpen}
        onClose={() => setDetailOpen(false)}
        destroyOnClose
      >
        {detail ? (
          <>
            <ProDescriptions column={1} size="small">
              <ProDescriptions.Item label={t('消息标题')}>
                {detail.messageTitle}
              </ProDescriptions.Item>
              <ProDescriptions.Item label={t('发送人')}>
                {detail.senderId}
              </ProDescriptions.Item>
              <ProDescriptions.Item label={t('接收人')}>
                {(detail.receiverIds ?? []).join(' ')}
              </ProDescriptions.Item>
              <ProDescriptions.Item label={t('创建时间')}>
                {detail.createTime}
              </ProDescriptions.Item>
              <ProDescriptions.Item label={t('内容')}>
                <div
                  dangerouslySetInnerHTML={{ __html: detail.messageBody || '' }}
                />
              </ProDescriptions.Item>
            </ProDescriptions>
            <div style={{ marginTop: 16, marginBottom: 8, fontWeight: 600 }}>
              {t('回复列表')}
            </div>
            {(detail.replies ?? []).map((item) => {
              const canDeleteReply =
                canHandle &&
                !!currentUserId &&
                (currentUserId === item.replierId ||
                  currentUserId === detail.senderId);
              return (
                <div key={item.replyId} style={{ marginBottom: 12 }}>
                  <Space align="start" style={{ width: '100%' }}>
                    <div style={{ flex: 1 }}>
                      <div>
                        {item.replierId} · {item.replyTime}
                      </div>
                      <div>{item.replyBody}</div>
                    </div>
                    {canDeleteReply ? (
                      <Popconfirm
                        title={t('确认删除该回复吗')}
                        onConfirm={async () => {
                          const next = await deleteMessageReply({
                            replyId: item.replyId,
                            messageId: detail.messageId,
                            receiId: detail.mrId ?? undefined,
                          });
                          setDetail(next);
                          message.success(t('删除成功'));
                        }}
                      >
                        <Button type="link" danger size="small">
                          {t('删除')}
                        </Button>
                      </Popconfirm>
                    ) : null}
                  </Space>
                </div>
              );
            })}
            {canHandle ? (
              <Form
                form={replyForm}
                layout="vertical"
                onFinish={async (values) => {
                  const next = await replyMessage({
                    messageId: detail.messageId,
                    receiId: detail.mrId ?? undefined,
                    replyBody: values.replyBody,
                  });
                  setDetail(next);
                  replyForm.resetFields();
                  message.success(t('回复成功'));
                  notifyUnreadMessageRefresh();
                }}
              >
                <Form.Item
                  name="replyBody"
                  label={t('回复内容')}
                  rules={[{ required: true, message: t('请输入回复内容') }]}
                >
                  <Input.TextArea rows={3} maxLength={300} />
                </Form.Item>
                <Button type="primary" htmlType="submit">
                  {t('回复')}
                </Button>
              </Form>
            ) : null}
          </>
        ) : null}
      </Drawer>

      <Drawer
        title={t('新建消息')}
        width={720}
        open={composeOpen}
        onClose={() => setComposeOpen(false)}
        destroyOnClose
      >
        <Form
          form={composeForm}
          layout="vertical"
          onFinish={async (values) => {
            await sendMessage({
              title: values.title,
              body: values.body,
              consumerType: values.consumerType,
              isPushMessage: values.isPushMessage,
              positions: values.positions,
              users: values.users,
            });
            message.success(t('发送成功'));
            setComposeOpen(false);
            setActiveTab('send');
            sendRef.current?.reload();
          }}
        >
          <Form.Item
            name="title"
            label={t('消息标题')}
            rules={[{ required: true, message: t('请输入消息标题') }]}
          >
            <Input maxLength={30} />
          </Form.Item>
          <Form.Item
            name="body"
            label={t('内容')}
            rules={[
              { required: true, message: t('请输入内容') },
              { max: 150, message: t('内容过长') },
            ]}
          >
            <Input.TextArea rows={5} maxLength={150} showCount />
          </Form.Item>
          <Form.Item name="consumerType" label={t('发送方式')} initialValue="position">
            <Radio.Group
              onChange={(e) => setConsumerType(e.target.value)}
              options={[
                { label: t('岗位'), value: 'position' },
                { label: t('个人'), value: 'user' },
              ]}
            />
          </Form.Item>
          <Form.Item name="isPushMessage" label={t('是否推送消息')} initialValue="N">
            <Radio.Group
              options={[
                { label: t('否'), value: 'N' },
                { label: t('是'), value: 'Y' },
              ]}
            />
          </Form.Item>
          {consumerType === 'position' ? (
            <Form.Item
              name="positions"
              label={t('发送到')}
              rules={[{ required: true, message: t('请选择接收岗位') }]}
            >
              <Checkbox.Group
                options={positions.map((item) => ({
                  label: item.label,
                  value: item.value,
                }))}
              />
            </Form.Item>
          ) : (
            <Form.Item
              name="users"
              label={t('发送到')}
              rules={[{ required: true, message: t('请选择接收人') }]}
            >
              <Checkbox.Group
                options={users.map((item) => ({
                  label: item.label,
                  value: item.value,
                }))}
              />
            </Form.Item>
          )}
          <Button type="primary" htmlType="submit">
            {t('保存')}
          </Button>
        </Form>
      </Drawer>
    </PageContainer>
  );
};

export default MessageManagePage;
