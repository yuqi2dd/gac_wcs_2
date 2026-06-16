import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import dayjs from 'dayjs';
import React from 'react';
import { useTranslation } from 'react-i18next';
import { querySensitiveOperations } from './api';
import type { SensitiveOperationFilters, SensitiveOperationRecord } from './types';

const DATE_TIME_FORMAT = 'YYYY-MM-DD HH:mm:ss';

const formatDateTime = (value: unknown) => {
  if (!value) {
    return undefined;
  }
  const next = dayjs(value as dayjs.ConfigType);
  return next.isValid() ? next.format(DATE_TIME_FORMAT) : String(value);
};

const SensitiveOperationPage: React.FC = () => {
  const { t } = useTranslation();
  const columns: ProColumns<SensitiveOperationRecord>[] = [
    { title: t('模块类型'), dataIndex: 'modelType', width: 180 },
    { title: t('操作类型'), dataIndex: 'operateType', width: 160 },
    { title: t('操作人'), dataIndex: 'operator', width: 160 },
    { title: t('操作时间'), dataIndex: 'operateTime', width: 180, search: false },
    {
      title: t('操作内容'),
      dataIndex: 'content',
      ellipsis: true,
      search: false,
    },
  ];

  return (
    <PageContainer
      title={t('敏感操作管理')}
      subTitle={t('敏感操作仅支持查询、重置和分页浏览。')}
    >
      <ProTable<
        SensitiveOperationRecord,
        SensitiveOperationFilters & { operateTimeRange?: unknown }
      >
        rowKey="id"
        columns={[
          {
            title: t('模块类型'),
            dataIndex: 'modelType',
            hideInTable: true,
          },
          {
            title: t('操作类型'),
            dataIndex: 'operateType',
            hideInTable: true,
          },
          {
            title: t('操作人'),
            dataIndex: 'operator',
            hideInTable: true,
          },
          {
            title: t('操作时间'),
            dataIndex: 'operateTimeRange',
            valueType: 'dateTimeRange',
            hideInTable: true,
            search: {
              transform: (value) => {
                const [operateTimeFrom, operateTimeTo] = Array.isArray(value)
                  ? (value as [unknown, unknown])
                  : [];

                return {
                  operateTimeFrom: formatDateTime(operateTimeFrom),
                  operateTimeTo: formatDateTime(operateTimeTo),
                };
              },
            },
          },
          ...columns,
        ]}
        request={async (params) => {
          const page = await querySensitiveOperations({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              modelType: params.modelType,
              operateType: params.operateType,
              operator: params.operator,
              operateTimeFrom: params.operateTimeFrom,
              operateTimeTo: params.operateTimeTo,
            },
          });

          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
        search={{ labelWidth: 110 }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />
    </PageContainer>
  );
};

export default SensitiveOperationPage;
