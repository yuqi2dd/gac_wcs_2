import {
  DeleteOutlined,
  EditOutlined,
  EyeOutlined,
  PlusOutlined,
} from '@ant-design/icons';
import {
  type ActionType,
  PageContainer,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Drawer, Popconfirm, Space } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createAccountEventCode,
  deleteAccountEventCode,
  getAccountEventCodeDetail,
  getAccountEventCodePreAdd,
  getAccountEventCodePreUpdate,
  queryAccountEventCodes,
  updateAccountEventCode,
} from './api';
import { AccountEventCodeModal } from './components/AccountEventCodeModal';
import type {
  AccountEventCodeDto,
  AccountEventCodeQueryFilters,
  AccountEventCodeSaveRequest,
} from './types';

const AccountEventCodePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<AccountEventCodeDto>();
  const [viewRecord, setViewRecord] = useState<AccountEventCodeDto>();
  const [viewOpen, setViewOpen] = useState(false);

  useEffect(() => {
    void getAccountEventCodePreAdd();
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<AccountEventCodeDto>[] = [
    { title: t('主键'), dataIndex: 'eventKey', width: 160 },
    { title: t('主事件编号'), dataIndex: 'mainEventType', width: 140 },
    { title: t('主事件描述'), dataIndex: 'mainEventDec', ellipsis: true },
    { title: t('子事件编号'), dataIndex: 'subEventType', width: 140 },
    {
      title: t('子事件描述'),
      dataIndex: 'subEventDec',
      ellipsis: true,
      search: false,
    },
    { title: t('Amount编号'), dataIndex: 'amountCode', width: 140 },
    {
      title: t('Amount编号描述'),
      dataIndex: 'amountDec',
      ellipsis: true,
      search: false,
    },
  ];

  return (
    <PageContainer
      title={t('会计事件配置')}
      subTitle={t('维护会计事件主键、主子事件编号和 Amount 映射关系。')}
    >
      <ProTable<AccountEventCodeDto, AccountEventCodeQueryFilters>
        rowKey="eventKey"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 180,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  icon={<EyeOutlined />}
                  onClick={async () => {
                    setViewRecord(
                      await getAccountEventCodeDetail(record.eventKey),
                    );
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageAccountEventCodes ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getAccountEventCodePreUpdate(
                        record.eventKey,
                      );
                      setCurrentRecord(response.accountEventCode);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageAccountEventCodes ? (
                  <Popconfirm
                    title={t('确认删除会计事件配置 {{id}}？', {
                      id: record.eventKey,
                    })}
                    onConfirm={async () => {
                      await deleteAccountEventCode(record.eventKey);
                      message.success(t('删除成功'));
                      reloadTable();
                    }}
                  >
                    <Button type="link" danger icon={<DeleteOutlined />}>
                      {t('删除')}
                    </Button>
                  </Popconfirm>
                ) : null}
              </Space>
            ),
          },
        ]}
        search={{ labelWidth: 120 }}
        toolBarRender={() =>
          access.canManageAccountEventCodes
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={() => {
                    setCurrentRecord(undefined);
                    setModalMode('create');
                    setModalOpen(true);
                  }}
                >
                  {t('新增')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryAccountEventCodes({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            filters: {
              eventKey: params.eventKey,
              mainEventType: params.mainEventType,
              mainEventDec: params.mainEventDec,
              subEventType: params.subEventType,
              subEventDec: params.subEventDec,
              amountCode: params.amountCode,
              amountDec: params.amountDec,
            },
          });

          return {
            data: page.items,
            success: true,
            total: page.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      <AccountEventCodeModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        onOpenChange={setModalOpen}
        onSubmit={async (values: AccountEventCodeSaveRequest) => {
          if (modalMode === 'create') {
            await createAccountEventCode(values);
            message.success(t('创建成功'));
          } else {
            await updateAccountEventCode(values);
            message.success(t('更新成功'));
          }
          setModalOpen(false);
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看会计事件配置')}
        width={680}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<AccountEventCodeDto>
            column={2}
            dataSource={viewRecord}
            columns={[
              { title: t('主键'), dataIndex: 'eventKey' },
              { title: t('主事件编号'), dataIndex: 'mainEventType' },
              { title: t('主事件描述'), dataIndex: 'mainEventDec' },
              { title: t('子事件编号'), dataIndex: 'subEventType' },
              { title: t('子事件描述'), dataIndex: 'subEventDec' },
              { title: t('Amount编号'), dataIndex: 'amountCode' },
              { title: t('Amount编号描述'), dataIndex: 'amountDec' },
              { title: t('更新用户'), dataIndex: 'updateUserId' },
              { title: t('更新时间'), dataIndex: 'updateDt' },
            ]}
          />
        ) : null}
      </Drawer>
    </PageContainer>
  );
};

export default AccountEventCodePage;
