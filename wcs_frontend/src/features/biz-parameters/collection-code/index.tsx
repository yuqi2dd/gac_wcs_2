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
import { App, Button, Drawer, Popconfirm, Space, Tag } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createCollectionCode,
  deleteCollectionCode,
  getCollectionCodeDetail,
  getCollectionCodePreAdd,
  getCollectionCodePreUpdate,
  queryCollectionCodes,
  updateCollectionCode,
} from './api';
import {
  CollectionCodeModal,
  COLLECTION_CASE_TYPE_OPTIONS,
} from './components/CollectionCodeModal';
import type { CollectionCodeDto, CollectionCodeSaveRequest } from './types';

const getCaseTypeText = (
  record: Partial<CollectionCodeDto> | undefined,
  t: (key: string) => string,
) =>
  COLLECTION_CASE_TYPE_OPTIONS.filter(
    (item) => record?.[item.value as keyof CollectionCodeDto] === 'Y',
  )
    .map((item) => t(item.label))
    .join('、');

const CollectionCodePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<CollectionCodeDto>();
  const [viewRecord, setViewRecord] = useState<CollectionCodeDto>();
  const [viewOpen, setViewOpen] = useState(false);

  useEffect(() => {
    void getCollectionCodePreAdd();
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<CollectionCodeDto>[] = [
    { title: t('催收代码'), dataIndex: 'collectionCodeId', width: 140 },
    {
      title: t('名称'),
      dataIndex: 'collectionCodeNameI18N',
      render: (_, record) =>
        record.collectionCodeNameI18N || record.collectionCodeName,
    },
    {
      title: t('备注'),
      dataIndex: 'collectionCodeCommentI18N',
      ellipsis: true,
      render: (_, record) =>
        record.collectionCodeCommentI18N || record.collectionCodeComment,
    },
    {
      title: t('是否具有承诺金额属性'),
      dataIndex: 'isPtpAmount',
      width: 180,
      render: (_, record) => (
        <Tag color={record.isPtpAmount === 'Y' ? 'success' : 'default'}>
          {record.isPtpAmount === 'Y' ? t('是') : t('否')}
        </Tag>
      ),
    },
    {
      title: t('所属案件类型'),
      key: 'caseTypes',
      search: false,
      render: (_, record) => getCaseTypeText(record, t) || '--',
    },
    {
      title: t('更新时间'),
      dataIndex: 'modifyDatetime',
      width: 180,
      search: false,
    },
  ];

  return (
    <PageContainer
      title={t('催收代码管理')}
      subTitle={t('维护催收代码基础配置，以及适用案件类型和承诺金额属性。')}
    >
      <ProTable<CollectionCodeDto>
        rowKey="collectionCodeId"
        actionRef={actionRef}
        search={false}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 220,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  icon={<EyeOutlined />}
                  onClick={async () => {
                    setViewRecord(
                      await getCollectionCodeDetail(record.collectionCodeId),
                    );
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageCollectionCodes ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getCollectionCodePreUpdate(
                        record.collectionCodeId,
                      );
                      setCurrentRecord(response.record);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageCollectionCodes ? (
                  <Popconfirm
                    title={t('确认删除催收代码 {{id}}？', {
                      id: record.collectionCodeId,
                    })}
                    onConfirm={async () => {
                      await deleteCollectionCode(record.collectionCodeId);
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
        toolBarRender={() =>
          access.canManageCollectionCodes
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
          const page = await queryCollectionCodes({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
          });

          return {
            data: page.items,
            success: true,
            total: page.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      <CollectionCodeModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        onOpenChange={setModalOpen}
        onSubmit={async (values: CollectionCodeSaveRequest) => {
          if (modalMode === 'create') {
            await createCollectionCode(values);
            message.success(t('创建成功'));
          } else {
            await updateCollectionCode(values);
            message.success(t('更新成功'));
          }
          setModalOpen(false);
          reloadTable();
        }}
      />

      <Drawer
        title={t('催收代码详情')}
        width={760}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<CollectionCodeDto>
            column={2}
            dataSource={viewRecord}
            columns={[
              { title: t('催收代码'), dataIndex: 'collectionCodeId' },
              {
                title: t('催收代码名称'),
                dataIndex: 'collectionCodeNameI18N',
                renderText: () =>
                  viewRecord.collectionCodeNameI18N ||
                  viewRecord.collectionCodeName,
              },
              {
                title: t('催收代码备注'),
                dataIndex: 'collectionCodeCommentI18N',
                renderText: () =>
                  viewRecord.collectionCodeCommentI18N ||
                  viewRecord.collectionCodeComment,
              },
              {
                title: t('是否有效'),
                dataIndex: 'isEffectable',
                renderText: (value: string) => (value === 'Y' ? t('是') : t('否')),
              },
              {
                title: t('是否具有承诺金额属性'),
                dataIndex: 'isPtpAmount',
                renderText: (value: string) => (value === 'Y' ? t('是') : t('否')),
              },
              { title: t('约会天数'), dataIndex: 'appointmentDay' },
              {
                title: t('所属案件类型'),
                span: 2,
                render: () => getCaseTypeText(viewRecord, t) || '--',
              },
              { title: t('更新用户'), dataIndex: 'modifyUser' },
              { title: t('更新时间'), dataIndex: 'modifyDatetime' },
            ]}
          />
        ) : null}
      </Drawer>
    </PageContainer>
  );
};

export default CollectionCodePage;
