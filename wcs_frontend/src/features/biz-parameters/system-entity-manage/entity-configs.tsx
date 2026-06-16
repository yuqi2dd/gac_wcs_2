import type { ProColumns } from '@ant-design/pro-components';
import { Tag } from 'antd';
import {
  createAttachmentType,
  createCityRegion,
  createClientGroupCode,
  createFraudFlag,
  deleteAttachmentType,
  deleteCityRegion,
  deleteClientGroupCode,
  deleteFraudFlag,
  getAttachmentTypeDetail,
  getCityRegionDetail,
  getClientGroupCodeDetail,
  getFraudFlagDetail,
  queryAttachmentTypes,
  queryCityRegions,
  queryClientGroupCodes,
  queryFraudFlags,
  updateAttachmentType,
  updateCityRegion,
  updateClientGroupCode,
  updateFraudFlag,
} from './api';
import type {
  AttachmentTypeRecord,
  AttachmentTypeRemovePayload,
  AttachmentTypeSavePayload,
  CityRegionRecord,
  CityRegionRemovePayload,
  CityRegionSavePayload,
  ClientGroupCodeRecord,
  ClientGroupCodeRemovePayload,
  ClientGroupCodeSavePayload,
  EntityPageConfig,
  FraudFlagRecord,
  FraudFlagRemovePayload,
  FraudFlagSavePayload,
} from './types';

const validValueEnum = {
  Y: { text: '有效' },
  N: { text: '无效' },
};

const renderValidTag = (value: string | null | undefined) => (
  <Tag color={value === 'Y' ? 'success' : 'default'}>
    {value === 'Y' ? '有效' : '无效'}
  </Tag>
);

const attachmentColumns: ProColumns<AttachmentTypeRecord>[] = [
  { title: '附件类型代码', dataIndex: 'typId', width: 180 },
  { title: '附件类型名称', dataIndex: 'typName', width: 220 },
  { title: '附件类型描述', dataIndex: 'typDesc' },
  {
    title: '有效状态',
    dataIndex: 'isvalid',
    width: 120,
    valueEnum: validValueEnum,
    render: (_, record) => renderValidTag(record.isvalid),
  },
];

const cityRegionColumns: ProColumns<CityRegionRecord>[] = [
  { title: '区域代码', dataIndex: 'regionCode', width: 160 },
  { title: '区域名称', dataIndex: 'regionName', width: 180 },
  { title: '区域描述', dataIndex: 'regionDescription' },
  { title: '区域名称(英文)', dataIndex: 'regionNameEn', width: 180 },
  { title: '区域描述(英文)', dataIndex: 'regionDescriptionEn' },
  {
    title: '有效状态',
    dataIndex: 'isvalid',
    width: 120,
    valueEnum: validValueEnum,
    render: (_, record) => renderValidTag(record.isvalid),
  },
];

const fraudFlagColumns: ProColumns<FraudFlagRecord>[] = [
  { title: '欺诈标识代码', dataIndex: 'fraudId', width: 180 },
  { title: '欺诈标识名称', dataIndex: 'fraudName', width: 220 },
  { title: '描述', dataIndex: 'description' },
  { title: '更新人', dataIndex: 'updateUserId', width: 180 },
  { title: '更新时间', dataIndex: 'updateDt', width: 180 },
];

const clientGroupCodeColumns: ProColumns<ClientGroupCodeRecord>[] = [
  { title: '敏感客户群代码', dataIndex: 'clientGroupId', width: 180 },
  { title: '敏感客户群名称', dataIndex: 'clientGroupName', width: 220 },
  { title: '描述', dataIndex: 'description' },
  { title: '更新人', dataIndex: 'updateUserId', width: 180 },
  { title: '更新时间', dataIndex: 'updateDt', width: 180 },
];

export const attachmentTypeConfig: EntityPageConfig<
  AttachmentTypeRecord,
  AttachmentTypeSavePayload,
  AttachmentTypeRemovePayload
> = {
  key: 'attachment-type-list',
  menuName: '附件类型',
  entityName: '附件类型',
  idKey: 'typId',
  fields: [
    { dataIndex: 'typId', title: '附件类型代码', required: true, disabledInEdit: true },
    { dataIndex: 'typName', title: '附件类型名称', required: true },
    { dataIndex: 'typDesc', title: '附件类型描述', component: 'textarea' },
    {
      dataIndex: 'isvalid',
      title: '有效状态',
      component: 'select',
      required: true,
      options: [
        { label: '有效', value: 'Y' },
        { label: '无效', value: 'N' },
      ],
    },
  ],
  columns: attachmentColumns,
  defaultValues: { isvalid: 'Y' },
  query: queryAttachmentTypes,
  detail: getAttachmentTypeDetail,
  create: createAttachmentType,
  update: updateAttachmentType,
  remove: deleteAttachmentType,
  toSavePayload: (values) => ({
    typId: String(values.typId ?? ''),
    typName: String(values.typName ?? ''),
    typDesc: (values.typDesc as string | null | undefined) ?? '',
    isvalid: (values.isvalid as string | null | undefined) ?? 'Y',
  }),
  toRemovePayload: (record) => ({ typId: [record.typId] }),
  getDeleteConfirmText: (record) => `确认删除附件类型 {{typId}} 吗？|${record.typId}`,
};

