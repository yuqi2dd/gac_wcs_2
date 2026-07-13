import {
  batchApplyContractDesensitization,
  exportContracts,
  getContractQueryOptions,
  queryContracts,
} from './api';
import {
  buildContractQueryColumns,
  contractQueryFields,
  initialOperatorValues,
  type ContractQueryFieldConfig,
} from './config';
import type {
  ContractQueryOperator,
  ContractQueryOptionsResponse,
  ContractQueryRequest,
  ContractQueryRow,
} from './types';
import {
  DownloadOutlined,
  ReloadOutlined,
  SafetyCertificateOutlined,
  SearchOutlined,
  UpOutlined,
} from '@ant-design/icons';
import type { ActionType } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useNavigate } from '@umijs/max';
import { App, Button, Col, Form, Input, Modal, Row, Select, Space } from 'antd';
import type { SortOrder } from 'antd/es/table/interface';
import { createStyles } from 'antd-style';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

type QueryFormValues = Partial<ContractQueryRequest>;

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
}));

const cleanPayload = (values: QueryFormValues): ContractQueryRequest => {
  const payload: ContractQueryRequest = {};
  Object.entries(values).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return;
    }
    payload[key as keyof ContractQueryRequest] = value as never;
  });
  return payload;
};

const normalizeSort = (
  sorter: Record<string, SortOrder> | undefined,
): Pick<ContractQueryRequest, 'orderBy' | 'orderSort'> => {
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
  options: ContractQueryOptionsResponse['options'],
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

const ContractQueryPage: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const { message } = App.useApp();
  const navigate = useNavigate();
  const [form] = Form.useForm<QueryFormValues>();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const [advancedOpen, setAdvancedOpen] = useState(false);
  const [selectedRows, setSelectedRows] = useState<ContractQueryRow[]>([]);
  const [queryOptions, setQueryOptions] = useState<
    ContractQueryOptionsResponse['options']
  >({});

  useEffect(() => {
    void getContractQueryOptions().then((response) => {
      setQueryOptions(response.options ?? {});
    });
  }, []);

  const visibleFields = useMemo(
    () => contractQueryFields.filter((field) => advancedOpen || !field.advanced),
    [advancedOpen],
  );

  const columns = useMemo(
    () =>
      buildContractQueryColumns(t, (record) => {
        navigate(
          `/collection-query/contract-query/detail/${encodeURIComponent(record.contractId)}?backPath=${encodeURIComponent(
            '/collection-query/contract-query',
          )}`,
        );
      }),
    [navigate, t],
  );

  const renderFieldInput = (field: ContractQueryFieldConfig) => {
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
        <Select<ContractQueryOperator>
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

  const renderQueryField = (field: ContractQueryFieldConfig) => (
    <Col key={field.name} xs={24} sm={12} lg={8} xl={6}>
      <Form.Item name={field.name} label={t(field.label)}>
        {renderFieldInput(field)}
      </Form.Item>
    </Col>
  );

  const handleSearch = async () => {
    await form.validateFields();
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
    const payload = await buildCurrentPayload();
    await exportContracts(payload);
    message.success(t('导出已开始'));
  };

  const handleBatchDesensitization = () => {
    const contractNos = selectedRows
      .map((record) => record.contractNo)
      .filter((contractNo): contractNo is string => !!contractNo);
    Modal.confirm({
      title: t('确认提交批量脱敏申请？'),
      content: t('已选择{{count}}个合同', { count: contractNos.length }),
      onOk: async () => {
        const response = await batchApplyContractDesensitization(contractNos);
        const failMessages = response.failMessages?.filter(Boolean) ?? [];
        if (response.failCount > 0) {
          Modal.warning({
            title:
              response.successCount > 0
                ? t('部分脱敏申请失败')
                : t('脱敏申请失败'),
            content: (
              <div>
                <div>
                  {t('脱敏申请已提交：成功{{success}}条，失败{{fail}}条', {
                    success: response.successCount,
                    fail: response.failCount,
                  })}
                </div>
                {failMessages.length > 0 && (
                  <ul
                    style={{
                      marginBlock: 12,
                      paddingInlineStart: 20,
                      maxHeight: 240,
                      overflow: 'auto',
                    }}
                  >
                    {failMessages.map((item) => (
                      <li key={item}>{item}</li>
                    ))}
                  </ul>
                )}
              </div>
            ),
          });
        } else {
          message.success(
            t('脱敏申请已提交：成功{{success}}条，失败{{fail}}条', {
              success: response.successCount,
              fail: response.failCount,
            }),
          );
        }
        setSelectedRows([]);
      },
    });
  };

  return (
    <PageContainer title={t('合同查询')}>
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

      <ProTable<ContractQueryRow>
        actionRef={actionRef}
        rowKey="contractId"
        size="small"
        search={false}
        columns={columns}
        scroll={{ x: 1240 }}
        pagination={{
          defaultPageSize: 20,
          showSizeChanger: true,
        }}
        rowSelection={{
          selectedRowKeys: selectedRows.map((record) => record.contractId),
          onChange: (_, rows) => setSelectedRows(rows),
          getCheckboxProps: (record) => ({
            disabled: !record.contractNo,
          }),
        }}
        toolBarRender={() => [
          <Button
            key="export"
            icon={<DownloadOutlined />}
            onClick={() => void handleExport()}
          >
            {t('导出')}
          </Button>,
          <Button
            key="desensitization"
            type="primary"
            icon={<SafetyCertificateOutlined />}
            disabled={selectedRows.length === 0}
            onClick={handleBatchDesensitization}
          >
            {t('批量脱敏申请')}({selectedRows.length})
          </Button>,
        ]}
        request={async (params, sorter) => {
          const values = cleanPayload(form.getFieldsValue());
          const response = await queryContracts({
            ...values,
            ...normalizeSort(sorter as Record<string, SortOrder> | undefined),
            page: params.current,
            size: params.pageSize,
          });
          return {
            data: response.list,
            total: response.total,
            success: true,
          };
        }}
      />
    </PageContainer>
  );
};

export default ContractQueryPage;
