import {
  cancelCaseEntrust,
  getCaseEntrustSettingInit,
  preloadCaseEntrustUsers,
  queryCaseEntrustSettings,
  submitCaseEntrust,
} from '@/features/case-manager/case-entrust-setting/api';
import type {
  CaseEntrustOption,
  CaseEntrustPreloadResponse,
  CaseEntrustSettingInitResponse,
  CaseEntrustSettingListItem,
  CaseEntrustSettingQueryRequest,
} from '@/features/case-manager/case-entrust-setting/types';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { App, Button, Checkbox, Form, Input, InputNumber, Modal, Select, Space, Tag } from 'antd';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type EntrustFormValues = {
  targetPositionId?: string;
  targetUserIds?: string[];
  days?: number;
  remark?: string;
};

const defaultFilters: Partial<CaseEntrustSettingQueryRequest> = {
  isEntrustment: 'N',
};

const toSelectOptions = (items: CaseEntrustOption[]) =>
  items.map((item) => ({
    value: item.value,
    label: item.label || item.labelEn || item.value,
  }));

const CaseEntrustSettingPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [initData, setInitData] = useState<CaseEntrustSettingInitResponse>();
  const [selectedRows, setSelectedRows] = useState<CaseEntrustSettingListItem[]>([]);
  const [modalOpen, setModalOpen] = useState(false);
  const [preload, setPreload] = useState<CaseEntrustPreloadResponse>();
  const [preloadLoading, setPreloadLoading] = useState(false);
  const [submitLoading, setSubmitLoading] = useState(false);
  const [form] = Form.useForm<EntrustFormValues>();

  useEffect(() => {
    void (async () => {
      const response = await getCaseEntrustSettingInit();
      setInitData(response);
    })();
  }, []);

  const reloadTable = () => {
    actionRef.current?.reload();
    setSelectedRows([]);
  };

  const loadPreEntrust = async (targetPositionId?: string) => {
    const taskIds = selectedRows.map((item) => item.taskId);
    if (taskIds.length === 0) {
      return;
    }
    setPreloadLoading(true);
    try {
      const response = await preloadCaseEntrustUsers({ taskIds, targetPositionId });
      setPreload(response);
      form.setFieldsValue({
        targetPositionId: response.selectedPositionId ?? undefined,
        targetUserIds: [],
      });
    } finally {
      setPreloadLoading(false);
    }
  };

  const openEntrustModal = async () => {
    if (selectedRows.length === 0) {
      message.warning(t('请选择需要代管的案件'));
      return;
    }
    if (selectedRows.some((item) => item.isEntrustment === 'Y')) {
      message.warning(t('当前选中案件已设置代管，不能设置代管'));
      return;
    }
    setModalOpen(true);
    await loadPreEntrust();
  };

  const handleCancelEntrust = async () => {
    if (selectedRows.length === 0) {
      message.warning(t('请选择需要取消代管的案件'));
      return;
    }
    if (selectedRows.some((item) => item.isEntrustment !== 'Y')) {
      message.warning(t('当前选中案件未代管，不能取消代管'));
      return;
    }
    await cancelCaseEntrust(selectedRows.map((item) => item.taskId));
    message.success(t('取消代管成功'));
    reloadTable();
  };

  const handleSubmitEntrust = async () => {
    const values = await form.validateFields();
    if (!values.targetPositionId || !values.targetUserIds?.length || !values.days) {
      return;
    }
    setSubmitLoading(true);
    try {
      await submitCaseEntrust({
        taskIds: selectedRows.map((item) => item.taskId),
        targetPositionId: values.targetPositionId,
        targetUserIds: values.targetUserIds,
        days: values.days,
        remark: values.remark,
      });
      message.success(t('设置代管成功'));
      setModalOpen(false);
      setPreload(undefined);
      form.resetFields();
      reloadTable();
    } finally {
      setSubmitLoading(false);
    }
  };

  const columns = useMemo<ProColumns<CaseEntrustSettingListItem>[]>(
    () => [
      {
        title: t('任务队列'),
        dataIndex: 'taskCategoryId',
        valueType: 'select',
        fieldProps: {
          options: toSelectOptions(initData?.taskCategories ?? []),
          showSearch: true,
        },
        render: (_, record) => record.taskCategoryName || record.taskCategoryId,
      },
      { title: t('手机号'), dataIndex: 'phoneNbr', hideInTable: true },
      { title: t('车牌号'), dataIndex: 'vehicleRegistrationNbr', hideInTable: true },
      { title: t('证件号码'), dataIndex: 'businessPartnerId', hideInTable: true },
      { title: t('客户名称'), dataIndex: 'bpName' },
      { title: t('合同号'), dataIndex: 'contractNo' },
      { title: t('逾期天数从'), dataIndex: 'dueDateFrom', hideInTable: true },
      { title: t('逾期天数到'), dataIndex: 'dueDateTo', hideInTable: true },
      { title: t('还款状态'), dataIndex: 'paymentStatus', hideInTable: true },
      { title: t('ET状态'), dataIndex: 'etStatus', hideInTable: true },
      {
        title: t('重组标识'),
        dataIndex: 'restructureFlag',
        hideInTable: true,
        valueType: 'select',
        fieldProps: { options: toSelectOptions(initData?.restructureFlagOptions ?? []) },
      },
      {
        title: t('PTP结果'),
        dataIndex: 'ptpBroken',
        hideInTable: true,
        valueType: 'select',
        fieldProps: { options: toSelectOptions(initData?.ptpBrokenOptions ?? []) },
      },
      { title: t('当前租期从'), dataIndex: 'rentalTermsMin', hideInTable: true },
      { title: t('当前租期到'), dataIndex: 'rentalTermsMax', hideInTable: true },
      { title: t('未还租期从'), dataIndex: 'rentalUnPaidMin', hideInTable: true },
      { title: t('未还租期到'), dataIndex: 'rentalUnPaidMax', hideInTable: true },
      {
        title: t('城市区域'),
        dataIndex: 'regionCode',
        hideInTable: true,
        valueType: 'select',
        fieldProps: {
          options: toSelectOptions(initData?.regions ?? []),
          showSearch: true,
        },
      },
      { title: t('付款日从'), dataIndex: 'od1DueDaysMin', hideInTable: true },
      { title: t('付款日到'), dataIndex: 'od1DueDaysMax', hideInTable: true },
      { title: t('省份'), dataIndex: 'stateNme' },
      {
        title: t('是否代管'),
        dataIndex: 'isEntrustment',
        valueType: 'select',
        fieldProps: { options: toSelectOptions(initData?.isEntrustmentOptions ?? []) },
        render: (_, record) => (
          <Tag color={record.isEntrustment === 'Y' ? 'processing' : 'default'}>
            {record.isEntrustment === 'Y' ? t('已代管') : t('未代管')}
          </Tag>
        ),
      },
      { title: t('当前处理人'), dataIndex: 'userId', search: false },
      { title: t('代管人'), dataIndex: 'entrustmentUser', search: false },
      { title: t('逾期天数'), dataIndex: 'overdueDD', search: false },
      { title: t('逾期金额'), dataIndex: 'totalODAmt', search: false },
      { title: t('城市'), dataIndex: 'cityNme', search: false },
      { title: t('区域'), dataIndex: 'cityRegion', search: false },
      { title: t('代管用户'), dataIndex: 'mandataryUser', hideInTable: true },
    ],
    [initData, t],
  );

  return (
    <PageContainer
      title={t('案件代管')}
      subTitle={t('查询未代管案件、批量设置代管或取消代管。')}
    >
      <ProTable<CaseEntrustSettingListItem, CaseEntrustSettingQueryRequest>
        rowKey="taskId"
        size={"small"}
        actionRef={actionRef}
        columns={columns}
        rowSelection={{
          selectedRowKeys: selectedRows.map((item) => item.taskId),
          onChange: (_, rows) => setSelectedRows(rows),
        }}
        search={{ labelWidth: 110, defaultCollapsed: false }}
        form={{ initialValues: defaultFilters }}
        options={{ reload: true, density: true, setting: true }}
        pagination={{ defaultPageSize: 10, showSizeChanger: true }}
        scroll={{ x: 1600 }}
        toolBarRender={() => [
          <Space key="actions">
            <Button type="primary" onClick={() => void openEntrustModal()}>
              {t('设置代管')}
            </Button>
            <Button danger onClick={() => void handleCancelEntrust()}>
              {t('取消代管')}
            </Button>
          </Space>,
        ]}
        request={async (params) => {
          const response = await queryCaseEntrustSettings({
            ...defaultFilters,
            ...params,
            page: params.current ?? 1,
            size: params.pageSize ?? 100,
          });
          return {
            data: response.list,
            success: true,
            total: response.total,
          };
        }}
      />

      <Modal
        title={t('设置代管')}
        open={modalOpen}
        confirmLoading={submitLoading}
        onCancel={() => {
          setModalOpen(false);
          setPreload(undefined);
          form.resetFields();
        }}
        onOk={() => void handleSubmitEntrust()}
        destroyOnHidden
      >
        <Form<EntrustFormValues> layout="vertical" form={form}>
          <Form.Item
            name="targetPositionId"
            label={t('代管岗位')}
            rules={[{ required: true, message: t('请选择代管岗位') }]}
          >
            <Select
              loading={preloadLoading}
              options={toSelectOptions(preload?.positionOptions ?? [])}
              onChange={(value) => void loadPreEntrust(value)}
            />
          </Form.Item>
          <Form.Item
            name="targetUserIds"
            label={t('代管用户')}
            rules={[{ required: true, message: t('请选择代管用户') }]}
          >
            <Checkbox.Group
              options={toSelectOptions(preload?.userOptions ?? [])}
              style={{ display: 'grid', gridTemplateColumns: 'repeat(2, minmax(0, 1fr))', rowGap: 8 }}
            />
          </Form.Item>
          <Form.Item
            name="days"
            label={t('代管天数')}
            rules={[{ required: true, message: t('请输入代管天数') }]}
          >
            <InputNumber min={1} precision={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="remark"
            label={t('备注')}
            rules={[
              {
                validator: async (_, value?: string) => {
                  if (!value) {
                    return;
                  }
                  let count = 0;
                  for (const char of value) {
                    count += char.charCodeAt(0) > 255 ? 2 : 1;
                  }
                  if (count > 600) {
                    throw new Error(t('备注不能超过300个中文字符'));
                  }
                },
              },
            ]}
          >
            <Input.TextArea rows={4} showCount maxLength={300} />
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default CaseEntrustSettingPage;