export const cityRegionConfig: EntityPageConfig<
  CityRegionRecord,
  CityRegionSavePayload,
  CityRegionRemovePayload
> = {
  key: 'city-region',
  menuName: '区域',
  entityName: '区域',
  idKey: 'regionCode',
  fields: [
    { dataIndex: 'regionCode', title: '区域代码', required: true, disabledInEdit: true },
    { dataIndex: 'regionName', title: '区域名称', required: true },
    { dataIndex: 'regionDescription', title: '区域描述', component: 'textarea' },
    { dataIndex: 'regionNameEn', title: '区域名称(英文)' },
    { dataIndex: 'regionDescriptionEn', title: '区域描述(英文)', component: 'textarea' },
    {
      dataIndex: 'isvalid',
      title: '有效状态',
      component: 'select',
      required: true,
      options: [
        { label: '有效', value: 'Y' },
        { label: '无效', value: 'N' },
      ],
    },
  ],
  columns: cityRegionColumns,
  defaultValues: { isvalid: 'Y' },
  query: queryCityRegions,
  detail: getCityRegionDetail,
  create: createCityRegion,
  update: updateCityRegion,
  remove: deleteCityRegion,
  toSavePayload: (values) => ({
    regionCode: String(values.regionCode ?? ''),
    regionName: String(values.regionName ?? ''),
    regionDescription:
      (values.regionDescription as string | null | undefined) ?? '',
    regionNameEn: (values.regionNameEn as string | null | undefined) ?? '',
    regionDescriptionEn:
      (values.regionDescriptionEn as string | null | undefined) ?? '',
    isvalid: (values.isvalid as string | null | undefined) ?? 'Y',
  }),
  toRemovePayload: (record) => ({ regionCode: [record.regionCode] }),
  getDeleteConfirmText: (record) => `确认删除区域 {{regionCode}} 吗？|${record.regionCode}`,
};

export const fraudFlagConfig: EntityPageConfig<
  FraudFlagRecord,
  FraudFlagSavePayload,
  FraudFlagRemovePayload
> = {
  key: 'fraud-flag',
  menuName: '欺诈标识',
  entityName: '欺诈标识',
  idKey: 'fraudId',
  fields: [
    { dataIndex: 'fraudId', title: '欺诈标识代码', required: true, disabledInEdit: true },
    { dataIndex: 'fraudName', title: '欺诈标识名称', required: true },
    { dataIndex: 'description', title: '描述', component: 'textarea' },
    { dataIndex: 'updateUserId', title: '更新人', hideInForm: true },
    { dataIndex: 'updateDt', title: '更新时间', hideInForm: true },
  ],
  columns: fraudFlagColumns,
  query: queryFraudFlags,
  detail: getFraudFlagDetail,
  create: createFraudFlag,
  update: updateFraudFlag,
  remove: deleteFraudFlag,
  toSavePayload: (values) => ({
    fraudId: String(values.fraudId ?? ''),
    fraudName: String(values.fraudName ?? ''),
    description: (values.description as string | null | undefined) ?? '',
  }),
  toRemovePayload: (record) => ({ fraudId: [record.fraudId] }),
  getDeleteConfirmText: (record) => `确认删除欺诈标识 {{fraudId}} 吗？|${record.fraudId}`,
};

export const clientGroupCodeConfig: EntityPageConfig<
  ClientGroupCodeRecord,
  ClientGroupCodeSavePayload,
  ClientGroupCodeRemovePayload
> = {
  key: 'client-group-code',
  menuName: '敏感客户群标识',
  entityName: '敏感客户群标识',
  idKey: 'clientGroupId',
  fields: [
    {
      dataIndex: 'clientGroupId',
      title: '敏感客户群代码',
      required: true,
      disabledInEdit: true,
    },
    { dataIndex: 'clientGroupName', title: '敏感客户群名称', required: true },
    { dataIndex: 'description', title: '描述', component: 'textarea' },
    { dataIndex: 'updateUserId', title: '更新人', hideInForm: true },
    { dataIndex: 'updateDt', title: '更新时间', hideInForm: true },
  ],
  columns: clientGroupCodeColumns,
  query: queryClientGroupCodes,
  detail: getClientGroupCodeDetail,
  create: createClientGroupCode,
  update: updateClientGroupCode,
  remove: deleteClientGroupCode,
  toSavePayload: (values) => ({
    clientGroupId: String(values.clientGroupId ?? ''),
    clientGroupName: String(values.clientGroupName ?? ''),
    description: (values.description as string | null | undefined) ?? '',
  }),
  toRemovePayload: (record) => ({ clientGroupId: [record.clientGroupId] }),
  getDeleteConfirmText: (record) =>
    `确认删除敏感客户群标识 {{clientGroupId}} 吗？|${record.clientGroupId}`,
};
