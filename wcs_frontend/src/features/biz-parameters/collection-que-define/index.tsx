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
import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  createTaskCategory,
  deleteTaskCategory,
  getTaskCategoryDetail,
  getTaskCategoryPreAdd,
  getTaskCategoryPreUpdate,
  queryTaskCategories,
  updateTaskCategory,
} from './api';
import { TaskCategoryModal } from './components/TaskCategoryModal';
import type {
  TaskCaseTypeDto,
  TaskCategoryDetailResponse,
  TaskCategoryDto,
  TaskCategoryQueryFilters,
  TaskCategorySaveRequest,
} from './types';

const yesNoValueEnum = {
  Y: { text: 'Y' },
  N: { text: 'N' },
};

const TaskCategoryPage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [currentRecord, setCurrentRecord] = useState<TaskCategoryDto>();
  const [caseTypeList, setCaseTypeList] = useState<TaskCaseTypeDto[]>([]);
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailRecord, setDetailRecord] = useState<TaskCategoryDetailResponse>();

  useEffect(() => {
    void getTaskCategoryPreAdd().then((response) => {
      setCaseTypeList(response.caseTypeList ?? []);
    });
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const caseTypeValueEnum = useMemo(
    () =>
      caseTypeList.reduce<Record<string, { text: string }>>((acc, item) => {
        acc[item.caseTypeId] = {
          text: item.caseTypeNameCn || item.caseTypeNameEn || item.caseTypeId,
        };
        return acc;
      }, {}),
    [caseTypeList],
  );

  const columns: ProColumns<TaskCategoryDto>[] = [
    {
      title: '任务队列ID',
      dataIndex: 'taskCategoryId',
    },
    {
      title: '案件类型',
      dataIndex: 'caseTypeId',
      valueType: 'select',
      valueEnum: caseTypeValueEnum,
    },
    {
      title: '任务队列名称',
      dataIndex: 'taskCategoryNameCn',
    },
    {
      title: '任务队列名称（英）',
      dataIndex: 'taskCategoryNameEn',
    },
    {
      title: '暂挂标识',
      dataIndex: 'hangupFlag',
      valueType: 'select',
      valueEnum: yesNoValueEnum,
    },
    {
      title: '分配方式',
      dataIndex: 'assignMethod',
      search: false,
    },
    {
      title: '分配策略',
      dataIndex: 'assignStrategy',
      search: false,
    },
    {
      title: '人工处理标识',
      dataIndex: 'hand',
      search: false,
    },
    {
      title: '是否系统队列',
      dataIndex: 'isSysCategory',
      valueType: 'select',
      valueEnum: yesNoValueEnum,
    },
  ];

  return (
    <PageContainer
      title="任务类型配置"
      subTitle="维护任务队列与案件类型绑定关系，不在本页处理岗位权重映射。"
    >
      <ProTable<TaskCategoryDto, TaskCategoryQueryFilters>
        rowKey="taskCategoryId"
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
                    const detail = await getTaskCategoryDetail(
                      record.taskCategoryId,
                    );
                    setDetailRecord(detail);
                    setDetailOpen(true);
                  }}
                >
                  查看
                </Button>
                {access.canManageTaskCategories ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getTaskCategoryPreUpdate(
                        record.taskCategoryId,
                      );
                      setCaseTypeList(response.caseTypeList ?? []);
                      setCurrentRecord(response.taskCategory);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    编辑
                  </Button>
                ) : null}
                {access.canManageTaskCategories ? (
                  <Popconfirm
                    title={`确认删除任务类型配置 ${record.taskCategoryId}？`}
                    onConfirm={async () => {
                      await deleteTaskCategory(record.taskCategoryId);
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
          access.canManageTaskCategories
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getTaskCategoryPreAdd();
                    setCaseTypeList(response.caseTypeList ?? []);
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
          const page = await queryTaskCategories({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            filters: {
              taskCategoryId: params.taskCategoryId,
              caseTypeId: params.caseTypeId,
              taskCategoryNameCn: params.taskCategoryNameCn,
              taskCategoryNameEn: params.taskCategoryNameEn,
              hangupFlag: params.hangupFlag,
              isSysCategory: params.isSysCategory,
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

      {access.canManageTaskCategories ? (
        <TaskCategoryModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          caseTypeList={caseTypeList}
          onOpenChange={setModalOpen}
          onSubmit={async (values: TaskCategorySaveRequest) => {
            if (modalMode === 'create') {
              await createTaskCategory(values);
              message.success('创建成功');
            } else {
              await updateTaskCategory(values);
              message.success('更新成功');
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}

      <Modal
        title="查看任务类型配置"
        open={detailOpen}
        footer={null}
        onCancel={() => setDetailOpen(false)}
        destroyOnHidden
        width={760}
      >
        <ProDescriptions
          column={2}
          dataSource={{
            ...detailRecord?.taskCategory,
            caseTypeName:
              detailRecord?.caseType?.caseTypeNameCn ||
              detailRecord?.caseType?.caseTypeNameEn ||
              detailRecord?.taskCategory.caseTypeId,
          }}
          columns={[
            { title: '任务队列ID', dataIndex: 'taskCategoryId' },
            { title: '案件类型', dataIndex: 'caseTypeName' },
            { title: '任务队列名称', dataIndex: 'taskCategoryNameCn' },
            { title: '任务队列名称（英）', dataIndex: 'taskCategoryNameEn' },
            { title: '暂挂标识', dataIndex: 'hangupFlag' },
            { title: '分配方式', dataIndex: 'assignMethod' },
            { title: '分配策略', dataIndex: 'assignStrategy' },
            { title: '人工处理标识', dataIndex: 'hand' },
            { title: '是否系统队列', dataIndex: 'isSysCategory' },
          ]}
        />
      </Modal>
    </PageContainer>
  );
};

export default TaskCategoryPage;
