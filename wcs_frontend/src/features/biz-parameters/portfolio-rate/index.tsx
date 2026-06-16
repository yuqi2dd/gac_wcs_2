import { EditOutlined } from '@ant-design/icons';
import { type ActionType, PageContainer, ProTable } from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Space } from 'antd';
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  getPortfolioFreqDetail,
  queryPortfolioFreqs,
  updatePortfolioFreq,
} from './api';
import { PortfolioRateModal } from './components/PortfolioRateModal';
import type {
  PortfolioFreqDto,
  PortfolioFreqUpdateRequest,
} from './types';

const PortfolioRatePage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const { t } = useTranslation();
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<PortfolioFreqDto>();

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<PortfolioFreqDto>[] = [
    {
      title: t('催收阶段'),
      dataIndex: 'caseTypeNameI18N',
      render: (_, record) =>
        record.caseTypeNameI18N ||
        record.caseTypeNameCn ||
        record.caseTypeNameEn ||
        record.caseTypeId,
    },
    {
      title: t('频率（天数）'),
      dataIndex: 'pflFreq',
      search: false,
    },
    {
      title: t('更新人'),
      dataIndex: 'updateUserNameI18N',
      search: false,
      render: (_, record) =>
        record.updateUserNameI18N ||
        record.updateUserNameCn ||
        record.updateUserNameEn ||
        record.updateBy,
    },
    {
      title: t('更新时间'),
      dataIndex: 'updateTime',
      search: false,
    },
    {
      title: t('操作'),
      valueType: 'option',
      width: 120,
      render: (_, record) =>
        access.canManagePortfolioRates ? (
          <Space size={0}>
            <Button
              type="link"
              icon={<EditOutlined />}
              onClick={async () => {
                const detail = await getPortfolioFreqDetail(record.caseTypeId);
                setCurrentRecord(detail);
                setModalOpen(true);
              }}
            >
              {t('编辑')}
            </Button>
          </Space>
        ) : null,
    },
  ];

  return (
    <PageContainer
      title={t('Portfolio频率设置')}
      subTitle={t('维护不同催收阶段的提醒频率。')}
    >
      <ProTable<PortfolioFreqDto>
        rowKey="caseTypeId"
        actionRef={actionRef}
        columns={columns}
        search={false}
        request={async (params) => {
          const response = await queryPortfolioFreqs({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
          });

          return {
            data: response.items,
            success: true,
            total: response.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      {access.canManagePortfolioRates ? (
        <PortfolioRateModal
          open={modalOpen}
          initialValues={currentRecord}
          onOpenChange={setModalOpen}
          onSubmit={async (values: PortfolioFreqUpdateRequest) => {
            await updatePortfolioFreq(values);
            message.success(t('更新成功'));
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}
    </PageContainer>
  );
};

export default PortfolioRatePage;
