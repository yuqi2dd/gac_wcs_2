import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import { querySmsRecord } from './api';
import type { SmsRecordFilters, SmsRecordRow } from './types';

/**
 * 短信日志记录页：只读查询 + 分页。
 */
const SmsRecordPage: React.FC = () => {
  const { t } = useTranslation();

  const tableColumns: ProColumns<SmsRecordRow>[] = [
    {
      title: t('合同号'),
      dataIndex: 'contractNo',
      width: 160,
      search: false,
    },
    {
      title: t('发送时间'),
      dataIndex: 'sendTime',
      width: 180,
      search: false,
      renderText: (value: string | null | undefined) => value || '--',
    },
    {
      title: t('接收人名称'),
      dataIndex: 'bpFullname',
      width: 140,
      search: false,
      renderText: (value: string | null | undefined) => value || '--',
    },
    {
      title: t('模板编号'),
      dataIndex: 'templateId',
      width: 120,
      search: false,
      renderText: (value: string | null | undefined) => value || '--',
    },
    {
      title: t('模板名称'),
      dataIndex: 'templateName',
      width: 180,
      search: false,
      ellipsis: true,
      renderText: (value: string | null | undefined) => value || '--',
    },
    {
      title: t('发送号码'),
      dataIndex: 'smsPhone',
      width: 140,
      search: false,
      renderText: (value: string | null | undefined) => value || '--',
    },
    {
      title: t('发送类型'),
      dataIndex: 'sendType',
      width: 100,
      search: false,
      // 后端已返回中文「自动/人工」，再经 i18n 做英文映射
      renderText: (value: string | null | undefined) =>
        value ? t(value, { defaultValue: value }) : '--',
    },
  ];

  return (
    <PageContainer
      title={t('短信日志记录')}
      subTitle={t('短信日志记录仅支持查询、重置和分页浏览。')}
    >
      <ProTable<SmsRecordRow, SmsRecordFilters>
        rowKey="recordId"
        columns={[
          {
            title: t('合同号'),
            dataIndex: 'contractNo',
            hideInTable: true,
          },
          {
            title: t('接收人名称'),
            dataIndex: 'bpFullname',
            hideInTable: true,
          },
          {
            title: t('手机号'),
            dataIndex: 'phoneNo',
            hideInTable: true,
          },
          ...tableColumns,
        ]}
        request={async (params) => {
          const page = await querySmsRecord({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              contractNo: params.contractNo,
              bpFullname: params.bpFullname,
              phoneNo: params.phoneNo,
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

export default SmsRecordPage;
