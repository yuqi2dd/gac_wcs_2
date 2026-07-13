import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import type { TabsProps } from 'antd';
import { App, Button, Form, Input, Modal, Space, Tabs, Tag } from 'antd';
import React, { useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  queryPendingSensitiveInfoApprovals,
  querySensitiveInfoApprovalHistory,
  submitSensitiveInfoApproval,
} from '@/features/case-manager/sensitive-info-approval/api';
import type {
  ApprovalAction,
  ApprovalStatus,
  SensitiveInfoApprovalHistoryFilters,
  SensitiveInfoApprovalPendingFilters,
  SensitiveInfoApprovalRecord,
} from '@/features/case-manager/sensitive-info-approval/types';

type ApprovalModalState = {
  action: ApprovalAction;
  ids: string[];
  titleKey: string;
} | null;

const APPROVAL_STATUS_COLOR: Record<string, string> = {
  PENDING: 'gold',
  APPROVED: 'green',
  REJECTED: 'red',
};

/**
 * 敏感信息审批页面，承接待审批处理和审批历史查询两个工作区。
 */
const SensitiveInfoApprovalPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const { message } = App.useApp();
  const pendingActionRef = useRef<ActionType | undefined>(undefined);
  const historyActionRef = useRef<ActionType | undefined>(undefined);
  const pendingPageRowsRef = useRef<SensitiveInfoApprovalRecord[]>([]);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [approvalModal, setApprovalModal] = useState<ApprovalModalState>(null);
  const [approvalSubmitting, setApprovalSubmitting] = useState(false);
  const [approvalForm] = Form.useForm<{ approvalReason?: string }>();

  const canManage = Boolean(access.canManageSensitiveInfoApproval);

  const renderStatus = (status?: string | null, label?: string | null) => (
    <Tag color={APPROVAL_STATUS_COLOR[status ?? ''] ?? 'default'}>
      {label ? t(label) : t(status || '-')}
    </Tag>
  );

  const openApprovalModal = (
    action: ApprovalAction,
    ids: string[],
    titleKey: string,
  ) => {
    if (ids.length === 0) {
      message.warning(t('请先选择要审批的记录'));
      return;
    }
    approvalForm.resetFields();
    setApprovalModal({ action, ids, titleKey });
  };

  const closeApprovalModal = () => {
    setApprovalModal(null);
    approvalForm.resetFields();
  };

  const confirmApproval = async () => {
    if (!approvalModal) {
      return;
    }
    const values = approvalForm.getFieldsValue();
    setApprovalSubmitting(true);
    try {
      const result = await submitSensitiveInfoApproval({
        approvalIds: approvalModal.ids,
        approvalAction: approvalModal.action,
        approvalReason: values.approvalReason,
      });
      message.success(
        `${t('审批完成')}：${result.successCount} ${t('成功')} / ${result.failCount} ${t('失败')}`,
      );
      // 审批会改变待处理与历史列表两个数据集，提交后同步刷新两个页签。
      setSelectedRowKeys([]);
      pendingActionRef.current?.reload();
      historyActionRef.current?.reload();
      closeApprovalModal();
    } finally {
      setApprovalSubmitting(false);
    }
  };

  const pendingColumns = useMemo<ProColumns<SensitiveInfoApprovalRecord>[]>(
    () => [
      { title: t('申请用户ID'), dataIndex: 'applyUserId', hideInTable: true },
      {
        title: t('申请用户姓名'),
        dataIndex: 'applyUserName',
        hideInTable: true,
      },
      { title: t('合同号'), dataIndex: 'contractNo', hideInTable: true },
      {
        title: t('申请用户ID'),
        dataIndex: 'userId',
        search: false,
        width: 140,
      },
      {
        title: t('申请用户'),
        dataIndex: 'userName',
        search: false,
        width: 140,
      },
      {
        title: t('合同号'),
        dataIndex: 'contractNo',
        search: false,
        width: 150,
        ellipsis: true,
      },
      {
        title: t('客户姓名'),
        dataIndex: 'customerName',
        search: false,
        width: 150,
        ellipsis: true,
      },
      {
        title: t('审批状态'),
        dataIndex: 'approvalStatusLabel',
        search: false,
        width: 120,
        render: (_, record) =>
          renderStatus(record.approvalStatus, record.approvalStatusLabel),
      },
      {
        title: t('申请时间'),
        dataIndex: 'applyTime',
        search: false,
        width: 180,
      },
      {
        title: t('操作'),
        valueType: 'option',
        width: 140,
        hideInTable: !canManage,
        render: (_, record) => (
          <Space>
            <Button
              type="link"
              size="small"
              onClick={() =>
                openApprovalModal('APPROVED', [record.id], '审批通过')
              }
            >
              {t('通过')}
            </Button>
            <Button
              type="link"
              size="small"
              danger
              onClick={() =>
                openApprovalModal('REJECTED', [record.id], '拒绝审批')
              }
            >
              {t('拒绝')}
            </Button>
          </Space>
        ),
      },
    ],
    [canManage, t],
  );

  const historyColumns = useMemo<ProColumns<SensitiveInfoApprovalRecord>[]>(
    () => [
      {
        title: t('申请用户姓名'),
        dataIndex: 'applyUserName',
        hideInTable: true,
      },
      { title: t('合同号'), dataIndex: 'contractNo', hideInTable: true },
      {
        title: t('审批状态'),
        dataIndex: 'approvalStatus',
        hideInTable: true,
        valueType: 'select',
        valueEnum: {
          APPROVED: { text: t('审批通过') },
          REJECTED: { text: t('拒绝') },
        },
      },
      {
        title: t('申请用户ID'),
        dataIndex: 'userId',
        search: false,
        width: 140,
      },
      {
        title: t('申请用户'),
        dataIndex: 'userName',
        search: false,
        width: 140,
      },
      {
        title: t('合同号'),
        dataIndex: 'contractNo',
        search: false,
        width: 150,
        ellipsis: true,
      },
      {
        title: t('客户姓名'),
        dataIndex: 'customerName',
        search: false,
        width: 150,
        ellipsis: true,
      },
      {
        title: t('审批状态'),
        dataIndex: 'approvalStatusLabel',
        search: false,
        width: 120,
        render: (_, record) =>
          renderStatus(record.approvalStatus, record.approvalStatusLabel),
      },
      {
        title: t('申请时间'),
        dataIndex: 'applyTime',
        search: false,
        width: 180,
      },
      {
        title: t('审批人'),
        dataIndex: 'approverName',
        search: false,
        width: 140,
      },
      {
        title: t('审批时间'),
        dataIndex: 'approvalTime',
        search: false,
        width: 180,
      },
      {
        title: t('审批意见'),
        dataIndex: 'approvalReason',
        search: false,
        width: 180,
        ellipsis: true,
        renderText: (value) => value || '-',
      },
      {
        title: t('有效期起'),
        dataIndex: 'validStartTime',
        search: false,
        width: 180,
      },
      {
        title: t('有效期止'),
        dataIndex: 'validEndTime',
        search: false,
        width: 180,
      },
    ],
    [t],
  );

  const pendingTable = (
    <ProTable<SensitiveInfoApprovalRecord, SensitiveInfoApprovalPendingFilters>
      actionRef={pendingActionRef}
      rowKey="id"
      size="small"
      columns={pendingColumns}
      request={async (params) => {
        const page = await queryPendingSensitiveInfoApprovals({
          pageIndex: params.current ?? 1,
          pageSize: params.pageSize ?? 100,
          filters: {
            applyUserId: params.applyUserId,
            applyUserName: params.applyUserName,
            contractNo: params.contractNo,
          },
        });
        pendingPageRowsRef.current = page.list;
        return { data: page.list, success: true, total: page.total };
      }}
      rowSelection={
        canManage
          ? {
              selectedRowKeys,
              onChange: setSelectedRowKeys,
            }
          : undefined
      }
      search={{ labelWidth: 110, defaultCollapsed: false }}
      options={{ reload: true, density: true, setting: true }}
      pagination={{ showSizeChanger: true, defaultPageSize: 100 }}
      scroll={{ x: 1200 }}
      tableAlertRender={false}
      toolbar={
        canManage
          ? {
              actions: [
                <Button
                  key="select-page"
                  onClick={() =>
                    setSelectedRowKeys(
                      pendingPageRowsRef.current.map((record) => record.id),
                    )
                  }
                >
                  {t('全部选择')}
                </Button>,
                <Button
                  key="select-none"
                  onClick={() => setSelectedRowKeys([])}
                  disabled={selectedRowKeys.length === 0}
                >
                  {t('取消全部')}
                </Button>,
                <Button
                  key="approve"
                  type="primary"
                  onClick={() =>
                    openApprovalModal(
                      'APPROVED',
                      selectedRowKeys.map(String),
                      '批量通过审批',
                    )
                  }
                >
                  {t('批量通过')}
                </Button>,
                <Button
                  key="reject"
                  danger
                  onClick={() =>
                    openApprovalModal(
                      'REJECTED',
                      selectedRowKeys.map(String),
                      '批量拒绝审批',
                    )
                  }
                >
                  {t('批量拒绝')}
                </Button>,
              ],
            }
          : undefined
      }
    />
  );

  const historyTable = (
    <ProTable<SensitiveInfoApprovalRecord, SensitiveInfoApprovalHistoryFilters>
      actionRef={historyActionRef}
      rowKey="id"
      size="small"
      columns={historyColumns}
      request={async (params) => {
        const page = await querySensitiveInfoApprovalHistory({
          pageIndex: params.current ?? 1,
          pageSize: params.pageSize ?? 100,
          filters: {
            applyUserName: params.applyUserName,
            contractNo: params.contractNo,
            approvalStatus: params.approvalStatus as ApprovalStatus | '',
          },
        });
        return { data: page.list, success: true, total: page.total };
      }}
      search={{ labelWidth: 110, defaultCollapsed: false }}
      options={{ reload: true, density: true, setting: true }}
      pagination={{ showSizeChanger: true, defaultPageSize: 100 }}
      scroll={{ x: 1700 }}
    />
  );

  const tabItems: TabsProps['items'] = [
    { key: 'pending', label: t('待审批列表'), children: pendingTable },
    { key: 'history', label: t('审批历史'), children: historyTable },
  ];

  return (
    <PageContainer title={t('敏感信息审批')}>
      <Tabs items={tabItems} destroyOnHidden />
      <Modal
        title={approvalModal ? t(approvalModal.titleKey) : undefined}
        open={Boolean(approvalModal)}
        onCancel={closeApprovalModal}
        onOk={() => void confirmApproval()}
        confirmLoading={approvalSubmitting}
        destroyOnClose
      >
        <Form form={approvalForm} layout="vertical">
          <Form.Item label={t('审批意见')} name="approvalReason">
            <Input.TextArea
              rows={4}
              placeholder={t('请输入审批意见（可选）')}
            />
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default SensitiveInfoApprovalPage;
