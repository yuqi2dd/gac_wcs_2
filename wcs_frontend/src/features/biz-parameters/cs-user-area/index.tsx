import {
  DeleteOutlined,
  EditOutlined,
  PlusOutlined,
} from '@ant-design/icons';
import { type ActionType, PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Popconfirm, Space } from 'antd';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createCsUserArea,
  getCsUserAreaPreAdd,
  getCsUserAreaPreUpdate,
  getCsUserAreaUsersByPosition,
  queryCsUserAreas,
  removeCsUserArea,
  updateCsUserArea,
} from './api';
import { CsUserAreaModal } from './components/CsUserAreaModal';
import type {
  CsUserAreaDto,
  CsUserAreaOption,
  CsUserAreaPreAddResponse,
  CsUserAreaSaveRequest,
  CsUserAreaUpdateRequest,
} from './types';

const emptyPreAdd: CsUserAreaPreAddResponse = {
  positions: [],
  areas: [],
  taskCategories: [],
  types: [],
  outsourceLitigaFlags: [],
};

const toLabel = (option?: CsUserAreaOption) =>
  option?.labelI18N || option?.labelCn || option?.labelEn || option?.value || '';

const CsUserAreaPage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const { t } = useTranslation();
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [preAdd, setPreAdd] = useState<CsUserAreaPreAddResponse>(emptyPreAdd);
  const [userOptions, setUserOptions] = useState<CsUserAreaOption[]>([]);
  const [queryUserOptions, setQueryUserOptions] = useState<CsUserAreaOption[]>([]);
  const [currentRecord, setCurrentRecord] = useState<Partial<CsUserAreaDto>>();

  useEffect(() => {
    void getCsUserAreaPreAdd().then((response) => {
      setPreAdd(response);
    });
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const queryUserValueEnum = useMemo(
    () =>
      queryUserOptions.reduce<Record<string, { text: string }>>((acc, item) => {
        acc[item.value] = { text: toLabel(item) };
        return acc;
      }, {}),
    [queryUserOptions],
  );

  const loadUsersByPosition = async (positionId?: string) => {
    if (!positionId) {
      setUserOptions([]);
      return;
    }

    const response = await getCsUserAreaUsersByPosition(positionId);
    setUserOptions(response.users ?? []);
  };

  const columns: ProColumns<CsUserAreaDto>[] = [
    {
      title: t('用户'),
      dataIndex: 'userId',
      valueType: 'select',
      valueEnum: queryUserValueEnum,
      render: (_, record) =>
        record.userNameI18N || record.userNameCn || record.userNameEn || record.userId,
    },
    {
      title: t('岗位'),
      dataIndex: 'positionNameI18N',
      search: false,
      render: (_, record) =>
        record.positionNameI18N ||
        record.positionNameCn ||
        record.positionNameEn ||
        record.positionId,
    },
    {
      title: t('区域'),
      dataIndex: 'areaNameI18N',
      search: false,
      render: (_, record) =>
        record.areaNameI18N || record.areaNameCn || record.areaNameEn || record.areaCode,
    },
    {
      title: t('专员类型'),
      dataIndex: 'taskCategoryLabel',
      search: false,
    },
    {
      title: t('类型'),
      dataIndex: 'typeLabel',
      search: false,
    },
    {
      title: t('外包诉讼标识'),
      dataIndex: 'outsourceLitigaFlagLabel',
      search: false,
    },
    {
      title: t('逾期天数起始值'),
      dataIndex: 'odDaysStart',
      search: false,
    },
    {
      title: t('逾期天数结束值'),
      dataIndex: 'odDaysEnd',
      search: false,
    },
    {
      title: t('操作'),
      valueType: 'option',
      width: 220,
      render: (_, record) => (
        <Space size={0}>
          {access.canManageCsUserAreas ? (
            <Button
              type="link"
              icon={<EditOutlined />}
              onClick={async () => {
                const response = await getCsUserAreaPreUpdate({
                  userId: record.userId,
                  areaCode: record.areaCode,
                  taskCategory: record.taskCategory,
                  positionId: record.positionId,
                  type: record.type,
                  outsourceLitigaFlag: record.outsourceLitigaFlag,
                });
                setCurrentRecord(response.record);
                setModalMode('edit');
                setModalOpen(true);
              }}
            >
              {t('编辑')}
            </Button>
          ) : null}
          {access.canManageCsUserAreas ? (
            <Popconfirm
              title={t('确认删除用户 {{userId}} 的专员区域映射吗？', {
                userId: record.userId,
              })}
              onConfirm={async () => {
                await removeCsUserArea({
                  userId: record.userId,
                  areaCode: record.areaCode,
                  taskCategory: record.taskCategory,
                  positionId: record.positionId,
                  type: record.type,
                  outsourceLitigaFlag: record.outsourceLitigaFlag,
                  odDaysStart: record.odDaysStart,
                  odDaysEnd: record.odDaysEnd,
                });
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
  ];

  return (
    <PageContainer
      title={t('专员区域管理')}
      subTitle={t('维护专员、岗位、区域和逾期区间映射。')}
    >
      <ProTable<CsUserAreaDto, { userId?: string }>
        rowKey={(record) =>
          [
            record.userId,
            record.areaCode,
            record.taskCategory,
            record.positionId,
            record.type,
            record.outsourceLitigaFlag,
            record.odDaysStart,
            record.odDaysEnd,
          ].join('-')
        }
        actionRef={actionRef}
        columns={columns}
        search={{ labelWidth: 120 }}
        toolBarRender={() =>
          access.canManageCsUserAreas
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getCsUserAreaPreAdd();
                    setPreAdd(response);
                    const defaultPositionId = response.positions[0]?.value;
                    if (defaultPositionId) {
                      await loadUsersByPosition(defaultPositionId);
                    } else {
                      setUserOptions([]);
                    }
                    setCurrentRecord(
                      defaultPositionId
                        ? {
                            positionId: defaultPositionId,
                          }
                        : undefined,
                    );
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
          const response = await queryCsUserAreas({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            userId: params.userId,
          });

          setQueryUserOptions(response.userOptions ?? []);

          return {
            data: response.items,
            success: true,
            total: response.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      {access.canManageCsUserAreas ? (
        <CsUserAreaModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          positions={preAdd.positions}
          areas={preAdd.areas}
          taskCategories={preAdd.taskCategories}
          types={preAdd.types}
          outsourceLitigaFlags={preAdd.outsourceLitigaFlags}
          users={userOptions}
          onOpenChange={setModalOpen}
          onPositionChange={(positionId) => {
            void loadUsersByPosition(positionId);
          }}
          onSubmit={async (values) => {
            if (modalMode === 'create') {
              await createCsUserArea(values as CsUserAreaSaveRequest);
              message.success(t('创建成功'));
            } else {
              await updateCsUserArea(values as CsUserAreaUpdateRequest);
              message.success(t('更新成功'));
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}
    </PageContainer>
  );
};

export default CsUserAreaPage;
