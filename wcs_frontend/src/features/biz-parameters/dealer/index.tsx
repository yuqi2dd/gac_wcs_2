import { PageContainer } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import React from 'react';
import { useTranslation } from 'react-i18next';
import {
  type CrudOption,
  type CrudPageConfig,
  CrudPage,
} from '@/shared/crud';
import { getDealerDetail, queryDealers, updateDealer } from './api';
import type { DealerDto, DealerRemovePayload, DealerSaveRequest } from './types';

const YES_OR_NO_OPTIONS: CrudOption[] = [
  { value: 'Y', label: '是' },
  { value: 'N', label: '否' },
];

const BLANK_OR_YES_OR_NO_OPTIONS: CrudOption[] = [
  { value: '', label: '（空）' },
  { value: 'Y', label: '是' },
  { value: 'N', label: '否' },
];

const HELP_FIELDS: Array<{
  dataIndex: keyof DealerDto & string;
  title: string;
  tooltip?: string;
}> = [
  { dataIndex: 'isMaintenance', title: '是否提供逾期客户维修保养情况' },
  { dataIndex: 'isHelpFind', title: '是否协助查找车辆' },
  { dataIndex: 'isHelpGps', title: '是否协助贴gps定位工具' },
  { dataIndex: 'isHelpCollection', title: '是否协助存放回收车辆' },
  { dataIndex: 'isHelpReturn', title: '是否协助交还客户车辆' },
  { dataIndex: 'isHelpPhone', title: '是否协助进行电话联系客户' },
  { dataIndex: 'isHelpFv', title: '是否协助进行实地回访' },
  { dataIndex: 'isHelpFile', title: '是否协助现场签署文件或交收相关文件' },
  {
    dataIndex: 'isHelpCollectionInfo',
    // 表单标签缩短，完整旧文案放 tooltip，避免 labelCol 被撑乱
    title: '是否协助收集客户最新信息',
    tooltip: '是否协助收集客户最新的信息（联系方式，地址，等）',
  },
];

const textValue = (value: unknown) =>
  value == null ? '' : String(value);

/**
 * 经销商信息维护：查询、查看、编辑（新增/删除对齐旧 UI 暂不开放）。
 */
const DealerPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();

  const columns: ProColumns<DealerDto>[] = [
    {
      title: t('经销商名称'),
      dataIndex: 'dealerName',
      ellipsis: true,
      width: 180,
    },
    {
      title: t('经销店电话'),
      dataIndex: 'dealerPhone',
      search: false,
      width: 130,
    },
    {
      title: t('经销店地址'),
      dataIndex: 'dealerAddr',
      search: false,
      ellipsis: true,
    },
    {
      title: t('联系人'),
      dataIndex: 'dealerContactName',
      search: false,
      width: 100,
    },
    {
      title: t('经销店联系人电话'),
      dataIndex: 'dealerContactPhone',
      search: false,
      width: 120,
      ellipsis: true,
    },
    {
      title: t('经销商联系邮箱'),
      dataIndex: 'dealerEmail',
      search: false,
      ellipsis: true,
    },
    {
      title: t('FA姓名'),
      dataIndex: 'dealerFaName',
      search: false,
      ellipsis: true,
      width: 100,
    },
    {
      title: t('FC姓名'),
      dataIndex: 'dealerFcName',
      search: false,
      ellipsis: true,
      width: 100,
    },
    {
      title: t('DM姓名'),
      dataIndex: 'dealerDmName',
      search: false,
      ellipsis: true,
      width: 100,
    },
    {
      title: t('FA联系电话'),
      dataIndex: 'dealerFaPhone',
      search: false,
      ellipsis: true,
      width: 120,
    },
    {
      title: t('FC联系电话'),
      dataIndex: 'dealerFcPhone',
      ellipsis: true,
      search: false,
      width: 120,
    },
    {
      title: t('DM联系电话'),
      dataIndex: 'dealerDmPhone',
      ellipsis: true,
      search: false,
      width: 120,
    },
    {
      title: t('是否修改'),
      dataIndex: 'isModify',
      search: false,
      width: 80,
      valueEnum: {
        Y: { text: t('是') },
        N: { text: t('否') },
      },
    },
  ];

  const config: CrudPageConfig<
    DealerDto,
    DealerSaveRequest,
    DealerRemovePayload
  > = {
    key: 'dealer',
    menuName: '经销商信息维护',
    entityName: '经销商',
    idKey: 'id',
    enableCreate: false,
    enableDelete: false,
    enableSearch: true,
    formLayout: {
      labelCol: { span: 9 },
      wrapperCol: { span: 15 },
    },
    columns,
    fields: [
      {
        dataIndex: 'dealerName',
        title: '经销商名称',
        required: true,
      },
      {
        dataIndex: 'dealerPhone',
        title: '经销店电话',
        required: true,
      },
      {
        dataIndex: 'dealerAddr',
        title: '经销店地址',
        required: true,
      },
      {
        dataIndex: 'dealerContactName',
        title: '联系人',
      },
      {
        dataIndex: 'dealerContactPhone',
        title: '经销店联系人电话',
      },
      {
        dataIndex: 'dealerEmail',
        title: '经销商联系邮箱',
        required: true,
      },
      {
        dataIndex: 'dealerFaName',
        title: 'FA姓名',
        required: true,
      },
      {
        dataIndex: 'dealerFcName',
        title: 'FC姓名',
        required: true,
      },
      {
        dataIndex: 'dealerDmName',
        title: 'DM姓名',
        required: true,
      },
      {
        dataIndex: 'dealerFaPhone',
        title: 'FA联系电话',
        required: true,
      },
      {
        dataIndex: 'dealerFcPhone',
        title: 'FC联系电话',
        required: true,
      },
      {
        dataIndex: 'dealerDmPhone',
        title: 'DM联系电话',
        required: true,
      },
      ...HELP_FIELDS.map((field) => ({
        dataIndex: field.dataIndex,
        title: field.title,
        tooltip: field.tooltip,
        component: 'select' as const,
        options: BLANK_OR_YES_OR_NO_OPTIONS,
        hideInTable: true,
      })),
      {
        dataIndex: 'isModify',
        title: '是否修改',
        component: 'select',
        options: YES_OR_NO_OPTIONS,
        disabledInEdit: true,
      },
      {
        dataIndex: 'createTime',
        title: '数据创建时间',
        disabledInEdit: true,
        hideInTable: true,
      },
    ],
    query: async ({ page, size, dealerName }) =>
      queryDealers({
        page,
        size,
        dealerName:
          typeof dealerName === 'string' && dealerName.trim()
            ? dealerName.trim()
            : undefined,
      }),
    detail: getDealerDetail,
    create: async () => {
      throw new Error('经销商新增已按旧 UI 延期');
    },
    update: updateDealer,
    remove: async () => {
      throw new Error('经销商删除已按旧 UI 延期');
    },
    toSavePayload: (values) => ({
      id: textValue(values.id),
      dealerName: textValue(values.dealerName),
      dealerPhone: textValue(values.dealerPhone) || null,
      dealerAddr: textValue(values.dealerAddr) || null,
      dealerContactName: textValue(values.dealerContactName) || null,
      dealerContactPhone: textValue(values.dealerContactPhone) || null,
      dealerEmail: textValue(values.dealerEmail) || null,
      dealerFaName: textValue(values.dealerFaName) || null,
      dealerFcName: textValue(values.dealerFcName) || null,
      dealerDmName: textValue(values.dealerDmName) || null,
      dealerFaPhone: textValue(values.dealerFaPhone) || null,
      dealerFcPhone: textValue(values.dealerFcPhone) || null,
      dealerDmPhone: textValue(values.dealerDmPhone) || null,
      isMaintenance: textValue(values.isMaintenance),
      isHelpFind: textValue(values.isHelpFind),
      isHelpGps: textValue(values.isHelpGps),
      isHelpCollection: textValue(values.isHelpCollection),
      isHelpReturn: textValue(values.isHelpReturn),
      isHelpPhone: textValue(values.isHelpPhone),
      isHelpFv: textValue(values.isHelpFv),
      isHelpFile: textValue(values.isHelpFile),
      isHelpCollectionInfo: textValue(values.isHelpCollectionInfo),
    }),
    toRemovePayload: (record) => ({ id: record.id }),
    getDeleteConfirmText: (record) =>
      `确认删除经销商 {{dealerName}} 吗？|${record.dealerName ?? record.id}`,
    updateSuccessText: '更新成功',
  };

  return (
    <PageContainer
      title={t('经销商信息维护')}
      subTitle={t('维护经销商联系信息、协助标志与 FA/FC/DM 信息。')}
    >
      <CrudPage config={config} canManage={Boolean(access.canManageDealers)} />
    </PageContainer>
  );
};

export default DealerPage;
