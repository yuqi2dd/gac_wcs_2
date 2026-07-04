import {
  type ProColumns,
  type ProDescriptionsItemProps,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import {
  ApplyFormModal,
  type ApplyModalValues,
  type SelectedItem,
} from '@/features/tab-page/feeWaiveoff/ApplyFormModal';
import {
  cancelFeeWaiveoff,
  applyFeeWaiveoff,
  getFeeWaiveoffCancelDetail,
  getFeeWaiveoffTab,
  resyncFeeWaiveoff,
} from '@/features/tab-page/feeWaiveoff/api';
import { CancelDetailModal } from '@/features/tab-page/feeWaiveoff/CancelDetailModal';
import {
  CancelFormModal,
  type CancelModalValues,
} from '@/features/tab-page/feeWaiveoff/CancelFormModal';
import type {
  FeeWaiveoffApproverOption,
  FeeWaiveoffCancelDetail,
  FeeWaiveoffChargeRow,
  FeeWaiveoffHistoryGroup,
  FeeWaiveoffHistoryItem,
  FeeWaiveoffOverdueRow,
  FeeWaiveoffRentalInterestRow,
  FeeWaiveoffTabDto,
  FeeWaiveoffWriteoffRow,
} from '@/features/tab-page/feeWaiveoff/types';
import { useTabPageStyles } from '@/features/tab-page/styles';
import {
  Alert,
  Button,
  Card,
  Collapse,
  Empty,
  Form,
  Space,
  Tag,
  message,
} from 'antd';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

const useLocalStyles = createStyles(({ token, css }) => ({
  summary: css`
    padding: 12px 16px;
    border-radius: 8px;
    border: 1px solid ${token.colorBorderSecondary};
    background: ${token.colorFillAlter};
  `,
  sectionGap: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  toolbar: css`
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  `,
}));

type SummaryInfo = {
  borrowerName?: string;
  contractNo?: string;
  writeoffCase?: string;
  selectedAmt?: string;
};

const parseNumber = (value?: string | null) => {
  const parsed = Number(value ?? 0);
  return Number.isFinite(parsed) ? parsed : 0;
};

const buildApproverOptions = (items: FeeWaiveoffApproverOption[]) =>
  items.map((item) => ({
    value: `${item.userId}@${item.positionId}`,
    label: `${item.userName || item.userId} / ${item.positionName || item.positionId}`,
  }));

const FeeWaiveoffTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  const { styles: tabStyles } = useTabPageStyles();
  const { styles } = useLocalStyles();
  const [data, setData] = useState<FeeWaiveoffTabDto>();
  const [loading, setLoading] = useState(false);
  const [selectedItems, setSelectedItems] = useState<SelectedItem[]>([]);
  const [applyOpen, setApplyOpen] = useState(false);
  const [cancelOpen, setCancelOpen] = useState(false);
  const [cancelDetail, setCancelDetail] = useState<FeeWaiveoffCancelDetail>();
  const [saving, setSaving] = useState(false);
  const [currentGroup, setCurrentGroup] = useState<FeeWaiveoffHistoryGroup>();
  const [applyForm] = Form.useForm<ApplyModalValues>();
  const [cancelForm] = Form.useForm<CancelModalValues>();

  const taskId = detail.taskId;
  const caseId = detail.caseId;
  const contractId = detail.contractId;

  const loadData = async () => {
    if (!taskId || !caseId || !contractId) {
      return;
    }
    setLoading(true);
    try {
      const response = await getFeeWaiveoffTab(taskId, caseId, contractId);
      setData(response);
      setSelectedItems([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadData();
  }, [taskId, caseId, contractId]);

  const totalSelectedAmount = useMemo(
    () => selectedItems.reduce((sum, item) => sum + parseNumber(item.waiveAmount), 0).toFixed(2),
    [selectedItems],
  );

  const syncSelectedItem = (nextItem: SelectedItem) => {
    setSelectedItems((current) => {
      const exists = current.some((item) => item.itemKey === nextItem.itemKey);
      if (!exists) {
        return [...current, nextItem];
      }
      return current.map((item) => (item.itemKey === nextItem.itemKey ? nextItem : item));
    });
  };

  const removeSelectedItem = (itemKey: string) => {
    setSelectedItems((current) => current.filter((item) => item.itemKey !== itemKey));
  };

  const selectedKeys = useMemo(() => selectedItems.map((item) => item.itemKey), [selectedItems]);

  const chargeSelection = {
    selectedRowKeys: selectedKeys,
    onSelect: (record: FeeWaiveoffChargeRow, selected: boolean) => {
      if (selected) {
        syncSelectedItem({
          itemKey: record.itemKey,
          itemType: 'charge',
          label: `${record.chargeTypeName || record.chargeCode} / ${record.availableAmt || '0'}`,
          chargeCode: record.chargeCode,
          chargeSeq: record.chargeSeq ?? undefined,
          baseAmount: record.availableAmt || '0',
          waiveAmount: record.availableAmt || '0',
        });
      } else {
        removeSelectedItem(record.itemKey);
      }
    },
    onSelectAll: (_selected: boolean, _selectedRows: FeeWaiveoffChargeRow[], changeRows: FeeWaiveoffChargeRow[]) => {
      changeRows.forEach((record) => {
        const checked = !selectedKeys.includes(record.itemKey);
        if (checked) {
          syncSelectedItem({
            itemKey: record.itemKey,
            itemType: 'charge',
            label: `${record.chargeTypeName || record.chargeCode} / ${record.availableAmt || '0'}`,
            chargeCode: record.chargeCode,
            chargeSeq: record.chargeSeq ?? undefined,
            baseAmount: record.availableAmt || '0',
            waiveAmount: record.availableAmt || '0',
          });
        } else {
          removeSelectedItem(record.itemKey);
        }
      });
    },
    getCheckboxProps: (record: FeeWaiveoffChargeRow) => ({ disabled: record.disabled }),
  };

  const overdueSelection = {
    selectedRowKeys: selectedKeys,
    onSelect: (record: FeeWaiveoffOverdueRow, selected: boolean) => {
      if (selected) {
        syncSelectedItem({
          itemKey: record.itemKey,
          itemType: 'overdue',
          label: `Rental ${record.rentalId}-${record.overdueSeq}`,
          rentalId: record.rentalId ?? undefined,
          overdueSeq: record.overdueSeq ?? undefined,
          fromDate: record.fromDate ?? undefined,
          toDate: record.toDate ?? undefined,
          baseAmount: record.availableAmt || '0',
          waiveAmount: record.availableAmt || '0',
        });
      } else {
        removeSelectedItem(record.itemKey);
      }
    },
    getCheckboxProps: (record: FeeWaiveoffOverdueRow) => ({ disabled: record.disabled }),
  };

  const rentalSelection = {
    selectedRowKeys: selectedKeys,
    onSelect: (record: FeeWaiveoffRentalInterestRow, selected: boolean) => {
      if (selected) {
        syncSelectedItem({
          itemKey: record.itemKey,
          itemType: 'rental',
          label: `Rental ${record.rentalId}`,
          rentalId: record.rentalId ?? undefined,
          baseAmount: record.availableAmt || '0',
          waiveAmount: record.availableAmt || '0',
        });
      } else {
        removeSelectedItem(record.itemKey);
      }
    },
    getCheckboxProps: (record: FeeWaiveoffRentalInterestRow) => ({ disabled: record.disabled }),
  };

  const writeoffSelection = {
    selectedRowKeys: selectedKeys,
    onSelect: (record: FeeWaiveoffWriteoffRow, selected: boolean) => {
      if (selected) {
        syncSelectedItem({
          itemKey: record.itemKey,
          itemType: 'writeoff',
          label: record.label || record.waiveType,
          waiveType: record.waiveType,
          baseAmount: record.availableAmt || '0',
          waiveAmount: record.availableAmt || '0',
        });
      } else {
        removeSelectedItem(record.itemKey);
      }
    },
    getCheckboxProps: (record: FeeWaiveoffWriteoffRow) => ({ disabled: record.disabled }),
  };

  const approverOptions = useMemo(
    () => buildApproverOptions(data?.approverOptions ?? []),
    [data?.approverOptions],
  );

  const summaryInfo = useMemo<SummaryInfo>(
    () => ({
      borrowerName: data?.borrowerName || '-',
      contractNo: data?.contractNo || '-',
      writeoffCase: data?.writeoffCase ? t('已核销') : t('未核销'),
      selectedAmt: totalSelectedAmount,
    }),
    [data?.borrowerName, data?.contractNo, data?.writeoffCase, t, totalSelectedAmount],
  );

  const summaryColumns = useMemo<ProDescriptionsItemProps<SummaryInfo>[]>(
    () => [
      { title: t('客户'), dataIndex: 'borrowerName' },
      { title: t('合同号'), dataIndex: 'contractNo' },
      { title: t('案件状态'), dataIndex: 'writeoffCase' },
      { title: t('已选减免金额'), dataIndex: 'selectedAmt' },
    ],
    [t],
  );

  const writeoffColumns = useMemo<ProColumns<FeeWaiveoffWriteoffRow>[]>(
    () => [
      { title: t('减免类型'), dataIndex: 'label' },
      { title: t('可减免金额'), dataIndex: 'availableAmt' },
      {
        title: t('状态'),
        render: (_, record) =>
          record.disabled ? (
            <Tag color="warning">{record.disabledReason || t('不可选')}</Tag>
          ) : (
            <Tag color="success">{t('可选')}</Tag>
          ),
      },
    ],
    [t],
  );

  const chargeColumns = useMemo<ProColumns<FeeWaiveoffChargeRow>[]>(
    () => [
      { title: t('费用类型'), dataIndex: 'chargeTypeName' },
      { title: t('费用金额'), dataIndex: 'chargeAmt' },
      { title: t('顺序'), dataIndex: 'chargeSeq' },
      { title: t('已减免'), dataIndex: 'waivedAmt' },
      { title: t('已入账'), dataIndex: 'settleAmt' },
      { title: t('已调整'), dataIndex: 'adjustedAmt' },
      { title: t('可减免'), dataIndex: 'availableAmt' },
    ],
    [t],
  );

  const overdueColumns = useMemo<ProColumns<FeeWaiveoffOverdueRow>[]>(
    () => [
      { title: t('月供ID'), dataIndex: 'rentalId' },
      { title: t('顺序'), dataIndex: 'overdueSeq' },
      { title: t('逾期利息'), dataIndex: 'overdueAmt' },
      { title: t('开始日期'), dataIndex: 'fromDate' },
      { title: t('结束日期'), dataIndex: 'toDate' },
      { title: t('已减免'), dataIndex: 'waivedAmt' },
    ],
    [t],
  );

  const rentalColumns = useMemo<ProColumns<FeeWaiveoffRentalInterestRow>[]>(
    () => [
      { title: t('月供ID'), dataIndex: 'rentalId' },
      { title: t('利息金额'), dataIndex: 'interestAmt' },
      { title: t('可减免'), dataIndex: 'availableAmt' },
    ],
    [t],
  );

  const handleOpenCancelDetail = async (waiveoffId: string) => {
    const response = await getFeeWaiveoffCancelDetail(waiveoffId);
    setCancelDetail(response);
  };

  const handleResync = async (waiveoffId: string) => {
    await resyncFeeWaiveoff(waiveoffId);
    message.success(t('重发同步已完成'));
    await loadData();
  };

  const historyItemColumns = useMemo<ProColumns<FeeWaiveoffHistoryItem>[]>(
    () => [
      { title: t('类型'), dataIndex: 'waiveTypeLabel' },
      { title: t('减免金额'), dataIndex: 'waiveAmt' },
      { title: t('百分比'), dataIndex: 'waivePercent' },
      { title: t('月供ID'), dataIndex: 'waiveRental' },
      { title: t('费用代码'), dataIndex: 'chargeCode' },
      { title: t('审批状态'), dataIndex: 'approveStatus' },
      { title: t('同步状态'), dataIndex: 'syncStatus' },
      { title: t('同步信息'), dataIndex: 'syncMessage' },
      {
        title: t('操作'),
        render: (_, row) => (
          <Space>
            {row.canResync ? (
              <Button type="link" onClick={() => void handleResync(row.waiveoffId)}>
                {t('重发同步')}
              </Button>
            ) : null}
            {row.canViewCancel ? (
              <Button type="link" onClick={() => void handleOpenCancelDetail(row.waiveoffId)}>
                {t('查看取消')}
              </Button>
            ) : null}
          </Space>
        ),
      },
    ],
    [t],
  );

  const handleCloseApplyModal = () => {
    setApplyOpen(false);
    applyForm.resetFields();
  };

  const handleCloseCancelModal = () => {
    setCancelOpen(false);
    cancelForm.resetFields();
    setCurrentGroup(undefined);
  };

  const openCancelModal = (group: FeeWaiveoffHistoryGroup) => {
    setCurrentGroup(group);
    cancelForm.resetFields();
    setCancelOpen(true);
  };

  const handleSubmitApply = async (values: ApplyModalValues) => {
    if (!data || !values.approverKey) {
      return false;
    }
    const [approverUserId, approverPositionId] = String(values.approverKey).split('@');
    setSaving(true);
    try {
      await applyFeeWaiveoff({
        taskId: data.taskId,
        caseId: data.caseId,
        contractId: data.contractId,
        approverUserId,
        approverPositionId,
        reason: values.reason || '',
        confirmAbs: data.absCase,
        items: selectedItems.map(({ itemKey: _itemKey, label: _label, ...rest }) => rest),
      });
      message.success(t('费用减免申请已提交'));
      handleCloseApplyModal();
      await loadData();
      return true;
    } finally {
      setSaving(false);
    }
  };

  const handleSubmitCancel = async (values: CancelModalValues) => {
    if (!data || !currentGroup) {
      return false;
    }
    setSaving(true);
    try {
      await cancelFeeWaiveoff({
        procInstId: currentGroup.procInstId,
        caseId: data.caseId,
        reason: values.reason || '',
      });
      message.success(t('取消申请已提交'));
      handleCloseCancelModal();
      await loadData();
      return true;
    } finally {
      setSaving(false);
    }
  };

  if (!taskId || !caseId || !contractId) {
    return <Empty description={t('当前任务缺少费用减免页签所需参数。')} />;
  }

  return (
    <div className={tabStyles.root}>
      {data?.absCase ? (
        <Alert showIcon type="warning" message={t('当前案件为 ABS 案件，提交前请谨慎确认。')} />
      ) : null}

      <Card
        title={t('费用减免')}
        size="small"
        loading={loading}
        extra={data?.editable ? <Tag color="processing">{t('可申请')}</Tag> : <Tag>{t('只读')}</Tag>}
      >
        <div className={styles.sectionGap}>
          <ProDescriptions<SummaryInfo>
            column={4}
            size="small"
            columns={summaryColumns}
            dataSource={summaryInfo}
          />

          <div className={styles.toolbar}>
            <div className={styles.summary}>
              {t('已选择 {{count}} 项，合计 {{amount}}', {
                count: selectedItems.length,
                amount: totalSelectedAmount,
              })}
            </div>
            <Button type="primary" disabled={!selectedItems.length} onClick={() => setApplyOpen(true)}>
              {t('发起减免申请')}
            </Button>
          </div>

          {data?.writeoffCase ? (
            <ProTable<FeeWaiveoffWriteoffRow>
              size="small"
              search={false}
              options={false}
              rowKey="itemKey"
              pagination={false}
              rowSelection={writeoffSelection}
              dataSource={data.writeoffAmounts}
              locale={{ emptyText: t('暂无核销后费用') }}
              columns={writeoffColumns}
            />
          ) : (
            <>
              <Card size="small" title={t('费用减免')}>
                <ProTable<FeeWaiveoffChargeRow>
                  size="small"
                  search={false}
                  options={false}
                  rowKey="itemKey"
                  pagination={false}
                  rowSelection={chargeSelection}
                  dataSource={data?.chargeReceivable ?? []}
                  locale={{ emptyText: t('暂无费用') }}
                  columns={chargeColumns}
                />
              </Card>
              <Card size="small" title={t('逾期利息减免')}>
                <ProTable<FeeWaiveoffOverdueRow>
                  size="small"
                  search={false}
                  options={false}
                  rowKey="itemKey"
                  pagination={false}
                  rowSelection={overdueSelection}
                  dataSource={data?.rentalOverdue ?? []}
                  locale={{ emptyText: t('暂无逾期利息') }}
                  columns={overdueColumns}
                />
              </Card>
              <Card size="small" title={t('月供利息减免')}>
                <ProTable<FeeWaiveoffRentalInterestRow>
                  size="small"
                  search={false}
                  options={false}
                  rowKey="itemKey"
                  pagination={false}
                  rowSelection={rentalSelection}
                  dataSource={data?.repaymentPlan ?? []}
                  locale={{ emptyText: t('暂无月供利息') }}
                  columns={rentalColumns}
                />
              </Card>
            </>
          )}
        </div>
      </Card>

      <Card title={t('减免历史')} size="small" loading={loading}>
        <Collapse
          items={(data?.historyGroups ?? []).map((group) => ({
            key: group.procInstId,
            label: `${group.proposer || '-'} / ${group.status || '-'} / ${group.totalWaiveAmt || '0'}`,
            extra: group.canCancel ? (
              <Button
                size="small"
                onClick={(event) => {
                  event.stopPropagation();
                  openCancelModal(group);
                }}
              >
                {t('取消申请')}
              </Button>
            ) : null,
            children: (
              <ProTable<FeeWaiveoffHistoryItem>
                size="small"
                search={false}
                options={false}
                pagination={false}
                rowKey="waiveoffId"
                dataSource={group.items}
                columns={historyItemColumns}
              />
            ),
          }))}
        />
      </Card>

      <ApplyFormModal
        open={applyOpen}
        form={applyForm}
        saving={saving}
        approverOptions={approverOptions}
        selectedItems={selectedItems}
        onClose={handleCloseApplyModal}
        onSubmit={handleSubmitApply}
        onWaiveAmountChange={(itemKey, waiveAmount) =>
          setSelectedItems((current) =>
            current.map((item) => (item.itemKey === itemKey ? { ...item, waiveAmount } : item)),
          )
        }
      />

      <CancelFormModal
        open={cancelOpen}
        form={cancelForm}
        saving={saving}
        onClose={handleCloseCancelModal}
        onSubmit={handleSubmitCancel}
      />

      <CancelDetailModal detail={cancelDetail} onClose={() => setCancelDetail(undefined)} />
    </div>
  );
};

export default FeeWaiveoffTab;
