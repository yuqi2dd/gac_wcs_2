import {
  DeleteOutlined,
  EditOutlined,
  PlusOutlined,
} from '@ant-design/icons';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import {
  App,
  Button,
  Card,
  Col,
  Empty,
  Input,
  Popconfirm,
  Row,
  Space,
  Tree,
} from 'antd';
import type { DataNode } from 'antd/es/tree';
import React, { useEffect, useMemo, useState } from 'react';
import {
  createCategoryPosition,
  deleteCategoryPosition,
  getCategoryPositionCategories,
  getCategoryPositionDetail,
  getCategoryPositionPreAdd,
  queryCategoryPositions,
  updateCategoryPosition,
} from './api';
import { CategoryPositionModal } from './components/CategoryPositionModal';
import type {
  CategoryPositionCandidateDto,
  CategoryPositionDetailDto,
  CategoryPositionItemDto,
  TaskCategoryOptionDto,
} from './types';

const CategoryPositionPage: React.FC = () => {
  const access = useAccess();
  const { message } = App.useApp();
  const [categories, setCategories] = useState<TaskCategoryOptionDto[]>([]);
  const [keyword, setKeyword] = useState('');
  const [selectedTaskCategoryId, setSelectedTaskCategoryId] = useState<string>();
  const [records, setRecords] = useState<CategoryPositionItemDto[]>([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [currentRecord, setCurrentRecord] =
    useState<Partial<CategoryPositionDetailDto>>();
  const [candidates, setCandidates] = useState<CategoryPositionCandidateDto[]>(
    [],
  );

  const loadCategories = async (preferredId?: string) => {
    const nextCategories = await getCategoryPositionCategories();
    setCategories(nextCategories);
    const nextSelectedId =
      preferredId && nextCategories.some((item) => item.taskCategoryId === preferredId)
        ? preferredId
        : nextCategories[0]?.taskCategoryId;
    setSelectedTaskCategoryId(nextSelectedId);
    if (nextSelectedId) {
      await loadRecords(nextSelectedId);
    } else {
      setRecords([]);
    }
  };

  const loadRecords = async (taskCategoryId: string) => {
    setLoading(true);
    try {
      const nextRecords = await queryCategoryPositions(taskCategoryId);
      setRecords(nextRecords);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadCategories();
  }, []);

  const treeData = useMemo<DataNode[]>(
    () =>
      categories
        .filter((item) => {
          const normalizedKeyword = keyword.trim().toLowerCase();
          if (!normalizedKeyword) {
            return true;
          }
          const values = [
            item.taskCategoryId,
            item.taskCategoryNameCn,
            item.taskCategoryNameEn,
          ]
            .filter(Boolean)
            .map((value) => String(value).toLowerCase());
          return values.some((value) => value.includes(normalizedKeyword));
        })
        .map((item) => ({
          key: item.taskCategoryId,
          title:
            item.taskCategoryNameCn ||
            item.taskCategoryNameEn ||
            item.taskCategoryId,
        })),
    [categories, keyword],
  );

  const columns: ProColumns<CategoryPositionItemDto>[] = [
    {
      title: '队列ID',
      dataIndex: 'taskCategoryId',
    },
    {
      title: '岗位ID',
      dataIndex: 'positionId',
    },
    {
      title: '岗位名称',
      dataIndex: 'positionName',
    },
    {
      title: '权重',
      dataIndex: 'power',
    },
  ];

  return (
    <PageContainer
      title="队列岗位权重"
      subTitle="左侧选择任务队列，右侧维护该队列下的岗位权重映射。"
    >
      <Row gutter={16} align="stretch">
        <Col xs={24} lg={8} xl={7}>
          <Card title="任务队列">
            <Space direction="vertical" size={12} style={{ display: 'flex' }}>
              <Input.Search
                placeholder="搜索任务队列"
                allowClear
                onChange={(event) => setKeyword(event.target.value)}
              />
              {treeData.length ? (
                <Tree
                  selectedKeys={selectedTaskCategoryId ? [selectedTaskCategoryId] : []}
                  treeData={treeData}
                  onSelect={(keys) => {
                    const taskCategoryId = keys[0] as string | undefined;
                    if (!taskCategoryId) {
                      return;
                    }
                    setSelectedTaskCategoryId(taskCategoryId);
                    void loadRecords(taskCategoryId);
                  }}
                />
              ) : (
                <Empty description="暂无任务队列" />
              )}
            </Space>
          </Card>
        </Col>

        <Col xs={24} lg={16} xl={17}>
          <ProTable<CategoryPositionItemDto>
            rowKey={(record) => `${record.taskCategoryId}-${record.positionId}`}
            loading={loading}
            columns={[
              ...columns,
              {
                title: '操作',
                valueType: 'option',
                width: 150,
                render: (_, record) => (
                  <Space size={0}>
                    {access.canManageCategoryPositions ? (
                      <Button
                        type="link"
                        icon={<EditOutlined />}
                        onClick={async () => {
                          const detail = await getCategoryPositionDetail(
                            record.taskCategoryId,
                            record.positionId,
                          );
                          setCurrentRecord(detail);
                          setCandidates([]);
                          setModalMode('edit');
                          setModalOpen(true);
                        }}
                      >
                        编辑
                      </Button>
                    ) : null}
                    {access.canManageCategoryPositions ? (
                      <Popconfirm
                        title={`确认删除队列 ${record.taskCategoryId} 下岗位 ${record.positionId} 的权重映射吗？`}
                        onConfirm={async () => {
                          await deleteCategoryPosition(
                            record.taskCategoryId,
                            record.positionId,
                          );
                          message.success('删除成功');
                          if (selectedTaskCategoryId) {
                            await loadRecords(selectedTaskCategoryId);
                          }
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
            search={false}
            pagination={false}
            dataSource={records}
            toolBarRender={() =>
              access.canManageCategoryPositions
                ? [
                    <Button
                      key="create"
                      type="primary"
                      icon={<PlusOutlined />}
                      disabled={!selectedTaskCategoryId}
                      onClick={async () => {
                        if (!selectedTaskCategoryId) {
                          return;
                        }
                        const response = await getCategoryPositionPreAdd(
                          selectedTaskCategoryId,
                        );
                        setCandidates(response.candidates ?? []);
                        setCurrentRecord({ taskCategoryId: selectedTaskCategoryId });
                        setModalMode('create');
                        setModalOpen(true);
                      }}
                    >
                      新增
                    </Button>,
                  ]
                : []
            }
            headerTitle={
              selectedTaskCategoryId
                ? `当前队列：${selectedTaskCategoryId}`
                : '请选择左侧任务队列'
            }
          />
        </Col>
      </Row>

      {access.canManageCategoryPositions ? (
        <CategoryPositionModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          candidates={candidates}
          onOpenChange={setModalOpen}
          onSubmit={async (values) => {
            if (!selectedTaskCategoryId) {
              throw new Error('请先选择任务队列');
            }

            if (modalMode === 'create') {
              await createCategoryPosition({
                taskCategoryId: selectedTaskCategoryId,
                positionId: String((values as { positionId: string }).positionId),
                power: Number(values.power),
              });
              message.success('创建成功');
            } else if (currentRecord?.positionId) {
              await updateCategoryPosition(
                selectedTaskCategoryId,
                currentRecord.positionId,
                { power: Number(values.power) },
              );
              message.success('更新成功');
            }

            setModalOpen(false);
            await loadRecords(selectedTaskCategoryId);
          }}
        />
      ) : null}
    </PageContainer>
  );
};

export default CategoryPositionPage;
