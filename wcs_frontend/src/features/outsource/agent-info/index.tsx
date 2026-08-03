import {
  DeleteOutlined,
  DownloadOutlined,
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
import { App, Button, Modal, Popconfirm, Space } from 'antd';
import dayjs from 'dayjs';
import React, { useEffect, useRef, useState } from 'react';
import {
  createAgentInfo,
  deleteAgentInfo,
  exportAgentInfos,
  getAgentInfoDetail,
  getAgentInfoOptions,
  queryAgentInfos,
  updateAgentInfo,
} from './api';
import { AgentInfoModal } from './components/AgentInfoModal';
import type {
  AgentInfoDto,
  AgentInfoQueryRequest,
  AgentInfoSaveRequest,
  OptionItem,
} from './types';

type SearchParams = {
  current?: number;
  pageSize?: number;
  agentId?: string;
  agentName?: string;
  partnerEndDateRange?: [string | dayjs.Dayjs, string | dayjs.Dayjs];
  agentType?: string;
  partnerShip?: string;
  isKey?: string;
  orderField?: string;
  orderSort?: string;
};

/**
 * 外包公司信息管理页：查询、排序、查看、新增、编辑、删除与导出。
 */
const AgentInfoPage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const lastQueryRef = useRef<AgentInfoQueryRequest>({});

  const [agents, setAgents] = useState<OptionItem[]>([]);
  const [agentTypes, setAgentTypes] = useState<OptionItem[]>([]);
  const [partnerShips, setPartnerShips] = useState<OptionItem[]>([]);
  const [yesOrNo, setYesOrNo] = useState<OptionItem[]>([]);
  const [positions, setPositions] = useState<OptionItem[]>([]);

  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [currentRecord, setCurrentRecord] = useState<AgentInfoDto>();
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailRecord, setDetailRecord] = useState<AgentInfoDto>();

  /** 初始化加载下拉选项，供搜索区与表单复用。 */
  useEffect(() => {
    void getAgentInfoOptions().then((response) => {
      setAgents(response.agents ?? []);
      setAgentTypes(response.agentTypes ?? []);
      setPartnerShips(response.partnerShips ?? []);
      setYesOrNo(response.yesOrNo ?? []);
      setPositions(response.positions ?? []);
    });
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const toValueEnum = (items: OptionItem[]) =>
    Object.fromEntries(
      items.map((item) => [item.value, { text: item.label || item.value }]),
    );

  const formatDateParam = (value?: string | dayjs.Dayjs) => {
    if (!value) {
      return undefined;
    }
    return dayjs(value).isValid() ? dayjs(value).format('YYYY-MM-DD') : undefined;
  };

  const buildQueryPayload = (params: SearchParams): AgentInfoQueryRequest => {
    const [from, to] = params.partnerEndDateRange || [];
    return {
      page: params.current ?? 1,
      size: params.pageSize ?? 10,
      agentId: params.agentId,
      partnerEndDateFrom: formatDateParam(from),
      partnerEndDateTo: formatDateParam(to),
      agentType: params.agentType,
      partnerShip: params.partnerShip,
      isKey: params.isKey,
      orderField: params.orderField,
      orderSort: params.orderSort,
    };
  };

  const columns: ProColumns<AgentInfoDto>[] = [
    {
      title: '外包公司',
      dataIndex: 'agentId',
      order: 6,
      valueType: 'select',
      fieldProps: {
        options: agents.map((item) => ({
          value: item.value,
          label: item.label,
        })),
        allowClear: true,
        showSearch: true,
        optionFilterProp: 'label',
      },
      render: (_, record) => record.agentName || record.agentId,
    },
    {
      title: '简称',
      dataIndex: 'shortName',
      search: false,
    },
    {
      title: '是否关键外包',
      dataIndex: 'isKey',
      valueType: 'select',
      valueEnum: toValueEnum(yesOrNo),
      order: 2,
    },
    {
      title: '外包类型',
      dataIndex: 'agentType',
      valueType: 'select',
      valueEnum: toValueEnum(agentTypes),
      order: 4,
    },
    {
      title: '合作状态',
      dataIndex: 'partnerShip',
      valueType: 'select',
      valueEnum: toValueEnum(partnerShips),
      order: 3,
    },
    {
      title: '区域',
      dataIndex: 'area',
      search: false,
    },
    {
      title: '省份',
      dataIndex: 'state',
      search: false,
    },
    {
      title: '城市',
      dataIndex: 'city',
      search: false,
    },
    {
      title: '联系电话',
      dataIndex: 'phone',
      search: false,
    },
    {
      title: '联系人',
      dataIndex: 'contactPerson',
      search: false,
    },
    {
      title: '备注',
      dataIndex: 'remark',
      search: false,
      ellipsis: true,
    },
    {
      title: '合作终止日期',
      dataIndex: 'partnerEndDateRange',
      valueType: 'dateRange',
      hideInTable: true,
      order: 5,
      search: {
        transform: (value) => ({
          partnerEndDateRange: value,
        }),
      },
    },
    {
      title: '一级排序',
      dataIndex: 'orderField',
      valueType: 'select',
      hideInTable: true,
      order: 1,
      valueEnum: {
        AGENT_NAME: { text: '外包公司名称' },
        PARTNER_END_DATE: { text: '合作终止日期' },
        AGENT_TYPE: { text: '外包类型' },
        PARTNER_SHIP: { text: '合作状态' },
        IS_KEY: { text: '是否关键外包' },
      },
    },
    {
      title: '排序方向',
      dataIndex: 'orderSort',
      valueType: 'select',
      hideInTable: true,
      order: 0,
      initialValue: 'DESC',
      valueEnum: {
        DESC: { text: '倒序' },
        ASC: { text: '升序' },
      },
    },
  ];

  const detailColumns = [
    { title: '外包公司ID', dataIndex: 'agentId' },
    { title: '外包公司名称', dataIndex: 'agentName' },
    { title: '简称', dataIndex: 'shortName' },
    { title: '是否关键外包', dataIndex: 'isKey' },
    { title: '外包类型', dataIndex: 'agentType' },
    { title: '外包岗位', dataIndex: 'positionName' },
    { title: '合作状态', dataIndex: 'partnerShip' },
    { title: '合作起始日期', dataIndex: 'partnerStartDate' },
    { title: '合作终止日期', dataIndex: 'partnerEndDate' },
    { title: '区域', dataIndex: 'area' },
    { title: '省份', dataIndex: 'state' },
    { title: '城市', dataIndex: 'city' },
    { title: '联系电话', dataIndex: 'phone' },
    { title: '联系人', dataIndex: 'contactPerson' },
    { title: '负责人', dataIndex: 'director' },
    { title: '负责人电话', dataIndex: 'directorPhone' },
    { title: '目前AFC合作伙伴', dataIndex: 'currentPartner' },
    { title: '优势区域', dataIndex: 'advantageRegional' },
    { title: '擅长', dataIndex: 'skilled' },
    { title: '是否有其他AFC推荐', dataIndex: 'isIntroducer' },
    { title: '其他AFC评价', dataIndex: 'evaluate' },
    { title: '备注', dataIndex: 'remark' },
  ];

  return (
    <PageContainer
      title="外包公司信息管理"
      subTitle="维护外包公司基础资料、合作状态与岗位绑定。"
    >
      <ProTable<AgentInfoDto, SearchParams>
        rowKey="agentId"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: '操作',
            valueType: 'option',
            width: 220,
            render: (_, record) => (
              <Space size={0}>
                {access.canViewAgentInfo ? (
                  <Button
                    type="link"
                    icon={<EyeOutlined />}
                    onClick={async () => {
                      const detail = await getAgentInfoDetail(record.agentId);
                      setDetailRecord(detail);
                      setDetailOpen(true);
                    }}
                  >
                    查看
                  </Button>
                ) : null}
                {access.canManageAgentInfo ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getAgentInfoOptions(record.agentId);
                      setAgents(response.agents ?? []);
                      setAgentTypes(response.agentTypes ?? []);
                      setPartnerShips(response.partnerShips ?? []);
                      setYesOrNo(response.yesOrNo ?? []);
                      setPositions(response.positions ?? []);
                      setCurrentRecord(response.record || record);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    编辑
                  </Button>
                ) : null}
                {access.canManageAgentInfo ? (
                  <Popconfirm
                    title={`确定要删除此数据？`}
                    onConfirm={async () => {
                      await deleteAgentInfo(record.agentId);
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
        search={{ labelWidth: 120, defaultCollapsed: false, span: 8 }}
        toolBarRender={() => [
          access.canManageAgentInfo ? (
            <Button
              key="create"
              type="primary"
              icon={<PlusOutlined />}
              onClick={async () => {
                const response = await getAgentInfoOptions();
                setAgents(response.agents ?? []);
                setAgentTypes(response.agentTypes ?? []);
                setPartnerShips(response.partnerShips ?? []);
                setYesOrNo(response.yesOrNo ?? []);
                setPositions(response.positions ?? []);
                setCurrentRecord(undefined);
                setModalMode('create');
                setModalOpen(true);
              }}
            >
              新增
            </Button>
          ) : null,
          access.canViewAgentInfo ? (
            <Button
              key="export"
              icon={<DownloadOutlined />}
              onClick={async () => {
                await exportAgentInfos(lastQueryRef.current);
                message.success('导出成功');
              }}
            >
              导出外包公司管理报表
            </Button>
          ) : null,
        ]}
        request={async (params) => {
          const payload = buildQueryPayload(params);
          lastQueryRef.current = payload;
          const response = await queryAgentInfos(payload);
          return {
            data: response.list,
            success: true,
            total: response.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      {access.canManageAgentInfo ? (
        <AgentInfoModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          agentTypes={agentTypes}
          partnerShips={partnerShips}
          yesOrNo={yesOrNo}
          positions={positions}
          onOpenChange={setModalOpen}
          onSubmit={async (values: AgentInfoSaveRequest) => {
            if (modalMode === 'create') {
              await createAgentInfo(values);
              message.success('创建成功');
            } else {
              await updateAgentInfo(currentRecord!.agentId, values);
              message.success('更新成功');
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}

      <Modal
        title="查看外包公司信息"
        open={detailOpen}
        footer={null}
        onCancel={() => setDetailOpen(false)}
        destroyOnHidden
        width={800}
      >
        <ProDescriptions<AgentInfoDto>
          column={2}
          dataSource={detailRecord}
          columns={detailColumns}
        />
      </Modal>
    </PageContainer>
  );
};

export default AgentInfoPage;
