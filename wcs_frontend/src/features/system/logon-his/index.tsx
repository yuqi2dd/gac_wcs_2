import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import dayjs from 'dayjs';
import React from 'react';
import { useTranslation } from 'react-i18next';
import { queryLogonHis } from './api';
import type { LogonHisFilters, LogonHisRecord } from './types';

const DATE_TIME_FORMAT = 'YYYY-MM-DD HH:mm:ss';

const formatDateTime = (value: unknown) => {
  if (!value) {
    return undefined;
  }
  const next = dayjs(value as dayjs.ConfigType);
  return next.isValid() ? next.format(DATE_TIME_FORMAT) : String(value);
};

const LogonHisPage: React.FC = () => {
  const { t } = useTranslation();
  const columns: ProColumns<LogonHisRecord>[] = [
    { title: t('用户ID'), dataIndex: 'userId', width: 180 },
    { title: t('客户端IP'), dataIndex: 'clientIp', width: 180 },
    {
      title: t('登录时间'),
      dataIndex: 'loginTime',
      width: 180,
      search: false,
      renderText: (value: string) => formatDateTime(value) ?? '--',
    },
    {
      title: t('退出时间'),
      dataIndex: 'logoutTime',
      width: 180,
      search: false,
      renderText: (value: string) => formatDateTime(value) ?? '--',
    },
    {
      title: t('登录结果'),
      dataIndex: 'loginResult',
      width: 160,
      search: false,
      renderText: (value: string | null | undefined) =>
        value ? t(value, { defaultValue: value }) : '--',
    },
  ];

  return (
    <PageContainer
      title={t('用户登录日志')}
      subTitle={t('用户登录日志仅支持查询、重置和分页浏览。')}
    >
      <ProTable<LogonHisRecord, LogonHisFilters & { loginTimeRange?: unknown }>
        rowKey="logonEntityId"
        columns={[
          {
            title: t('用户ID'),
            dataIndex: 'userId',
            hideInTable: true,
          },
          {
            title: t('客户端IP'),
            dataIndex: 'clientIp',
            hideInTable: true,
          },
          {
            title: t('登录时间'),
            dataIndex: 'loginTimeRange',
            valueType: 'dateTimeRange',
            hideInTable: true,
            search: {
              transform: (value) => {
                const [loginTimeStart, loginTimeEnd] = Array.isArray(value)
                  ? (value as [unknown, unknown])
                  : [];

                return {
                  loginTimeStart: formatDateTime(loginTimeStart),
                  loginTimeEnd: formatDateTime(loginTimeEnd),
                };
              },
            },
          },
          ...columns,
        ]}
        request={async (params) => {
          const page = await queryLogonHis({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              userId: params.userId,
              clientIp: params.clientIp,
              loginTimeStart: params.loginTimeStart,
              loginTimeEnd: params.loginTimeEnd,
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

export default LogonHisPage;
