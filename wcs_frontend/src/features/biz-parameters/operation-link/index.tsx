import { DeleteOutlined, PlusOutlined } from '@ant-design/icons';
import { type ActionType, PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Popconfirm, Space, Tag } from 'antd';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { createOperationLink, deleteOperationLink, getOperationLinkPreAdd, queryOperationLinks } from './api';
import { OperationLinkModal } from './components/OperationLinkModal';
import type {
  OperationLinkCreatePayload,
  OperationLinkFilters,
  OperationLinkPreAddResponse,
  OperationLinkRecord,
  OperationLinkSelectOption,
} from './types';

const toValueEnum = (
  items: OperationLinkSelectOption[] | undefined,
  language: string,
) =>
  (items ?? []).reduce<Record<string, { text: string }>>((acc, item) => {
    acc[item.id] = {
      text: language === 'en-US' ? item.nameEn || item.nameCn || item.id : item.nameCn || item.nameEn || item.id,
    };
    return acc;
  }, {});

const OperationLinkPage: React.FC = () => {
  const { t, i18n } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<OperationLinkRecord>();
  const [preAdd, setPreAdd] = useState<OperationLinkPreAddResponse>({
    operateList: [],
    caseTypeList: [],
    taskCategoryList: [],
    positionList: [],
  });

  useEffect(() => {
    void getOperationLinkPreAdd().then(setPreAdd);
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
  const operateValueEnum = useMemo(() => toValueEnum(preAdd.operateList, i18n.resolvedLanguage ?? 'zh-CN'), [i18n.resolvedLanguage, preAdd.operateList]);
  const caseTypeValueEnum = useMemo(() => toValueEnum(preAdd.caseTypeList, i18n.resolvedLanguage ?? 'zh-CN'), [i18n.resolvedLanguage, preAdd.caseTypeList]);
  const taskCategoryValueEnum = useMemo(() => toValueEnum(preAdd.taskCategoryList, i18n.resolvedLanguage ?? 'zh-CN'), [i18n.resolvedLanguage, preAdd.taskCategoryList]);
  const positionValueEnum = useMemo(() => toValueEnum(preAdd.positionList, i18n.resolvedLanguage ?? 'zh-CN'), [i18n.resolvedLanguage, preAdd.positionList]);

  const columns: ProColumns<OperationLinkRecord>[] = [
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
      title: t('功能按钮'),
      dataIndex: 'operateCode',
      valueType: 'select',
      valueEnum: operateValueEnum,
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
      dataIndex: 'position',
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
      title: t('功能按钮'),
      dataIndex: 'operateName',
      width: 180,
      render: (_, record) =>
        isEn ? record.operateNameEn || record.operateName || record.operateCode : record.operateName || record.operateNameEn || record.operateCode,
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
        isEn ? record.positionNameEn || record.positionName || record.position : record.positionName || record.positionNameEn || record.position,
    },
    {
      title: t('排序'),
      dataIndex: 'buttonOrder',
      width: 90,
      search: false,
    },
  ];

  return (
    <PageContainer title={t('功能按钮配置')} subTitle={t('按案件类型、任务类型、岗位和按钮定义可见性与排序。')}>
      <ProTable<OperationLinkRecord, OperationLinkFilters>
        rowKey="id"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 120,
            render: (_, record) => (
              <Space size={0}>
                <Popconfirm
                  title={t('确认删除功能按钮配置 {{id}}？', { id: record.id })}
                  onConfirm={async () => {
                    await deleteOperationLink(record.id);
                    message.success(t('删除成功'));
                    reloadTable();
                  }}
                >
                  <Button type="link" danger icon={<DeleteOutlined />}>
                    {t('删除')}
                  </Button>
                </Popconfirm>
              </Space>
            ),
          },
        ]}
        search={{ labelWidth: 110 }}
        toolBarRender={() =>
          access.canManageOperationLinks
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={() => {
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
          const page = await queryOperationLinks({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            filters: {
              type: params.type,
              isSme: params.isSme,
              operateCode: params.operateCode,
              caseTypeId: params.caseTypeId,
              taskCategoryId: params.taskCategoryId,
              position: params.position,
            },
          });

          setPreAdd((prev) => ({
            ...prev,
            operateList: page.operateList ?? prev.operateList,
            caseTypeList: page.caseTypeList ?? prev.caseTypeList,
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

      {access.canManageOperationLinks ? (
        <OperationLinkModal
          open={modalOpen}
          initialValues={currentRecord}
          preAdd={preAdd}
          onOpenChange={setModalOpen}
          onSubmit={async (values: OperationLinkCreatePayload) => {
            const payload = {
              ...values,
              caseTypeId: values.type === 'C' ? null : values.caseTypeId ?? null,
              taskCategoryId: values.type === 'C' ? null : values.taskCategoryId ?? null,
            };
            await createOperationLink(payload);
            message.success(t('创建成功'));
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}
    </PageContainer>
  );
};

export default OperationLinkPage;
