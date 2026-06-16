import {
  DeleteOutlined,
  EyeOutlined,
  EditOutlined,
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
import { App, Button, Modal, Popconfirm, Space } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import {
  createCaseType,
  deleteCaseType,
  getCaseTypeDetail,
  getCaseTypePreAdd,
  getCaseTypePreUpdate,
  queryCaseTypes,
  updateCaseType,
} from './api';
import { CaseTypeModal } from './components/CaseTypeModal';
import type {
  CaseTypeDto,
  CaseTypeQueryFilters,
  CaseTypeSaveRequest,
} from './types';

const CaseTypePage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [currentRecord, setCurrentRecord] = useState<CaseTypeDto>();
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailRecord, setDetailRecord] = useState<CaseTypeDto>();

  useEffect(() => {
    void getCaseTypePreAdd();
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<CaseTypeDto>[] = [
    {
      title: '案件类型ID',
      dataIndex: 'caseTypeId',
    },
    {
      title: '案件类型名称',
      dataIndex: 'caseTypeNameCn',
    },
    {
      title: '案件类型名称（英）',
      dataIndex: 'caseTypeNameEn',
      search: true,
    },
  ];

  return (
    <PageContainer
      title="案件类型配置"
      subTitle="维护任务类型依赖的案件类型基础字典。"
    >
      <ProTable<CaseTypeDto, CaseTypeQueryFilters>
        rowKey="caseTypeId"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: '操作',
            valueType: 'option',
            width: 180,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  icon={<EyeOutlined />}
                  onClick={async () => {
                    const detail = await getCaseTypeDetail(record.caseTypeId);
                    setDetailRecord(detail);
                    setDetailOpen(true);
                  }}
                >
                  查看
                </Button>
                {access.canManageCaseTypes ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getCaseTypePreUpdate(record.caseTypeId);
                      setCurrentRecord(response.caseType);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    编辑
                  </Button>
                ) : null}
                {access.canManageCaseTypes ? (
                  <Popconfirm
                    title={`确认删除案件类型配置 ${record.caseTypeId}？`}
                    onConfirm={async () => {
                      await deleteCaseType(record.caseTypeId);
                      message.success('删除成功');
                      reloadTable();
                    }}
                  >
                    <Button type="link" danger icon={<DeleteOutlined />}>
                      删除
                    </Button>
                  </Popconfirm>
                ) : null}
              </Space>
            ),
          },
        ]}
        search={{ labelWidth: 120 }}
        toolBarRender={() =>
          access.canManageCaseTypes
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
                  新增
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryCaseTypes({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            filters: {
              caseTypeId: params.caseTypeId,
              caseTypeNameCn: params.caseTypeNameCn,
              caseTypeNameEn: params.caseTypeNameEn,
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

      {access.canManageCaseTypes ? (
        <CaseTypeModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          onOpenChange={setModalOpen}
          onSubmit={async (values: CaseTypeSaveRequest) => {
            if (modalMode === 'create') {
              await createCaseType(values);
              message.success('创建成功');
            } else {
              await updateCaseType(values);
              message.success('更新成功');
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}

      <Modal
        title="查看案件类型配置"
        open={detailOpen}
        footer={null}
        onCancel={() => setDetailOpen(false)}
        destroyOnHidden
      >
        <ProDescriptions<CaseTypeDto>
          column={1}
          dataSource={detailRecord}
          columns={[
            { title: '案件类型ID', dataIndex: 'caseTypeId' },
            { title: '案件类型名称', dataIndex: 'caseTypeNameCn' },
            { title: '案件类型名称（英）', dataIndex: 'caseTypeNameEn' },
          ]}
        />
      </Modal>
    </PageContainer>
  );
};

export default CaseTypePage;
