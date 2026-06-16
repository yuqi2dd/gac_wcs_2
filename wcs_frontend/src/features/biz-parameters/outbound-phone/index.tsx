import {
  DeleteOutlined,
  EditOutlined,
  EyeOutlined,
  PlusOutlined,
  SettingOutlined,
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
  checkOutboundPhoneNo,
  createOutboundPhone,
  deleteOutboundPhone,
  getOutboundPhoneDetail,
  getOutboundPhonePreAdd,
  getOutboundPhonePreUpdate,
  queryOutboundPhones,
  updateOutboundPhone,
} from './api';
import { OutboundPhoneMappingModal } from './components/OutboundPhoneMappingModal';
import { OutboundPhoneModal } from './components/OutboundPhoneModal';
import type {
  OutboundPhoneOption,
  OutboundPhoneQueryFilters,
  OutboundPhoneRecord,
  OutboundPhoneSaveRequest,
} from './types';

const getOptionLabel = (options: OutboundPhoneOption[], value?: string | null) =>
  options.find((item) => item.value === value)?.labelCn ||
  options.find((item) => item.value === value)?.labelEn ||
  value ||
  '--';

const OutboundPhonePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [mappingOpen, setMappingOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<OutboundPhoneRecord>();
  const [viewRecord, setViewRecord] = useState<OutboundPhoneRecord>();
  const [viewOpen, setViewOpen] = useState(false);
  const [validOptions, setValidOptions] = useState<OutboundPhoneOption[]>([]);

  useEffect(() => {
    void getOutboundPhonePreAdd().then((response) => {
      setValidOptions(response.validOptions ?? []);
    });
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const ensureUniquePhoneNo = async (
    phoneNo: string,
    excludeSapId?: string | null,
  ) => {
    const response = await checkOutboundPhoneNo(phoneNo, excludeSapId || undefined);
    if (response.exists) {
      throw new Error(t('外呼号码已存在'));
    }
  };

  const columns: ProColumns<OutboundPhoneRecord>[] = [
    { title: t('SAP ID'), dataIndex: 'sapId', width: 140, search: false },
    { title: t('外呼号码'), dataIndex: 'phoneNo', width: 160 },
    {
      title: t('是否有效'),
      dataIndex: 'isValid',
      valueType: 'select',
      valueEnum: validOptions.reduce<Record<string, { text: string }>>(
        (acc, item) => {
          acc[item.value] = {
            text: item.labelCn || item.labelEn || item.value,
          };
          return acc;
        },
        {},
      ),
      render: (_, record) => (
        <Tag color={record.isValid === 'Y' ? 'success' : 'default'}>
          {getOptionLabel(validOptions, record.isValid)}
        </Tag>
      ),
    },
    { title: t('更新用户'), dataIndex: 'updateUserId', width: 160 },
    { title: t('更新时间'), dataIndex: 'updateDt', width: 180, search: false },
  ];

  return (
    <PageContainer
      title={t('外呼号码配置')}
      subTitle={t(
        '维护外呼号码主数据，并在页内管理号码与 PHONE_COLL 任务队列的映射关系。',
      )}
    >
      <ProTable<OutboundPhoneRecord, OutboundPhoneQueryFilters>
        rowKey="sapId"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 260,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  icon={<EyeOutlined />}
                  onClick={async () => {
                    setViewRecord(await getOutboundPhoneDetail(record.sapId));
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageOutboundPhones ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getOutboundPhonePreUpdate(
                        record.sapId,
                      );
                      setValidOptions(response.validOptions ?? []);
                      setCurrentRecord(response.outboundPhone);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageOutboundPhones ? (
                  <Button
                    type="link"
                    icon={<SettingOutlined />}
                    onClick={() => setMappingOpen(true)}
                  >
                    {t('号码队列配置')}
                  </Button>
                ) : null}
                {access.canManageOutboundPhones ? (
                  <Popconfirm
                    title={t('确认删除外呼号码 {{id}}？', {
                      id: record.phoneNo,
                    })}
                    onConfirm={async () => {
                      await deleteOutboundPhone(record.sapId);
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
        search={{ labelWidth: 110 }}
        toolBarRender={() =>
          access.canManageOutboundPhones
            ? [
                <Button
                  key="mapping"
                  icon={<SettingOutlined />}
                  onClick={() => setMappingOpen(true)}
                >
                  {t('号码队列配置')}
                </Button>,
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getOutboundPhonePreAdd();
                    setValidOptions(response.validOptions ?? []);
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
          const page = await queryOutboundPhones({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            filters: {
              phoneNo: params.phoneNo,
              isValid: params.isValid,
              updateUserId: params.updateUserId,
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

      <OutboundPhoneModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        validOptions={validOptions}
        onOpenChange={setModalOpen}
        onSubmit={async (values: OutboundPhoneSaveRequest) => {
          await ensureUniquePhoneNo(values.phoneNo, values.sapId);
          if (modalMode === 'create') {
            await createOutboundPhone(values);
            message.success(t('创建成功'));
          } else {
            await updateOutboundPhone(values);
            message.success(t('更新成功'));
          }
          setModalOpen(false);
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看外呼号码配置')}
        width={640}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<OutboundPhoneRecord>
            column={2}
            dataSource={viewRecord}
            columns={[
              { title: t('SAP ID'), dataIndex: 'sapId' },
              { title: t('外呼号码'), dataIndex: 'phoneNo' },
              {
                title: t('是否有效'),
                dataIndex: 'isValid',
                renderText: (value: string) => getOptionLabel(validOptions, value),
              },
              { title: t('更新用户'), dataIndex: 'updateUserId' },
              { title: t('更新时间'), dataIndex: 'updateDt' },
            ]}
          />
        ) : null}
      </Drawer>

      <OutboundPhoneMappingModal
        open={mappingOpen}
        onOpenChange={setMappingOpen}
      />
    </PageContainer>
  );
};

export default OutboundPhonePage;
