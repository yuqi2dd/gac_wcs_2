import {
  cancelMandatoryColl,
  queryMandatoryCollHistory,
  queryMandatoryCollManagePage,
  queryMandatoryCollStages,
  updateMandatoryCollStage,
} from '@/features/case-manager/mandatory-coll/api';
import type {
  MandatoryCollHistoryRow,
  MandatoryCollManageFilters,
  MandatoryCollManageRow,
  MandatoryCollStageOption,
} from '@/features/case-manager/mandatory-coll/types';
import type { ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import type { ActionType } from '@ant-design/pro-components';
import { useAccess, useNavigate } from '@umijs/max';
import { App, Button, Drawer, Popconfirm, Select, Space, Table, Tooltip } from 'antd';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

const buildDetailUrl = (record: MandatoryCollManageRow) => {
  const taskId = record.viewTaskId ?? '';
  const params = new URLSearchParams();
  if (record.viewTaskCategoryId) {
    params.set('taskCategoryId', record.viewTaskCategoryId);
  }
  if (record.viewType) {
    params.set('type', record.viewType);
  }
  if (record.contractNo) {
    params.set('contractNo', record.contractNo);
  }
  params.set('tabTitle', ['任务详情', record.contractNo].filter(Boolean).join('-'));
  return `/case-manager/collection-tasks/detail/${encodeURIComponent(taskId)}?${params.toString()}`;
};

const ManageMandatoryCollPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const navigate = useNavigate();
  const { message } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [stageOptions, setStageOptions] = useState<MandatoryCollStageOption[]>([]);
  const [updateStage, setUpdateStage] = useState<string>();
  const [selectedRows, setSelectedRows] = useState<MandatoryCollManageRow[]>([]);
  const [historyOpen, setHistoryOpen] = useState(false);
  const [historyRows, setHistoryRows] = useState<MandatoryCollHistoryRow[]>([]);
  const [historyTitle, setHistoryTitle] = useState<string>();

  useEffect(() => {
    void queryMandatoryCollStages().then((options) => {
      setStageOptions(options);
      setUpdateStage(options[0]?.value);
    });
  }, []);

  const columns = useMemo<ProColumns<MandatoryCollManageRow>[]>(
    () => [
      { title: t('合同号'), dataIndex: 'contractNo', hideInTable: true },
      {
        title: t('入催阶段'),
        dataIndex: 'stageTag',
        valueType: 'select',
        hideInTable: true,
        valueEnum: Object.fromEntries(
          stageOptions.map((item) => [item.value, { text: item.label }]),
        ),
      },
      {
        title: t('出催标识'),
        dataIndex: 'isOut',
        valueType: 'select',
        hideInTable: true,
        valueEnum: {
          Y: { text: 'Y' },
          N: { text: 'N' },
        },
      },
      {
        title: t('是否产生案件'),
        dataIndex: 'inCase',
        valueType: 'select',
        hideInTable: true,
        valueEnum: {
          Y: { text: 'Y' },
          N: { text: 'N' },
        },
      },
      {
        title: t('操作'),
        key: 'action',
        search: false,
        width: 140,
        render: (_, record) => {
          const disabled = !record.viewable || !record.viewTaskId;
          const viewButton = (
            <Button
              type="link"
              disabled={disabled}
              onClick={() => {
                if (!disabled) {
                  navigate(buildDetailUrl(record));
                }
              }}
            >
              {t('查看')}
            </Button>
          );
          return (
            <Space size={0}>
              {disabled ? (
                <Tooltip title={t('未找到可查看的当前任务')}>
                  <span>{viewButton}</span>
                </Tooltip>
              ) : (
                viewButton
              )}
              <Button
                type="link"
                onClick={async () => {
                  const contractNo = record.contractNo;
                  if (!contractNo) {
                    return;
                  }
                  setHistoryTitle(contractNo);
                  setHistoryRows(await queryMandatoryCollHistory(contractNo));
                  setHistoryOpen(true);
                }}
              >
                {t('操作历史')}
              </Button>
            </Space>
          );
        },
      },
      { title: t('合同号'), dataIndex: 'contractNo', search: false, width: 140 },
      { title: t('客户名称'), dataIndex: 'businessPartnerName', search: false, width: 180 },
      { title: t('合同状态'), dataIndex: 'requestStatusDesc', search: false, width: 140 },
      { title: t('金融产品名称'), dataIndex: 'financialProductName', search: false, width: 180 },
      {
        title: t('入催阶段'),
        dataIndex: 'stageTag',
        search: false,
        width: 140,
        renderText: (value) => stageOptions.find((item) => item.value === value)?.label ?? value ?? '--',
      },
      { title: t('出催标识'), dataIndex: 'outTag', search: false, width: 100 },
      { title: t('是否产生案件'), dataIndex: 'inCase', search: false, width: 120 },
      { title: t('入催设置时间'), dataIndex: 'inTime', search: false, width: 180 },
      { title: t('更新时间'), dataIndex: 'updateTime', search: false, width: 180 },
      { title: t('更新人'), dataIndex: 'updateUser', search: false, width: 120 },
    ],
    [navigate, stageOptions, t],
  );

  return (
    <PageContainer title={t('强制入催管理')} subTitle={t('维护已入催合同、修改入催阶段并查看操作历史。')}>
      <ProTable<MandatoryCollManageRow, MandatoryCollManageFilters>
        rowKey={(record) => record.contractNo ?? record.contractId ?? ''}
        size={"small"}
        columns={columns}
        search={{ labelWidth: 100, defaultCollapsed: false }}
        pagination={{ showSizeChanger: true, defaultPageSize: 100 }}
        actionRef={actionRef}
        rowSelection={{
          onChange: (_, rows) => setSelectedRows(rows),
        }}
        toolBarRender={() => [
          <Space key="toolbar">
            <Select
              style={{ width: 180 }}
              value={updateStage}
              onChange={setUpdateStage}
              placeholder={t('请选择入催阶段')}
              options={stageOptions.map((item) => ({
                value: item.value,
                label: item.label,
              }))}
            />
            <Button
              disabled={!access.canManageMandatoryColl || selectedRows.length === 0 || !updateStage}
              onClick={async () => {
                if (!updateStage) {
                  message.warning(t('请选择入催阶段'));
                  return;
                }
                const result = await updateMandatoryCollStage(
                  selectedRows.map((item) => item.contractNo).filter(Boolean) as string[],
                  updateStage,
                );
                message.success(
                  t('修改入催标识成功') +
                    `：${result.successCount}${t('条成功')} / ${result.skippedCount}${t('条跳过')}`,
                );
                setSelectedRows([]);
                actionRef.current?.reload();
              }}
            >
              {t('修改入催标识')}
            </Button>
            <Popconfirm
              title={t('确认取消选中的强制入催吗？')}
              disabled={!access.canManageMandatoryColl || selectedRows.length === 0}
              onConfirm={async () => {
                const result = await cancelMandatoryColl(
                  selectedRows.map((item) => item.contractNo).filter(Boolean) as string[],
                );
                message.success(
                  t('取消入催成功') +
                    `：${result.successCount}${t('条成功')} / ${result.skippedCount}${t('条跳过')}`,
                );
                setSelectedRows([]);
                actionRef.current?.reload();
              }}
            >
              <Button danger disabled={!access.canManageMandatoryColl || selectedRows.length === 0}>
                {t('取消入催')}
              </Button>
            </Popconfirm>
          </Space>,
        ]}
        request={async (params) => {
          const page = await queryMandatoryCollManagePage({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              contractNo: params.contractNo,
              stageTag: params.stageTag,
              isOut: params.isOut,
              inCase: params.inCase,
            },
          });
          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
      />

      <Drawer
        title={historyTitle ? `${t('操作历史')}-${historyTitle}` : t('操作历史')}
        width={720}
        open={historyOpen}
        onClose={() => setHistoryOpen(false)}
        destroyOnHidden
      >
        <Table<MandatoryCollHistoryRow>
          rowKey={(record, index) => `${record.contractNo}-${record.operateTime}-${index}`}
          dataSource={historyRows}
          pagination={false}
          columns={[
            { title: t('合同号'), dataIndex: 'contractNo', width: 140 },
            { title: t('操作类型'), dataIndex: 'operationTypeLabel', width: 120 },
            { title: t('入催阶段'), dataIndex: 'tagLabel', width: 140 },
            { title: t('操作人'), dataIndex: 'operator', width: 120 },
            { title: t('操作时间'), dataIndex: 'operateTime', width: 180 },
          ]}
        />
      </Drawer>
    </PageContainer>
  );
};

export default ManageMandatoryCollPage;
