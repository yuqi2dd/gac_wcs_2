import {
  exportTaskCustomerInfo,
  exportTasks,
  getTaskParallelOptions,
  getTaskQueryOptions,
  queryTasks,
  submitTaskParallel,
} from './api';
import {
  buildTaskQueryColumns,
  initialOperatorValues,
  taskQueryFields,
  type TaskQueryFieldConfig,
} from './config';
import type {
  TaskParallelOptionsResponse,
  TaskQueryOperator,
  TaskQueryOptionsResponse,
  TaskQueryRequest,
  TaskQueryRow,
} from './types';
import {
  DownloadOutlined,
  ReloadOutlined,
  SearchOutlined,
  TeamOutlined,
  UpOutlined,
} from '@ant-design/icons';
import type { ActionType } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useAccess, useNavigate } from '@umijs/max';
import { App, Button, Col, Form, Input, Modal, Row, Select, Space } from 'antd';
import type { SortOrder } from 'antd/es/table/interface';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type QueryFormValues = Partial<TaskQueryRequest>;

type ParallelFormValues = {
  stage?: string;
  targetTaskCategoryId?: string;
  targetPositionId?: string;
  targetUserId?: string;
  memo?: string;
};

const useStyles = createStyles(({ token, css }) => ({
  queryBand: css`
    margin-block-end: ${token.marginMD}px;
    padding: ${token.paddingMD}px ${token.paddingLG}px ${token.paddingSM}px;
    background: ${token.colorBgContainer};
    border: 1px solid ${token.colorBorderSecondary};
    border-radius: ${token.borderRadius}px;
  `,
  fieldInput: css`
    width: 100%;
  `,
  operatorSelect: css`
    width: 74px;
  `,
  actionRow: css`
    display: flex;
    justify-content: space-between;
    gap: ${token.marginSM}px;
    flex-wrap: wrap;
  `,
  failureList: css`
    margin: 12px 0 0;
    padding-inline-start: 20px;
    max-height: 240px;
    overflow: auto;
  `,
  modalHint: css`
    color: ${token.colorTextSecondary};
  `,
}));

const integerRule = {
  pattern: /^\d+$/,
  message: '请输入整数',
};

const moneyRule = {
  pattern: /^\d+(\.\d{1,2})?$/,
  message: '请输入金额，最多两位小数',
};

const cleanPayload = (values: QueryFormValues): TaskQueryRequest => {
  const payload: TaskQueryRequest = {};
  Object.entries(values).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return;
    }
    payload[key as keyof TaskQueryRequest] = value as never;
  });
  return payload;
};

const normalizeSort = (
  sorter: Record<string, SortOrder> | undefined,
): Pick<TaskQueryRequest, 'orderBy' | 'orderSort'> => {
  const firstSort = Object.entries(sorter ?? {}).find(([, order]) => !!order);
  if (!firstSort) {
    return {};
  }
  const [orderBy, order] = firstSort;
  return {
    orderBy,
    orderSort: order === 'ascend' ? 'asc' : 'desc',
  };
};

const toSelectOptions = (
  options: TaskQueryOptionsResponse['options'],
  optionGroup?: string,
) => {
  if (!optionGroup) {
    return [];
  }
  return (options[optionGroup] ?? []).map((item) => ({
    label: item.label,
    value: item.value,
  }));
};

const getSelectedContractNos = (rows: TaskQueryRow[]) =>
  rows
    .map((record) => record.contractNo)
    .filter((contractNo): contractNo is string => !!contractNo)
    .filter((contractNo, index, all) => all.indexOf(contractNo) === index);

