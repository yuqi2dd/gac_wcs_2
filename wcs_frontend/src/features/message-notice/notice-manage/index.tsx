import {
  PageContainer,
  ProDescriptions,
  ProTable,
  type ActionType,
  type ProColumns,
} from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import {
  App,
  Button,
  Checkbox,
  DatePicker,
  Drawer,
  Form,
  Input,
  Popconfirm,
  Radio,
  Space,
} from 'antd';
import dayjs from 'dayjs';
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  deleteNotice,
  fetchNoticeDetail,
  fetchNoticePreAdd,
  fetchNoticePreUpdate,
  queryNotices,
  saveNotice,
  updateNotice,
} from './api';
import type { NoticeDetail, NoticeListItem, NoticeRoleOption } from './types';

/**
 * 公告管理：列表 / 新建 / 查看 / 编辑 / 删除（仅创建人可改删）。
 */
const NoticeManagePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const { message } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const canHandle = access.canHandleNoticeManage;
  const [detail, setDetail] = useState<NoticeDetail>();
  const [detailOpen, setDetailOpen] = useState(false);
  const [formOpen, setFormOpen] = useState(false);
  const [editingId, setEditingId] = useState<number>();
  const [roles, setRoles] = useState<NoticeRoleOption[]>([]);
  const [form] = Form.useForm();

  const openCreate = async () => {
    const pre = await fetchNoticePreAdd();
    setRoles(pre.roles ?? []);
    setEditingId(undefined);
    form.resetFields();
    form.setFieldsValue({
      isPushMessage: 'N',
      invalidDate: pre.invalidDate ? dayjs(pre.invalidDate) : undefined,
    });
    setFormOpen(true);
  };

  const openEdit = async (noticeId: number) => {
    const data = await fetchNoticePreUpdate(noticeId);
    setEditingId(noticeId);
    form.resetFields();
    form.setFieldsValue({
      title: data.title,
      body: (data.body || '').replaceAll('<br>', '\n'),
      invalidDate: data.invalidDate ? dayjs(data.invalidDate) : undefined,
    });
    setFormOpen(true);
  };

  const columns: ProColumns<NoticeListItem>[] = [
    {
      title: t('公告标题'),
      dataIndex: 'title',
      width: 180,
      search: false,
    },
    {
      title: t('内容'),
      dataIndex: 'body',
      search: false,
      ellipsis: true,
      render: (_, record) => (
        <span
          dangerouslySetInnerHTML={{
            __html: (record.body || '').slice(0, 120),
          }}
        />
      ),
    },
    {
      title: t('创建人'),
      dataIndex: 'createUser',
      width: 120,
      search: false,
    },
    {
      title: t('创建时间'),
      dataIndex: 'createDatetime',
      width: 150,
      search: false,
    },
    {
      title: t('修改人'),
      dataIndex: 'modifyUser',
      width: 120,
      search: false,
    },
    {
      title: t('修改时间'),
      dataIndex: 'modifyDatetime',
      width: 150,
      search: false,
    },
    {
      title: t('失效日期'),
      dataIndex: 'invalidDate',
      width: 120,
      search: false,
    },
    {
      title: t('操作'),
      valueType: 'option',
      width: 180,
      render: (_, record) => (
        <Space size={0}>
          <Button
            type="link"
            onClick={async () => {
              const data = await fetchNoticeDetail(record.noticeId);
              setDetail(data);
              setDetailOpen(true);
            }}
          >
            {t('查看')}
          </Button>
          {canHandle && record.canEdit ? (
            <>
              <Button type="link" onClick={() => openEdit(record.noticeId)}>
                {t('编辑')}
              </Button>
              <Popconfirm
                title={t('确认删除该公告吗')}
                onConfirm={async () => {
                  await deleteNotice({ noticeId: record.noticeId });
                  message.success(t('删除成功'));
                  actionRef.current?.reload();
                }}
              >
                <Button type="link" danger>
                  {t('删除')}
                </Button>
              </Popconfirm>
            </>
          ) : null}
        </Space>
      ),
    },
  ];

  return (
    <PageContainer
      title={t('公告管理')}
      subTitle={t('发布与维护系统公告。')}
    >
      <ProTable<NoticeListItem>
        rowKey="noticeId"
        size="small"
        search={false}
        actionRef={actionRef}
        columns={columns}
        pagination={false}
        toolBarRender={() =>
          canHandle
            ? [
                <Button key="new" type="primary" onClick={openCreate}>
                  {t('新建')}
                </Button>,
              ]
            : []
        }
        request={async () => {
          const data = await queryNotices();
          return {
            data: data.items,
            success: true,
          };
        }}
      />

      <Drawer
        title={t('公告详情')}
        width={640}
        open={detailOpen}
        onClose={() => setDetailOpen(false)}
        destroyOnClose
      >
        {detail ? (
          <ProDescriptions column={1} size="small">
            <ProDescriptions.Item label={t('公告标题')}>
              {detail.title}
            </ProDescriptions.Item>
            <ProDescriptions.Item label={t('创建人')}>
              {detail.createUser}
            </ProDescriptions.Item>
            <ProDescriptions.Item label={t('创建时间')}>
              {detail.createDatetime}
            </ProDescriptions.Item>
            <ProDescriptions.Item label={t('失效日期')}>
              {detail.invalidDate}
            </ProDescriptions.Item>
            <ProDescriptions.Item label={t('内容')}>
              <div dangerouslySetInnerHTML={{ __html: detail.body || '' }} />
            </ProDescriptions.Item>
          </ProDescriptions>
        ) : null}
      </Drawer>

      <Drawer
        title={editingId ? t('编辑公告') : t('新建公告')}
        width={720}
        open={formOpen}
        onClose={() => setFormOpen(false)}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={async (values) => {
            const invalidDate = values.invalidDate
              ? dayjs(values.invalidDate).format('YYYY-MM-DD')
              : '';
            if (editingId) {
              await updateNotice({
                noticeId: editingId,
                title: values.title,
                body: values.body,
                invalidDate,
              });
              message.success(t('保存成功'));
            } else {
              await saveNotice({
                title: values.title,
                body: values.body,
                invalidDate,
                isPushMessage: values.isPushMessage || 'N',
                roles: values.roles || [],
              });
              message.success(t('保存成功'));
            }
            setFormOpen(false);
            actionRef.current?.reload();
          }}
        >
          <Form.Item
            name="title"
            label={t('公告标题')}
            rules={[{ required: true, message: t('请输入公告标题') }]}
          >
            <Input maxLength={50} />
          </Form.Item>
          <Form.Item
            name="body"
            label={t('内容')}
            rules={[
              { required: true, message: t('请输入内容') },
              { max: 300, message: t('内容过长') },
            ]}
          >
            <Input.TextArea rows={6} maxLength={300} showCount />
          </Form.Item>
          {!editingId ? (
            <>
              <Form.Item
                name="isPushMessage"
                label={t('是否推送消息')}
                initialValue="N"
              >
                <Radio.Group
                  options={[
                    { label: t('否'), value: 'N' },
                    { label: t('是'), value: 'Y' },
                  ]}
                />
              </Form.Item>
              <Form.Item
                name="roles"
                label={t('通知角色')}
                rules={[{ required: true, message: t('请选择通知角色') }]}
              >
                <Checkbox.Group
                  options={roles.map((item) => ({
                    label: item.roleName,
                    value: item.roleId,
                  }))}
                />
              </Form.Item>
            </>
          ) : null}
          <Form.Item
            name="invalidDate"
            label={t('失效日期')}
            rules={[{ required: true, message: t('请选择失效日期') }]}
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Button type="primary" htmlType="submit">
            {t('保存')}
          </Button>
        </Form>
      </Drawer>
    </PageContainer>
  );
};

export default NoticeManagePage;
