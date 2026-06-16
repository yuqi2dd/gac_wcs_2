import { DeleteOutlined, EditOutlined, PlusOutlined } from '@ant-design/icons';
import { type ActionType, PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Popconfirm, Space } from 'antd';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { checkTabPageLinkAdd, createTabPageLink, deleteTabPageLink, getTabPageLinkPreAdd, queryTabPageLinks, updateTabPageLink } from './api';
import { TabPageLinkModal } from './components/TabPageLinkModal';
import type {
  TabPageLinkCreatePayload,
  TabPageLinkFilters,
  TabPageLinkPreAddResponse,
  TabPageLinkRecord,
  TabPageLinkSelectOption,
  TabPageOption,
} from './types';

const toValueEnum = (
  items: TabPageLinkSelectOption[] | undefined,
  language: string,
) =>
  (items ?? []).reduce<Record<string, { text: string }>>((acc, item) => {
    acc[item.id] = {
      text: language === 'en-US' ? item.nameEn || item.nameCn || item.id : item.nameCn || item.nameEn || item.id,
    };
    return acc;
  }, {});

const TabPageLinkPage: React.FC = () => {
  const { t, i18n } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [currentRecord, setCurrentRecord] = useState<TabPageLinkRecord>();
  const [preAdd, setPreAdd] = useState<TabPageLinkPreAddResponse>({
    caseTypeList: [],
    tabPageList: [],
    taskCategoryList: [],
    positionList: [],
  });

  useEffect(() => {
    void getTabPageLinkPreAdd().then(setPreAdd);
  }, []);

  const reloadTable = () => actionRef.current?.reload();
  const isEn = i18n.resolvedLanguage === 'en-US';
  const typeValueEnum = useMemo(
    () => ({
      C: { text: isEn ? 'Case Type' : '案件类型' },
      T: { text: isEn ? 'Task Type' : '任务类型' },
    }),
    [isEn],
  );
  const isSmeValueEnum = useMemo(
    () => ({
      0: { text: isEn ? 'Retail' : '零售' },
      1: { text: 'SME' },
    }),
    [isEn],
  );
  const caseTypeValueEnum = useMemo(() => toValueEnum(preAdd.caseTypeList, i18n.resolvedLanguage ?? 'zh-CN'), [i18n.resolvedLanguage, preAdd.caseTypeList]);
  const taskCategoryValueEnum = useMemo(() => toValueEnum(preAdd.taskCategoryList, i18n.resolvedLanguage ?? 'zh-CN'), [i18n.resolvedLanguage, preAdd.taskCategoryList]);
  const positionValueEnum = useMemo(() => toValueEnum(preAdd.positionList, i18n.resolvedLanguage ?? 'zh-CN'), [i18n.resolvedLanguage, preAdd.positionList]);
  const tabPageValueEnum = useMemo(
    () =>
      (preAdd.tabPageList ?? []).reduce<Record<string, { text: string }>>((acc, item: TabPageOption) => {
        acc[item.tabPageCode] = {
          text: isEn ? item.tabPageNameEn || item.tabPageName || item.tabPageCode : item.tabPageName || item.tabPageNameEn || item.tabPageCode,
        };
        return acc;
      }, {}),
    [isEn, preAdd.tabPageList],
  );

  const columns: ProColumns<TabPageLinkRecord>[] = [
    {
      title: t('类型'),
      dataIndex: 'type',
      valueType: 'select',
      valueEnum: typeValueEnum,
      hideInTable: true,
    },
    {
      title: t('零售/SME'),
      dataIndex: 'isSme',
      valueType: 'select',
      valueEnum: isSmeValueEnum,
      hideInTable: true,
    },
    {
      title: t('案件Tab页'),
      dataIndex: 'tabPageCode',
      valueType: 'select',
      valueEnum: tabPageValueEnum,
      hideInTable: true,
    },
    {
      title: t('阶段'),
      dataIndex: 'caseTypeId',
      valueType: 'select',
      valueEnum: caseTypeValueEnum,
      hideInTable: true,
    },
    {
      title: t('任务队列'),
      dataIndex: 'taskCategoryId',
      valueType: 'select',
      valueEnum: taskCategoryValueEnum,
      hideInTable: true,
    },
    {
      title: t('岗位'),
      dataIndex: 'positionId',
      valueType: 'select',
      valueEnum: positionValueEnum,
      hideInTable: true,
    },
    {
      title: t('类型'),
      dataIndex: 'type',
      valueEnum: typeValueEnum,
      width: 110,
    },
    {
      title: t('零售/SME'),
      dataIndex: 'isSme',
      valueEnum: isSmeValueEnum,
      width: 110,
    },
    {
      title: t('案件Tab页'),
      dataIndex: 'tabPageName',
      width: 180,
      render: (_, record) =>
        isEn ? record.tabPageNameEn || record.tabPageName || record.tabPageCode : record.tabPageName || record.tabPageNameEn || record.tabPageCode,
    },
    {
      title: t('阶段'),
      dataIndex: 'caseTypeNameCn',
      width: 150,
      render: (_, record) =>
        isEn ? record.caseTypeNameEn || record.caseTypeNameCn || record.caseTypeId : record.caseTypeNameCn || record.caseTypeNameEn || record.caseTypeId,
    },
    {
      title: t('任务队列'),
      dataIndex: 'taskCategoryNameCn',
      width: 160,
      render: (_, record) =>
        isEn ? record.taskCategoryNameEn || record.taskCategoryNameCn || record.taskCategoryId : record.taskCategoryNameCn || record.taskCategoryNameEn || record.taskCategoryId,
    },
    {
      title: t('岗位'),
      dataIndex: 'positionName',
      width: 160,
      render: (_, record) =>
        isEn ? record.positionNameEn || record.positionName || record.positionId : record.positionName || record.positionNameEn || record.positionId,
    },
    {
      title: t('排序'),
      dataIndex: 'pageOrder',
      width: 90,
      search: false,
    },
  ];

  return (
    <PageContainer title={t('案件Tab页配置')} subTitle={t('按案件类型、任务队列和岗位配置案件页签展示顺序。')}>
      <ProTable<TabPageLinkRecord, TabPageLinkFilters>
        rowKey="id"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 160,
            render: (_, record) => (
              <Space size={0}>
                {access.canManageTabPageLinks ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={() => {
                      setModalMode('edit');
                      setCurrentRecord(record);
                      setModalOpen(true);
                    }}
                    >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageTabPageLinks ? (
                  <Popconfirm
                    title={t('确认删除案件Tab页配置 {{id}}？', { id: record.id })}
                    onConfirm={async () => {
                      await deleteTabPageLink(record.id);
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
          access.canManageTabPageLinks
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={() => {
                    setModalMode('create');
                    setCurrentRecord(undefined);
                    setModalOpen(true);
                  }}
                >
                  {t('新增')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryTabPageLinks({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
          filters: {
              type: params.type,
              caseTypeId: params.caseTypeId,
              taskCategoryId: params.taskCategoryId,
              tabPageCode: params.tabPageCode,
              positionId: params.positionId,
              isSme: params.isSme,
            },
          });

          setPreAdd((prev) => ({
            ...prev,
            caseTypeList: page.caseTypeList ?? prev.caseTypeList,
            tabPageList: page.tabPageList ?? prev.tabPageList,
            taskCategoryList: page.taskCategoryList ?? prev.taskCategoryList,
            positionList: page.positionList ?? prev.positionList,
          }));

          return {
            data: page.items,
            success: true,
            total: page.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      {access.canManageTabPageLinks ? (
        <TabPageLinkModal
          mode={modalMode}
          open={modalOpen}
          initialValues={
            currentRecord
              ? {
                  ...currentRecord,
                  position: currentRecord.positionId,
                }
              : undefined
          }
          preAdd={preAdd}
          onOpenChange={setModalOpen}
          onSubmit={async (values: TabPageLinkCreatePayload) => {
            const payload = {
              ...values,
              caseTypeId: values.type === 'C' ? null : values.caseTypeId ?? null,
              taskCategoryId: values.type === 'C' ? null : values.taskCategoryId ?? null,
            };

            if (modalMode === 'create') {
              const check = await checkTabPageLinkAdd(payload);
              if (check.ajaxString === 'A') {
                throw new Error(t('存在上级案件Tab页配置'));
              }
              if (check.ajaxString === 'B') {
                throw new Error(t('案件Tab页配置已存在'));
              }
              await createTabPageLink(payload);
              message.success(t('创建成功'));
            } else {
              await updateTabPageLink({
                ...payload,
                id: currentRecord?.id,
              });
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

export default TabPageLinkPage;