const CollectionTaskQueryPage: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const access = useAccess();
  const navigate = useNavigate();
  const { message, modal } = App.useApp();
  const [form] = Form.useForm<QueryFormValues>();
  const [parallelForm] = Form.useForm<ParallelFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [selectedRows, setSelectedRows] = useState<TaskQueryRow[]>([]);
  const [pageRows, setPageRows] = useState<TaskQueryRow[]>([]);
  const [queryOptions, setQueryOptions] = useState<
    TaskQueryOptionsResponse['options']
  >({});
  const [parallelOpen, setParallelOpen] = useState(false);
  const [parallelLoading, setParallelLoading] = useState(false);
  const [parallelOptions, setParallelOptions] = useState<TaskParallelOptionsResponse>();

  useEffect(() => {
    void getTaskQueryOptions().then((response) => {
      setQueryOptions(response.options ?? {});
    });
  }, []);

  useEffect(() => {
    const pageTaskIds = new Set(pageRows.map((record) => record.taskId));
    setSelectedRows((current) =>
      current.filter((record) => pageTaskIds.has(record.taskId)),
    );
  }, [pageRows]);

  const visibleFields = useMemo(
    () => taskQueryFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const selectedContractNos = useMemo(
    () => getSelectedContractNos(selectedRows),
    [selectedRows],
  );

  const openDetail = (record: TaskQueryRow) => {
    const params = new URLSearchParams();
    if (record.taskCategoryId) {
      params.set('taskCategoryId', record.taskCategoryId);
    }
    if (record.contractNo) {
      params.set('contractNo', record.contractNo);
    }
    params.set('backPath', '/collection-query/task-query');
    if (!access.canHandleCollectionTasks) {
      params.set('readOnly', 'true');
    }
    navigate(
      `/collection-query/task-query/detail/${encodeURIComponent(record.taskId)}?${params.toString()}`,
    );
  };

  const columns = useMemo(
    () => buildTaskQueryColumns(t, openDetail),
    [access.canHandleCollectionTasks, navigate, t],
  );

  const renderFieldInput = (field: TaskQueryFieldConfig) => {
    if (field.type === 'select') {
      return (
        <Select
          allowClear
          showSearch
          placeholder={`${t('请选择')}${t(field.label)}`}
          options={toSelectOptions(queryOptions, field.optionGroup)}
          optionFilterProp="label"
        />
      );
    }

    const addonBefore = field.operatorName ? (
      <Form.Item name={field.operatorName} noStyle>
        <Select<TaskQueryOperator>
          className={styles.operatorSelect}
          options={(field.operators ?? ['=']).map((operator) => ({
            label: operator,
            value: operator,
          }))}
        />
      </Form.Item>
    ) : undefined;

    return (
      <Input
        allowClear
        className={styles.fieldInput}
        addonBefore={addonBefore}
        placeholder={`${t('请输入')}${t(field.label)}`}
      />
    );
  };

  const renderQueryField = (field: TaskQueryFieldConfig) => {
    const rules =
      field.type === 'integer'
        ? [integerRule]
        : field.type === 'money'
          ? [moneyRule]
          : undefined;

    return (
      <Col key={field.name} xs={24} sm={12} lg={8} xl={6}>
        <Form.Item name={field.name} label={t(field.label)} rules={rules}>
          {renderFieldInput(field)}
        </Form.Item>
      </Col>
    );
  };

  const handleSearch = async () => {
    await form.validateFields();
    setSelectedRows([]);
    actionRef.current?.reloadAndRest?.();
  };

  const handleReset = () => {
    form.resetFields();
    form.setFieldsValue(initialOperatorValues);
    setSelectedRows([]);
    actionRef.current?.reloadAndRest?.();
  };

  const buildCurrentPayload = async () => {
    const values = await form.validateFields();
    return cleanPayload(values);
  };

  const handleExport = async () => {
    try {
      const payload = await buildCurrentPayload();
      await exportTasks(payload);
      message.success(t('导出已开始'));
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('导出失败'));
    }
  };

  const handleCustomerExport = async () => {
    if (selectedContractNos.length === 0) {
      message.warning(t('请先选择需要导出客户资料的合同'));
      return;
    }
    await exportTaskCustomerInfo({ contractNos: selectedContractNos });
    message.success(t('客户资料导出已开始'));
  };

  const syncParallelForm = (response: TaskParallelOptionsResponse) => {
    const currentMemo = parallelForm.getFieldValue('memo');
    const nextUserValue =
      response.users.find(
        (item) => item.value === parallelForm.getFieldValue('targetUserId'),
      )?.value ?? response.users[0]?.value;

    parallelForm.setFieldsValue({
      stage: response.selectedStage ?? undefined,
      targetTaskCategoryId: response.selectedTaskCategoryId ?? undefined,
      targetPositionId: response.selectedPositionId ?? undefined,
      targetUserId: nextUserValue,
      memo: currentMemo,
    });
  };

  const loadParallelOptions = async (
    stage?: string,
    targetTaskCategoryId?: string,
    targetPositionId?: string,
  ) => {
    setParallelLoading(true);
    try {
      const response = await getTaskParallelOptions(
        stage,
        targetTaskCategoryId,
        targetPositionId,
      );
      setParallelOptions(response);
      syncParallelForm(response);
    } finally {
      setParallelLoading(false);
    }
  };

  const handleOpenParallel = async () => {
    if (selectedRows.length === 0) {
      message.warning(t('请先选择需要并行催收的任务'));
      return;
    }
    setParallelOpen(true);
    await loadParallelOptions();
  };

  const handleParallelSubmit = async () => {
    const values = await parallelForm.validateFields();
    const response = await submitTaskParallel({
      taskIds: selectedRows.map((record) => record.taskId),
      stage: values.stage ?? '',
      targetTaskCategoryId: values.targetTaskCategoryId ?? '',
      targetPositionId: values.targetPositionId ?? '',
      ...(values.targetUserId ? { targetUserId: values.targetUserId } : {}),
      ...(values.memo ? { memo: values.memo } : {}),
    });

    const failRows = response.failRows ?? [];
    if (response.failCount > 0) {
      modal.warning({
        title:
          response.successCount > 0
            ? t('部分并行创建失败')
            : t('并行创建失败'),
        width: 760,
        content: (
          <div>
            <div>
              {t('并行创建完成：成功{{success}}条，失败{{fail}}条', {
                success: response.successCount,
                fail: response.failCount,
              })}
            </div>
            {failRows.length > 0 && (
              <ul className={styles.failureList}>
                {failRows.map((row, index) => (
                  <li
                    key={`${row.contractNo ?? 'row'}-${row.currentTaskCategoryName ?? index}`}
                  >
                    {[
                      row.contractNo ? `${t('合同号')}: ${row.contractNo}` : null,
                      row.cityNme ? `${t('城市')}: ${row.cityNme}` : null,
                      row.currentTaskCategoryName
                        ? `${t('当前所在任务队列')}: ${row.currentTaskCategoryName}`
                        : null,
                      row.reason ? `${t('失败原因')}: ${row.reason}` : null,
                    ]
                      .filter(Boolean)
                      .join(' | ')}
                  </li>
                ))}
              </ul>
            )}
          </div>
        ),
      });
    } else {
      message.success(
        t('并行创建完成：成功{{success}}条，失败{{fail}}条', {
          success: response.successCount,
          fail: response.failCount,
        }),
      );
    }

    setParallelOpen(false);
    setSelectedRows([]);
    parallelForm.resetFields();
    actionRef.current?.reload();
  };

  const renderParallelHint = () => {
    if (!parallelOptions) {
      return null;
    }
    if (parallelOptions.users.length > 0) {
      return null;
    }
    return (
      <div className={styles.modalHint}>
        {t('当前目标队列按 GROUP 分配，提交后将保留未分配状态。')}
      </div>
    );
  };

  return (
    <PageContainer title={t('任务查询')}>
      <div className={styles.queryBand}>
        <Form<QueryFormValues>
          form={form}
          layout="horizontal"
          initialValues={initialOperatorValues}
        >
          <Row gutter={12}>{visibleFields.map(renderQueryField)}</Row>
          <div className={styles.actionRow}>
            <Space>
              <Button
                type="primary"
                icon={<SearchOutlined />}
                onClick={() => void handleSearch()}
              >
                {t('查询')}
              </Button>
              <Button icon={<ReloadOutlined />} onClick={handleReset}>
                {t('重置')}
              </Button>
            </Space>
            <Button
              type="link"
              icon={<UpOutlined rotate={advancedOpen ? 0 : 180} />}
              onClick={() => setAdvancedOpen((open) => !open)}
            >
              {advancedOpen ? t('收起更多条件') : t('展开更多条件')}
            </Button>
          </div>
        </Form>
      </div>

      <ProTable<TaskQueryRow>
        actionRef={actionRef}
        rowKey="taskId"
        size="small"
        search={false}
        columns={columns}
        tableAlertRender={false}
        scroll={{ x: 2480 }}
        pagination={{
          defaultPageSize: 20,
          showSizeChanger: true,
        }}
        rowSelection={{
          selectedRowKeys: selectedRows.map((record) => record.taskId),
          onChange: (_, rows) => setSelectedRows(rows),
        }}
        toolBarRender={() => [
          <Button
            key="export"
            icon={<DownloadOutlined />}
            onClick={() => void handleExport()}
          >
            {t('导出催收任务列表')}
          </Button>,
          <Button
            key="customerExport"
            icon={<DownloadOutlined />}
            disabled={selectedContractNos.length === 0}
            onClick={() => void handleCustomerExport()}
          >
            {t('导出客户信息')}({selectedContractNos.length})
          </Button>,
          <Button
            key="parallel"
            type="primary"
            icon={<TeamOutlined />}
            disabled={selectedRows.length === 0}
            onClick={() => void handleOpenParallel()}
          >
            {t('批量并行催收')}({selectedRows.length})
          </Button>,
        ]}
        request={async (params, sorter) => {
          const values = cleanPayload(form.getFieldsValue());
          const response = await queryTasks({
            ...values,
            ...normalizeSort(sorter as Record<string, SortOrder> | undefined),
            page: params.current,
            size: params.pageSize,
          });
          setPageRows(response.list ?? []);
          return {
            data: response.list,
            total: response.total,
            success: true,
          };
        }}
      />

      <Modal
        title={t('批量并行催收')}
        open={parallelOpen}
        onCancel={() => setParallelOpen(false)}
        onOk={() => void handleParallelSubmit()}
        confirmLoading={parallelLoading}
        destroyOnClose
        width={720}
      >
        <Form<ParallelFormValues>
          form={parallelForm}
          layout="vertical"
          initialValues={{ memo: '' }}
        >
          <Row gutter={12}>
            <Col xs={24} md={12}>
              <Form.Item
                label={t('目标阶段')}
                name="stage"
                rules={[{ required: true, message: t('请选择目标阶段') }]}
              >
                <Select
                  options={(parallelOptions?.stages ?? []).map((item) => ({
                    label: item.label,
                    value: item.value,
                  }))}
                  onChange={(value) => {
                    parallelForm.setFieldsValue({
                      targetTaskCategoryId: undefined,
                      targetPositionId: undefined,
                      targetUserId: undefined,
                    });
                    void loadParallelOptions(value);
                  }}
                />
              </Form.Item>
            </Col>
            <Col xs={24} md={12}>
              <Form.Item
                label={t('目标任务队列')}
                name="targetTaskCategoryId"
                rules={[{ required: true, message: t('请选择目标任务队列') }]}
              >
                <Select
                  options={(parallelOptions?.categories ?? []).map((item) => ({
                    label: item.label,
                    value: item.value,
                  }))}
                  onChange={(value) => {
                    parallelForm.setFieldsValue({
                      targetPositionId: undefined,
                      targetUserId: undefined,
                    });
                    void loadParallelOptions(
                      parallelForm.getFieldValue('stage'),
                      value,
                    );
                  }}
                />
              </Form.Item>
            </Col>
            <Col xs={24} md={12}>
              <Form.Item
                label={t('目标岗位')}
                name="targetPositionId"
                rules={[{ required: true, message: t('请选择目标岗位') }]}
              >
                <Select
                  options={(parallelOptions?.positions ?? []).map((item) => ({
                    label: item.label,
                    value: item.value,
                  }))}
                  onChange={(value) => {
                    parallelForm.setFieldsValue({ targetUserId: undefined });
                    void loadParallelOptions(
                      parallelForm.getFieldValue('stage'),
                      parallelForm.getFieldValue('targetTaskCategoryId'),
                      value,
                    );
                  }}
                />
              </Form.Item>
            </Col>
            <Col xs={24} md={12}>
              <Form.Item label={t('处理人')} name="targetUserId">
                <Select
                  allowClear
                  disabled={(parallelOptions?.users?.length ?? 0) === 0}
                  options={(parallelOptions?.users ?? []).map((item) => ({
                    label: item.label,
                    value: item.value,
                  }))}
                  placeholder={
                    (parallelOptions?.users?.length ?? 0) === 0
                      ? t('当前目标队列无需指定处理人')
                      : `${t('请选择')}${t('处理人')}`
                  }
                />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item label={t('备注')} name="memo" rules={[{ max: 300 }]}>
            <Input.TextArea
              rows={4}
              placeholder={t('请输入备注')}
              maxLength={300}
              showCount
            />
          </Form.Item>
          {renderParallelHint()}
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default CollectionTaskQueryPage;
