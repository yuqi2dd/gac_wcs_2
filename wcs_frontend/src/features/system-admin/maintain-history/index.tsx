import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import { queryMaintainHistory } from './api';
import type { MaintainHistoryFilters, MaintainHistoryRecord } from './types';

const MaintainHistoryPage: React.FC = () => {
  const { t } = useTranslation();
  const columns: ProColumns<MaintainHistoryRecord>[] = [
    { title: t('模块类型'), dataIndex: 'modleType', width: 180 },
    { title: t('操作类型'), dataIndex: 'operateType', width: 160 },
    { title: t('操作人'), dataIndex: 'operator', width: 160 },
    { title: t('操作时间'), dataIndex: 'operateTime', width: 180, search: false },
    { title: t('操作内容'), dataIndex: 'content', ellipsis: true, search: false },
  ];

  return (
    <PageContainer title={t('参数维护日志')} subTitle={t('只读查看系统参数与基础资料的维护轨迹。')}>
      <ProTable<MaintainHistoryRecord, MaintainHistoryFilters>
        rowKey="logId"
        columns={[
          {
            title: t('模块类型'),
            dataIndex: 'modleType',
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
          ...columns,
        ]}
        request={async (params) => {
          const page = await queryMaintainHistory({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              modleType: params.modleType,
              operateType: params.operateType,
              operator: params.operator,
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

export default MaintainHistoryPage;
